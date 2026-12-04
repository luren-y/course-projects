# -*- coding: utf-8 -*-
"""从 Wikimedia Commons API 获取婚礼主题图片直链"""
import json
import sys
import urllib.parse
import urllib.request

HEADERS = {
    "User-Agent": "WeddingPlatformDev/1.0 (educational project; contact: dev@example.com)",
}

def fetch_json(url):
    req = urllib.request.Request(url, headers=HEADERS)
    with urllib.request.urlopen(req, timeout=20) as resp:
        return json.loads(resp.read().decode("utf-8"))

def search_images(query, limit=6, width=800):
    """返回 [{title, url}] 列表,url 为指定宽度的缩略图直链"""
    params = {
        "action": "query",
        "generator": "search",
        "gsrsearch": query,
        "gsrnamespace": "6",  # File namespace
        "gsrlimit": str(limit),
        "prop": "imageinfo",
        "iiprop": "url|extmetadata",
        "iiurlwidth": str(width),
        "format": "json",
    }
    url = "https://commons.wikimedia.org/w/api.php?" + urllib.parse.urlencode(params)
    data = fetch_json(url)
    pages = data.get("query", {}).get("pages", {})
    results = []
    for pid, page in pages.items():
        ii = page.get("imageinfo", [{}])[0]
        thumburl = ii.get("thumburl") or ii.get("url")
        if thumburl:
            # 过滤 SVG/PDF 等非位图
            ext = page.get("title", "").lower().rsplit(".", 1)[-1]
            if ext in ("jpg", "jpeg", "png"):
                results.append({"title": page["title"], "url": thumburl})
    return results

if __name__ == "__main__":
    query = sys.argv[1] if len(sys.argv) > 1 else "chinese wedding"
    try:
        results = search_images(query)
        print(f"query={query} -> {len(results)} images")
        for r in results:
            print(f"  {r['title']}\n    {r['url']}")
    except Exception as e:
        print(f"ERROR: {e}")
        sys.exit(1)
