# -*- coding: utf-8 -*-
"""验证扩充后知识库的直接回答能力"""
import json
import urllib.request

BACKEND = "http://localhost:8080/api"


def post(url, payload, headers=None):
    d = json.dumps(payload, ensure_ascii=False).encode("utf-8")
    hd = {"Content-Type": "application/json; charset=utf-8"}
    if headers:
        hd.update(headers)
    req = urllib.request.Request(url, data=d, headers=hd, method="POST")
    return json.loads(urllib.request.urlopen(req, timeout=30).read().decode("utf-8"))


login = post(f"{BACKEND}/front/user/login", {"username": "fronttest", "password": "newpass888"})
hdr = {"satoken": login["data"]["token"]}

# 用户实际问的问题 + 其他新增领域问题
questions = [
    "中式婚礼需要准备些什么?",
    "伴郎需要做什么?",
    "婚礼致辞怎么说?",
    "第一次见对方父母带什么礼物?",
    "领证需要准备什么材料?",
]
for q in questions:
    r = post(f"{BACKEND}/front/ai/chat", {"question": q}, hdr)
    ans = r.get("data", {}).get("answer", "") if isinstance(r.get("data"), dict) else ""
    print(f"问: {q}")
    print(f"答: {ans[:130]}")
    print()
