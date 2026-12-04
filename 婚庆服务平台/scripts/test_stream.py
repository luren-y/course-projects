# -*- coding: utf-8 -*-
"""流式问答测试(多用户轮换规避限流):问候语、分块到达、自然对话"""
import json
import time
import urllib.error
import urllib.request

BACKEND = "http://localhost:8080/api"
USERS = [
    {"username": "testuser01", "password": "123456"},
    {"username": "testuser02", "password": "123456"},
    {"username": "fronttest", "password": "newpass888"},
]

lines = []


def log(s=""):
    print(s)
    lines.append(s)


def post(url, payload, headers=None):
    data = json.dumps(payload, ensure_ascii=False).encode("utf-8")
    hdrs = {"Content-Type": "application/json; charset=utf-8"}
    if headers:
        hdrs.update(headers)
    req = urllib.request.Request(url, data=data, headers=hdrs, method="POST")
    with urllib.request.urlopen(req, timeout=30) as resp:
        return json.loads(resp.read().decode("utf-8"))


def post_stream(url, payload, headers=None):
    """流式读取,返回 (分块数, 首块耗时ms, 完整文本)"""
    data = json.dumps(payload, ensure_ascii=False).encode("utf-8")
    hdrs = {"Content-Type": "application/json; charset=utf-8"}
    if headers:
        hdrs.update(headers)
    req = urllib.request.Request(url, data=data, headers=hdrs, method="POST")
    with urllib.request.urlopen(req, timeout=30) as resp:
        chunks = []
        t0 = time.time()
        while True:
            chunk = resp.read(64)
            if not chunk:
                break
            chunks.append(chunk)
        text = b"".join(chunks).decode("utf-8")
        return len(chunks), (time.time() - t0) * 1000, text


# 预登录全部用户轮换使用(每个用户每分钟限3次)
tokens = []
for u in USERS:
    r = post(f"{BACKEND}/front/user/login", u)
    tokens.append(r["data"]["token"])

idx = 0


def next_hdr():
    global idx
    t = tokens[idx % len(tokens)]
    idx += 1
    return {"satoken": t}


# 1. 问候语(客服式开场)
log("=" * 60)
log("1. 问候测试:用户说「你好」")
log("=" * 60)
r = post(f"{BACKEND}/front/ai/chat", {"question": "你好"}, next_hdr())
log(f"客服回复: {r['data']['answer']}")

# 2. 流式输出测试(问候 → 流式)
log()
log("=" * 60)
log("2. 流式:问候")
log("=" * 60)
n, ms, text = post_stream(f"{BACKEND}/front/ai/chat/stream", {"question": "你好"}, next_hdr())
log(f"分块数: {n}  总耗时: {ms:.0f}ms")
log(f"完整内容: {text}")

# 3. 流式输出测试(领域内知识库命中)
log()
log("=" * 60)
log("3. 流式:婚宴菜单怎么定?")
log("=" * 60)
n2, ms2, text2 = post_stream(f"{BACKEND}/front/ai/chat/stream", {"question": "婚宴菜单怎么定?"}, next_hdr())
log(f"分块数: {n2}  总耗时: {ms2:.0f}ms")
log(f"内容前80字: {text2[:80]}...")

# 4. 流式:非领域拒答
log()
log("=" * 60)
log("4. 流式:非领域(今天天气怎么样?)")
log("=" * 60)
n3, ms3, text3 = post_stream(f"{BACKEND}/front/ai/chat/stream", {"question": "今天天气怎么样?"}, next_hdr())
log(f"分块数: {n3}  内容: {text3[:80]}...")

# 5. 多轮客服式自然对话
log()
log("=" * 60)
log("5. 客服式多轮自然对话")
log("=" * 60)
for q in ["您好呀", "婚纱怎么选啊?", "那婚礼当天流程呢?", "谢谢啦,你真棒"]:
    r = post(f"{BACKEND}/front/ai/chat", {"question": q}, next_hdr())
    ans = r.get("data", {}).get("answer") if isinstance(r.get("data"), dict) else None
    log(f"用户: {q}")
    if ans is not None:
        log(f"客服: {ans[:140]}")
    else:
        log(f"!! 无answer: code={r.get('code')} msg={r.get('msg','')[:80]} 完整={json.dumps(r, ensure_ascii=False)[:200]}")
    log()

with open("stream-test-result.txt", "w", encoding="utf-8") as f:
    f.write("\n".join(lines))
print("\n完成,结果已写入 stream-test-result.txt")
