# class Car:
#     wheel=4
#     rata=3
#     def __init__(self,c_brand,c_name,c_price):
#         self.brand=c_brand
#         self.name=c_name
#         self.price=c_price
#
#     def __str__(self):
#         print(f"{self.brand0},价格为：{self.price}")
#
#     def __eq__(self, other):
#         return self.price==other.price and self.brand==other.brand and self.name==other.name
#
#     def __lt__(self, other):
#         return self.price<other.price
#
#
#     def zhekou(self,yhj):
#         self.price-=yhj
#         print(f"优惠完的价格为{self.price}")
#
#     def running(self):
#         print(f"{self.brand}{self.name}正在高速行驶中")
#
#     def total_cost(self,discount,rate):
#         """
#         :param discount: 折扣
#         :param rate: 税率
#         :return: 提车费用
#         """
#         total=self.price*discount+rate*self.price
#         return total
# c1=Car('a','b',10)
# c1.running()
# c2=Car('a','b',10)
# print(c1>c2)
# print(c1==c2)
# print(c1.total_cost(0.85,0.02))
# print(c1.__dict__)
from demo import student


class Student:
    def __init__(self,sname,yw,sx,yy):
        self.sname=sname
        self.yw=yw
        self.sx=sx
        self.yy=yy

    def __str__(self):
        print(f"姓名：{self.sname}|语文：{self.yw}|数学：{self.sx}|英语：{self.yy}")

    def update_score(self,yw=None,sx=None,yy=None):
        if self.yw is not None:
            self.yw=yw

        if self.sx is not None:
            self.sx=sx

        if self.yw is not None:
            self.yy=yy


class EduMangement:
    version="1.0"
    system_name="教务管理系统"

    def __init__(self):
        self.student_list=[]

    def add_student_score(self):
        name=input("请输入学生的姓名：")
        for s in self.student_list:
            if s.name==name:
                print("该学生已存在，添加失败")
                return
        yw=float(input("请输入学生的语文成绩："))
        sx=float(input("请输入学生的数学成绩："))
        yy=float(input("请输入学生的英语成绩："))

        if 0 <=yw<100 and 0<=sx<100 and 0<=yy<100:
            stu=Student(name,yw,sx,yy)
            self.student_list.append(stu)
            print("添加成功")
        else:
            print("各科成绩必须在0-100之间")

    def del_student(self):
        name=input("请输入删除学生的姓名：")
        for s in self.student_list:
            if s.name==name:
                self.student_list.remove(name)
                print("删除成功")
            else:
                print("学生不存在")

    def update(self):
        name = input("请输入修改学生的姓名：")
        for s in self.student_list:
            if s.name == name:
                print(f"当前成绩{s}")
                yw = float(input("请输入学生修改后的语文成绩："))
                sx = float(input("请输入学生修改后的数学成绩："))
                yy = float(input("请输入学生修改后的英语成绩："))
            if 0 <= yw < 100 and 0 <= sx < 100 and 0 <= yy < 100:
                print(type(s))
                print("修改成功")
            else:
                print("学生不存在")


edu=EduMangement()
edu.add_student_score("奶龙",30,40,50)
edu.update()
# while True:
