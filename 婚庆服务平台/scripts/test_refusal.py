# -*- coding: utf-8 -*-
"""AI在线时:非领域问题的针对性拒答测试"""
import json
import time
import urllib.request

AGENT = "http://127.0.0.1:8000/api/agent/knowledge_chat"
TK = {"X-Agent-Token": "your-shared-secret-key"}


def post(q):
    d = json.dumps({"question": q, "fragments": [], "history": []}, ensure_ascii=False).encode("utf-8")
    req = urllib.request.Request(AGENT, data=d, headers={**TK, "Content-Type": "application/json"}, method="POST")
    return json.loads(urllib.request.urlopen(req, timeout=60).read().decode("utf-8"))


out = []
# 非领域:不同类型问题 → 拒答应贴合问题
out.append("=== 非领域问题(应生成贴合问题的针对性拒答) ===")
for q in ["Python怎么写爬虫?", "今天上海天气怎么样?", "帮我分析一下这支股票",
          "感冒了吃什么药?", "怎么做红烧肉?", "推荐一款性价比高的手机"]:
    r = post(q)
    out.append(f"问: {q}")
    out.append(f"答: {r.get('answer', '')}")
    out.append("")
    time.sleep(0.3)

# 领域内问题 → 正常回答(不受影响)
out.append("=== 领域内问题(应正常回答) ===")
r = post("中式婚礼要准备什么?")
out.append(f"问: 中式婚礼要准备什么?")
out.append(f"答: {r.get('answer', '')[:120]}")

open("D:/deepseek harness/test1/refusal-test.txt", "w", encoding="utf-8").write("\n".join(out))
print("done")
