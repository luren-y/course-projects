# -*- coding: utf-8 -*-
"""NDJSON 流 + 套餐卡片推送测试"""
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

# 1. 非流式:问套餐 → 应含 answer 简短 + packages 卡片数组
out.append("=== 1. 非流式问套餐(检查 packages 结构) ===")
r = call("POST", f"{BACKEND}/front/ai/chat", {"question": "你们店里有什么套餐?", "sessionId": None}, hdr)
d = r["data"]
out.append(f"answer: {d['answer']}")
pkgs = d.get("packages") or []
out.append(f"packages 数量: {len(pkgs)}")
for p in pkgs[:3]:
    out.append(f"  卡片: id={p.get('packageId')} {p.get('name')} ¥{p.get('price')} {p.get('styleTag')} cover={p.get('cover')}")
out.append("")

# 2. 流式接口:解析 NDJSON 行
out.append("=== 2. 流式 NDJSON(问套餐) ===")
payload = json.dumps({"question": "你们店里有什么套餐?", "sessionId": None}, ensure_ascii=False).encode("utf-8")
req = urllib.request.Request(f"{BACKEND}/front/ai/chat/stream", data=payload,
                             headers={"Content-Type": "application/json", "satoken": login["data"]["token"]}, method="POST")
with urllib.request.urlopen(req, timeout=120) as resp:
    body = resp.read().decode("utf-8")
    ct = resp.headers.get("Content-Type", "")
out.append(f"Content-Type: {ct}")
lines = [ln for ln in body.split("\n") if ln.strip()]
out.append(f"事件行数: {len(lines)}")
texts = 0
has_pkg = False
has_end = False
for ln in lines:
    ev = json.loads(ln)
    if ev["type"] == "text":
        texts += 1
    elif ev["type"] == "packages":
        has_pkg = True
        out.append(f"packages 事件 → {len(ev['v'])} 张卡片")
    elif ev["type"] == "end":
        has_end = True
out.append(f"text 块数: {texts} | 含 packages: {has_pkg} | 含 end: {has_end}")
out.append("")

# 3. 问其他(非套餐)→ 不应有 packages
out.append("=== 3. 问知识问题(不应有 packages) ===")
r = call("POST", f"{BACKEND}/front/ai/chat", {"question": "中式婚礼要准备什么?", "sessionId": None}, hdr)
pkgs2 = r["data"].get("packages") or []
out.append(f"packages 数量: {len(pkgs2)} (应为0)")
out.append(f"answer 前60字: {r['data']['answer'][:60]}")

open("D:/deepseek harness/test1/card-test.txt", "w", encoding="utf-8").write("\n".join(out))
print("done")
