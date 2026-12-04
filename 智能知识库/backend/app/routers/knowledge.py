import os
import json
import urllib.parse
from datetime import datetime
from fastapi import APIRouter, Depends, HTTPException, UploadFile, File, Form
from fastapi.responses import PlainTextResponse
from sqlalchemy.orm import Session
from typing import Optional, List
from app import crud, schemas, models
from app.database import get_db
from app.config import settings
from app.routers.auth import get_current_user

router = APIRouter(prefix='/api/knowledge', tags=['知识管理'])


# ==================== 知识库接口 ====================

@router.get('/bases', response_model=list[schemas.KnowledgeBaseResponse])
def list_knowledge_bases(
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user)
):
    """获取当前用户的所有知识库列表"""
    return crud.get_knowledge_bases(db, current_user.id)


@router.post('/bases', response_model=schemas.KnowledgeBaseResponse, status_code=201)
def create_knowledge_base(
    data: schemas.KnowledgeBaseCreate,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user)
):
    """创建新的知识库"""
    return crud.create_knowledge_base(db, data, current_user.id)


@router.get('/bases/{kb_id}', response_model=schemas.KnowledgeBaseResponse)
def get_knowledge_base(
    kb_id: int,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user)
):
    """获取单个知识库详情"""
    kb = crud.get_knowledge_base(db, kb_id)
    if not kb or kb.user_id != current_user.id:
        raise HTTPException(status_code=404, detail='知识库不存在')
    result = schemas.KnowledgeBaseResponse.model_validate(kb)
    result.doc_count = len(kb.documents)
    return result


@router.put('/bases/{kb_id}', response_model=schemas.KnowledgeBaseResponse)
def update_knowledge_base(
    kb_id: int,
    data: schemas.KnowledgeBaseUpdate,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user)
):
    """更新知识库信息"""
    kb = crud.get_knowledge_base(db, kb_id)
    if not kb or kb.user_id != current_user.id:
        raise HTTPException(status_code=404, detail='知识库不存在')
    kb = crud.update_knowledge_base(db, kb_id, data)
    return kb


@router.delete('/bases/{kb_id}')
def delete_knowledge_base(
    kb_id: int,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user)
):
    """删除知识库及其所有文档"""
    kb = crud.get_knowledge_base(db, kb_id)
    if not kb or kb.user_id != current_user.id:
        raise HTTPException(status_code=404, detail='知识库不存在')
    crud.delete_knowledge_base(db, kb_id)
    return {'message': '删除成功'}


# ==================== 文档接口 ====================

@router.get('/documents', response_model=list[schemas.DocumentSummary])
def list_documents(
    knowledge_base_id: Optional[int] = None,
    tag_id: Optional[int] = None,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user)
):
    """获取文档列表，可按知识库或标签筛选（仅限当前用户）"""
    if knowledge_base_id is not None:
        kb = crud.get_knowledge_base(db, knowledge_base_id)
        if not kb or kb.user_id != current_user.id:
            raise HTTPException(status_code=404, detail='知识库不存在')
    return crud.get_documents(db, knowledge_base_id, tag_id)


@router.post('/documents', response_model=schemas.DocumentResponse, status_code=201)
def create_document(
    data: schemas.DocumentCreate,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user)
):
    """创建新文档"""
    kb = crud.get_knowledge_base(db, data.knowledge_base_id)
    if not kb or kb.user_id != current_user.id:
        raise HTTPException(status_code=404, detail='知识库不存在')
    return crud.create_document(db, data)


@router.get('/documents/{doc_id}', response_model=schemas.DocumentResponse)
def get_document(
    doc_id: int,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user)
):
    """获取文档详情（含全文内容）"""
    doc = crud.get_document(db, doc_id)
    if not doc or doc.knowledge_base.user_id != current_user.id:
        raise HTTPException(status_code=404, detail='文档不存在')
    return doc


