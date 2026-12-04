# -*- coding: utf-8 -*-
"""用户真实场景复现:先看全店套餐,再指代"套餐一"应只返回第1个"""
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

def cards_of(r):
    return (r["data"].get("packages") or [])

def names(pk):
    return [p.get("name") for p in pk]

# 场景复现:同一会话
out.append("=== 用户场景复现 ===")
sid = None

# 第1轮:看全店套餐
r = call("POST", f"{BACKEND}/front/ai/chat", {"question": "你们店里有什么套餐?", "sessionId": sid}, hdr)
sid = r["data"]["sessionId"]
first_list = cards_of(r)
out.append(f"[1] 问「你们店里有什么套餐?」 → {len(first_list)} 张卡片:")
out.append(f"    顺序: {names(first_list)}")
out.append("")

# 第2轮:指代"套餐一"(用户原句)
r2 = call("POST", f"{BACKEND}/front/ai/chat", {"question": "我想详细的了解一下套餐一", "sessionId": sid}, hdr)
pk2 = cards_of(r2)
out.append(f"[2] 问「我想详细的了解一下套餐一」 → 卡片数: {len(pk2)} (期望1)")
out.append(f"    返回: {names(pk2)}")
out.append(f"    应等于列表第1个: {names(first_list)[:1]}")
out.append("")

# 第3轮:指代"套餐二"
r3 = call("POST", f"{BACKEND}/front/ai/chat", {"question": "那第二个套餐呢?", "sessionId": sid}, hdr)
pk3 = cards_of(r3)
out.append(f"[3] 问「那第二个套餐呢?」 → 卡片数: {len(pk3)}")
out.append(f"    返回: {names(pk3)} (期望=列表第2个 {names(first_list)[1:2]})")

# 结果判定
ok2 = len(pk2) == 1 and pk2[0]["packageId"] == first_list[0]["packageId"]
ok3 = len(pk3) == 1 and pk3[0]["packageId"] == first_list[1]["packageId"]
out.append("")
out.append(f">>> 指代套餐一正确: {ok2} | 指代第二个正确: {ok3}")

open("D:/deepseek harness/test1/card-index-test.txt", "w", encoding="utf-8").write("\n".join(out))
print("done")
