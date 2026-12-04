"""AI Agent 引擎：理解意图、调用工具、返回结果"""
import json
import os
from typing import Optional
from sqlalchemy.orm import Session
from app.config import settings
from app import tools, crud
from app.rag_service import search_similar_documents
from app.verifier import HallucinationVerifier


class ZhiYuanAgent:
    """知源 AI Agent 引擎"""

    def __init__(self):
        self.model_name = settings.DEEPSEEK_MODEL
        self.api_key = settings.DEEPSEEK_API_KEY
        self.api_base = settings.DEEPSEEK_API_BASE

    def run(self, user_message: str, history: list, db: Session) -> dict:
        """处理用户消息并返回回复

        Args:
            user_message: 用户输入的文本
            history: 历史消息列表（MessageResponse 对象列表）
            db: 数据库会话

        Returns:
            {"reply": "回复文本", "generated_files": [...]}
        """
        # 1. 构建系统提示词
        tools_desc = '\n'.join([
            f'- {t["name"]}: {t["description"]} 参数: {json.dumps(t["parameters"], ensure_ascii=False)}'
            for t in tools.get_tool_descriptions()
        ])

        system_prompt = f'''你是一个名为"知源"的 AI 智能知识助手，运行在个人知识管理平台中。

## 你的能力范围
你可以做的：
- ✅ 生成 PPT、Word、Excel、思维导图等文件
- ✅ 回答学习、知识类问题（优先搜索知识库，用 search_knowledge）
- ✅ 读取和管理知识库中的文档
- ✅ 识别图片中的文字
- ✅ 帮助用户使用本系统的各项功能

你不能做的：
- ❌ 回答与学习、知识管理、系统使用完全无关的问题

## 上下文理解规则（必须遵守）
- **代词解析**：用户说"它"、"这个"等代词时，必须从上文找到指代对象，**绝对禁止反问"它指什么"**
- **追问处理**：用户追问"继续"、"详细说说"、"还有吗"、"举个例子"等，必须基于上文扩展
- **不要重复**：不要原样重复已说过的内容，在已有基础上补充新信息
- **禁止行为**：禁止说"没有明确说明"、"无法确定"、"请明确"等推诿话语，直接回答
- **示例**：用户问"它和线程有什么区别？" → 直接回答"进程与线程的区别..."，禁止反问

## 核心规则
1. **知识库优先**：用户问学习/知识问题，必须先用 search_knowledge 搜索知识库
2. **文件生成**：用户要求生成文件时，必须立即使用对应的工具
3. **范围限制**：只回答学习、知识管理、系统使用相关的问题
4. **拒绝无关问题**：遇到天气、新闻、娱乐、体育等与学习和系统无关的问题，请回复固定格式：
   {{"intent": "chat", "params": {{"reply": "抱歉，我只能回答学习、知识管理和系统使用相关的问题。请尝试询问知识库中的内容或使用系统功能。"}}}}

## 可用工具
{tools_desc}

**重要：你必须始终输出 JSON 格式（json object），不要输出其他文字。**
## 输出格式（json）
工具调用：{{"intent": "工具名", "params": {{参数}} }}
直接回复：{{"intent": "chat", "params": {{"reply": "回复内容"}} }}

## 工具使用
- 生成PPT：用 generate_ppt，3-5 个章节
- 生成Word：用 generate_docx
- 生成思维导图：用 generate_mindmap
- 生成Excel：用 generate_excel
- 搜索知识库：用 search_knowledge（查知识必用）
- 读取文档：用 read_knowledge_document
- 识别图片：用 extract_image_text

注意：你有完整的文件生成能力，不要说"无法生成"。'''

        # 1.5 硬编码无关问题过滤（不依赖LLM判断）
        unrelated_keywords = ['天气', '新闻', '娱乐', '体育', '股票', '彩票', '明星', '八卦',
                              '电影', '电视剧', '游戏攻略', '美食菜谱', '旅游攻略',
                              '星座', '运势', '算命', '风水', '招聘', '求职',
                              '购物', '优惠', '外卖', '快递', '打车', '导航']
        user_lower = user_message.lower()
        is_unrelated = False
        for kw in unrelated_keywords:
            if kw in user_lower:
                is_unrelated = True
                break
        # 额外检查：如果消息很短（<5字）且不是"你好"之类的问候，也视为无关
        very_short = len(user_message.strip()) < 3

        if is_unrelated and not any(g in user_message for g in ['PPT', 'Word', 'Excel', '文档', '表格', '导图', '知识', '学习', '教育', '学科', '专业', '课程', '学']):
            return {'reply': '抱歉，我只能回答学习、知识管理和系统使用相关的问题。\n\n你可以尝试：\n- 📚 **询问知识库中的内容**（如"什么是进程？"）\n- 📄 **生成文档**（如"帮我生成一份AI发展PPT"）\n- 🔍 **搜索知识库**（如"搜索关于Python的文档"）\n- 🖼️ **识别图片文字**（上传图片自动识别）', 'generated_files': []}

        # 2. 代词消解：自动补充指代对象的说明
        resolved_message = user_message
        if history and len(history) >= 2:
            prev_user_msg = None
            for msg in reversed(history[:-1]):
                if msg.role == 'user':
                    prev_user_msg = msg.content
                    break
            if prev_user_msg:
                import re
                subject = re.sub(r'[？?！!，,。\.]', '', prev_user_msg).strip()
                q_match = re.search(r'什么是(.+?)(？|$)', prev_user_msg)
                if q_match:
                    subject = q_match.group(1).strip()
                pronouns = {'它': subject, '这个': subject, '那个': subject, '它们': subject, '这些': subject, '那些': subject}
                for p, s in pronouns.items():
                    if p in resolved_message and s:
                        resolved_message = resolved_message.replace(p, s, 1)
                        break

        # 3. 构建带历史上下文的消息列表（最多保留最近10轮对话）
        llm_messages = [{'role': 'system', 'content': system_prompt}]
        recent = history[-20:] if len(history) > 20 else history
        for i, msg in enumerate(recent):
            if not hasattr(msg, 'role') or not hasattr(msg, 'content'):
                continue
            # 助手消息存储的是JSON格式，需要提取纯文本回复
            content = msg.content
            if msg.role == 'assistant' and content:
                try:
                    parsed = json.loads(content)
                    if isinstance(parsed, dict):
                        content = parsed.get('params', {}).get('reply', content)
                except (json.JSONDecodeError, TypeError):
                    pass  # 不是JSON就用原文
            # 跳过最后一条历史消息（当前用户消息的原始版），用消解后的版本替代
            if i == len(recent) - 1 and resolved_message != user_message:
                llm_messages.append({'role': 'user', 'content': resolved_message})
            else:
                llm_messages.append({'role': msg.role, 'content': content})

        # 3. 调用 LLM（传入完整消息列表，强制 JSON 输出）
        from langchain_openai import ChatOpenAI

        def _get_llm():
            return ChatOpenAI(
                model=self.model_name,
                openai_api_key=self.api_key,
                openai_api_base=self.api_base,
                temperature=0.1,  # 降低温度使输出更稳定
                max_tokens=4000
            )

        llm = _get_llm()
        response = llm.invoke(llm_messages)
        reply_text = response.content.strip()

        # 4. 尝试解析 JSON
        parsed = None
        for raw_text in [reply_text]:
            cleaned = raw_text.strip()
            # 移除可能存在的 markdown 包围
            if cleaned.startswith('```'):
                lines = cleaned.split('\n')
                if len(lines) > 2:
                    cleaned = '\n'.join(lines[1:-1])
            try:
                parsed = json.loads(cleaned)
                break
            except json.JSONDecodeError:
                continue

        if parsed is None:
            # 第二次尝试：用更严格的提示重试
            try:
                retry_llm = _get_llm()
                retry_resp = retry_llm.invoke([
                    {'role': 'system', 'content': '你是一个JSON输出助手。根据用户消息和工具定义，只输出JSON，不要输出其他文字。'},
                    {'role': 'user', 'content': f'用户说: {user_message}\n\n请判断意图并返回JSON。生成PPT用generate_ppt，生成Word用generate_docx，生成Excel用generate_excel，查看文档用read_knowledge_document，识别图片用extract_image_text，搜索知识库用search_knowledge。只回答学习/知识/系统相关的问题。'}
                ])
                cleaned = retry_resp.content.strip()
                if cleaned.startswith('```'):
                    lines = cleaned.split('\n')
                    if len(lines) > 2:
                        cleaned = '\n'.join(lines[1:-1])
                parsed = json.loads(cleaned)
            except (json.JSONDecodeError, Exception) as e:
                print(f'[Agent] LLM JSON 解析失败: {e}')
                return {'reply': '抱歉，我没有理解你的需求，请换一种方式描述。', 'generated_files': []}

        # 5. 执行工具
        intent = parsed.get('intent', 'chat')
        params = parsed.get('params', {})
        print(f'[Agent] intent={intent}, params={params}')

        # 执行意图得到结果
        if intent == 'generate_ppt':
            result = self._handle_generate_ppt(params, db)
        elif intent == 'generate_docx':
            result = self._handle_generate_docx(params, db)
        elif intent == 'generate_mindmap':
            result = self._handle_generate_mindmap(params, db)
        elif intent == 'generate_excel':
            result = self._handle_generate_excel(params, db)
        elif intent == 'read_knowledge_document':
            result = self._handle_read_document(params, db)
        elif intent == 'extract_image_text':
            result = self._handle_read_image(params, db)
        elif intent == 'search_knowledge':
            result = self._handle_search_knowledge(params, db)
        elif intent == 'list_knowledge_bases':
            result = self._handle_list_knowledge_bases(db)
        else:
            result = {'reply': params.get('reply', '你好！有什么可以帮你的吗？'), 'generated_files': []}

        # 6. 幻觉检测与修复（文件生成结果跳过检测）
        reply_text = result.get('reply', '')
        generated_files = result.get('generated_files', [])

        if reply_text and len(reply_text) > 20 and not generated_files:
            verifier = HallucinationVerifier()
            verdict = verifier.verify(user_message, reply_text)

            if not verdict.get('passed', True) and verdict.get('concerns'):
                concerns = verdict.get('concerns', [])
                score = verdict.get('score', 50)
                print(f'[Verifier] 问题发现 (score={score}): {concerns}')

                # 尝试修复（最多 2 次）
                for attempt in range(2):
                    concerns_text = '\n'.join(concerns)
                    fix_prompt = (
                        f'之前的回复存在以下问题，请修正后重新生成严格准确的回复。\n\n'
                        f'问题：\n{concerns_text}\n\n'
                        f'用户原问题：{user_message}\n\n'
                        f'修正要求：\n'
                        f'- 避免编造不存在的具体数字、日期、引用\n'
                        f'- 如果不确定，明确说明"根据已有信息"或"可能需要核实"\n'
                        f'- 不要承诺系统不具备的能力\n'
                        f'- 保持回答的相关性和准确性\n'
                        f'请直接输出修正后的回复，以 JSON 格式输出，intent 为 "chat"。'
                    )

                    try:
                        from langchain_openai import ChatOpenAI
                        fix_llm = ChatOpenAI(
                            model=self.model_name,
                            openai_api_key=self.api_key,
                            openai_api_base=self.api_base,
                            temperature=0.2,
                            max_tokens=4000,
                                                    )
                        fix_resp = fix_llm.invoke([
                            {'role': 'system', 'content': '你是一个严谨的信息助手。输出 JSON 格式：{"intent":"chat","params":{"reply":"修正后的回复"}}'},
                            {'role': 'user', 'content': fix_prompt}
                        ])
                        fix_text = fix_resp.content.strip()
                        if fix_text.startswith('```'):
                            lines = fix_text.split('\n')
                            if len(lines) > 2:
                                fix_text = '\n'.join(lines[1:-1])
                        fix_parsed = json.loads(fix_text)
                        fix_reply = fix_parsed.get('params', {}).get('reply', '')
                        if fix_reply:
                            # 再次验证修复结果
                            retry_verdict = verifier.verify(user_message, fix_reply)
                            print(f'[Verifier] 第{attempt+1}次修复验证: score={retry_verdict.get("score", 0)}')
                            if retry_verdict.get('passed', False) or retry_verdict.get('score', 0) >= 70:
                                result['reply'] = fix_reply
                                print(f'[Verifier] 修复成功')
                                break
                            else:
                                concerns = retry_verdict.get('concerns', concerns)
                    except Exception as e:
                        print(f'[Verifier] 修复调用失败: {e}')
                        continue
                else:
                    # 所有修复尝试均失败，附加提示
                    result['reply'] = reply_text + (
                        '\n\n---\n'
                        '⚠️ **内容提示**：以上内容由 AI 自动生成，部分信息可能需要核实。'
                        '建议通过搜索知识库或查阅权威资料验证关键信息。'
                    )
                    print(f'[Verifier] 修复均未通过，附加提示')

        return result

    def _handle_generate_ppt(self, params: dict, db: Session) -> dict:
        """处理 PPT 生成"""
        title = params.get('title', '演示文稿')
        sections = params.get('sections', [])

        # 审核文件内容的准确性
        verifier = HallucinationVerifier()
        content_verdict = verifier.verify_file_content(title, sections, 'pptx')
        if not content_verdict.get('passed', True) and content_verdict.get('concerns'):
            concerns = content_verdict.get('concerns', [])
            suggestion = content_verdict.get('suggestion', '')
            print(f'[Verifier] PPT 内容问题: {concerns}')
            # 把审核结果传给工具，但 PPT 仍然生成（用户可自行判断）
            # 实际上我们在生成后添加提示

        result = tools.generate_pptx(title, sections)

        if result.get('success'):
            reply = f'✅ PPT 已生成！\n\n**{title}**\n- 文件大小：{result["file_size"] / 1024:.1f} KB\n- 共 {len(sections)} 页\n\n文件已保存，请在生成的对话框中查看下载链接。'
            file_result = {
                'reply': reply,
                'generated_files': [result]
            }
            # 如果内容审核发现问题，在回复中添加提示
            if not content_verdict.get('passed', True) and content_verdict.get('concerns'):
                warning = '\n\n---\n⚠️ **内容审核提示**：PPT 内容由 AI 自动组织，以下方面建议核实：\n'
                for c in content_verdict.get('concerns', []):
                    warning += f'- {c}\n'
                file_result['reply'] += warning
            return file_result
        else:
            return {'reply': f'❌ PPT 生成失败：{result.get("error", "未知错误")}', 'generated_files': []}

    def _handle_generate_docx(self, params: dict, db: Session) -> dict:
        """处理 Word 生成"""
        title = params.get('title', '文档')
        content = params.get('content', '')

        # 审核文档内容的准确性
        verifier = HallucinationVerifier()
        raw_sections = [{"heading": title, "content": content}]
        content_verdict = verifier.verify_file_content(title, raw_sections, 'docx')
        if not content_verdict.get('passed', True) and content_verdict.get('concerns'):
            print(f'[Verifier] DOCX 内容问题: {content_verdict.get("concerns")}')

        result = tools.generate_docx(title, content)

        if result.get('success'):
            reply = f'✅ Word 文档已生成！\n\n**{title}**\n- 文件大小：{result["file_size"] / 1024:.1f} KB\n\n文件已保存，请在生成的对话框中查看下载链接。'
            file_result = {
                'reply': reply,
                'generated_files': [result]
            }
            # 如果内容审核发现问题，在回复中添加提示
            if not content_verdict.get('passed', True) and content_verdict.get('concerns'):
                warning = '\n\n---\n⚠️ **内容审核提示**：文档内容由 AI 自动生成，以下方面建议核实：\n'
                for c in content_verdict.get('concerns', []):
                    warning += f'- {c}\n'
                file_result['reply'] += warning
            return file_result
        else:
            return {'reply': f'❌ 文档生成失败：{result.get("error", "未知错误")}', 'generated_files': []}

    def _handle_search_knowledge(self, params: dict, db: Session) -> dict:
        """处理知识库搜索"""
        query = params.get('query', '')

        try:
            results = search_similar_documents(query, db)
            if results:
                reply = f'🔍 在知识库中找到以下相关内容：\n\n'
                for r in results[:5]:
                    reply += f'**{r["title"]}**（相似度：{r["score"]:.0%}）\n{r["content"][:200]}...\n\n'
                return {'reply': reply, 'generated_files': []}
            else:
                # 没有 RAG 结果时，使用 LLM 直接回答
                return {'reply': '知识库中暂未找到相关内容。你可以上传文档到知识库，我会学习其中的知识后帮你解答。', 'generated_files': []}
        except Exception as e:
            return {'reply': f'搜索时出现错误：{str(e)}', 'generated_files': []}

    def _handle_generate_mindmap(self, params: dict, db: Session) -> dict:
        """处理思维导图生成"""
        title = params.get('title', '思维导图')
        content = params.get('content', '# 中心主题\n## 分支1\n### 子分支1.1\n### 子分支1.2\n## 分支2\n### 子分支2.1')

        if not content.strip().startswith('#'):
            content = f'# {title}\n{content}'

        result = tools.generate_mindmap(title, content)

        if result.get('success'):
            reply = f'🧠 思维导图已生成！\n\n**{title}**\n\n> 以下是可交互的思维导图，你可以缩放、拖动查看\n\n'
            reply += '---\n[MINDMAP]\n' + result['markdown'] + '\n[/MINDMAP]\n---\n'
            reply += '\n💡 *提示：上方的思维导图可以点击展开/折叠节点，也可以拖拽平移*'
            return {
                'reply': reply,
                'generated_files': [],
                'mindmap_data': result
            }
        else:
            return {'reply': f'❌ 思维导图生成失败', 'generated_files': []}

    def _handle_generate_excel(self, params: dict, db: Session) -> dict:
        """处理 Excel 生成"""
        title = params.get('title', '数据表格')
        headers = params.get('headers', [])
        rows = params.get('rows', [])

        if not headers:
            return {'reply': '❌ Excel 生成失败：未提供表头信息', 'generated_files': []}
        if not rows:
            return {'reply': '❌ Excel 生成失败：未提供数据行', 'generated_files': []}

        result = tools.generate_excel(title, headers, rows)

        if result.get('success'):
            reply = f'✅ Excel 表格已生成！\n\n**{title}**\n- 文件大小：{result["file_size"] / 1024:.1f} KB\n- 共 {len(rows)} 行数据，{len(headers)} 列\n\n文件已保存，请在生成的对话框中查看下载链接。'
            return {
                'reply': reply,
                'generated_files': [result]
            }
        else:
            return {'reply': f'❌ Excel 生成失败：{result.get("error", "未知错误")}', 'generated_files': []}

    def _handle_read_document(self, params: dict, db: Session) -> dict:
        """处理文档读取"""
        doc_id = params.get('doc_id')
        if not doc_id:
            return {'reply': '❌ 请提供要读取的文档ID', 'generated_files': []}

        result = tools.read_knowledge_document(doc_id, db)
        if result.get('success'):
            content = result.get('content', '')
            title = result.get('title', '')
            summary = result.get('summary', '')
            file_type = result.get('file_type', '')

            # 限制内容长度，防止超出 token 限制
            MAX_LEN = 8000
            if len(content) > MAX_LEN:
                content = content[:MAX_LEN] + f'\n\n...（内容较长，仅显示前 {MAX_LEN} 字）'

            reply = f'📄 **{title}**\n'
            if summary:
                reply += f'> 📝 摘要：{summary}\n\n'
            if file_type:
                reply += f'类型：{file_type} | '
            reply += f'字数：{len(content)}\n\n---\n\n{content}'
            return {'reply': reply, 'generated_files': []}
        else:
            return {'reply': f'❌ 读取文档失败：{result.get("error", "未知错误")}', 'generated_files': []}

    def _handle_read_image(self, params: dict, db: Session) -> dict:
        """处理图片文字识别"""
        image_path = params.get('image_path', '')
        if not image_path:
            return {'reply': '❌ 请提供要识别的图片路径', 'generated_files': []}

        result = tools.extract_image_text(image_path)
        if result.get('success'):
            text = result.get('text', '')
            confidence = result.get('confidence', '')
            word_count = result.get('word_count', 0)

            reply = f'🖼️ **图片文字识别结果**\n'
            if confidence:
                reply += f'- 置信度：{confidence}\n'
            if word_count:
                reply += f'- 识别字数：{word_count}\n'
            reply += f'\n---\n\n{text}'
            return {'reply': reply, 'generated_files': []}
        else:
            return {'reply': f'❌ 图片识别失败：{result.get("error", "未知错误")}', 'generated_files': []}

    def _handle_list_knowledge_bases(self, db: Session) -> dict:
        """处理知识库列表查询"""
        try:
            bases = crud.get_knowledge_bases(db)
            if bases:
                reply = f'📚 共有 {len(bases)} 个知识库：\n\n'
                for b in bases:
                    reply += f'- **{b.name}**（{b.doc_count} 篇文档）\n  {b.description or "暂无描述"}\n\n'
                return {'reply': reply, 'generated_files': []}
            else:
                return {'reply': '目前还没有创建知识库，快去新建吧！', 'generated_files': []}
        except Exception as e:
            return {'reply': f'查询知识库时出错：{str(e)}', 'generated_files': []}
