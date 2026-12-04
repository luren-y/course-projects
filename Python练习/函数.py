# # 函数基础
# # 定义函数
# # def out_line():
# #     print("--------------------------")
# #
# # out_line()
# # print("我是奶龙")
# # out_line()
# from itertools import count
#
# # 函数的参数与返回值
# # def circle_area(r):
# #     area=3.14*r**2
# #     return area
# #
# # print(circle_area(3))
# #
# #
# # def rect_area(l,w):
# #     area=l*w
# #     return area
# # print(rect_area(3,4))
# #
# # def circle_area_len(r):
# #     """
# #     该函数用于计算圆的周长和面积
# #     :param r: 圆的半径
# #     :return: 返回圆的周长与面积
# #     """
# #     area=round(3.14*r*r,1)
# #     c=round(3.14*2*r,1)
# #     return area,c
# # #
# # al,bl=circle_area_len(5)
# # print(al,bl)
#
# # def Triangle_area(b,h):
# #     area=round(b*h/2,2)
# #     return area
# #
# # print(Triangle_area(4,5))
# #
# # def countaeiou(s):
# #     count=0
# #     for i in s:
# #         match i :
# #             case "a":count+=1;
# #             case "e":count+=1;
# #             case "i":count+=1;
# #             case "o":count+=1;
# #             case "u":count+=1;
# #             case "A":count+=1;
# #             case "E":count+=1;
# #             case "I":count+=1;
# #             case "0":count+=1;
# #             case "U":count+=1;
# #     return count
# #
# # print(countaeiou("aeiou111a"))
#
# # def scorelist(list):
# #     ma=max(list)
# #     mi=min(list)
# #     avg=round(sum(list)/len(list),1)
# #     return ma,mi,avg
# #
# # score=[20,30,40,50,60]
# # print(scorelist(score))
#
# # def score(sc):
# #     if sc>=90:
# #         return "A"
# #     elif sc>=75:
# #         return "b"
# #     elif sc >=60:
# #         return "C"
# #     else:
# #         return "D"
# #
# # print(score(66))
#
# # def Palindrome(s):
# #     if s==s[-1::-1]:
# #         return True
# #     else:
# #         return False
# #
# # print(Palindrome("abac"))
#
# # def retime(time):
# #     h=time//3600
# #     m=(time-h*3600)//60
# #     s=time-h*3600-m*60
# #     return h,m,s
# # print(retime(3661))
#
# # def Triangle_area(a,b,c):
# #     if a+b>c and a+c>b and b+c>a and a-c<b and a-b<c and b-c<a:
# #         if a==b==c:
# #             print("三角形是等边三角形")
# #         elif a==b or b==c or a==c:
# #             print("三角形是等腰三角形")
# #         else:
# #             print("三角形是普通三级型")
# #     else:
# #         print("不能构成三角形")
# #
# # Triangle_area(1,2,4)
#
# # num=100
# # def circcle_area(r):
# #     pi=3.14
# #     area=pi*r*r
# #     return area
# #
# #
# # print(circcle_area(num))
# # print(123)
#
# # def hanshu(*args,**kwargs):
# #     max_s=max(args)
# #     min_s=min(args)
# #     avg_s=sum(args)/len(args)
# #
# #     if kwargs.get("round") is not None:
# #         avg=round(avg_s,kwargs.get("round"))
# #
# #     if kwargs.get("print"):
# #         print("123")
# #
# #     return max_s,min_s,avg
#
# # a=lambda : print("123")
# #
# # add=lambda x,y:x+y-8
# #
# # print(add(3,5))
#
# # data_list=["as","2","333"]
# # data_list.sort(key=lambda item:len(item),reverse=True)
# # print(data_list)
#
# # def jieceng(x):
# #     if x==1:
# #         return 1
# #     else:
# #        return x*jieceng(x-1)
# #
# # print(jieceng(20))
#
# def shopping_cost(*args,yhj,jifen,kdf):
#     list=[goods[1]*goods[2] for goods in args]
#     total=sum(list)
#
#     if total>=5000 and yhj<total:
#         total-=yhj
#
#     if total >= 5000 and jifen/100 < total:
#         total -= jifen/100
#
#     total+=kdf
#     return total
#
# print(shopping_cost(("a",660,100),("b",30,40),yhj=100,jifen=2000,kdf=20))