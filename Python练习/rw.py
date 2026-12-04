from pydoc import stripid

f=open("resources/test.txt","r",encoding="utf-8")

print(f.read())
list=f.readlines()
for i in list:
    print(i,stripid())
f.close()

with open("resources/test2.txt","w",encoding="utf-8") as f:
        f.write("hello world\n")
        f.write("123")

