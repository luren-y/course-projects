student={}
ywlist=[]
sxlist=[]
yylist=[]
flag=True
while flag:
    print("#" * 160)
    print("#" + " " * 50 + "[菜单]" + " " * 102 + "#")
    print(
        "#  1. 添加学生信息    2. 修改学生信息    3. 删除学生信息    4. 查询学生信息    5. 列出所有学生    6. 统计班级成绩    7. 退出系统  " + " " * 29 + "#")
    print("#" * 160)
    x = int(input("请选择操作： "))
    match x:
        case 1:
            sname=input("请输入学生姓名： ")
            if sname in student:
                print("学生已存在，请重新输入")
            else:
                yw=int(input("请输入语文成绩： "))
                sx=int(input("请输入数学成绩： "))
                yy=int(input("请输入英语成绩： "))
                student[sname]={"yw":yw,"sx":sx,"yy":yy}
        case 2:
            sname = input("请输入修改学生姓名： ")
            if sname in student:
                yw = int(input("请输入语文成绩： "))
                sx = int(input("请输入数学成绩： "))
                yy = int(input("请输入英语成绩： "))
                student[sname] = {"yw": yw, "sx": sx, "yy": yy}
                print("修改成功")
            else:
                print("学生不存在，请重新输入")
        case 3:
            sname = input("请输入删除学生姓名： ")
            if sname in student:
                del student[sname]
                print("删除成功")
            else:
                print("学生不存在，请重新输入")
        case 4:
            sname = input("请输入查询学生姓名： ")
            if sname in student:
                yw=student[sname]["yw"]
                sx=student[sname]["sx"]
                yy=student[sname]["yy"]
                print(f"学生姓名{sname},语文成绩{yw},数学成绩{sx},英语成绩{yy}")
            else:
                print("该学生不存在！")
        case 5:
            for i in student:
                yw=student[i]["yw"]
                sx=student[i]["sx"]
                yy=student[i]["yy"]
                print(f"学生姓名{i},语文成绩{yw},数学成绩{sx},英语成绩{yy}")
        case 6:

            if not student:
                print("没有学生，暂时无法统计")
            else:
                ywlist.clear()
                sxlist.clear()
                yylist.clear()
                for i in student:
                    ywlist.append(student[i]["yw"])
                    sxlist.append(student[i]["sx"])
                    yylist.append(student[i]["yy"])
                ywmax=max(ywlist)
                sxmax=max(sxlist)
                yymax=max(yylist)

                ywmin=(min(ywlist))
                sxmin=(min(sxlist))
                yymin=(min(yylist))
                for i in student:
                    if student[i]["yw"]==ywmax:
                        ywmaxname=i
                    if student[i]["sx"]==sxmax:
                        sxmaxname=i
                    if student[i]["yy"]==yymax:
                        yymaxname=i

                    if student[i]["yw"]==ywmin:
                        ywminname=i
                    if student[i]["sx"]==sxmin:
                        sxminname=i
                    if student[i]["yy"]==yymin:
                        yyminname=i

                print(f"语文的最高分是{max(ywlist)},是{ywmaxname}，最低分是{min(ywlist)},是{ywminname}")
                print(f"数学的最高分是{max(sxlist)},是{sxmaxname},最低分是{min(sxlist)},是{sxminname}")
                print(f"英语的最高分是{max(yylist)},是{yymaxname},最低分是{min(yylist)},是{yyminname}")
        case 7:flag=False
        case _:print("不在服务范围重新输入")