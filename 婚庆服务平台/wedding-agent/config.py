# -*- coding: utf-8 -*-
"""配置读取"""
import os

from dotenv import load_dotenv

load_dotenv()

# ===== DeepSeek =====
DEEPSEEK_API_KEY = os.getenv("DEEPSEEK_API_KEY", "").strip()
DEEPSEEK_BASE_URL = os.getenv("DEEPSEEK_BASE_URL", "https://api.deepseek.com").strip()
DEEPSEEK_MODEL = os.getenv("DEEPSEEK_MODEL", "deepseek-chat").strip()

# ===== 共享密钥(与 Java 端 agent.token 一致) =====
AGENT_TOKEN = os.getenv("AGENT_TOKEN", "your-shared-secret-key").strip()

# ===== 超时 =====
LLM_TIMEOUT = float(os.getenv("LLM_TIMEOUT", "10"))

# ===== 监听地址 =====
AGENT_HOST = os.getenv("AGENT_HOST", "127.0.0.1").strip()
AGENT_PORT = int(os.getenv("AGENT_PORT", "8000"))

# ===== 业务常量 =====
TOP_N = 3                 # 推荐返回最多套餐数
MAX_QUESTION_LEN = 500    # 用户问题最大长度(防注入/超长)

# ===== 上下文压缩(节省 token) =====
HISTORY_CHAR_BUDGET = 1200   # 历史总字符数超过该预算时触发压缩(约600-800 token)
SUMMARY_MAX_CHARS = 220      # LLM 摘要最长字符
RECENT_FULL_ROUNDS = 2       # 压缩时保留的最近完整对话轮数(不压缩)
MAX_HISTORY_ITEMS = 20       # 参与压缩/送入的历史条目上限(与 Java 端对齐)
LOCAL_KEEP_ROUNDS = 4        # LLM 不可用时的本地规则压缩保留轮数


def llm_enabled() -> bool:
    """
    判断大模型是否可用(API Key 是否已正确配置)。
    未配置或仍是占位值时返回 False —— 此时 Agent 直接走本地规则兜底,
    保证在没有 API Key 的环境下整条链路依然可用(毕设演示友好)。
    """
    key = DEEPSEEK_API_KEY
    if not key or not key.startswith("sk-"):
        return False
    if "xxxx" in key.lower():
        return False
    return True
