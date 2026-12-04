from sqlalchemy.orm import Session
from sqlalchemy import desc
from typing import List, Optional
from app import models, schemas


# ==================== 知识库 CRUD ====================

def get_knowledge_bases(db: Session, user_id: int) -> list:
    """获取用户的所有知识库（含文档计数）"""
    bases = db.query(models.KnowledgeBase).filter(
        models.KnowledgeBase.user_id == user_id
    ).order_by(desc(models.KnowledgeBase.updated_at)).all()
    result = []
    for base in bases:
        item = schemas.KnowledgeBaseResponse.model_validate(base)
        item.doc_count = len(base.documents)
        result.append(item)
    return result


def get_knowledge_base(db: Session, kb_id: int) -> Optional[models.KnowledgeBase]:
    return db.query(models.KnowledgeBase).filter(models.KnowledgeBase.id == kb_id).first()


def create_knowledge_base(db: Session, data: schemas.KnowledgeBaseCreate, user_id: int) -> models.KnowledgeBase:
    kb = models.KnowledgeBase(**data.model_dump(), user_id=user_id)
    db.add(kb)
    db.commit()
    db.refresh(kb)
    return kb


def update_knowledge_base(db: Session, kb_id: int, data: schemas.KnowledgeBaseUpdate) -> Optional[models.KnowledgeBase]:
    kb = get_knowledge_base(db, kb_id)
    if not kb:
        return None
    for key, value in data.model_dump(exclude_unset=True).items():
        setattr(kb, key, value)
    db.commit()
    db.refresh(kb)
    return kb


def delete_knowledge_base(db: Session, kb_id: int) -> bool:
    kb = get_knowledge_base(db, kb_id)
    if not kb:
        return False
    db.delete(kb)
    db.commit()
    return True


# ==================== 标签 CRUD ====================

def get_tags(db: Session) -> list:
    return db.query(models.Tag).order_by(models.Tag.name).all()


def create_tag(db: Session, data: schemas.TagCreate) -> models.Tag:
    tag = models.Tag(**data.model_dump())
    db.add(tag)
    db.commit()
    db.refresh(tag)
    return tag


# ==================== 文档 CRUD ====================

def get_documents(db: Session, knowledge_base_id: Optional[int] = None, tag_id: Optional[int] = None) -> list:
    """获取文档列表（支持按知识库和标签筛选）"""
    query = db.query(models.Document)
    if knowledge_base_id is not None:
        query = query.filter(models.Document.knowledge_base_id == knowledge_base_id)
    if tag_id is not None:
        query = query.join(models.document_tags).filter(models.document_tags.c.tag_id == tag_id)
    docs = query.order_by(desc(models.Document.updated_at)).all()
    # 返回摘要列表（不含全文）
    result = []
    for doc in docs:
        item = schemas.DocumentSummary.model_validate(doc)
        result.append(item)
    return result


def get_document(db: Session, doc_id: int) -> Optional[models.Document]:
    return db.query(models.Document).filter(models.Document.id == doc_id).first()


def create_document(db: Session, data: schemas.DocumentCreate) -> models.Document:
    tag_ids = data.tag_ids or []
    # 分离标签 ID
    create_data = data.model_dump(exclude={'tag_ids'})
    doc = models.Document(**create_data)
    # 关联标签
    if tag_ids:
        tags = db.query(models.Tag).filter(models.Tag.id.in_(tag_ids)).all()
        doc.tags = tags
    db.add(doc)
    db.commit()
    db.refresh(doc)
    return doc


def update_document(db: Session, doc_id: int, data: schemas.DocumentUpdate) -> Optional[models.Document]:
    doc = get_document(db, doc_id)
    if not doc:
        return None
    update_data = data.model_dump(exclude_unset=True, exclude={'tag_ids'})
    for key, value in update_data.items():
        setattr(doc, key, value)
    # 更新标签
    if data.tag_ids is not None:
        tags = db.query(models.Tag).filter(models.Tag.id.in_(data.tag_ids)).all()
        doc.tags = tags
    db.commit()
    db.refresh(doc)
    return doc


def delete_document(db: Session, doc_id: int) -> bool:
    doc = get_document(db, doc_id)
    if not doc:
        return False
    db.delete(doc)
    db.commit()
    return True


