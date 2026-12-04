# -*- coding: utf-8 -*-
"""精确重放 test_stream 中 user1 的调用序列,失败时打印完整响应"""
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
        return json.loads(resp.read().decode("utf-8"))


login = post(f"{BACKEND}/front/user/login", {"username": "testuser01", "password": "123456"})
tk = {"satoken": login["data"]["token"]}

# user1 在 test_stream 中的三次调用
for label, q in [("1-问候", "你好"), ("4-天气", "今天天气怎么样?"), ("7-流程", "那婚礼当天流程呢?")]:
    r = post(f"{BACKEND}/front/ai/chat", {"question": q}, tk)
    ans = r.get("data", {}).get("answer") if isinstance(r.get("data"), dict) else None
    print(f"[{label}] code={r.get('code')} 有answer={ans is not None} msg={r.get('msg','')[:60]}")
    if ans is None:
        print(f"   原始响应: {json.dumps(r, ensure_ascii=False)[:200]}")
