"""计算机基础知识库 — 追加种子数据（不影响已有数据）"""
import sys
import os
sys.path.insert(0, os.path.dirname(__file__))

from app.database import SessionLocal, init_db
from app import crud, schemas
from app.rag_service import index_document


def seed_computer_knowledge():
    """添加计算机基础知识库及文档"""
    db = SessionLocal()

    # 检查是否已有该知识库
    existing = crud.get_knowledge_bases(db)
    for kb in existing:
        if kb.name == '计算机基础':
            print(f'[INFO] 计算机基础知识库已存在，跳过')
            db.close()
            return

    print('[START] 正在创建计算机基础知识库...')

    # 1. 创建标签
    tags_data = [
        {'name': '计算机网络', 'color': '#0ea5e9'},
        {'name': '操作系统', 'color': '#8b5cf6'},
        {'name': '数据结构', 'color': '#f59e0b'},
        {'name': '算法', 'color': '#ef4444'},
        {'name': 'Git', 'color': '#e94e31'},
        {'name': 'Linux', 'color': '#f59e0b'},
        {'name': '设计模式', 'color': '#6366f1'},
        {'name': '安全', 'color': '#10b981'},
    ]
    tag_map = {}
    for t in tags_data:
        # 检查标签是否已存在
        existing_tag = db.query(type(crud.create_tag(db, schemas.TagCreate(**t))).__class__).filter(
            type(crud.create_tag(db, schemas.TagCreate(**t))).name == t['name']
        ).first() if False else None

        try:
            tag = crud.create_tag(db, schemas.TagCreate(**t))
            tag_map[t['name']] = tag
        except Exception:
            # 标签可能已存在
            from app import models
            tag = db.query(models.Tag).filter(models.Tag.name == t['name']).first()
            if tag:
                tag_map[t['name']] = tag
    print(f'[OK] 已准备 {len(tag_map)} 个标签')

    # 2. 创建计算机基础知识库
    kb = crud.create_knowledge_base(db, schemas.KnowledgeBaseCreate(
        name='计算机基础',
        description='计算机科学基础知识大全：编程语言、网络、操作系统、数据结构与算法等',
        icon='star'
    ))
    print(f'[OK] 已创建知识库: {kb.name}')

    # 3. 创建文档
    docs = []

    docs.append({
        'kb': kb, 'title': 'Python 编程语言核心知识',
        'content': '''# Python 编程语言核心知识

## 概述
Python 是一种解释型、面向对象、动态数据类型的高级编程语言，由 Guido van Rossum 于 1989 年发明。

## 基础特性
- **动态类型**：变量无需声明类型
- **自动内存管理**：垃圾回收机制
- **丰富的标准库**："内置电池"哲学
- **跨平台**：Windows / macOS / Linux

## 常用数据结构
| 类型 | 特点 | 示例 |
|------|------|------|
| list | 有序可变 | `[1, 2, 3]` |
| tuple | 有序不可变 | `(1, 2, 3)` |
| dict | 键值对 | `{"a": 1}` |
| set | 无序不重复 | `{1, 2, 3}` |

## 函数式编程
```python
# Lambda 表达式
square = lambda x: x ** 2

# map/filter/reduce
list(map(str, [1, 2, 3]))
list(filter(lambda x: x > 0, [-1, 0, 1]))
```

## 装饰器
```python
def timer(func):
    def wrapper(*args, **kwargs):
        import time
        start = time.time()
        result = func(*args, **kwargs)
        print(f"耗时: {time.time()-start:.2f}s")
        return result
    return wrapper

@timer
def slow_func():
    time.sleep(1)
```

## 异步编程
```python
import asyncio

async def fetch_data():
    await asyncio.sleep(1)
    return "done"

asyncio.run(fetch_data())
```''',
        'status': 'published', 'tag_ids': [tag_map.get('Python', tag_map.get(list(tag_map.keys())[0])).id]
    })

    docs.append({
        'kb': kb, 'title': '计算机网络基础',
        'content': '''# 计算机网络基础

## OSI 七层模型
| 层 | 名称 | 协议/单位 | 设备 |
|----|------|----------|------|
| 7 | 应用层 | HTTP/FTP/DNS | 网关 |
| 6 | 表示层 | SSL/TLS | — |
| 5 | 会话层 | RPC | — |
| 4 | 传输层 | TCP/UDP（段） | 四层交换机 |
| 3 | 网络层 | IP（包） | 路由器 |
| 2 | 数据链路层 | Ethernet（帧） | 交换机 |
| 1 | 物理层 | 比特流 | 网线/中继器 |

## TCP/IP 四层模型
1. **应用层**：HTTP、HTTPS、FTP、DNS、SMTP
2. **传输层**：TCP（可靠）、UDP（快速）
3. **网络层**：IP、ICMP、ARP
4. **网络接口层**：Ethernet

## TCP 三次握手
```
Client                    Server
  |---- SYN=1, seq=x ---->|
  |<-- SYN=1, ACK=1, seq=y, ack=x+1 ----|
  |---- ACK=1, seq=x+1 -->|
```

## HTTP/HTTPS
- **HTTP**：无状态、明文传输，端口 80
- **HTTPS**：HTTP + SSL/TLS 加密，端口 443
- **HTTP 方法**：GET（查）、POST（增）、PUT（改）、DELETE（删）
- **状态码**：200 OK、301 重定向、400 坏请求、401 未授权、403 禁止、404 未找到、500 服务器错误

## DNS 解析流程
1. 浏览器缓存 → 2. 操作系统缓存 → 3. hosts 文件 → 4. 本地 DNS 服务器 → 5. 根 DNS → 6. 顶级域 DNS → 7. 权威 DNS

## 常见网络命令
```bash
ping 8.8.8.8          # 测试连通性
traceroute google.com # 路由追踪
nslookup example.com  # DNS 查询
curl -I example.com   # HTTP 请求
netstat -an           # 端口状态
```''',
        'status': 'published', 'tag_ids': [tag_map['计算机网络'].id]
    })

    docs.append({
        'kb': kb, 'title': '操作系统核心概念',
        'content': '''# 操作系统核心概念

## 操作系统的功能
1. **进程管理**：创建、调度、同步、通信
2. **内存管理**：分配、回收、虚拟内存
3. **文件系统**：文件的组织和管理
4. **设备管理**：I/O 设备驱动
5. **用户接口**：Shell、GUI

## 进程 vs 线程
| 特性 | 进程 | 线程 |
|------|------|------|
| 地址空间 | 独立 | 共享 |
| 资源开销 | 大 | 小 |
| 通信方式 | IPC（管道/消息队列） | 直接共享内存 |
| 崩溃影响 | 不影响其他进程 | 可能影响同进程线程 |

## 进程调度算法
- **先来先服务 FCFS**：简单但平均等待时间长
- **短作业优先 SJF**：最小化平均等待时间
- **时间片轮转 RR**：公平，适合交互系统
- **优先级调度**：可能出现饥饿
- **多级反馈队列**：Linux 默认策略

## 死锁的四个必要条件
1. **互斥**：资源一次只能一个进程用
2. **持有并等待**：进程持有资源同时等待其他资源
3. **不可剥夺**：资源只能主动释放
4. **循环等待**：进程间形成资源等待环

## 虚拟内存
- 每个进程有独立的虚拟地址空间
- 通过页表映射到物理内存
- 缺页中断时从磁盘换入
- **页面置换算法**：FIFO、LRU（最近最少使用）、Clock

## Linux 常见命令
```bash
ls -la          # 列出文件
ps aux          # 查看进程
top             # 系统监控
chmod 755 file  # 修改权限
grep "text" file# 文本搜索
awk '{print $1}'# 文本处理
sed 's/a/b/g'   # 替换
```''',
        'status': 'published', 'tag_ids': [tag_map['操作系统'].id]
    })

    docs.append({
        'kb': kb, 'title': '数据结构与算法',
        'content': '''# 数据结构与算法

## 常见数据结构

### 数组 (Array)
- 连续内存空间，随机访问 O(1)
- 插入/删除 O(n)
- 适用于频繁读取的场景

### 链表 (Linked List)
- 非连续内存，通过指针连接
- 插入/删除 O(1)
- 查找 O(n)
- 类型：单向、双向、循环链表

### 栈 (Stack)
- 后进先出 LIFO
- 操作：push、pop、peek
- 应用：函数调用、括号匹配、撤销操作

### 队列 (Queue)
- 先进先出 FIFO
- 操作：enqueue、dequeue
- 变体：双端队列、优先队列（堆实现）

### 树 (Tree)
```
二叉树遍历：
- 前序：根 → 左 → 右
- 中序：左 → 根 → 右
- 后序：左 → 右 → 根
- 层序：逐层遍历
```
- **二叉搜索树 BST**：左 < 根 < 右
- **平衡树 AVL/红黑树**：自动平衡
- **B 树/B+ 树**：数据库索引

### 哈希表 (Hash Table)
- 键值对存储，平均 O(1) 访问
- 哈希冲突解决：链地址法、开放地址法
- 负载因子决定扩容时机

## 常见算法

### 排序算法对比
| 算法 | 平均时间 | 最差时间 | 空间 | 稳定 |
|------|---------|---------|------|------|
| 快速排序 | O(nlogn) | O(n²) | O(logn) | 否 |
| 归并排序 | O(nlogn) | O(nlogn) | O(n) | 是 |
| 堆排序 | O(nlogn) | O(nlogn) | O(1) | 否 |
| 插入排序 | O(n²) | O(n²) | O(1) | 是 |

### 搜索算法
```python
# 二分查找（有序数组）
def binary_search(arr, target):
    left, right = 0, len(arr) - 1
    while left <= right:
        mid = (left + right) // 2
        if arr[mid] == target: return mid
        elif arr[mid] < target: left = mid + 1
        else: right = mid - 1
    return -1
```

### 动态规划
- 核心思想：将问题分解为子问题，缓存结果避免重复计算
- 经典问题：斐波那契、背包问题、最长公共子序列

## 时间复杂度
- O(1)：常数时间，哈希表查找
- O(logn)：对数时间，二分查找
- O(n)：线性时间，遍历
- O(nlogn)：快速排序
- O(n²)：冒泡排序
- O(2^n)：斐波那契递归''',
        'status': 'published', 'tag_ids': [tag_map['数据结构'].id, tag_map['算法'].id]
    })

    docs.append({
        'kb': kb, 'title': 'Git 版本控制完全指南',
        'content': '''# Git 版本控制完全指南

## 什么是 Git
Git 是一个分布式版本控制系统，由 Linus Torvalds 于 2005 年创建，用于 Linux 内核开发。

## 核心概念
- **仓库 (Repository)**：存储代码和版本历史
- **提交 (Commit)**：代码的快照
- **分支 (Branch)**：独立的开发线
- **暂存区 (Staging Area)**：提交前的准备区域
- **远程 (Remote)**：远程仓库（如 GitHub）

## 基本工作流
```bash
# 初始化
git init

# 配置
git config --global user.name "Your Name"
git config --global user.email "email@example.com"

# 基本操作
git add file.txt          # 暂存
git commit -m "message"   # 提交
git status                # 查看状态
git log                   # 查看历史
git diff                  # 查看变更
```

## 分支操作
```bash
git branch feature-x      # 创建分支
git checkout feature-x    # 切换分支
git switch feature-x      # 切换分支（新语法）
git merge feature-x       # 合并到当前分支
git branch -d feature-x   # 删除分支
```

## 远程协作
```bash
git clone url             # 克隆仓库
git push origin main      # 推送到远程
git pull origin main      # 拉取并合并
git fetch origin          # 拉取但不合并
git remote -v             # 查看远程
```

## 合并 vs 变基
- **merge**：保留完整历史，创建合并提交
- **rebase**：线性化历史，更整洁
```
# 变基示例
git checkout feature
git rebase main           # 将 feature 基于 main 的最新提交
```

## 撤销操作
```bash
git restore file          # 撤销工作区修改
git reset HEAD file       # 取消暂存
git reset --soft HEAD~1   # 撤销提交，保留修改
git reset --hard HEAD~1   # 彻底撤销
git revert HEAD           # 创建反向提交
```

## Git 工作流
- **Git Flow**：main → develop → feature/release/hotfix
- **GitHub Flow**：main → feature branch → PR → merge
- **Trunk Based**：所有人在 main 上开发，短生命周期分支

## .gitignore 示例
```
node_modules/
.env
*.pyc
__pycache__/
dist/
build/
.DS_Store
*.log
```''',
        'status': 'published', 'tag_ids': [tag_map['Git'].id]
    })

    docs.append({
        'kb': kb, 'title': 'Linux 系统管理基础',
        'content': '''# Linux 系统管理基础

## Linux 文件系统结构
```
/       → 根目录
/bin    → 用户二进制命令
/sbin   → 系统管理命令
/etc    → 配置文件
/home   → 用户主目录
/var    → 可变数据（日志）
/tmp    → 临时文件
/usr    → 用户程序和数据
/proc   → 进程信息（虚拟文件系统）
```

## 文件权限
```
-rwxr-xr-x
|└┬┘└┬┘└┬┘
| │  │  └── 其他用户权限
| │  └───── 同组用户权限
| └──────── 文件所有者权限
└────────── 文件类型（-文件 d目录）
```
- **chmod**：修改权限（`chmod 755 file`）
- **chown**：修改所有者（`chown user:group file`）

## 常用命令速查

### 文件操作
```bash
cat file          # 查看内容
less file         # 分页查看
head -n 10 file   # 前10行
tail -f file      # 实时跟踪
vim file          # 编辑
```

### 进程管理
```bash
ps aux            # 所有进程
top / htop        # 实时监控
kill -9 PID       # 强制终止
nohup cmd &       # 后台运行
systemctl start   # systemd 服务管理
```

### 网络
```bash
ss -tlnp          # 监听端口
ip addr           # IP 地址
iptables -L       # 防火墙规则
```

### 磁盘
```bash
df -h             # 磁盘使用
du -sh dir        # 目录大小
mount /dev/sda1   # 挂载
```

## Vim 基础
```
模式切换：
i     → 插入模式
ESC   → 普通模式
:w    → 保存
:q    → 退出
:wq   → 保存退出
/word → 搜索
dd    → 删除行
yy    → 复制行
p     → 粘贴
```''',
        'status': 'published', 'tag_ids': [tag_map['Linux'].id, tag_map['操作系统'].id]
    })

    docs.append({
        'kb': kb, 'title': '常见设计模式详解',
        'content': '''# 常见设计模式详解

## 创建型模式

### 单例模式 (Singleton)
确保一个类只有一个实例。
```python
class Singleton:
    _instance = None
    def __new__(cls):
        if cls._instance is None:
            cls._instance = super().__new__(cls)
        return cls._instance
```

### 工厂模式 (Factory)
将对象创建逻辑封装在工厂类中。
```python
class AnimalFactory:
    def create_animal(self, type):
        if type == "dog": return Dog()
        elif type == "cat": return Cat()
```

### 建造者模式 (Builder)
分步骤构建复杂对象。
- 适用于对象有多个可选配置项的场景
- 例如：构建一个 HTTP 请求（URL、headers、body）

## 结构型模式

### 适配器模式 (Adapter)
让不兼容的接口一起工作。
```python
class OldInterface:
    def old_method(self): pass

class Adapter:
    def __init__(self, old):
        self.old = old
    def new_method(self):
        return self.old.old_method()
```

### 装饰器模式 (Decorator)
动态给对象添加新功能。
- Python 的 `@decorator` 语法就是装饰器模式
- 示例：日志、计时、权限校验

### 代理模式 (Proxy)
为对象提供替身以控制访问。
- **虚拟代理**：延迟加载大对象
- **保护代理**：控制访问权限
- **远程代理**：代表远程对象

## 行为型模式

### 观察者模式 (Observer)
一对多依赖，状态变化时通知所有观察者。
```python
class Subject:
    def __init__(self):
        self.observers = []
    def notify(self, data):
        for obs in self.observers:
            obs.update(data)
```

### 策略模式 (Strategy)
定义一系列算法，使它们可以互相替换。
```python
class SortStrategy:
    def sort(self, data): pass

class QuickSort(SortStrategy):
    def sort(self, data): # 快排实现

class MergeSort(SortStrategy):
    def sort(self, data): # 归并实现
```

## 设计原则 SOLID
1. **单一职责**：一个类只做一件事
2. **开放封闭**：对扩展开放，对修改封闭
3. **里氏替换**：子类必须能替换父类
4. **接口隔离**：接口要小，不强迫实现不需要的方法
5. **依赖反转**：依赖抽象，不依赖具体实现''',
        'status': 'published', 'tag_ids': [tag_map['设计模式'].id]
    })

    docs.append({
        'kb': kb, 'title': 'Web 安全基础',
        'content': '''# Web 安全基础

## OWASP Top 10（2021）

### 1. 注入攻击 (Injection)
- **SQL 注入**：恶意构造 SQL 语句
- **防御**：参数化查询、ORM、输入验证
```python
# 错误做法
cursor.execute(f"SELECT * FROM users WHERE name = '{name}'")
# 正确做法
cursor.execute("SELECT * FROM users WHERE name = %s", (name,))
```

### 2. XSS（跨站脚本攻击）
- **存储型**：恶意脚本存储在服务器
- **反射型**：URL 参数包含恶意脚本
- **DOM 型**：前端 JavaScript 修改 DOM
- **防御**：输出编码、CSP（内容安全策略）、HttpOnly Cookie

### 3. CSRF（跨站请求伪造）
- 用户在已登录状态下访问恶意网站
- 攻击者利用用户的登录态发送请求
- **防御**：CSRF Token、SameSite Cookie

### 4. 认证失效
- 弱密码、未做登录限制
- Session 固定攻击
- JWT 未验证
- **防御**：多因素认证、安全的密码策略

## HTTPS/TLS

### TLS 握手过程
1. Client Hello（支持的加密套件）
2. Server Hello（选择加密套件 + 证书）
3. 客户端验证证书
4. 密钥交换（DH/ECDH）
5. 开始加密通信

## 密码存储最佳实践
```python
import bcrypt
# 哈希密码
hashed = bcrypt.hashpw(password.encode(), bcrypt.gensalt())
# 验证密码
bcrypt.checkpw(password.encode(), hashed)
```

## 安全 HTTP Headers
```
Content-Security-Policy: default-src 'self'
X-Content-Type-Options: nosniff
X-Frame-Options: DENY
X-XSS-Protection: 1; mode=block
Strict-Transport-Security: max-age=31536000
```

## API 安全
- 使用 HTTPS
- API Key / JWT 认证
- 速率限制（Rate Limiting）
- 输入验证
- 最小权限原则''',
        'status': 'published', 'tag_ids': [tag_map['安全'].id]
    })

    # 批量创建文档
    created_ids = []
    for d in docs:
        doc = crud.create_document(db, schemas.DocumentCreate(
            knowledge_base_id=d['kb'].id,
            title=d['title'],
            content=d['content'],
            status=d['status'],
            tag_ids=d['tag_ids']
        ))
        created_ids.append(doc.id)
    print(f'[OK] 创建了 {len(docs)} 篇计算机基础文档')

    # 索引到 RAG
    print('[INDEX] 正在索引文档到知识库...')
    indexed = 0
    for i, d in enumerate(docs):
        try:
            success = index_document(created_ids[i], d['title'], d['content'], db)
            if success: indexed += 1
        except Exception as e:
            print(f'  [WARN] 索引失败: {d["title"]} - {e}')

    db.close()
    print(f'''
[SUCCESS] 计算机基础知识库创建完成！
统计:
   - 新增知识库: 1 个（计算机基础）
   - 新增文档: {len(docs)} 篇
   - RAG 已索引: {indexed} 篇
   - 涵盖: Python / 计算机网络 / 操作系统 / 数据结构与算法 / Git / Linux / 设计模式 / Web安全
''')


if __name__ == '__main__':
    init_db()
    seed_computer_knowledge()