# ==================== 视频 CRUD ====================

def get_videos(db: Session, knowledge_base_id: int) -> list:
    """获取知识库下的视频列表"""
    return db.query(models.Video).filter(
        models.Video.knowledge_base_id == knowledge_base_id
    ).order_by(desc(models.Video.created_at)).all()


def get_video(db: Session, video_id: int) -> Optional[models.Video]:
    """获取单个视频"""
    return db.query(models.Video).filter(models.Video.id == video_id).first()


def create_video(db: Session, data: schemas.VideoCreate, file_path: str, file_size: int = 0, duration: Optional[int] = None) -> models.Video:
    """创建视频记录（上传后调用）"""
    video = models.Video(
        knowledge_base_id=data.knowledge_base_id,
        title=data.title,
        description=data.description or '',
        file_path=file_path,
        file_size=file_size,
        duration=duration
    )
    db.add(video)
    db.commit()
    db.refresh(video)
    return video


def update_video(db: Session, video_id: int, data: schemas.VideoUpdate) -> Optional[models.Video]:
    """更新视频信息"""
    video = get_video(db, video_id)
    if not video:
        return None
    for key, value in data.model_dump(exclude_unset=True).items():
        setattr(video, key, value)
    db.commit()
    db.refresh(video)
    return video


def delete_video(db: Session, video_id: int) -> bool:
    """删除视频记录（不删除文件，文件由调用方处理）"""
    video = get_video(db, video_id)
    if not video:
        return False
    db.delete(video)
    db.commit()
    return True


# ==================== 对话 CRUD ====================

def get_conversations(db: Session, user_id: int) -> list:
    convs = db.query(models.Conversation).filter(
        models.Conversation.user_id == user_id
    ).order_by(desc(models.Conversation.updated_at)).all()
    result = []
    for conv in convs:
        item = schemas.ConversationResponse.model_validate(conv)
        item.message_count = len(conv.messages)
        result.append(item)
    return result


def get_conversation(db: Session, conv_id: int) -> Optional[models.Conversation]:
    return db.query(models.Conversation).filter(models.Conversation.id == conv_id).first()


def create_conversation(db: Session, data: schemas.ConversationCreate, user_id: int) -> models.Conversation:
    conv = models.Conversation(**data.model_dump(), user_id=user_id)
    db.add(conv)
    db.commit()
    db.refresh(conv)
    return conv


def update_conversation(db: Session, conv_id: int, data: schemas.ConversationUpdate) -> Optional[models.Conversation]:
    """更新对话信息（如标题）"""
    conv = get_conversation(db, conv_id)
    if not conv:
        return None
    for key, value in data.model_dump(exclude_unset=True).items():
        setattr(conv, key, value)
    db.commit()
    db.refresh(conv)
    return conv


def delete_conversation(db: Session, conv_id: int) -> bool:
    conv = get_conversation(db, conv_id)
    if not conv:
        return False
    db.delete(conv)
    db.commit()
    return True


# ==================== 消息 CRUD ====================

def get_messages(db: Session, conversation_id: int) -> list:
    msgs = db.query(models.Message).filter(
        models.Message.conversation_id == conversation_id
    ).order_by(models.Message.created_at).all()
    return [schemas.MessageResponse.model_validate(m) for m in msgs]


def create_message(db: Session, data: schemas.MessageCreate) -> models.Message:
    msg = models.Message(**data.model_dump())
    db.add(msg)
    db.commit()
    db.refresh(msg)
    return msg


# ==================== 生成文件 CRUD ====================

def get_generated_files(db: Session, conversation_id: int) -> list:
    files = db.query(models.GeneratedFile).filter(
        models.GeneratedFile.conversation_id == conversation_id
    ).order_by(desc(models.GeneratedFile.created_at)).all()
    return [schemas.GeneratedFileResponse.model_validate(f) for f in files]


def create_generated_file(db: Session, conversation_id: int, file_name: str, file_path: str, file_type: str, file_size: int = 0) -> models.GeneratedFile:
    gf = models.GeneratedFile(
        conversation_id=conversation_id,
        file_name=file_name,
        file_path=file_path,
        file_type=file_type,
        file_size=file_size
    )
    db.add(gf)
    db.commit()
    db.refresh(gf)
    return gf