@router.put('/documents/{doc_id}', response_model=schemas.DocumentResponse)
def update_document(
    doc_id: int,
    data: schemas.DocumentUpdate,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user)
):
    """更新文档信息"""
    doc = crud.get_document(db, doc_id)
    if not doc or doc.knowledge_base.user_id != current_user.id:
        raise HTTPException(status_code=404, detail='文档不存在')
    doc = crud.update_document(db, doc_id, data)
    return doc


@router.delete('/documents/{doc_id}')
def delete_document(
    doc_id: int,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user)
):
    """删除文档"""
    doc = crud.get_document(db, doc_id)
    if not doc or doc.knowledge_base.user_id != current_user.id:
        raise HTTPException(status_code=404, detail='文档不存在')
    crud.delete_document(db, doc_id)
    return {'message': '删除成功'}


# ==================== 标签接口 ====================

@router.get('/tags', response_model=list[schemas.TagResponse])
def list_tags(db: Session = Depends(get_db)):
    """获取所有标签"""
    return crud.get_tags(db)


@router.post('/tags', response_model=schemas.TagResponse, status_code=201)
def create_tag(data: schemas.TagCreate, db: Session = Depends(get_db)):
    """创建新标签"""
    return crud.create_tag(db, data)


# ==================== 文档索引与 RAG ====================

@router.post('/documents/{doc_id}/index')
def index_document_for_rag(
    doc_id: int,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user)
):
    """将文档内容索引到向量库，供 RAG 搜索使用"""
    from app.rag_service import index_document as rag_index

    doc = crud.get_document(db, doc_id)
    if not doc or doc.knowledge_base.user_id != current_user.id:
        raise HTTPException(status_code=404, detail='文档不存在')
    if not doc.content:
        raise HTTPException(status_code=400, detail='文档内容为空，无法索引')

    rag_index(doc.id, doc.title, doc.content, db)

    return {'message': f'文档 "{doc.title}" 已成功索引到知识库'}


# ==================== 文件上传 ====================

SUPPORTED_EXTENSIONS = {'.txt', '.md', '.pdf', '.docx', '.doc'}


def extract_text_from_file(file_path: str) -> str:
    """根据文件类型提取文本内容"""
    ext = os.path.splitext(file_path)[1].lower()

    if ext in ('.txt', '.md'):
        with open(file_path, 'r', encoding='utf-8', errors='replace') as f:
            return f.read()

    elif ext == '.docx':
        try:
            from docx import Document
            doc = Document(file_path)
            return '\n'.join([p.text for p in doc.paragraphs])
        except Exception as e:
            raise HTTPException(status_code=400, detail=f'无法读取 Word 文件: {str(e)}')

    elif ext == '.pdf':
        try:
            import fitz  # PyMuPDF
            doc = fitz.open(file_path)
            text = ''
            for page in doc:
                text += page.get_text()
            doc.close()
            return text
        except ImportError:
            # 降级方案：使用 pdftotext 或返回文件名
            return f'[PDF 文件: {os.path.basename(file_path)}，请安装 PyMuPDF 以提取内容]'
        except Exception as e:
            raise HTTPException(status_code=400, detail=f'无法读取 PDF 文件: {str(e)}')

    return ''


