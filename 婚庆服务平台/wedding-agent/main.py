# -*- coding: utf-8 -*-
"""
婚庆服务平台 AI Agent 子服务

职责:接收 SpringBoot 传入的数据 → 组装 Prompt → 调用 DeepSeek → 校验结构化结果
约束:不连接数据库;共享密钥鉴权;仅内网监听;大模型失败时本地规则兜底
"""
import logging
import time
from typing import Dict, List

from fastapi import Body, FastAPI, Header, HTTPException
from fastapi.responses import StreamingResponse

import config
import context
import domain
import llm
import prompts
import validator
from models import ChatRequest, ChatResponse, RecommendRequest, RecommendResponse

logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s %(levelname)s [%(name)s] %(message)s",
)
logger = logging.getLogger("wedding-agent")

app = FastAPI(
    title="婚庆服务平台 AI Agent",
    description="套餐推荐 + 备婚问答(DeepSeek 大模型推理服务)",
    version="1.0.0",
)


# ==================== 鉴权 ====================
def verify_token(x_agent_token: str = Header(default="", alias="X-Agent-Token")) -> None:
    """共享密钥校验(与 Java 端 agent.token 一致)"""
    if x_agent_token != config.AGENT_TOKEN:
        logger.warning("鉴权失败:token 不匹配")
        raise HTTPException(status_code=401, detail="invalid agent token")


# ==================== 健康检查 ====================
@app.get("/health")
def health() -> Dict:
    """健康检查(无需鉴权),同时反馈大模型是否已配置"""
    return {
        "status": "ok",
        "llm_enabled": config.llm_enabled(),
        "model": config.DEEPSEEK_MODEL,
    }


# ==================== 接口1:套餐推荐 ====================
@app.post("/api/agent/recommend", response_model=RecommendResponse)
def recommend(
    req: RecommendRequest = Body(...),
    x_agent_token: str = Header(default="", alias="X-Agent-Token"),
) -> Dict:
    verify_token(x_agent_token)
    if not req.candidates:
        raise HTTPException(status_code=400, detail="候选套餐为空")

    started = time.time()
    valid_ids = [c.id for c in req.candidates]

    # 大模型未配置 → 直接本地兜底(快速返回,避免拖过 Java 3s 超时)
    if not config.llm_enabled():
        result = _fallback_recommend(req)
        logger.info(
            "推荐[本地兜底/未配置API Key] ids=%s 耗时=%.0fms",
            result["recommend_ids"], (time.time() - started) * 1000,
        )
        return result

    # 调用大模型,校验失败重试 1 次
    prompt = prompts.build_recommend_prompt(req)
    for attempt in range(2):
        try:
            raw = llm.chat_json(prompts.RECOMMEND_SYSTEM, prompt)
            result = validator.validate_recommend(raw, valid_ids)
            if result["recommend_ids"]:
                logger.info(
                    "推荐[大模型] ids=%s scores=%s 耗时=%.0fms",
                    result["recommend_ids"], result["match_score"],
                    (time.time() - started) * 1000,
                )
                return result
            logger.warning("第%d次大模型推荐有效ID为空", attempt + 1)
        except Exception as e:  # noqa: BLE001
            logger.warning("第%d次大模型推荐失败: %s", attempt + 1, e)

    # 大模型不可用 → 本地兜底
    result = _fallback_recommend(req)
    logger.info(
        "推荐[本地兜底/大模型失败] ids=%s 耗时=%.0fms",
        result["recommend_ids"], (time.time() - started) * 1000,
    )
    return result


# ==================== 备婚问答统一回答逻辑 ====================
def _answer_chat(question: str, fragments: List, history: List = None) -> Dict:
    """
    生成最终回答(客服式 + 多轮上下文 + 可执行动作)。

    :return: {"answer": str, "action": dict|None}  action 为预约下单动作
    """
    started = time.time()

    # 0. 短对话社交话术(客服式):问候 → 感谢 → 告别
    if domain.is_greeting(question):
        logger.info("问答[问候] 耗时=%.0fms", (time.time() - started) * 1000)
        return {"answer": domain.random_greeting(), "action": None}
    if domain.is_thanks(question):
        logger.info("问答[感谢] 耗时=%.0fms", (time.time() - started) * 1000)
        return {"answer": domain.random_thanks(), "action": None}
    if domain.is_goodbye(question):
        logger.info("问答[告别] 耗时=%.0fms", (time.time() - started) * 1000)
        return {"answer": domain.random_goodbye(), "action": None}

    # 1. 大模型未配置:本地话术兜底
    if not config.llm_enabled():
        if fragments:
            logger.info("问答[本地兜底/知识库原文] 耗时=%.0fms", (time.time() - started) * 1000)
            return {"answer": fragments[0].answer, "action": None}
        if not domain.is_wedding_domain(question):
            logger.info("问答[本地兜底/非领域] 耗时=%.0fms", (time.time() - started) * 1000)
            return {"answer": domain.random_refusal(), "action": None}
        logger.info("问答[本地兜底/领域内无资料] 耗时=%.0fms", (time.time() - started) * 1000)
        return {"answer": domain.random_in_domain_no_data(), "action": None}

    # 2. 大模型:上下文压缩(节省token) → 领域判断 + 结合历史作答
    summary, recent_history = context.compress(history or [])
    chat_req = ChatRequest(question=question, fragments=fragments, history=recent_history)
    if summary:
        chat_req.summary = summary
    prompt = prompts.build_chat_prompt(chat_req)
    for attempt in range(2):
        try:
            raw = llm.chat_json(prompts.CHAT_SYSTEM, prompt)
            result = validator.validate_chat(raw)
            if not result["in_domain"]:
                # 非领域:采用大模型贴合用户问题生成的针对性拒答(而非固定套话)
                llm_refusal = (result.get("answer") or "").strip()
                if 5 <= len(llm_refusal) <= 120:
                    logger.info(
                        "问答[大模型/非领域→针对性拒答] 长度=%d 耗时=%.0fms",
                        len(llm_refusal), (time.time() - started) * 1000,
                    )
                    return {"answer": llm_refusal, "action": None}
                # 内容异常时回退本地话术
                logger.warning("大模型拒答内容异常,回退本地话术")
                return {"answer": domain.random_refusal(), "action": None}
            logger.info(
                "问答[大模型/领域内作答] 有资料=%s 历史=%d(压缩后) 摘要=%s action=%s 长度=%d 耗时=%.0fms",
                bool(fragments), len(recent_history), bool(summary),
                bool(result.get("action")), len(result["answer"]), (time.time() - started) * 1000,
            )
            return {"answer": result["answer"], "action": result.get("action")}
        except Exception as e:  # noqa: BLE001
            logger.warning("第%d次大模型问答失败: %s", attempt + 1, e)

    # 3. 大模型失败:退回本地策略
    if not domain.is_wedding_domain(question):
        answer = domain.random_refusal()
    elif fragments:
        answer = fragments[0].answer
    else:
        answer = domain.random_in_domain_no_data()
    logger.info("问答[本地兜底/大模型失败] 耗时=%.0fms", (time.time() - started) * 1000)
    return {"answer": answer, "action": None}


