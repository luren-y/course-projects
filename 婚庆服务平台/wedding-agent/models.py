# -*- coding: utf-8 -*-
"""
Pydantic 请求/响应模型

字段命名约定(与 Java 端 AgentClient 严格对齐):
- 请求:Java(Jackson)发送 camelCase,如 guestCount / minGuests / styleTag
- 响应:Java 端 @JsonProperty 指定 snake_case,如 recommend_ids / match_score
"""
from typing import Dict, List, Optional

from pydantic import BaseModel, ConfigDict, Field


# ==================== 请求模型 ====================
class Candidate(BaseModel):
    """候选套餐(SpringBoot 预过滤后传入,含口碑数据)"""
    model_config = ConfigDict(populate_by_name=True)

    id: int
    name: str
    price: float = 0
    min_guests: Optional[int] = Field(default=None, alias="minGuests")
    max_guests: Optional[int] = Field(default=None, alias="maxGuests")
    style_tag: Optional[str] = Field(default=None, alias="styleTag")
    view_count: Optional[int] = Field(default=0, alias="viewCount")
    book_count: Optional[int] = Field(default=0, alias="bookCount")
    rating_avg: Optional[float] = Field(default=None, alias="ratingAvg")
    rating_count: Optional[int] = Field(default=0, alias="ratingCount")


class RecommendRequest(BaseModel):
    """套餐推荐请求"""
    model_config = ConfigDict(populate_by_name=True)

    budget: float
    style: Optional[str] = None
    guest_count: int = Field(alias="guestCount")
    candidates: List[Candidate] = Field(default_factory=list)


class Fragment(BaseModel):
    """知识库片段"""
    question: str = ""
    answer: str = ""


class HistoryItem(BaseModel):
    """历史对话消息"""
    role: str = "user"       # user / assistant
    content: str = ""


class ChatRequest(BaseModel):
    """备婚问答请求(含历史上下文与压缩摘要)"""
    model_config = ConfigDict(populate_by_name=True)

    question: str
    fragments: List[Fragment] = Field(default_factory=list)
    history: List[HistoryItem] = Field(default_factory=list)
    # 较早对话的要点摘要(上下文压缩产物;由服务端填充,Java 无需传入)
    summary: str = ""


# ==================== 响应模型 ====================
class RecommendResponse(BaseModel):
    """套餐推荐响应(snake_case,对齐 Java @JsonProperty)"""
    recommend_ids: List[int]
    reason: str
    match_score: List[int]


class ChatResponse(BaseModel):
    """备婚问答响应"""
    answer: str
    action: Optional[Dict] = None  # 预约下单等可执行动作(可选)