@router.post('/documents/upload', response_model=schemas.DocumentResponse, status_code=201)
async def upload_document(
    knowledge_base_id: int = Form(...),
    file: UploadFile = File(...),
    title: Optional[str] = Form(None),
    tag_ids: Optional[str] = Form(None),  # JSON 数组字符串，如 "[1,2,3]"
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user)
):
    """上传文件并创建文档（支持 txt/md/pdf/docx）"""
    # 检查知识库归属
    kb = crud.get_knowledge_base(db, knowledge_base_id)
    if not kb or kb.user_id != current_user.id:
        raise HTTPException(status_code=404, detail='知识库不存在')

    # 校验文件扩展名
    ext = os.path.splitext(file.filename)[1].lower()
    if ext not in SUPPORTED_EXTENSIONS:
        raise HTTPException(
            status_code=400,
            detail=f'不支持的文件格式: {ext}，支持: {", ".join(SUPPORTED_EXTENSIONS)}'
        )

    # 保存文件到 uploads 目录
    os.makedirs(settings.UPLOAD_DIR, exist_ok=True)
    safe_name = f'{datetime.now().strftime("%Y%m%d_%H%M%S")}_{file.filename}'
    file_path = os.path.join(settings.UPLOAD_DIR, safe_name)

    content_bytes = await file.read()
    with open(file_path, 'wb') as f:
        f.write(content_bytes)

    file_size = len(content_bytes)

    # 提取文本内容
    text_content = extract_text_from_file(file_path)

    # 如果没有提供标题，使用文件名（不含扩展名）
    doc_title = title or os.path.splitext(file.filename)[0]

    # 解析标签 ID
    parsed_tag_ids = []
    if tag_ids:
        try:
            parsed_tag_ids = json.loads(tag_ids)
        except json.JSONDecodeError:
            pass

    # 创建文档
    doc_data = schemas.DocumentCreate(
        knowledge_base_id=knowledge_base_id,
        title=doc_title,
        content=text_content,
        file_path=file_path,
        file_type=ext.lstrip('.'),
        file_size=file_size,
        status='published',
        tag_ids=parsed_tag_ids
    )
    doc = crud.create_document(db, doc_data)

    return doc


# ==================== AI 文档总结 ====================

@router.post('/documents/{doc_id}/summarize')
def summarize_document(
    doc_id: int,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user)
):
    """使用 AI 生成文档摘要"""
    doc = crud.get_document(db, doc_id)
    if not doc or doc.knowledge_base.user_id != current_user.id:
        raise HTTPException(status_code=404, detail='文档不存在')
    if not doc.content or len(doc.content.strip()) < 20:
        raise HTTPException(status_code=400, detail='文档内容太少，无法生成摘要')

    from langchain_openai import ChatOpenAI

    llm = ChatOpenAI(
        model=settings.DEEPSEEK_MODEL,
        openai_api_key=settings.DEEPSEEK_API_KEY,
        openai_api_base=settings.DEEPSEEK_API_BASE,
        temperature=0.3,
        max_tokens=1000
    )

    # 截取前 3000 字作为摘要源
    content = doc.content[:3000]
    prompt = f'''请为以下文档内容生成一段中文摘要（200字以内），提炼核心要点：

文档标题：{doc.title}

内容：
{content}

摘要：'''

    response = llm.invoke([
        {'role': 'system', 'content': '你是一个专业的文档摘要助手，擅长提炼核心内容。'},
        {'role': 'user', 'content': prompt}
    ])

    summary = response.content.strip()

    # 保存摘要到数据库
    doc.summary = summary
    db.commit()

    return {'summary': summary}

# ==================== 文档 AI 处理 ====================

def _call_llm(prompt, system_prompt='', temperature=0.3, max_tokens=2000):
    """调用 LLM 的辅助函数"""
    from langchain_openai import ChatOpenAI
    from app.config import settings
    llm = ChatOpenAI(
        model=settings.DEEPSEEK_MODEL,
        openai_api_key=settings.DEEPSEEK_API_KEY,
        openai_api_base=settings.DEEPSEEK_API_BASE,
        temperature=temperature,
        max_tokens=max_tokens
    )
    messages = []
    if system_prompt:
        messages.append({'role': 'system', 'content': system_prompt})
    messages.append({'role': 'user', 'content': prompt})
    return llm.invoke(messages).content.strip()


def _get_doc(doc_id, db, current_user):
    """获取文档或404"""
    doc = crud.get_document(db, doc_id)
    if not doc or doc.knowledge_base.user_id != current_user.id:
        raise HTTPException(status_code=404, detail='文档不存在')
    return doc


@router.post('/documents/{doc_id}/paragraph-summary')
def paragraph_summary(doc_id: int, db: Session = Depends(get_db), current_user: models.User = Depends(get_current_user)):
    """AI 逐段摘要与重点提取"""
    doc = _get_doc(doc_id, db, current_user)
    c = (doc.content or '')[:4000]
    if len(c.strip()) < 20:
        raise HTTPException(status_code=400, detail='文档内容太少')
    prompt = f'请分析以下文档，逐段生成摘要并提取3-5个关键词和核心观点：\n\n{c}'
    result = _call_llm(prompt, '你是一个文档分析专家，擅长提取段落要点。', max_tokens=2000)
    return {'result': result}


@router.post('/documents/{doc_id}/chapter-split')
def chapter_split(doc_id: int, db: Session = Depends(get_db), current_user: models.User = Depends(get_current_user)):
    """AI 智能拆分章节与知识卡片"""
    doc = _get_doc(doc_id, db, current_user)
    c = (doc.content or '')[:4000]
    if len(c.strip()) < 50:
        raise HTTPException(status_code=400, detail='文档内容太少')
    prompt = f'将以下文档按章节和知识点拆分，输出JSON格式：{{"chapters":[{{"title":"章节名","summary":"摘要"}}],"cards":[{{"title":"知识点","content":"核心内容"}}]}}\n\n文档：\n{c}'
    result = _call_llm(prompt, '你是一个文档结构分析专家。只输出JSON。', max_tokens=3000)
    return {'result': result}


@router.post('/documents/{doc_id}/polish')
def polish_document(doc_id: int, style: str = 'general', db: Session = Depends(get_db), current_user: models.User = Depends(get_current_user)):
    """AI 内容润色"""
    doc = _get_doc(doc_id, db, current_user)
    c = (doc.content or '')[:4000]
    styles = {'general': '使表达更流畅专业', 'academic': '改为学术风格', 'simple': '简化为通俗表达', 'formal': '改为公文风格', 'vivid': '使表达更生动'}
    desc = styles.get(style, styles['general'])
    prompt = f'润色以下文档，{desc}。保持原意不变。\n\n标题：{doc.title}\n\n内容：\n{c}'
    result = _call_llm(prompt, '你是一个专业的文档润色编辑。', max_tokens=3000)
    return {'result': result}


@router.post('/documents/{doc_id}/rewrite')
def rewrite_document(doc_id: int, db: Session = Depends(get_db), current_user: models.User = Depends(get_current_user)):
    """AI 内容改写（换种表达）"""
    doc = _get_doc(doc_id, db, current_user)
    c = (doc.content or '')[:4000]
    prompt = f'改写以下文档，保持核心信息不变，完全换一种表达方式。\n\n标题：{doc.title}\n\n原文：\n{c}'
    result = _call_llm(prompt, '你是一个内容改写专家。', temperature=0.5, max_tokens=3000)
    return {'result': result}


@router.post('/documents/{doc_id}/expand')
def expand_document(doc_id: int, db: Session = Depends(get_db), current_user: models.User = Depends(get_current_user)):
    """AI 内容扩写（补充细节案例）"""
    doc = _get_doc(doc_id, db, current_user)
    c = (doc.content or '')[:3000]
    prompt = f'扩写以下文档，补充更多细节、案例、数据或解释，扩充至2-3倍。\n\n标题：{doc.title}\n\n原文：\n{c}'
    result = _call_llm(prompt, '你是一个内容创作专家。', temperature=0.5, max_tokens=4000)
    return {'result': result}


@router.post('/documents/{doc_id}/simplify')
def simplify_document(doc_id: int, db: Session = Depends(get_db), current_user: models.User = Depends(get_current_user)):
    """AI 内容精简到1/3"""
    doc = _get_doc(doc_id, db, current_user)
    c = (doc.content or '')[:4000]
    prompt = f'精简以下文档到原文1/3，保留核心信息和关键数据。\n\n标题：{doc.title}\n\n原文：\n{c}'
    result = _call_llm(prompt, '你是一个内容提炼专家。', temperature=0.2, max_tokens=2000)
    return {'result': result}


@router.post('/documents/{doc_id}/translate')
def translate_document(doc_id: int, target_lang: str = 'en', db: Session = Depends(get_db), current_user: models.User = Depends(get_current_user)):
    """AI 翻译（en/ja/ko/fr/de/es/ru）"""
    doc = _get_doc(doc_id, db, current_user)
    c = (doc.content or '')[:4000]
    lang_map = {'en': 'English', 'ja': 'Japanese', 'ko': 'Korean', 'fr': 'French', 'de': 'German', 'es': 'Spanish', 'ru': 'Russian'}
    lang = lang_map.get(target_lang, 'English')
    prompt = f'将以下文档翻译成{lang}，保持术语准确，格式清晰。\n\n标题：{doc.title}\n\n原文：\n{c}'
    result = _call_llm(prompt, f'你是一个专业翻译。', temperature=0.2, max_tokens=3000)
    return {'result': result, 'target_lang': target_lang}


@router.post('/documents/{doc_id}/correct')
def correct_document(doc_id: int, db: Session = Depends(get_db), current_user: models.User = Depends(get_current_user)):
    """AI 自动纠错（错别字、格式、语病）"""
    doc = _get_doc(doc_id, db, current_user)
    c = (doc.content or '')[:4000]
    prompt = f'对以下文档纠错：修正错别字、整理格式、修正语病。输出纠错后内容和修改说明。\n\n文档：\n{c}'
    result = _call_llm(prompt, '你是一个专业文字校对专家。', temperature=0.1, max_tokens=3000)
    return {'result': result}


@router.post('/documents/{doc_id}/extract-knowledge')
def extract_knowledge(doc_id: int, db: Session = Depends(get_db), current_user: models.User = Depends(get_current_user)):
    """AI 知识点抽取（术语、流程、规则、参数、关系）"""
    doc = _get_doc(doc_id, db, current_user)
    c = (doc.content or '')[:4000]
    prompt = f'从以下文档提取知识点，输出JSON格式：{{"terms":[{{"name":"术语","definition":"定义"}}],"processes":[{{"name":"流程","steps":["步骤"]}}],"rules":[{{"name":"规则","content":"内容"}}],"parameters":[{{"name":"参数","value":"值"}}]}}\n\n文档：\n{c}'
    result = _call_llm(prompt, '你是一个知识图谱构建专家。只输出JSON。', temperature=0.1, max_tokens=4000)
    return {'result': result}


@router.post('/documents/{doc_id}/ai-mindmap')
def generate_doc_mindmap(doc_id: int, db: Session = Depends(get_db), current_user: models.User = Depends(get_current_user)):
    """AI 从文档生成思维导图"""
    doc = _get_doc(doc_id, db, current_user)
    c = (doc.content or '')[:3500]
    prompt = f'根据以下文档生成思维导图Markdown（#标题表示层级）：\n\n{c}\n\n思维导图：'
    result = _call_llm(prompt, '用Markdown标题层级表示树形结构。', max_tokens=2000)
    md = result if result.strip().startswith('#') else f'# {doc.title}\n{result}'
    return {'result': result, 'mindmap': f'[MINDMAP]\n{md}\n[/MINDMAP]', 'title': doc.title}


# ==================== 文档导出 ====================

@router.get('/documents/{doc_id}/export')
def export_document(
    doc_id: int,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user)
):
    """导出文档为 Markdown 文件"""
    from fastapi.responses import PlainTextResponse

    doc = crud.get_document(db, doc_id)
    if not doc or doc.knowledge_base.user_id != current_user.id:
        raise HTTPException(status_code=404, detail='文档不存在')

    content = doc.content or ''
    filename = f"{doc.title}.md"

    # 如果内容不是 Markdown 格式，包一层
    if not content.startswith('#') and doc.file_type not in ('md', 'txt'):
        content = f'# {doc.title}\n\n{content}'

    return PlainTextResponse(
        content=content,
        headers={
            'Content-Disposition': f"attachment; filename*=utf-8''{urllib.parse.quote(filename)}"
        }
    )
