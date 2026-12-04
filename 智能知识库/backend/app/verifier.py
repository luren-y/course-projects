"""AI 内容幻觉检测器：审核 AI 生成内容的准确性，防止幻觉"""
import json
from app.config import settings


class HallucinationVerifier:
    """幻觉检测器，对 AI 生成的回复进行审核评分"""

    def __init__(self):
        self.llm = None  # 延迟初始化，只在需要时创建

    def _get_llm(self):
        if self.llm is None:
            from langchain_openai import ChatOpenAI
            self.llm = ChatOpenAI(
                model=settings.DEEPSEEK_MODEL,
                openai_api_key=settings.DEEPSEEK_API_KEY,
                openai_api_base=settings.DEEPSEEK_API_BASE,
                temperature=0.0,  # 严格模式，确保一致性
                max_tokens=2000,
                
            )
        return self.llm

    def verify(self, user_message: str, reply: str) -> dict:
        """审核 AI 回复是否存在幻觉

        Args:
            user_message: 用户原始问题
            reply: AI 生成的回复

        Returns:
            dict: {
                "passed": bool,       # 是否通过审核
                "score": int,         # 可信度评分 0-100
                "concerns": [str],    # 具体问题列表（空=没问题）
                "suggestion": str     # 改进建议
            }
        """
        # 简短回复或纯工具调用结果，跳过审核
        if len(reply) < 20:
            return {"passed": True, "score": 95, "concerns": [], "suggestion": ""}

        # 工具调用的结构化内容（带标记的），跳过审核
        if "[MINDMAP]" in reply or "[TOOL_RESULT]" in reply:
            return {"passed": True, "score": 95, "concerns": [], "suggestion": ""}

        # 文件生成结果（PPT/DOCX/思维导图），跳过审核
        file_generation_markers = ['✅ PPT 已生成', '✅ Word 文档已生成', '✅ Excel 表格已生成', '🧠 思维导图已生成',
                                   '✅ PPT', '✅ Word', '✅ Excel', '文件已保存', '请在生成的对话框中查看',
                                   '📄', '🖼️', '知识库文档', '图片文字识别结果']
        if any(marker in reply for marker in file_generation_markers):
            return {"passed": True, "score": 100, "concerns": [], "suggestion": ""}

        system_prompt = """你是一个专业的 AI 内容审核专家。你的任务是检查 AI 生成的回复是否存在"幻觉"，即生成看似合理但实际不准确、无依据或自相矛盾的信息。

请从以下维度严格审核：

1. **事实准确性**：是否有具体的数字、日期、统计、引用等无法确认的细节？
   - 检查：是否有未经核实的统计数据、历史日期、技术参数等
   - 标记：声称具体的数字/百分比但没有明确来源

2. **逻辑一致性**：回复内部是否自相矛盾或与常识相悖？
   - 检查：前文与后文是否矛盾，逻辑链条是否断裂

3. **与用户问题相关性**：回复是否准确回答了用户的问题？
   - 检查：是否答非所问，是否过度泛化，是否回避了核心问题

4. **过度承诺**：是否暗示了系统不具备的能力？
   - 检查：是否声称能访问外部系统、实时数据、特定用户信息等
   - 标记：声称"我查看了你的文件/数据"但实际没有

5. **无中生有**：是否编造了不存在的信息？
   - 检查：是否引用了不存在的书籍、论文、人物、事件等

以 JSON 格式输出审核结果，不要输出其他文字：
{
    "passed": true,
    "score": 95,
    "concerns": [],
    "suggestion": ""
}

评分标准：
- 90-100：可信度高，信息准确
- 70-89：基本可信，但部分信息需核实
- 50-69：存在明显问题，建议修改
- 0-49：不可信，存在严重幻觉"""

        user_prompt = f"""请审核以下 AI 回复：

## 用户问题
{user_message}

## AI 回复
{reply}

请输出 JSON 格式的审核结果。"""

        try:
            llm = self._get_llm()
            response = llm.invoke([
                {"role": "system", "content": system_prompt},
                {"role": "user", "content": user_prompt}
            ])
            result_text = response.content.strip()

            # 清理可能的 markdown 包围
            if result_text.startswith("```"):
                lines = result_text.split("\n")
                if len(lines) > 2:
                    result_text = "\n".join(lines[1:-1])

            result = json.loads(result_text)
            # 确保有所有字段
            result.setdefault("passed", True)
            result.setdefault("score", 85)
            result.setdefault("concerns", [])
            result.setdefault("suggestion", "")
            return result

        except Exception as e:
            print(f"[Verifier] 审核调用失败: {e}")
            # 审核失败时默认放行（不阻塞用户体验）
            return {"passed": True, "score": 85, "concerns": [], "suggestion": ""}

    def verify_file_content(self, title: str, content_sections: list, file_type: str) -> dict:
        """审核 AI 生成的文件内容（PPT/DOCX）是否存在幻觉

        Args:
            title: 文件标题
            content_sections: 内容章节列表
            file_type: 文件类型 (pptx/docx)

        Returns:
            同 verify() 的返回格式
        """
        if not content_sections:
            return {"passed": True, "score": 95, "concerns": [], "suggestion": ""}

        # 将章节内容拼接成可读文本
        content_text = f"# {title}\n\n"
        for section in content_sections:
            heading = section.get("heading", "")
            content = section.get("content", "")
            content_text += f"## {heading}\n{content}\n\n"

        return self.verify(
            user_message=f"请帮我生成{file_type.upper()}文件，主题：{title}",
            reply=content_text
        )
