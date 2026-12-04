class Car:
    def __init__(self,brand,model,color,owner):
        self.brand=brand
        self.model=model
        self.color=color
        self.__owner=owner
    def start(self):
        print(f"{self.brand}{self.model} 正在启动")
    def run(self):
        print(f"{self.brand}{self.model} 正在运行")
    def stop(self):
        print(f"{self.brand}{self.model} 停止运行")
    def charge(self):
        print(f"{self.brand}{self.model} 正在补充燃料")

# 多继承
class HuaWeiAiDirver:
    def __init__(self,version='1.0'):
        self.version=version
    def run(self):
        print(f"华为智慧驾驶系统{self.version} 正在运行")

class HuaweiCar(Car,HuaWeiAiDirver):
   def __init__(self,brand,model,color,owner,version='1.0'):
       Car.__init__(self,brand,model,color,owner)
       HuaWeiAiDirver.__init__(self,version)

   def run(self):
        Car.run(self)
        HuaWeiAiDirver.run(self)



class FuleCar(Car):
    def charge(self):
        super().charge()
        print(f"{self.brand}{self.model} 正在充电")

F1=FuleCar("奔驰","GLC","白色","张三")
print(F1.brand)
F1.start()
F1.charge()

c1=HuaweiCar("奔驰","GLC","白色","张三","1.0")
c1.run()