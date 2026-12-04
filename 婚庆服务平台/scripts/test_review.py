# -*- coding: utf-8 -*-
"""套餐评价全流程测试:未完成拦截→完成订单→评价→重复拦截→公开列表"""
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
    return json.loads(urllib.request.urlopen(req, timeout=60).read().decode("utf-8"))


ul = call("POST", f"{BACKEND}/front/user/login", {"username": "fronttest", "password": "newpass888"})
uh = {"satoken": ul["data"]["token"]}
al = call("POST", f"{BACKEND}/admin/login", {"username": "admin", "password": "123456"}, None)
ah = {"satoken": al["data"]["token"]}
out = []

PKG = 2  # 浪漫唯美·西式婚礼套餐(fronttest 刚对话预约了它,状态待处理)

# 1. 未完成订单 → check
r = call("GET", f"{BACKEND}/front/review/check?packageId={PKG}", None, uh)
c = r["data"]
out.append(f"[1] check(订单未完成): canReview={c['canReview']} hasFinished={c['hasFinishedOrder']} reviewed={c['reviewed']}")

# 2. 未完成时提交 → 应拦截
r = call("POST", f"{BACKEND}/front/review", {"packageId": PKG, "rating": 5, "content": "测试评价"}, uh)
out.append(f"[2] 未完成订单提交评价: code={r['code']} msg={r.get('msg','')[:40]}")

# 3. 管理员把 fronttest 该订单改为已完成
books = call("GET", f"{BACKEND}/admin/book/list?page=1&size=20", None, ah)["data"]["records"]
target = None
for b in books:
    if b.get("packageId") == PKG and b.get("status") in (0, 1):
        target = b
        break
if target:
    call("PUT", f"{BACKEND}/admin/book/status/{target['id']}?status=2", None, ah)
    out.append(f"[3] 已将订单 {target['bookNo']} 置为已完成")
else:
    out.append("[3] ❌ 未找到待处理订单")

# 4. check → canReview
r = call("GET", f"{BACKEND}/front/review/check?packageId={PKG}", None, uh)
c = r["data"]
out.append(f"[4] check(订单已完成): canReview={c['canReview']} hasFinished={c['hasFinishedOrder']}")

# 5. 发表评价
r = call("POST", f"{BACKEND}/front/review",
         {"packageId": PKG, "rating": 5, "content": "婚宴布置超美,团队很专业,宾客都说好!强烈推荐~"}, uh)
out.append(f"[5] 发表评价: code={r['code']} msg={r.get('msg','')[:30]}")

# 6. 重复评价拦截
r = call("POST", f"{BACKEND}/front/review", {"packageId": PKG, "rating": 4, "content": "再评一次"}, uh)
out.append(f"[6] 重复评价: code={r['code']} msg={r.get('msg','')[:40]}")

# 7. 公开列表 + 统计
r = call("GET", f"{BACKEND}/front/package/{PKG}/reviews?page=1&size=10", None, uh)
out.append(f"[7] 评价列表: total={r['data']['total']}")
for rv in r["data"]["records"]:
    out.append(f"    {rv['nickname']} {rv['rating']}星: {rv['content'][:30]}")
s = call("GET", f"{BACKEND}/front/package/{PKG}/review-stats", None, uh)["data"]
out.append(f"[8] 评分统计: avg={s['avg']} total={s['total']}")

# 9. 未登录查看评价(公开)
try:
    r = call("GET", f"{BACKEND}/front/package/{PKG}/reviews?page=1&size=5", None)
    out.append(f"[9] 未登录查看评价(公开): total={r['data']['total']}")
except Exception as e:
    out.append(f"[9] 公开访问失败: {e}")

open("D:/deepseek harness/test1/review-test.txt", "w", encoding="utf-8").write("\n".join(out))
print("done")
