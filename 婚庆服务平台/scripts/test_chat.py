# -*- coding: utf-8 -*-
"""备婚问答智能客服行为测试(Agent 直连 + 经 Java 后端集成)"""
import json
import urllib.error
import urllib.request

AGENT = "http://127.0.0.1:8000/api/agent/knowledge_chat"
BACKEND = "http://localhost:8080/api"
AGENT_TOKEN = "your-shared-secret-key"

lines = []


def log(s=""):
    print(s)
    lines.append(s)


def post(url, payload, headers=None):
    data = json.dumps(payload, ensure_ascii=False).encode("utf-8")
    hdrs = {"Content-Type": "application/json; charset=utf-8"}
    if headers:
        hdrs.update(headers)
    req = urllib.request.Request(url, data=data, headers=hdrs, method="POST")
    with urllib.request.urlopen(req, timeout=20) as resp:
        return json.loads(resp.read().decode("utf-8"))


# ==================== A. Agent 直连测试 ====================
log("=" * 70)
log("A. Agent 直连:领域内 + 知识库命中")
log("=" * 70)
r = post(AGENT, {
    "question": "婚纱怎么选择?",
    "fragments": [{"question": "婚纱怎么选择?",
                   "answer": "选择婚纱建议:①提前3-6个月开始试纱,热门款式档期紧张;②根据婚礼风格选择;③根据身材选择版型。"}],
}, {"X-Agent-Token": AGENT_TOKEN})
log(f"问:婚纱怎么选择?")
log(f"答:{r['answer']}")

log()
log("=" * 70)
log("B. Agent 直连:领域内 + 知识库【未命中】(改造前会被拒答)")
log("=" * 70)
for q in ["婚礼请柬怎么写?", "伴娘要准备什么?", "婚车怎么安排?"]:
    r = post(AGENT, {"question": q, "fragments": []}, {"X-Agent-Token": AGENT_TOKEN})
    log(f"问:{q}")
    log(f"答:{r['answer']}")
    log()

log("=" * 70)
log("C. Agent 直连:非领域问题 x8(验证随机拒答话术,且不连续重复)")
log("=" * 70)
answers = []
for q in ["今天天气怎么样?", "Java怎么学习?", "股票能买吗?", "感冒吃什么药?",
          "帮我写一段代码", "世界杯谁赢了?", "北京到上海多远?", "怎么做红烧肉?"]:
    r = post(AGENT, {"question": q, "fragments": []}, {"X-Agent-Token": AGENT_TOKEN})
    answers.append(r["answer"])
    log(f"问:{q}")
    log(f"答:{r['answer']}")
    log()
repeat_pairs = sum(1 for i in range(1, len(answers)) if answers[i] == answers[i - 1])
log(f">>> 8 次拒答共出现 {len(set(answers))} 种不同话术;连续重复次数 = {repeat_pairs}(应为 0)")

# ==================== D. 经 Java 后端集成测试 ====================
log()
log("=" * 70)
log("D. 经 Java 后端集成(注意:AI接口限流 3次/分钟)")
log("=" * 70)
try:
    login = post(f"{BACKEND}/front/user/login", {"username": "testuser01", "password": "123456"})
    token = login["data"]["token"]
    hdr = {"satoken": token}

    r1 = post(f"{BACKEND}/front/ai/chat", {"question": "婚礼请柬怎么写?"}, hdr)
    log("问(领域内/知识库未命中):婚礼请柬怎么写?")
    log(f"答:{r1['data']['answer']}")
    log(f"fallback={r1['data']['fallback']}")
    log()

    r2 = post(f"{BACKEND}/front/ai/chat", {"question": "今天天气怎么样?"}, hdr)
    log("问(非领域):今天天气怎么样?")
    log(f"答:{r2['data']['answer']}")
    log(f"fallback={r2['data']['fallback']}")
    log()

    r3 = post(f"{BACKEND}/front/ai/chat", {"question": "婚宴菜单怎么定?"}, hdr)
    log("问(领域内/知识库命中):婚宴菜单怎么定?")
    log(f"答:{r3['data']['answer'][:120]}...")
    log(f"fallback={r3['data']['fallback']}")
except Exception as e:
    log(f"后端集成测试异常: {e}")

with open("chat-test-result.txt", "w", encoding="utf-8") as f:
    f.write("\n".join(lines))
print("\n结果已写入 chat-test-result.txt")
