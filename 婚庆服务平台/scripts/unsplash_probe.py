# -*- coding: utf-8 -*-
"""爬取 Unsplash 婚礼主题图片 URL(从搜索页 HTML 提取直链)"""
import re
import sys
import urllib.request

HEADERS = {
    "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Safari/537.36",
    "Accept-Language": "en-US,en;q=0.9",
}

def fetch(url):
    req = urllib.request.Request(url, headers=HEADERS)
    with urllib.request.urlopen(req, timeout=20) as resp:
        return resp.read().decode("utf-8", errors="ignore")

def extract_photo_urls(html):
    # images.unsplash.com/photo-xxxx? 提取完整 URL(去重)
    urls = re.findall(r'https://images\.unsplash\.com/photo-\d+-[a-f0-9]+', html)
    return list(dict.fromkeys(urls))

if __name__ == "__main__":
    query = sys.argv[1] if len(sys.argv) > 1 else "wedding"
    url = f"https://unsplash.com/s/photos/{query}"
    print(f"fetching {url} ...")
    try:
        html = fetch(url)
        print(f"html length: {len(html)}")
        urls = extract_photo_urls(html)
        print(f"extracted {len(urls)} urls")
        for u in urls[:10]:
            print(u)
    except Exception as e:
        print(f"ERROR: {e}")
        sys.exit(1)
