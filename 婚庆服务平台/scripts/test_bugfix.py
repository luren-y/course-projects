# -*- coding: utf-8 -*-
"""双 Bug 验证:①对话式预约真实入库 ②卡片收敛不误弹"""
import json
import time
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

# ===== Bug1: 对话式预约 =====
out.append("=== Bug1: 对话式预约真实入库 ===")
r = call("POST", f"{BACKEND}/front/ai/chat",
         {"question": "帮我预约浪漫唯美·西式婚礼套餐,婚礼日期2026-12-20,宾客150人", "sessionId": None}, hdr)
sid = r["data"]["sessionId"]
ans = r["data"]["answer"]
out.append(f"答: {ans[:200]}")
# 查询我的预约
books = call("GET", f"{BACKEND}/front/book/list?page=1&size=10", None, hdr)["data"]["records"]
out.append(f"我的预约总数: {len(books)}")
for b in books:
    out.append(f"  {b['bookNo']} | {b['packageName']} | {b['weddingDate']} | {b['guestCount']}人 | 状态{b['status']}")

# 重复预约 → 应被拦截
r2 = call("POST", f"{BACKEND}/front/ai/chat",
          {"question": "再帮我预约一次浪漫唯美套餐,同样是2026-12-20,150人", "sessionId": sid}, hdr)
out.append(f"重复预约回答: {r2['data']['answer'][:150]}")
out.append("")

# ===== Bug2: 卡片收敛 =====
out.append("=== Bug2: 卡片是否误弹 ===")
cases = [
    ("帮我推荐几首婚礼音乐", "不应弹"),
    ("婚纱怎么选?", "不应弹"),
    ("你们店几点营业?", "不应弹"),
    ("有什么推荐的婚礼歌单吗", "不应弹"),
    ("你们店里有什么套餐?", "应弹(全店)"),
    ("浪漫唯美套餐怎么样?", "应弹(单卡)"),
]
for q, expect in cases:
    r = call("POST", f"{BACKEND}/front/ai/chat", {"question": q, "sessionId": None}, hdr)
    pk = r["data"].get("packages") or []
    out.append(f"[{expect}] 「{q}」 → 卡片 {len(pk)} 张")

open("D:/deepseek harness/test1/bugfix-test.txt", "w", encoding="utf-8").write("\n".join(out))
print("done")
