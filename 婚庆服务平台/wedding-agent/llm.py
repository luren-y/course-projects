# -*- coding: utf-8 -*-
"""DeepSeek 大模型调用封装"""
import logging

import config

logger = logging.getLogger("wedding-agent.llm")

_client = None


def _get_client():
    """惰性初始化 OpenAI 兼容客户端(DeepSeek)"""
    global _client
    if _client is None:
        from openai import OpenAI

        _client = OpenAI(
            api_key=config.DEEPSEEK_API_KEY or "sk-placeholder",
            base_url=config.DEEPSEEK_BASE_URL,
            timeout=config.LLM_TIMEOUT,
            max_retries=0,  # 关闭 SDK 内部重试,由业务层控制,避免拖过 Java 端 3s 超时
        )
    return _client


def chat_json(system_prompt: str, user_prompt: str, max_tokens: int = 1024) -> str:
    """
    调用 DeepSeek 并要求返回 JSON 文本。
    使用 response_format={'type':'json_object'} 强制 JSON 输出。
    """
    client = _get_client()
    resp = client.chat.completions.create(
        model=config.DEEPSEEK_MODEL,
        messages=[
            {"role": "system", "content": system_prompt},
            {"role": "user", "content": user_prompt},
        ],
        response_format={"type": "json_object"},
        temperature=0.3,  # 低温度,推荐结果更稳定
        max_tokens=max_tokens,
    )
    content = resp.choices[0].message.content or ""
    logger.info("LLM(json) 返回 %d 字符", len(content))
    return content


def chat_text(system_prompt: str, user_prompt: str, max_tokens: int = 1024) -> str:
    """调用 DeepSeek 返回纯文本(问答润色用)"""
    client = _get_client()
    resp = client.chat.completions.create(
        model=config.DEEPSEEK_MODEL,
        messages=[
            {"role": "system", "content": system_prompt},
            {"role": "user", "content": user_prompt},
        ],
        temperature=0.5,
        max_tokens=max_tokens,
    )
    content = resp.choices[0].message.content or ""
    logger.info("LLM(text) 返回 %d 字符", len(content))
    return content
