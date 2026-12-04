from pydantic import BaseModel, Field
from typing import Optional, List
from datetime import datetime


# ========== 知识库 ==========
class KnowledgeBaseCreate(BaseModel):
    name: str = Field(..., min_length=1, max_length=100, description='知识库名称')
    description: Optional[str] = None
    icon: Optional[str] = 'folder'


class KnowledgeBaseUpdate(BaseModel):
    name: Optional[str] = None
    description: Optional[str] = None
    icon: Optional[str] = None


class KnowledgeBaseResponse(BaseModel):
    id: int
    name: str
    description: Optional[str] = None
    icon: Optional[str] = None
    doc_count: Optional[int] = 0
    created_at: datetime
    updated_at: datetime

    model_config = {'from_attributes': True}


# ========== 标签 ==========
class TagCreate(BaseModel):
    name: str = Field(..., min_length=1, max_length=50)
    color: Optional[str] = '#1890ff'


class TagResponse(BaseModel):
    id: int
    name: str
    color: Optional[str] = None
    created_at: datetime

    model_config = {'from_attributes': True}


# ========== 文档 ==========
class DocumentCreate(BaseModel):
    knowledge_base_id: int
    title: str = Field(..., min_length=1, max_length=200)
    content: Optional[str] = None
    file_path: Optional[str] = None
    file_type: Optional[str] = None
    file_size: Optional[int] = None
    status: Optional[str] = 'draft'
    tag_ids: Optional[List[int]] = []


class DocumentUpdate(BaseModel):
    title: Optional[str] = None
    content: Optional[str] = None
    status: Optional[str] = None
    tag_ids: Optional[List[int]] = None


class DocumentResponse(BaseModel):
    id: int
    knowledge_base_id: int
    title: str
    content: Optional[str] = None
    file_path: Optional[str] = None
    file_type: Optional[str] = None
    file_size: Optional[int] = None
    summary: Optional[str] = None
    status: str
    tags: List[TagResponse] = []
    created_at: datetime
    updated_at: datetime

    model_config = {'from_attributes': True}


class DocumentSummary(BaseModel):
    """文档列表中的摘要信息（不含全文内容）"""
    id: int
    knowledge_base_id: int
    title: str
    summary: Optional[str] = None
    file_type: Optional[str] = None
    status: str
    tags: List[TagResponse] = []
    created_at: datetime
    updated_at: datetime

    model_config = {'from_attributes': True}


# ========== 对话 ==========
class ConversationCreate(BaseModel):
    title: Optional[str] = '新对话'


class ConversationUpdate(BaseModel):
    title: str = Field(..., min_length=1, max_length=200, description='对话标题')


class ConversationResponse(BaseModel):
    id: int
    title: str
    message_count: Optional[int] = 0
    created_at: datetime
    updated_at: datetime

    model_config = {'from_attributes': True}


# ========== 消息 ==========
class MessageCreate(BaseModel):
    conversation_id: int
    role: str = Field(..., pattern='^(user|assistant|system)$')
    content: str


class MessageResponse(BaseModel):
    id: int
    conversation_id: int
    role: str
    content: str
    created_at: datetime

    model_config = {'from_attributes': True}


# ========== Agent 对话 ==========
class AgentChatRequest(BaseModel):
    conversation_id: int
    message: str = Field(..., min_length=1, description='用户消息')


class AgentChatResponse(BaseModel):
    reply: str
    generated_files: List[dict] = []


# ========== 用户认证 ==========
class UserRegister(BaseModel):
    username: str = Field(..., min_length=3, max_length=50, description='用户名')
    password: str = Field(..., min_length=6, max_length=100, description='密码')
    nickname: Optional[str] = None
    email: Optional[str] = None

class UserLogin(BaseModel):
    username: str
    password: str

class UserResponse(BaseModel):
    id: int
    username: str
    nickname: Optional[str] = None
    email: Optional[str] = None
    avatar: Optional[str] = None
    created_at: datetime

    model_config = {'from_attributes': True}

class UserUpdate(BaseModel):
    nickname: Optional[str] = None
    email: Optional[str] = None

class PasswordChange(BaseModel):
    old_password: str
    new_password: str = Field(..., min_length=6)

class TokenResponse(BaseModel):
    token: str
    user: UserResponse

# ========== 系统统计 ==========
class SystemStats(BaseModel):
    total_knowledge_bases: int = 0
    total_documents: int = 0
    total_videos: int = 0
    total_conversations: int = 0
    total_generated_files: int = 0

# ========== 全局搜索 ==========
class SearchResult(BaseModel):
    id: int
    title: str
    content_preview: str
    knowledge_base_name: str
    file_type: Optional[str] = None
    updated_at: datetime

# ========== 视频 ==========
class VideoCreate(BaseModel):
    knowledge_base_id: int
    title: str = Field(..., min_length=1, max_length=200)
    description: Optional[str] = None

class VideoResponse(BaseModel):
    id: int
    knowledge_base_id: int
    title: str
    description: Optional[str] = None
    file_path: Optional[str] = None
    file_size: Optional[int] = None
    duration: Optional[int] = None
    thumbnail: Optional[str] = None
    created_at: datetime
    updated_at: datetime

    model_config = {'from_attributes': True}

class VideoUpdate(BaseModel):
    title: Optional[str] = None
    description: Optional[str] = None

# ========== 生成文件 ==========
class GeneratedFileResponse(BaseModel):
    id: int
    file_name: str
    file_type: str
    file_size: Optional[int] = None
    created_at: datetime

    model_config = {'from_attributes': True}
