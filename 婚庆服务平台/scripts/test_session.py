# -*- coding: utf-8 -*-
"""会话记忆 + 多轮上下文 + 会话隔离测试"""
import json
import time
import urllib.request

BACKEND = "http://localhost:8080/api"


def post(url, payload, headers=None):
    d = json.dumps(payload, ensure_ascii=False).encode("utf-8")
    hd = {"Content-Type": "application/json; charset=utf-8"}
    if headers:
        hd.update(headers)
    req = urllib.request.Request(url, data=d, headers=hd, method="POST")
    return json.loads(urllib.request.urlopen(req, timeout=60).read().decode("utf-8"))


def get(url, headers=None):
    hd = {}
    if headers:
        hd.update(headers)
    req = urllib.request.Request(url, headers=hd, method="GET")
    return json.loads(urllib.request.urlopen(req, timeout=30).read().decode("utf-8"))


def delete(url, headers=None):
    req = urllib.request.Request(url, headers=headers or {}, method="DELETE")
    return json.loads(urllib.request.urlopen(req, timeout=30).read().decode("utf-8"))


login = post(f"{BACKEND}/front/user/login", {"username": "fronttest", "password": "newpass888"})
hdr = {"satoken": login["data"]["token"]}
out = []

# 1. 新建会话
r = post(f"{BACKEND}/front/chat/session", {}, hdr)
sid = r["data"]["sessionId"]
out.append(f"[1] 新建会话 sessionId={sid}")

# 2. 会话A:第1问(带 sessionId)
r = post(f"{BACKEND}/front/ai/chat", {"question": "我打算办一场中式婚礼", "sessionId": sid}, hdr)
out.append(f"[2] 会话A第1问 → sessionId={r['data']['sessionId']} (应为 {sid})")
out.append(f"    答: {r['data']['answer'][:80]}...")

# 3. 会话A:第2问(省略主语,考验上下文:"那一般要准备哪些东西?")
r = post(f"{BACKEND}/front/ai/chat", {"question": "那一般要准备哪些东西?", "sessionId": sid}, hdr)
out.append("[3] 会话A第2问(省略语境:「那一般要准备哪些东西?」)")
out.append(f"    答: {r['data']['answer'][:150]}")

# 4. 会话A:第3问(进一步追问,考验多轮记忆)
r = post(f"{BACKEND}/front/ai/chat", {"question": "预算大概要多少?", "sessionId": sid}, hdr)
out.append("[4] 会话A第3问(继续追问:「预算大概要多少?」)")
out.append(f"    答: {r['data']['answer'][:150]}")
out.append("")

# 5. 会话B:新建(隔离验证)
r = post(f"{BACKEND}/front/chat/session", {}, hdr)
sid2 = r["data"]["sessionId"]
r = post(f"{BACKEND}/front/ai/chat", {"question": "那一般要准备哪些东西?", "sessionId": sid2}, hdr)
out.append(f"[5] 会话B(新会话)问同样的省略问题 → sessionId={r['data']['sessionId']}")
out.append(f"    答: {r['data']['answer'][:150]}")
out.append("")

# 6. 消息持久化检查(会话A历史应有 3问3答 = 6条)
r = get(f"{BACKEND}/front/chat/session/{sid}/messages", hdr)
msgs = r["data"]
out.append(f"[6] 会话A历史消息数: {len(msgs)} (应为6:3问3答)")
for m in msgs[:4]:
    who = "用户" if m["role"] == 0 else "客服"
    out.append(f"    {who}: {m['content'][:50]}")

# 7. 会话列表(应有2个会话,标题应为首个问题)
r = get(f"{BACKEND}/front/chat/session/list", hdr)
out.append(f"[7] 我的会话数: {len(r['data'])}")
for s in r["data"]:
    out.append(f"    id={s['id']} 标题={s['title']}")

# 8. 删除会话B
r = delete(f"{BACKEND}/front/chat/session/{sid2}", hdr)
out.append(f"[8] 删除会话B: code={r['code']}")

open("D:/deepseek harness/test1/session-test.txt", "w", encoding="utf-8").write("\n".join(out))
print("done")
