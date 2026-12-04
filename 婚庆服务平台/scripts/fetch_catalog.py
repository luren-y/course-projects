# -*- coding: utf-8 -*-
"""
批量合法抓取婚礼主题图片到 upload/catalog/
源1: Unsplash CDN(已知/候选ID,自动跳过404)
源2: loremflickr(Flickr CC 公共图库,按 tag+lock 取不同图)
目标:至少 70 张有效图(50 封面 + 补充图集)
"""
import os
import sys
import time
import urllib.request

HEADERS = {
    "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Safari/537.36",
}

OUT_DIR = r"D:\deepseek harness\test1\wedding-server\upload\catalog"
os.makedirs(OUT_DIR, exist_ok=True)

# ---- Unsplash 候选(婚礼主题;失败自动跳过) ----
UNSPLASH_IDS = [
    # 已确认可用的
    "1519741497674-611481863552", "1522673607200-164d1b6ce486", "1519225421980-715cb0215aed",
    "1511285560929-80b456fea0bc", "1511795409834-ef04bbd61622", "1465495976277-4387d4b0b4c6",
    "1474552226712-ac0f0961a954", "1515934751635-c81c6bc9a2d8", "1520854221256-17451cc331bf",
    "1510076857177-7470076d4098", "1511882150382-421056c89033", "1517841905240-472988babdf9",
    "1519699047748-de8e457a634e", "1537633552985-df8429e8048b", "1522337660859-02fbefca4702",
    "1543807535-eceef0bc6599", "1529634806980-85c3dd6d34ac", "1583939003579-730e3918a45a",
    "1606800052052-a08af7148866", "1507504031003-b417219a0fde", "1546032996-6dfacbacbf3f",
    "1507003211169-0a1dd7228f2d",
    # 更多候选(婚礼/婚宴/新人)
    "1515934751635-c81c6bc9a2d8", "1523438885200-e635ba2c371e", "1532712938314-8a8a7d5c5e1f",
    "1522069166074-6f829c7e6b7a", "1519671482749-fd09be7ccebf", "1530124566582-a618bc2615dc",
    "1519683109079-d5f539e1542f", "1516192518150-0d8fee5425e3", "1526047932273-341f2a7631f9",
    "1544117519-31a4b719223d", "1518568814500-bf0f8d81746f", "1522093007474-d86e9bf7ba6f",
    "1512917774080-9991f1c4c750", "1523217582562-09d0def993a6", "1505935424142-b8f6e1076651",
    "1543362906-acfc16c675a9", "1524504388940-b1c1722653e1", "1519861531473-9200262188bf",
    "1517263904146-3a6c6883e3d6", "1529148482758-c35e28bd5d5d", "1533396129587-02d0f42d89a0",
    "1513151233558-d860c5398176", "1478147427282-58a87a120781", "1490215224520-7f34d4e63f29",
    "1502635385003-bee1bc6a82f4", "1494790108377-be9c29b29330", "1529626455594-4ff0802cfb7e",
    "1531123897727-8f129e1688ce", "1508214751196-bcfd4ca60f91", "1506181960141-2dd1d1a03a93",
    "1536708882754-6297f3f61e93", "1533001837681-9c4f6f4b1b7a", "1529973625058-a665431328fb",
]

# ---- loremflickr tag 池(主题贴近婚礼) ----
FLICKR_TAGS = ["wedding", "weddingreception", "weddingdress", "bride", "weddingcake",
               "weddingflowers", "weddingceremony", "church", "beach", "garden",
               "reception", "bouquet", "ring", "couple", "party"]

TARGET = 70


def fetch(url, dest):
    req = urllib.request.Request(url, headers=HEADERS)
    with urllib.request.urlopen(req, timeout=40) as resp:
        data = resp.read()
    if len(data) < 6000:
        raise Exception("too small: %d" % len(data))
    with open(dest, "wb") as f:
        f.write(data)
    return len(data)


def main():
    saved = []
    idx = 0

    # 1) Unsplash
    for pid in UNSPLASH_IDS:
        if len(saved) >= TARGET:
            break
        idx += 1
        name = "img%03d.jpg" % idx
        dest = os.path.join(OUT_DIR, name)
        try:
            fetch("https://images.unsplash.com/photo-%s?w=800&q=80&fm=jpg" % pid, dest)
            saved.append(name)
            print("OK u", name, pid)
        except Exception as e:
            print("skip u", pid, str(e)[:40])
        time.sleep(0.1)

    # 2) loremflickr 补齐
    n = 0
    while len(saved) < TARGET and n < TARGET * 4:
        n += 1
        tag = FLICKR_TAGS[n % len(FLICKR_TAGS)]
        idx += 1
        name = "img%03d.jpg" % idx
        dest = os.path.join(OUT_DIR, name)
        url = "https://loremflickr.com/800/600/%s?lock=%d" % (tag, 1000 + n)
        try:
            fetch(url, dest)
            saved.append(name)
            print("OK f", name, tag)
        except Exception as e:
            print("skip f", tag, str(e)[:40])
        time.sleep(0.15)

    print("TOTAL saved:", len(saved))
    with open(os.path.join(OUT_DIR, "catalog-list.txt"), "w", encoding="utf-8") as f:
        f.write("\n".join("/upload/catalog/" + s for s in saved))


if __name__ == "__main__":
    main()
