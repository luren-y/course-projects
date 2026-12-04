# -*- coding: utf-8 -*-
"""
上下文压缩(节省 token)

策略(业界主流「摘要 + 最近窗口」):
1. 历史总字符数未超预算 → 原文直用(最近 MAX_HISTORY_ITEMS 条)
2. 超预算 → 较早对话调 LLM 生成要点摘要,保留最近 RECENT_FULL_ROUNDS 轮完整原文
3. LLM 不可用/摘要失败 → 本地规则压缩:只保留最近若干轮(保近丢远)
"""
import logging

import config
import llm
import prompts
from models import HistoryItem

logger = logging.getLogger("wedding-agent.context")


def _clean(items):
    """条目上限 + 单条长度保护"""
    cleaned = []
    for it in (items or [])[-config.MAX_HISTORY_ITEMS:]:
        content = (it.content or "").strip()
        if len(content) > 500:
            content = content[:500] + "…"
        cleaned.append(HistoryItem(role=it.role, content=content))
    return cleaned


def compress(history):
    """
    压缩历史上下文。

    :return: (summary, recent_history)
      - summary: 较早对话的要点摘要(str),无需压缩或压缩失败时为 None
      - recent_history: 送入大模型的最近对话原文(HistoryItem 列表)
    """
    cleaned = _clean(history)
    if not cleaned:
        return None, []

    total = sum(len(it.content) for it in cleaned)
    # 历史很短或轮次很少 → 无需压缩
    if total <= config.HISTORY_CHAR_BUDGET or len(cleaned) <= 4:
        return None, cleaned

    keep = config.RECENT_FULL_ROUNDS * 2
    recent = cleaned[-keep:] if len(cleaned) > keep else cleaned
    old = cleaned[:-len(recent)] if len(cleaned) > len(recent) else []

    if not old:
        return None, recent

    # 1) LLM 摘要压缩
    if config.llm_enabled():
        try:
            summary = _summarize(old)
            if summary:
                logger.info(
                    "上下文压缩[LLM摘要]: 原 %d 条/%d 字 → 摘要 %d 字 + 保留 %d 条",
                    len(cleaned), total, len(summary), len(recent),
                )
                return summary, recent
        except Exception as e:  # noqa: BLE001
            logger.warning("上下文摘要失败,回退本地压缩: %s", e)

    # 2) 本地规则压缩(保近丢远)
    keep_local = config.LOCAL_KEEP_ROUNDS * 2
    kept = cleaned[-keep_local:] if len(cleaned) > keep_local else cleaned
    dropped = len(cleaned) - len(kept)
    logger.info("上下文压缩[本地规则]: 保留最近 %d 条,丢弃较早 %d 条", len(kept), dropped)
    return None, kept


def _summarize(old):
    """对较早对话生成要点摘要(普通文本输出,比 JSON 更省 token)"""
    prompt = prompts.build_summary_user_prompt(old)
    text = llm.chat_text(
        prompts.SUMMARY_SYSTEM,
        prompt,
        max_tokens=256,
    )
    text = (text or "").strip()
    # 去掉可能存在的引号包裹
    text = text.strip('"').strip("'").strip()
    if len(text) > config.SUMMARY_MAX_CHARS:
        text = text[: config.SUMMARY_MAX_CHARS] + "…"
    return text or None
