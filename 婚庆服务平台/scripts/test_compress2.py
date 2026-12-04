# -*- coding: utf-8 -*-
"""上下文压缩验证:超预算触发摘要,早期关键信息(预算/风格)仍在摘要中可回忆"""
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


login = call("POST", f"{BACKEND}/front/user/login", {"username": "testuser01", "password": "123456"})
hdr = {"satoken": login["data"]["token"]}
out = []
sid = None

rounds = [
    "我预算大概3万左右,想办一场中式婚礼,宾客约120人",
    "中式婚礼当天流程具体怎么安排?",
    "那婚服怎么选,秀禾服和龙凤褂有什么区别?",
    "120人的婚宴菜单怎么搭配比较合理?",
    "中式婚礼的座位一般怎么安排?",
    "帮我推荐几首适合中式婚礼的音乐",
    "婚房布置有什么讲究?",
    "伴手礼送什么合适?",
]
for q in rounds:
    r = call("POST", f"{BACKEND}/front/ai/chat", {"question": q, "sessionId": sid}, hdr)
    sid = r["data"]["sessionId"]
    out.append(f"问: {q[:20]}... 答:{len(r['data']['answer'])}字")
    time.sleep(1)

out.append("")
out.append("=== 末轮验证(应触发压缩,且记得预算3万/中式/120人) ===")
r = call("POST", f"{BACKEND}/front/ai/chat",
         {"question": "你还记得我之前说的预算、风格和宾客人数吗?帮我完整复述一下我的备婚需求", "sessionId": sid}, hdr)
ans = r["data"]["answer"]
out.append(f"答: {ans[:420]}")

open("D:/deepseek harness/test1/compress2-test.txt", "w", encoding="utf-8").write("\n".join(out))
print("done")
