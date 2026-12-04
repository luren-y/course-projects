# -*- coding: utf-8 -*-
"""套餐卡片:指名单卡/泛问全卡/历史卡片恢复 测试"""
import json
import urllib.request

BACKEND = "http://localhost:8080/api"


def call(method, url, payload=None, headers=None):
    hd = {"Content-Type": "application/json; charset=utf-8"}
    if headers:
        hd.update(headers)
    data = json.dumps(payload, ensure_ascii=False).encode("utf-8") if payload is not None else None
    req = urllib.request.Request(url, data=data, headers=hd, method=method)
    return json.loads(urllib.request.urlopen(req, timeout=120).read().decode("utf-8"))


login = call("POST", f"{BACKEND}/front/user/login", {"username": "fronttest", "password": "newpass888"})
hdr = {"satoken": login["data"]["token"]}
out = []

def cards_of(r):
    return (r["data"].get("packages") or [])

# 1. 指名:浪漫唯美套餐怎么样? → 应只返回该套餐 1 张卡片
out.append("=== 1. 指名:浪漫唯美套餐怎么样? ===")
r = call("POST", f"{BACKEND}/front/ai/chat", {"question": "浪漫唯美套餐怎么样?", "sessionId": None}, hdr)
pk = cards_of(r)
out.append(f"卡片数: {len(pk)} (期望1)")
for p in pk:
    out.append(f"   {p.get('name')}")
out.append(f"answer: {r['data']['answer'][:100]}")
out.append("")

# 2. 指名(风格):你们有中式套餐吗? → 应返回中式套餐
out.append("=== 2. 按风格指名:你们有中式套餐吗? ===")
r = call("POST", f"{BACKEND}/front/ai/chat", {"question": "你们有中式套餐吗?", "sessionId": None}, hdr)
pk = cards_of(r)
out.append(f"卡片数: {len(pk)}")
for p in pk:
    out.append(f"   {p.get('name')} [{p.get('styleTag')}]")
out.append("")

# 3. 泛问:你们店里有什么套餐? → 应返回全部
out.append("=== 3. 泛问:你们店里有什么套餐? ===")
r = call("POST", f"{BACKEND}/front/ai/chat", {"question": "你们店里有什么套餐?", "sessionId": None}, hdr)
pk = cards_of(r)
out.append(f"卡片数: {len(pk)} (期望4)")
for p in pk[:4]:
    out.append(f"   {p.get('name')}")
out.append("")

# 4. 历史恢复:重新进会话,AI消息应带 packages
out.append("=== 4. 历史卡片恢复 ===")
sid = None
for q in ["你们店里有什么套餐?", "浪漫唯美套餐怎么样?"]:
    r = call("POST", f"{BACKEND}/front/ai/chat", {"question": q, "sessionId": sid}, hdr)
    sid = r["data"]["sessionId"]
msgs = call("GET", f"{BACKEND}/front/chat/session/{sid}/messages", None, hdr)["data"]
ai_msgs = [m for m in msgs if m["role"] == 1]
out.append(f"会话 {sid} 共 {len(msgs)} 条, AI {len(ai_msgs)} 条")
for m in ai_msgs:
    has = bool(m.get("packages"))
    out.append(f"  AI消息 packages存在={has} 内容前25字={m['content'][:25]}")
    if has:
        arr = json.loads(m["packages"])
        out.append(f"    恢复卡片数={len(arr)} 首个={arr[0].get('name')}")

open("D:/deepseek harness/test1/card-fix-test.txt", "w", encoding="utf-8").write("\n".join(out))
print("done")
