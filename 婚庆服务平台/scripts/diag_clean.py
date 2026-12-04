# -*- coding: utf-8 -*-
"""干净环境限流实验:单用户连调5次,看第几次开始429"""
import json
import time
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
for i in range(1, 6):
    r = post(f"{BACKEND}/front/ai/chat", {"question": f"测试问题{i}"}, tk)
    ans = r.get("data", {}).get("answer") if isinstance(r.get("data"), dict) else None
    print(f"第{i}次: code={r.get('code')} 有answer={ans is not None}")
    time.sleep(0.5)
