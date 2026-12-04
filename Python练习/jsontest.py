# 写入json文件
import json
from operator import index

data = {"name": "张三", "age": 18}
with open("resources/json.txt", "w", encoding="utf-8") as f:
    json.dump(data,f,ensure_ascii=False,indent=4)

with open("resources/json.txt","r",encoding="utf-8") as f:
    dict=json.load(f)
    print(dict)