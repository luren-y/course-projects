# -*- coding: utf-8 -*-
"""目录扩充端到端验证"""
import json
import urllib.request

BACKEND = "http://localhost:8080/api"


def call(method, url, payload=None, headers=None):
    hd = {"Content-Type": "application/json; charset=utf-8"}
    if headers:
        hd.update(headers)
    data = json.dumps(payload, ensure_ascii=False).encode("utf-8") if payload is not None else None
    req = urllib.request.Request(url, data=data, headers=hd, method=method)
    return json.loads(urllib.request.urlopen(req, timeout=60).read().decode("utf-8"))


out = []
login = call("POST", f"{BACKEND}/front/user/login", {"username": "fronttest", "password": "newpass888"})
hdr = {"satoken": login["data"]["token"]}

r = call("GET", f"{BACKEND}/front/package/list?page=1&size=10", None)
out.append(f"套餐列表 total={r['data']['total']} 前两:{r['data']['records'][0]['name']} / {r['data']['records'][1]['name']}")

r = call("GET", f"{BACKEND}/front/case/list?page=1&size=5", None)
out.append(f"案例列表 total={r['data']['total']} 首个={r['data']['records'][0]['title']}")

r = call("POST", f"{BACKEND}/front/ai/chat", {"question": "你们店里有什么套餐?", "sessionId": None}, hdr)
pk = r["data"].get("packages") or []
out.append(f"问答「有什么套餐」卡片数={len(pk)} 首个={pk[0]['name'] if pk else '-'}")

r = call("POST", f"{BACKEND}/front/ai/chat", {"question": "星空梦幻套餐怎么样?", "sessionId": None}, hdr)
pk = r["data"].get("packages") or []
out.append(f"问答「星空梦幻套餐」卡片数={len(pk)} 答前60={r['data']['answer'][:60]}")

r = call("GET", f"{BACKEND}/front/case/list?page=1&size=20", None)
records = r["data"]["records"]
last = records[-1]
c = call("GET", f"{BACKEND}/front/case/{last['id']}", None)["data"]
imgs = json.loads(c["images"] or "[]")
out.append(f"案例抽查 id={last['id']} {last['title']} images条数={len(imgs)} 首图={imgs[0] if imgs else '-'}")

open("D:/deepseek harness/test1/catalog-verify.txt", "w", encoding="utf-8").write("\n".join(out))
print("ok")
