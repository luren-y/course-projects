# -*- coding: utf-8 -*-
"""上下文压缩测试:长对话后触发压缩,且关键信息(预算/风格)仍可回忆"""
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


login = call("POST", f"{BACKEND}/front/user/login", {"username": "fronttest", "password": "newpass888"})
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
]
for q in rounds:
    r = call("POST", f"{BACKEND}/front/ai/chat", {"question": q, "sessionId": sid}, hdr)
    sid = r["data"]["sessionId"]
    ans = r["data"]["answer"]
    out.append(f"问: {q}")
    out.append(f"答长度: {len(ans)}字 | {ans[:60]}...")
    out.append("")
    time.sleep(1)

# 关键验证:早期信息(预算3万/中式/120人)压缩后是否仍被记住
out.append("=== 末轮验证:回忆早期信息 ===")
r = call("POST", f"{BACKEND}/front/ai/chat",
         {"question": "你还记得我之前说的预算和风格吗?120人的事也别忘了,帮我总结一下我的需求", "sessionId": sid}, hdr)
ans = r["data"]["answer"]
out.append(f"答: {ans[:400]}")

# 检查 Agent 日志中的压缩记录
out.append("")
out.append("=== Agent 压缩日志 ===")
import subprocess
log = subprocess.run(["powershell", "-Command",
                      "Get-Content 'D:/deepseek harness/test1/wedding-agent/agent-err.log' -Tail 40 | Select-String '上下文压缩|压缩'"],
                     capture_output=True, text=True, encoding="utf-8", errors="ignore")
out.append(log.stdout or "(日志中无压缩记录)")

open("D:/deepseek harness/test1/compress-test.txt", "w", encoding="utf-8").write("\n".join(out))
print("done")
