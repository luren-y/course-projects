from sqlalchemy import Column, Integer, String, Text, DateTime, ForeignKey, Table, JSON
from sqlalchemy.orm import relationship
from datetime import datetime
from app.database import Base


# ---------- 用户 ----------
class User(Base):
    __tablename__ = 'users'

    id = Column(Integer, primary_key=True, autoincrement=True)
    username = Column(String(50), unique=True, nullable=False, comment='用户名')
    password_hash = Column(String(255), nullable=False, comment='密码哈希')
    nickname = Column(String(50), comment='昵称')
    email = Column(String(100), comment='邮箱')
    avatar = Column(String(500), comment='头像URL')
    created_at = Column(DateTime, default=datetime.now)
    updated_at = Column(DateTime, default=datetime.now, onupdate=datetime.now)

    def __repr__(self):
        return f'<User {self.username}>'


# ---------- 关联表 ----------
document_tags = Table(
    'document_tags', Base.metadata,
    Column('document_id', Integer, ForeignKey('documents.id', ondelete='CASCADE'), primary_key=True),
    Column('tag_id', Integer, ForeignKey('tags.id', ondelete='CASCADE'), primary_key=True)
)


# ---------- 知识库 ----------
class KnowledgeBase(Base):
    __tablename__ = 'knowledge_bases'

    id = Column(Integer, primary_key=True, autoincrement=True)
    user_id = Column(Integer, ForeignKey('users.id', ondelete='CASCADE'), nullable=False, comment='所属用户')
    name = Column(String(100), nullable=False, comment='知识库名称')
    description = Column(Text, comment='描述')
    icon = Column(String(50), default='folder', comment='图标标识')
    created_at = Column(DateTime, default=datetime.now, comment='创建时间')
    updated_at = Column(DateTime, default=datetime.now, onupdate=datetime.now, comment='更新时间')

    # 关联
    user = relationship('User', backref='knowledge_bases')
    documents = relationship('Document', back_populates='knowledge_base', cascade='all, delete-orphan')

    def __repr__(self):
        return f'<KnowledgeBase {self.name}>'


# ---------- 文档 ----------
class Document(Base):
    __tablename__ = 'documents'

    id = Column(Integer, primary_key=True, autoincrement=True)
    knowledge_base_id = Column(Integer, ForeignKey('knowledge_bases.id', ondelete='CASCADE'), nullable=False, comment='所属知识库')
    title = Column(String(200), nullable=False, comment='文档标题')
    content = Column(Text, comment='文档内容（纯文本）')
    file_path = Column(String(500), comment='文件存储路径')
    file_type = Column(String(20), comment='文件类型: pdf/docx/txt/md')
    file_size = Column(Integer, comment='文件大小（字节）')
    summary = Column(Text, comment='AI 生成的摘要')
    status = Column(String(20), default='draft', comment='状态: draft/published/archived')
    created_at = Column(DateTime, default=datetime.now)
    updated_at = Column(DateTime, default=datetime.now, onupdate=datetime.now)

    # 关联
    knowledge_base = relationship('KnowledgeBase', back_populates='documents')
    tags = relationship('Tag', secondary=document_tags, back_populates='documents')

    def __repr__(self):
        return f'<Document {self.title}>'


# ---------- 标签 ----------
class Tag(Base):
    __tablename__ = 'tags'

    id = Column(Integer, primary_key=True, autoincrement=True)
    name = Column(String(50), unique=True, nullable=False, comment='标签名称')
    color = Column(String(7), default='#1890ff', comment='标签颜色（十六进制）')
    created_at = Column(DateTime, default=datetime.now)

    # 关联
    documents = relationship('Document', secondary=document_tags, back_populates='tags')

    def __repr__(self):
        return f'<Tag {self.name}>'


# ---------- 对话 ----------
class Conversation(Base):
    __tablename__ = 'conversations'

    id = Column(Integer, primary_key=True, autoincrement=True)
    user_id = Column(Integer, ForeignKey('users.id', ondelete='CASCADE'), nullable=False, comment='所属用户')
    title = Column(String(200), default='新对话', comment='对话标题')
    created_at = Column(DateTime, default=datetime.now)
    updated_at = Column(DateTime, default=datetime.now, onupdate=datetime.now)

    # 关联
    user = relationship('User', backref='conversations')
    messages = relationship('Message', back_populates='conversation', cascade='all, delete-orphan', order_by='Message.created_at')
    generated_files = relationship('GeneratedFile', back_populates='conversation')

    def __repr__(self):
        return f'<Conversation {self.title}>'


# ---------- 消息 ----------
class Message(Base):
    __tablename__ = 'messages'

    id = Column(Integer, primary_key=True, autoincrement=True)
    conversation_id = Column(Integer, ForeignKey('conversations.id', ondelete='CASCADE'), nullable=False)
    role = Column(String(20), nullable=False, comment='角色: user / assistant / system')
    content = Column(Text, nullable=False, comment='消息内容')
    metadata_ = Column('metadata', JSON, nullable=True, comment='附加元数据（如文件引用）')
    created_at = Column(DateTime, default=datetime.now)

    # 关联
    conversation = relationship('Conversation', back_populates='messages')

    def __repr__(self):
        return f'<Message {self.role}: {self.content[:30]}...>'


# ---------- 视频 ----------
class Video(Base):
    __tablename__ = 'videos'

    id = Column(Integer, primary_key=True, autoincrement=True)
    knowledge_base_id = Column(Integer, ForeignKey('knowledge_bases.id', ondelete='CASCADE'), nullable=False)
    title = Column(String(200), nullable=False, comment='视频标题')
    description = Column(Text, comment='视频描述')
    file_path = Column(String(500), nullable=False, comment='文件存储路径')
    file_size = Column(Integer, comment='文件大小（字节）')
    duration = Column(Integer, comment='时长（秒）')
    thumbnail = Column(String(500), comment='缩略图路径')
    created_at = Column(DateTime, default=datetime.now)
    updated_at = Column(DateTime, default=datetime.now, onupdate=datetime.now)

    knowledge_base = relationship('KnowledgeBase', backref='videos')

    def __repr__(self):
        return f'<Video {self.title}>'


# ---------- 生成文件 ----------
class GeneratedFile(Base):
    __tablename__ = 'generated_files'

    id = Column(Integer, primary_key=True, autoincrement=True)
    conversation_id = Column(Integer, ForeignKey('conversations.id', ondelete='SET NULL'), nullable=True)
    file_name = Column(String(200), nullable=False, comment='文件名')
    file_path = Column(String(500), nullable=False, comment='存储路径')
    file_type = Column(String(20), nullable=False, comment='文件类型: pptx/docx')
    file_size = Column(Integer, comment='文件大小（字节）')
    created_at = Column(DateTime, default=datetime.now)

    # 关联
    conversation = relationship('Conversation', back_populates='generated_files')

    def __repr__(self):
        return f'<GeneratedFile {self.file_name}>'
