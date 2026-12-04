# -*- coding: utf-8 -*-
"""套餐问答推荐 + 上架自动入RAG 测试"""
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
    return json.loads(urllib.request.urlopen(req, timeout=90).read().decode("utf-8"))


# 登录(用户 + 管理员)
ul = call("POST", f"{BACKEND}/front/user/login", {"username": "testuser01", "password": "123456"})
uh = {"satoken": ul["data"]["token"]}
al = call("POST", f"{BACKEND}/admin/login", {"username": "admin", "password": "123456"}, None)
ah = {"satoken": al["data"]["token"]}
out = []

# 1. 问答:问本店套餐
out.append("=== 1. 用户问:你们店里有什么套餐? ===")
r = call("POST", f"{BACKEND}/front/ai/chat", {"question": "你们店里有什么套餐?", "sessionId": None}, uh)
out.append(f"fallback={r['data']['fallback']}")
out.append(f"答: {r['data']['answer'][:500]}")
out.append("")

# 2. 问答:本店有哪些套餐推荐(带预算)
out.append("=== 2. 用户问:本店3万以内的套餐有推荐吗? ===")
r = call("POST", f"{BACKEND}/front/ai/chat", {"question": "本店3万以内的套餐有推荐吗?", "sessionId": None}, uh)
out.append(f"答: {r['data']['answer'][:400]}")
out.append("")

# 3. 后台新增上架套餐 → 检查自动入 RAG
out.append("=== 3. 后台新增上架套餐(星空主题) ===")
new_pkg = {"name": "星空浪漫·主题婚礼套餐", "price": 39888, "minGuests": 60, "maxGuests": 180,
           "styleTag": "星空", "serviceContent": "星空主题场景布置、浪漫灯光秀、专业摄影摄像、主持司仪、婚纱礼服租赁",
           "status": 1}
r = call("POST", f"{BACKEND}/admin/package", new_pkg, ah)
out.append(f"新增 code={r['code']}")
# 查最新套餐 id
pkgs = call("GET", f"{BACKEND}/admin/package/list?page=1&size=50", None, ah)
newid = None
for p in pkgs["data"]["records"]:
    if p["name"] == "星空浪漫·主题婚礼套餐":
        newid = p["id"]
out.append(f"新套餐id={newid}")
# 查 RAG 条目(source=1,target=新id)
import urllib.parse
kk = call("GET", f"{BACKEND}/admin/knowledge/list?page=1&size=100", None, ah)
rag_hit = [k for k in kk["data"]["records"] if k.get("source") == 1 and k.get("targetId") == newid]
if rag_hit:
    out.append(f"✅ RAG自动入库: 条目id={rag_hit[0]['id']} 关键词={rag_hit[0]['keyword']}")
    out.append(f"   问题='{rag_hit[0]['question']}'")
else:
    out.append("❌ 未找到自动生成的 RAG 条目")
out.append("")

# 4. 问该套餐名 → 命中 RAG 回答
out.append("=== 4. 用户问:星空浪漫套餐怎么样? ===")
r = call("POST", f"{BACKEND}/front/ai/chat", {"question": "星空浪漫套餐怎么样?", "sessionId": None}, uh)
out.append(f"答: {r['data']['answer'][:400]}")
out.append("")

# 5. 下架该套餐 → RAG 条目禁用
out.append("=== 5. 下架该套餐 → RAG 条目应禁用 ===")
r = call("PUT", f"{BACKEND}/admin/package/status/{newid}?status=0", None, ah)
kk2 = call("GET", f"{BACKEND}/admin/knowledge/list?page=1&size=100", None, ah)
rag_disabled = [k for k in kk2["data"]["records"] if k.get("source") == 1 and k.get("targetId") == newid]
if rag_disabled:
    st = rag_disabled[0]["status"]
    out.append(f"条目状态={st} ({'已禁用✅' if st == 0 else '未禁用❌'})")
# 再问该套餐名,应不再推荐(或答通用)
r = call("POST", f"{BACKEND}/front/ai/chat", {"question": "星空浪漫套餐怎么样?", "sessionId": None}, uh)
out.append(f"下架后再问: {r['data']['answer'][:200]}")
out.append("")

# 6. 恢复上架(清理:删除该测试套餐)
r = call("PUT", f"{BACKEND}/admin/package/status/{newid}?status=1", None, ah)
r = call("DELETE", f"{BACKEND}/admin/package/{newid}", None, ah)
out.append(f"6. 清理测试套餐: code={r['code']}")

open("D:/deepseek harness/test1/rag-test.txt", "w", encoding="utf-8").write("\n".join(out))
print("done")
