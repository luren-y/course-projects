# -*- coding: utf-8 -*-
"""口碑加分验证:规则降级(Agent停)中口碑好的套餐1应获加分并进推荐"""
import json
import urllib.request

BACKEND = "http://localhost:8080/api"


def call(method, url, payload=None, headers=None):
    hd = {"Content-Type": "application/json; charset=utf-8"}
    if headers:
        hd.update(headers)
    data = json.dumps(payload, ensure_ascii=False).encode("utf-8") if payload is not None else None
    req = urllib.request.Request(url, data=data, headers=hd, method=method)
    return json.loads(urllib.request.urlopen(req, timeout=30).read().decode("utf-8"))


login = call("POST", f"{BACKEND}/front/user/login", {"username": "fronttest", "password": "newpass888"})
hdr = {"satoken": login["data"]["token"]}
out = []

# 规则降级(Agent 未启动 → fallback=true),预算30000/120人/不限风格
r = call("POST", f"{BACKEND}/front/ai/recommend", {"budget": 30000, "style": "", "guestCount": 120}, hdr)
d = r["data"]
out.append(f"fallback={d['fallback']} (True=规则算法)")
for it in d.get("items") or []:
    out.append(f"  id={it['packageId']} {it['name']} 分={it['matchScore']} 理由={it['reason']}")

out.append("")
out.append("对照(口碑最差组): 套餐2(1单1评5星)/套餐3(无口碑)/套餐4(无口碑)")
open("D:/deepseek harness/test1/pop-test.txt", "w", encoding="utf-8").write("\n".join(out))
print("ok")
