# -*- coding: utf-8 -*-
"""验证 stream 请求是否被双计数"""
import json
import urllib.request

BACKEND = "http://localhost:8080/api"


def post(url, payload, headers=None):
    data = json.dumps(payload, ensure_ascii=False).encode("utf-8")
    hdrs = {"Content-Type": "application/json; charset=utf-8"}
    if headers:
        hdrs.update(headers)
    req = urllib.request.Request(url, data=data, headers=hdrs, method="POST")
    with urllib.request.urlopen(req, timeout=30) as resp:
        body = resp.read().decode("utf-8")
        try:
            return json.loads(body)
        except Exception:
            return {"_raw": body[:100]}


login = post(f"{BACKEND}/front/user/login", {"username": "fronttest", "password": "newpass888"})
tk = {"satoken": login["data"]["token"]}
# 先重启后端已清空;现在:stream x1, stream x2
r1 = post(f"{BACKEND}/front/ai/chat/stream", {"question": "你好"}, tk)
print(f"stream#1: code={r1.get('code')} 或 raw={r1.get('_raw','')}")
r2 = post(f"{BACKEND}/front/ai/chat/stream", {"question": "你好"}, tk)
print(f"stream#2: code={r2.get('code')} 或 raw={r2.get('_raw','')}")
