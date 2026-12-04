# -*- coding: utf-8 -*-
"""大模型输出校验(含幻觉过滤)"""
import json
import logging
import re
from typing import Dict, List

import config

logger = logging.getLogger("wedding-agent.validator")


def parse_json_strict(text: str) -> dict:
    """
    从模型输出中提取 JSON 对象:
    1. 剥离 ```json ... ``` markdown 包裹
    2. 截取第一个 { 到最后一个 } 之间的内容
    """
    if not text:
        raise ValueError("模型输出为空")
    text = text.strip()

    m = re.search(r"```(?:json)?\s*(.*?)\s*```", text, re.S)
    if m:
        text = m.group(1).strip()

    start, end = text.find("{"), text.rfind("}")
    if start == -1 or end == -1 or end <= start:
        raise ValueError("输出中未找到JSON对象")
    return json.loads(text[start:end + 1])


def validate_recommend(raw: str, valid_ids: List[int]) -> Dict:
    """
    校验推荐输出:
    - 过滤幻觉 ID(不在候选集合内的剔除)
    - 分数限制在 0-100 整数,并与 ID 数量对齐
    - 最多保留 TOP_N 个
    """
    data = parse_json_strict(raw)
    valid_set = set(valid_ids)

    raw_ids = data.get("recommend_ids") or []
    ids: List[int] = []
    for item in raw_ids:
        try:
            pid = int(item)
        except (TypeError, ValueError):
            continue
        if pid in valid_set and pid not in ids:
            ids.append(pid)
    ids = ids[: config.TOP_N]

    dropped = len(raw_ids) - len(ids)
    if dropped > 0:
        logger.warning("过滤掉 %d 个无效/幻觉套餐ID", dropped)

    raw_scores = data.get("match_score") or []
    scores: List[int] = []
    for item in raw_scores:
        try:
            scores.append(max(0, min(100, int(float(item)))))
        except (TypeError, ValueError):
            continue
    # 与 ids 数量对齐:不足补 80,多余截断
    if len(scores) < len(ids):
        scores += [80] * (len(ids) - len(scores))
    scores = scores[: len(ids)]

    reason = str(data.get("reason") or "").strip()[:100] or "综合匹配推荐"

    return {"recommend_ids": ids, "reason": reason, "match_score": scores}


def validate_chat(raw: str) -> Dict:
    """
    校验问答输出。

    返回 {"in_domain": bool, "answer": str, "action": dict|None}
    - in_domain 缺省时视为 True(倾向于回答,避免误拒领域内问题)
    - action 为可选的预约下单动作(大模型按规则7输出)
    """
    data = parse_json_strict(raw)

    answer = str(data.get("answer") or "").strip()
    if not answer:
        raise ValueError("answer 为空")

    raw_flag = data.get("in_domain", True)
    if isinstance(raw_flag, bool):
        in_domain = raw_flag
    elif isinstance(raw_flag, str):
        in_domain = raw_flag.strip().lower() not in ("false", "0", "no", "否")
    else:
        in_domain = bool(raw_flag)

    action = data.get("action")
    if isinstance(action, dict):
        action = dict(action)
    else:
        action = None

    return {"in_domain": in_domain, "answer": answer, "action": action}
