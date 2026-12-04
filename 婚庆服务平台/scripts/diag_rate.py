# -*- coding: utf-8 -*-
"""限流窗口诊断:按轮换顺序调用,打印每次 code"""
import json
import time
import urllib.request

BACKEND = "http://localhost:8080/api"
USERS = [
    {"username": "testuser01", "password": "123456"},
    {"username": "testuser02", "password": "123456"},
    {"username": "fronttest", "password": "newpass888"},
]


def post(url, payload, headers=None):
    data = json.dumps(payload, ensure_ascii=False).encode("utf-8")
    hdrs = {"Content-Type": "application/json; charset=utf-8"}
    if headers:
        hdrs.update(headers)
    req = urllib.request.Request(url, data=data, headers=hdrs, method="POST")
    with urllib.request.urlopen(req, timeout=30) as resp:
        return json.loads(resp.read().decode("utf-8"))


tokens = []
for u in USERS:
    r = post(f"{BACKEND}/front/user/login", u)
    tokens.append(r["data"]["token"])

questions = ["你好", "你好", "婚宴菜单怎么定?", "今天天气怎么样?",
             "您好呀", "婚纱怎么选啊?", "那婚礼当天流程呢?", "谢谢啦,你真棒"]
for i, q in enumerate(questions):
    tk = tokens[i % 3]
    r = post(f"{BACKEND}/front/ai/chat", {"question": q}, {"satoken": tk})
    code = r.get("code")
    msg = r.get("msg", "")
    has_data = "data" in r and "answer" in r.get("data", {})
    print(f"[{i + 1}] user{i % 3 + 1} 问「{q}」→ code={code} 有answer={has_data} msg={msg[:30]}")
    time.sleep(1)
