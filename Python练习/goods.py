from sys import flags

flags=True
class Goods:
    def __init__(self,name,price,num):
        self.name=name
        self.price=price
        self.num=num

    def __str__(self):
        return f"商品名称：{self.name},商品价格：{self.price},商品数量：{self.num}"

    def updata_goods(self,price,num=1):
        self.price=price
        self.num=num



class ShoppingCart:
    name="购物车系统"
    version="1.0"

    def __init__(self):
        self.shoplist=[]

    def add_goods(self):
        name=input("请输入添加的商品名称：")
        for goods in self.shoplist:
            if goods.name == name:
                print("商品已存在，请重新选择")
                return

        price=float(input("请输入商品价格："))
        num=float(input("请输入商品数量："))
        self.shoplist.append(Goods(name,price,num))
        print("商品添加成功")
        return

    def up_goods(self):
        name = input("请输入修改的商品名称：")
        for goods in self.shoplist:
            if goods.name == name:
                price = float(input("请输入商品价格："))
                num = int(input("请输入商品数量："))
                goods.updata_goods(price,num)
                print(f"修改后的商品为{goods}")
                return
        print("购物车中没有该商品，请先将商品加入购物车")
        return

    def del_goods(self):
        name = input("请输入删除的商品名称：")
        for goods in self.shoplist:
            if goods.name == name:
                self.shoplist.remove(goods)
                return
        print("购物车中没有该商品，请先将商品加入购物车")
        return

    def query_goods(self):
        name = input("请输入查询的商品名称：")
        for goods in self.shoplist:
            if goods.name == name:
                print(goods)
                return
        print("购物车中没有该商品，请先将商品加入购物车")
        return

    def queryall_goods(self):
        for goods in self.shoplist:
            print(goods)

    def close(self):
        global flags
        flags=False

    def list(self):
        print("1.添加 2.修改 3.删除 4.查询 5.查询所有 6.退出")
g=ShoppingCart()
print(f"欢迎使用{g.name}v{g.version}")
while flags:
    g.list()
    x=int(input("请输入你要执行的操作："))
    match x:
        case 1:g.add_goods()
        case 2:g.up_goods()
        case 3:g.del_goods()
        case 4:g.query_goods()
        case 5:g.queryall_goods()
        case 6:g.close()
# print(g.version)