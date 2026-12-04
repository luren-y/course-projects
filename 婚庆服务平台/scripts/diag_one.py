# -*- coding: utf-8 -*-
"""定位:user1 连续调用 你好→天气→流程,检查第3次响应"""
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


login = post(f"{BACKEND}/front/user/login", {"username": "fronttest", "password": "newpass888"})
tk = {"satoken": login["data"]["token"]}
for q in ["你好", "今天天气怎么样?", "那婚礼当天流程呢?", "谢谢啦"]:
    r = post(f"{BACKEND}/front/ai/chat", {"question": q}, tk)
    ans = r.get("data", {}).get("answer") if isinstance(r.get("data"), dict) else None
    print(f"问「{q}」 code={r.get('code')} answer存在={ans is not None} msg={r.get('msg','')[:40]}")
    if ans:
        print(f"   → {ans[:60]}")
