from abc import ABC, abstractmethod
import json


# 书籍类
class Book:
    def __init__(self, book_id, title, author, total_num):
        self.book_id = book_id
        self.title = title
        self.author = author
        self.total_num = total_num
        # 可用数量
        self.__available_num = total_num

    def borrow_book(self):
        if self.__available_num > 0:
            self.__available_num -= 1
            return True
        else:
            return False

    def return_book(self):
        self.__available_num += 1
        return True

    def get_available_num(self):
        return self.__available_num


# 会员类
class Member(ABC):
    def __init__(self, card_id, name, passwd):
        self.card_id = card_id
        self.name = name
        self.__passwd = passwd
        # 借阅的书籍列表
        self.__borrow_books = []

    def borrow_book(self, book):
        if len(self.__borrow_books) >= self.get_max_borrow_num():
            print("当前会员借阅数量已达到最大值")
            return False

        if book.borrow_book():
            self.__borrow_books.append(book)
            print(f"{self.name}成功借阅《{book.title}》")
            return True
        else:
            print(f"{self.name}借阅《{book.title}》失败")
            return False

    # 判断当前会员借阅数量是否到达最大值
    @abstractmethod
    def get_max_borrow_num(self):
        pass

    # 还书
    def return_book(self, book):
        if book in self.__borrow_books:
            self.__borrow_books.remove(book)
            book.return_book()
            print(f"{self.name}成功还《{book.title}》")
        else:
            print(f"归还失败，您没有借阅这本书")

    def get_borrow_books(self):
        return self.__borrow_books


# 普通会员
class NormalMember(Member):
    def get_max_borrow_num(self) -> int:
        return 3


class VipMember(Member):
    def __init__(self, card_id, name, passwd, vip_level):
        super().__init__(card_id, name, passwd)
        self.vip_level = int(vip_level)

    def get_max_borrow_num(self):
        return 6 + self.vip_level


# 图书系统
class LibrarySystem:
    def __init__(self):
        self.books = {}
        self.members = {}
        self.current_member: Member | None = None
        # 加载数据
        self.load_data()
        self.load_members()

    def load_data(self):
        with open("resources/books.json", "r", encoding="utf-8") as f:
            books = json.load(f)
            for book_data in books:
                self.books[book_data["编号"]] = Book(
                    book_data["编号"],
                    book_data["标题"],
                    book_data["作者"],
                    book_data["数量"]
                )
            print("图书数据加载完成")

    def load_members(self):
        with open("resources/members.json", "r", encoding="utf-8") as f:
            members = json.load(f)
            # 判断会员类型
            for member_data in members:
                if member_data["卡号"].startswith("N"):
                    self.members[member_data["卡号"]] = NormalMember(
                        member_data["卡号"],
                        member_data["姓名"],
                        member_data["密码"]
                    )
                elif member_data["卡号"].startswith("V"):
                    self.members[member_data["卡号"]] = VipMember(
                        member_data["卡号"],
                        member_data["姓名"],
                        member_data["密码"],
                        member_data["会员等级"]
                    )
            print("会员数据加载完成")

    # 登录判断
    def login(self):
        while True:
            print("【登录】")
            member_id = input("请输入会员卡号： ")
            password = input("请输入密码： ")
            if member_id not in self.members:
                print("会员卡号不存在")
                continue
            member = self.members[member_id]
            if member._Member__passwd == password:
                self.current_member = member
                print(f"登录成功，欢迎您{member.name}")
                return True
            else:
                print("登录失败,密码错误")
                continue
    # 借书
    def borrow_book(self):
        for book in self.books.values():
            print(f"编号：{book.book_id}, 标题：{book.title}, 作者：{book.author}, 数量：{book.total_num}, 可用数量：{book.get_available_num()}")
    #    获取用户输入的图书编号
        book_id = input("请输入图书编号： ")
        if book_id not in self.books:
            print("图书编号不存在")
            return
        self.current_member.borrow_book(self.books[book_id])
    # 还书

    def return_book(self):
        borrow_book = self.current_member.get_borrow_books()
        for book in borrow_book:
            print("【已经借阅的图书列表】")
            print(f"编号：{book.book_id}, 标题：{book.title} ")

        book_id = input("请输入还书的图书编号： ")
        if book_id not in self.books:
            print("图书编号不存在")
            return
        self.current_member.return_book(self.books[book_id])

    # 查看借阅
    def show_book(self):
        borrow_books = self.current_member.get_borrow_books()
        if len(borrow_books) == 0:
            print("您当前没有借阅任何图书")
            return
        for book in borrow_books:
            print(f"编号：{book.book_id}, 标题：{book.title}, 作者：{book.author}, 数量：{book.total_num}, 可用数量：{book.get_available_num()}")







    def run(self):
        if self.login():
            while True:
                print("【主菜单】")
                print("1.借书")
                print("2.还书")
                print("3.查询借阅")
                print("4.退出")

                choice = input("请输入你的选择： ")

                match choice:
                    case "1":
                        self.borrow_book()
                    case "2":
                        self.return_book()
                    case "3":
                        self.show_book()
                    case "4":
                        print("退出系统")
                        break
                    case _:
                        print("无效的选择，请重新输入")





if __name__ == '__main__':
    ls = LibrarySystem()
    ls.run()