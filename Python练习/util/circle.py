
class Student:
    def __init__(self,name,yw,sx,yy):
        self.name=name
        self.yw=yw
        self.sx=sx
        self.yy=yy

    def __str__(self):
        return f"姓名：{self.name}|语文：{self.yw}|数学：{self.sx}|英语：{self.yy}"

    def update_score(self,yw=None,sx=None,yy=None):
        if yw is not None:
            self.yw=yw

        if sx is not None:
            self.sx=sx

        if yw is not None:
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

        try:
            yw=float(input("请输入学生的语文成绩："))
            sx=float(input("请输入学生的数学成绩："))
            yy=float(input("请输入学生的英语成绩："))
        except ValueError as e:
            print(f"出错{e}")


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
                self.student_list.remove(s)
                print("删除成功")
                return
        print("学生不存在")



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
                    print(f"修改后的成绩{s}")
                    return
                else:
                    print("各科成绩必须在0-100之间")
                    return
        print("未找到该学生")

    def query_student(self):
        for s in self.student_list:
            name=input("请输入查询学生的姓名：")
            if s.name==name:
                print(s)
            return

        print("学生不存在")

    def list_student(self):
        for s in self.student_list:
            print(s)

    def run(self):
        print(f"欢迎使用{self.system_name} v{self.version}")
try:
    edu=EduMangement()
    edu.run()
    while True:
        print()
        print("1.添加 2.修改 3.删除 4.查询 5.查询所有 6.退出")
        x=int(input("请输入你要执行的操作："))
        match x:
            case 1:edu.add_student_score()
            case 2:edu.update()
            case 3:edu.del_student()
            case 4:edu.query_student()
            case 5:edu.list_student()
            case 6:break
            case _:print("输入错误，请输入1-6")
except Exception as e:
        print(f"出错了，是{e}错误")




