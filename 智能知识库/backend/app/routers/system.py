"""系统功能路由：统计、全局搜索"""
from fastapi import APIRouter, Depends, HTTPException, Query
from sqlalchemy.orm import Session
from sqlalchemy import func
from typing import Optional
from app.database import get_db
from app import models, schemas
from app.routers.auth import get_current_user

router = APIRouter(prefix='/api/system', tags=['系统功能'])


@router.get('/stats', response_model=schemas.SystemStats)
def get_stats(
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user)
):
    """获取当前用户的系统统计数据"""
    kb_count = db.query(func.count(models.KnowledgeBase.id)).filter(
        models.KnowledgeBase.user_id == current_user.id
    ).scalar() or 0
    doc_count = db.query(func.count(models.Document.id)).filter(
        models.Document.knowledge_base.has(user_id=current_user.id)
    ).scalar() or 0
    video_count = db.query(func.count(models.Video.id)).filter(
        models.Video.knowledge_base.has(user_id=current_user.id)
    ).scalar() or 0
    conv_count = db.query(func.count(models.Conversation.id)).filter(
        models.Conversation.user_id == current_user.id
    ).scalar() or 0
    file_count = db.query(func.count(models.GeneratedFile.id)).filter(
        models.GeneratedFile.conversation.has(user_id=current_user.id)
    ).scalar() or 0

    return schemas.SystemStats(
        total_knowledge_bases=kb_count,
        total_documents=doc_count,
        total_videos=video_count,
        total_conversations=conv_count,
        total_generated_files=file_count
    )


@router.get('/search', response_model=list[schemas.SearchResult])
def search_documents(
    q: str = Query('', min_length=1, description='搜索关键词'),
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user)
):
    """全局搜索文档（按标题和内容匹配，仅限当前用户的知识库）"""
    if not q:
        return []

    keyword = f'%{q}%'
    docs = db.query(models.Document).filter(
        (models.Document.title.like(keyword)) |
        (models.Document.content.like(keyword))
    ).join(models.KnowledgeBase).filter(
        models.KnowledgeBase.user_id == current_user.id
    ).order_by(models.Document.updated_at.desc()).limit(20).all()

    results = []
    for doc in docs:
        # 截取匹配内容片段
        content = doc.content or ''
        preview = ''
        if content:
            idx = content.lower().find(q.lower())
            if idx >= 0:
                start = max(0, idx - 40)
                end = min(len(content), idx + len(q) + 80)
                preview = ('...' if start > 0 else '') + content[start:end] + ('...' if end < len(content) else '')
            else:
                preview = content[:150] + ('...' if len(content) > 150 else '')

        kb_name = ''
        if doc.knowledge_base:
            kb_name = doc.knowledge_base.name

        results.append(schemas.SearchResult(
            id=doc.id,
            title=doc.title,
            content_preview=preview,
            knowledge_base_name=kb_name,
            file_type=doc.file_type,
            updated_at=doc.updated_at
        ))

    return results


@router.get('/recent-documents', response_model=list[schemas.DocumentSummary])
def get_recent_documents(
    limit: int = Query(6, le=20),
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user)
):
    """获取当前用户最近更新的文档"""
    docs = db.query(models.Document).join(models.KnowledgeBase).filter(
        models.KnowledgeBase.user_id == current_user.id
    ).order_by(models.Document.updated_at.desc()).limit(limit).all()

    results = []
    for doc in docs:
        item = schemas.DocumentSummary.model_validate(doc)
        results.append(item)
    return results
