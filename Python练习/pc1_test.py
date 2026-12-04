import requests
from lxml import html

# # 1.定义url
url="https://www.tiobe.com/tiobe-index/"
# 2.发送请求
response=requests.get(url)
# 3.输出数据到控制台
html_text=response.text

document=html.fromstring(html_text)
# 解析

table_tr=document.xpath("//table[@id='top20']/thead/tr/th/text()")
print(table_tr)

table_th=document.xpath("//table[@id='top20']/tbody/tr")
for tr in table_th:
    print(tr.xpath("./td/text()"))

