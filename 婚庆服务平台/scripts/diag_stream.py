# -*- coding: utf-8 -*-
"""诊断:查看 chat 与 stream 接口的原始返回"""
import json
import urllib.error
import urllib.request

BACKEND = "http://localhost:8080/api"


def call(url, payload, headers=None):
    data = json.dumps(payload, ensure_ascii=False).encode("utf-8")
    hdrs = {"Content-Type": "application/json; charset=utf-8"}
    if headers:
        hdrs.update(headers)
    req = urllib.request.Request(url, data=data, headers=hdrs, method="POST")
    try:
        with urllib.request.urlopen(req, timeout=30) as resp:
            return resp.status, resp.read().decode("utf-8")
    except urllib.error.HTTPError as e:
        return e.code, e.read().decode("utf-8")


def post_json(url, payload, headers=None):
    st, body = call(url, payload, headers)
    print(f"[HTTP {st}] {body[:400]}")
    return json.loads(body)


login = post_json(f"{BACKEND}/front/user/login", {"username": "testuser01", "password": "123456"})
token = login["data"]["token"]
hdr = {"satoken": token}

print("=== chat:你好 ===")
post_json(f"{BACKEND}/front/ai/chat", {"question": "你好"}, hdr)

print("\n=== chat/stream:你好 ===")
st, body = call(f"{BACKEND}/front/ai/chat/stream", {"question": "你好"}, hdr)
print(f"[HTTP {st}] 长度={len(body)} 内容={body[:300]}")
