from demo import student


class Student:
    def __init__(self,name,yw,sx,yy):
        self.name=name
        self.yw=yw
        self.sx=sx
        self.yy=yy

    def __str__(self):
        print(f"姓名：{self.name}|语文：{self.yw}|数学：{self.sx}|英语：{self.yy}")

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
        print(self.student_list)

    def update(self):
        name = input("请输入修改学生的姓名：")
        for s in self.student_list:
            if s.name==name:
                print(f"当前成绩{s}")
                yw = float(input("请输入学生的语文成绩："))
                sx = float(input("请输入学生的数学成绩："))
                yy = float(input("请输入学生的英语成绩："))
                if 0<yw<100 and 0<sx<100 and 0<yy<100:
                    s.update_score(yw,sx,yy)
                    print("成绩修改成功")
                    return
                else:
                    print("各科成绩必须在0-100之间")
                    return
        print("未找到该学生")




edu=EduMangement()
edu.add_student_score()
print()
edu.update()
# while True: