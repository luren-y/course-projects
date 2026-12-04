# -*- coding: utf-8 -*-
"""批量下载 Unsplash 婚礼主题图片(候选ID,逐个验证下载)"""
import os
import sys
import urllib.request

HEADERS = {
    "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Safari/537.36",
}

# 候选 Unsplash photo ID(婚礼主题候选)
CANDIDATES = [
    "1519741497674-611481863552",  # 婚礼现场
    "1522673607200-164d1b6ce486",  # 婚礼
    "1519225421980-715cb0215aed",  # 婚礼餐桌
    "1511285560929-80b456fea0bc",  # 婚礼
    "1511795409834-ef04bbd61622",  # 婚礼聚会
    "1465495976277-4387d4b0b4c6",  # 婚礼
    "1474552226712-ac0f0961a954",  # 婚戒
    "1515934751635-c81c6bc9a2d8",  # 婚礼
    "1520854221256-17451cc331bf",  # 婚礼
    "1510076857177-7470076d4098",  # 新娘
    "1511882150382-421056c89033",  # 中式红
    "1517841905240-472988babdf9",  # 人物
    "1519699047748-de8e457a634e",  # 新娘
    "1537633552985-df8429e8048b",  # 婚礼
    "1522337660859-02fbefca4702",  # 新娘化妆
    "1543807535-eceef0bc6599",     # 婚礼布置
    "1529634806980-85c3dd6d34ac",  # 婚礼蛋糕
    "1546156929-4def0a4b1f56",     # 婚礼
    "1583939003579-730e3918a45a",  # 婚礼花
    "1606800052052-a08af7148866",  # 婚礼
    "1510076867177-7470076d4098",  # 婚礼(重复候选)
    "1507504031003-b417219a0fde",  # 婚礼
    "1522337660859-02fbefca4702",  # 重复
    "1519741497674-611481863552",  # 重复
    "1546032996-6dfacbacbf3f",     # 婚礼?
    "1581605278184-f64c1b378b34",  # 婚礼?
    "1521255505270-4e8aef86fdb4",  # ?
    "1532712938314-5f4de2c2f8a3",  # ?
    "1521541624703-8b4d3a2e5f1b",  # ?
    "1507003211169-0a1dd7228f2d",  # 情侣
]

def download(url, dest):
    req = urllib.request.Request(url, headers=HEADERS)
    with urllib.request.urlopen(req, timeout=30) as resp:
        data = resp.read()
    if len(data) < 5000:
        raise Exception(f"file too small: {len(data)} bytes")
    with open(dest, "wb") as f:
        f.write(data)

def main():
    out_dir = sys.argv[1] if len(sys.argv) > 1 else "downloads"
    os.makedirs(out_dir, exist_ok=True)
    ok, fail = [], []
    seen = set()
    idx = 0
    for pid in CANDIDATES:
        if pid in seen:
            continue
        seen.add(pid)
        idx += 1
        name = f"u{idx:02d}.jpg"
        url = f"https://images.unsplash.com/photo-{pid}?w=800&q=80&fm=jpg"
        dest = os.path.join(out_dir, name)
        try:
            download(url, dest)
            ok.append((name, pid))
            print(f"OK   {name}  {pid}")
        except Exception as e:
            fail.append((name, pid))
            print(f"FAIL {name}  {pid}  ({e})")
    print(f"\n=== success {len(ok)} / total {len(ok)+len(fail)} ===")
    for name, pid in ok:
        print(f"{name} = https://images.unsplash.com/photo-{pid}")

if __name__ == "__main__":
    main()
