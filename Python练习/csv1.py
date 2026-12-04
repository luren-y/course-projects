import csv

import csv1
# print("写入csv文件")
# with open("resources/test.csv",'w',encoding="utf-8") as f:
#
#     f.write("姓名,年龄,成绩\n")
#     f.write("张三,18,90\n")
#     f.write("李四,19,80\n")
#
# with open("resources/test.csv", 'r', encoding="utf-8") as f:
#    print(f)

with open("resources/test.csv", 'r', encoding="utf-8") as f:
    reader=csv.DictReader(f)
    head=reader.fieldnames
    print(head)
    for line in reader:
        print(line)

with open("resources/test.csv", 'w', encoding="utf-8") as f:
        writer=csv.DictWriter(f,fieldnames=['name','age','score'])
        writer.writeheader()
        writer.writerow({'name':'张三','age':18,'score':90})
        writer.writerows([{'name':'张三','age':18,'score':90},{'name':'李四','age':19,'score':80}])