# ==================== 接口2a:备婚问答(非流式,兼容) ====================
@app.post("/api/agent/knowledge_chat", response_model=ChatResponse)
def knowledge_chat(
    req: ChatRequest = Body(...),
    x_agent_token: str = Header(default="", alias="X-Agent-Token"),
) -> Dict:
    """
    智能客服式问答(非流式):
    - 问候语 → 自然开场
    - 婚庆领域问题 → 一定回答(有知识库用知识库,无资料用大模型专业知识)
    - 非领域问题 → 返回随机拒答话术(每次不同)
    """
    verify_token(x_agent_token)
    question = (req.question or "").strip()
    if not question:
        raise HTTPException(status_code=400, detail="问题不能为空")
    out = _answer_chat(question, req.fragments or [], req.history or [])
    resp = {"answer": out["answer"]}
    if out.get("action"):
        resp["action"] = out["action"]
    return resp


# ==================== 接口2b:备婚问答(流式输出) ====================
@app.post("/api/agent/knowledge_chat/stream")
def knowledge_chat_stream(
    req: ChatRequest = Body(...),
    x_agent_token: str = Header(default="", alias="X-Agent-Token"),
) -> StreamingResponse:
    """
    智能客服式问答(流式输出):先计算完整回答,再按小块推送,
    前端呈现打字机效果。content-type: text/plain(纯文本块)。
    """
    verify_token(x_agent_token)
    question = (req.question or "").strip()
    if not question:
        raise HTTPException(status_code=400, detail="问题不能为空")

    out = _answer_chat(question, req.fragments or [], req.history or [])
    answer = out["answer"]

    def generate():
        chunk_size = 5
        for i in range(0, len(answer), chunk_size):
            yield answer[i:i + chunk_size]
            time.sleep(0.02)

    return StreamingResponse(
        generate(),
        media_type="text/plain; charset=utf-8",
        headers={"X-Answer-Length": str(len(answer))},
    )


# ==================== 本地规则兜底 ====================
def _fallback_recommend(req: RecommendRequest) -> Dict:
    """
    本地规则兜底(大模型不可用时的最后防线,保证 Java 端永不收到 5xx):
    综合分 = 预算匹配 * 0.5 + 人数匹配 * 0.3 + 风格匹配 * 0.2
    """
    scored: List[tuple] = []
    budget = max(req.budget, 1.0)

    for c in req.candidates:
        # 预算匹配度
        budget_score = max(0.0, 1 - abs(c.price - budget) / budget)
        # 人数匹配度
        if c.min_guests is not None and c.max_guests is not None:
            if c.min_guests <= req.guest_count <= c.max_guests:
                guest_score = 1.0
            elif req.guest_count < c.min_guests:
                guest_score = max(0.0, 1 - (c.min_guests - req.guest_count) / max(c.min_guests, 1))
            else:
                guest_score = max(0.0, 1 - (req.guest_count - c.max_guests) / max(c.max_guests, 1))
        else:
            guest_score = 0.5
        # 风格匹配度
        if not req.style:
            style_score = 1.0
        else:
            style_score = 1.0 if (c.style_tag and req.style in c.style_tag) else 0.0

        total = budget_score * 0.5 + guest_score * 0.3 + style_score * 0.2
        scored.append((c.id, int(round(total * 100)), budget_score, guest_score, style_score))

    scored.sort(key=lambda x: -x[1])
    top = scored[: config.TOP_N]

    # 生成理由
    parts = []
    if top:
        _, _, b, g, s = top[0]
        if b >= 0.8:
            parts.append("预算匹配度高")
        elif b >= 0.5:
            parts.append("预算较为接近")
        if g >= 0.99:
            parts.append("宾客人数适配")
        if s >= 0.99 and req.style:
            parts.append("风格契合")
    reason = "、".join(parts) if parts else "综合匹配推荐"

    return {
        "recommend_ids": [t[0] for t in top],
        "reason": reason,
        "match_score": [t[1] for t in top],
    }


if __name__ == "__main__":
    import uvicorn

    logger.info(
        "启动 AI Agent: %s:%s  llm_enabled=%s  model=%s",
        config.AGENT_HOST, config.AGENT_PORT, config.llm_enabled(), config.DEEPSEEK_MODEL,
    )
    uvicorn.run(app, host=config.AGENT_HOST, port=config.AGENT_PORT)
