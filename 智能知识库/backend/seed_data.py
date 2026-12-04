"""种子数据脚本 — 初始化示例数据"""
import sys
import os
sys.path.insert(0, os.path.dirname(__file__))

from app.database import SessionLocal, init_db
from app import crud, schemas
from app.rag_service import index_document


def create_seed_data():
    """创建示例数据"""
    db = SessionLocal()

    # 检查是否已有数据
    existing = crud.get_knowledge_bases(db)
    if existing:
        print(f'[WARN] 数据库中已有 {len(existing)} 个知识库，跳过种子数据')
        db.close()
        return

    print('[START] 开始创建种子数据...')

    # 1. 创建标签
    tags_data = [
        {'name': 'Python', 'color': '#3572A5'},
        {'name': 'AI', 'color': '#FF6B35'},
        {'name': '前端', 'color': '#61DAFB'},
        {'name': '数据库', 'color': '#336791'},
        {'name': '教程', 'color': '#2E8B57'},
    ]
    tags = {}
    for t in tags_data:
        tag = crud.create_tag(db, schemas.TagCreate(**t))
        tags[t['name']] = tag
    print(f'[OK] 创建了 {len(tags)} 个标签')

    # 2. 创建知识库
    kbs_data = [
        {'name': '技术文档', 'description': '存储各类技术相关的文档和教程', 'icon': 'document'},
        {'name': '项目管理', 'description': '项目相关的文档、计划和报告', 'icon': 'folder'},
        {'name': '学习资料', 'description': '学习笔记和参考资料汇总', 'icon': 'reading'},
    ]
    kbs = []
    for kb_data in kbs_data:
        kb = crud.create_knowledge_base(db, schemas.KnowledgeBaseCreate(**kb_data))
        kbs.append(kb)
    print(f'[OK] 创建了 {len(kbs)} 个知识库')

    # 3. 创建文档（直接创建并保存返回的 doc 对象以便获取正确 ID）
    doc_specs = [
        (kbs[0], 'Python 入门教程',
         '# Python 入门教程\n\n## 什么是 Python\nPython 是一种高级编程语言，以其简洁易读的语法著称。\n\n## 基础语法\n### 变量和数据类型\n- 字符串（str）：用于存储文本\n- 整数（int）：用于存储整数\n- 浮点数（float）：用于存储小数\n- 布尔值（bool）：True 或 False\n\n### 控制流程\n- if/elif/else 条件判断\n- for 循环遍历\n- while 条件循环\n\n### 函数定义\ndef hello(name):\n    return f"你好, {name}!"\n\n## 特点\n- 简单易学：语法简洁，适合初学者\n- 生态丰富：大量的第三方库\n- 应用广泛：Web开发、数据分析、AI等领域',
         'published', [tags['Python'].id, tags['教程'].id]),

        (kbs[0], 'FastAPI 快速上手',
         '# FastAPI 快速上手\n\n## 什么是 FastAPI\nFastAPI 是一个现代、快速的 Python Web 框架。\n\n## 核心特性\n1. 自动生成 OpenAPI 文档\n2. 基于 Pydantic 的数据验证\n3. 异步支持\n4. 类型提示驱动\n\n## 基础示例\nfrom fastapi import FastAPI\n\napp = FastAPI()\n\n@app.get("/")\ndef read_root():\n    return {"message": "Hello World"}\n\n## 路由定义\n- @app.get()：处理 GET 请求\n- @app.post()：处理 POST 请求\n- @app.put()：处理 PUT 请求\n- @app.delete()：处理 DELETE 请求',
         'published', [tags['Python'].id]),

        (kbs[0], 'MySQL 基础操作',
         '# MySQL 基础操作\n\n## 数据库操作\nCREATE DATABASE database_name;\nUSE database_name;\n\n## 表操作\nCREATE TABLE users (\n    id INT PRIMARY KEY AUTO_INCREMENT,\n    name VARCHAR(100),\n    age INT\n);\n\n## 增删改查\n-- 插入\nINSERT INTO users (name, age) VALUES (\'张三\', 25);\n-- 查询\nSELECT * FROM users WHERE age > 20;\n-- 更新\nUPDATE users SET age = 26 WHERE name = \'张三\';\n-- 删除\nDELETE FROM users WHERE id = 1;\n\n## 连表查询\nSELECT u.name, o.order_name\nFROM users u\nJOIN orders o ON u.id = o.user_id;',
         'published', [tags['数据库'].id]),

        (kbs[1], '项目周报模板',
         '# 项目周报\n\n## 本周工作\n1. 完成了用户模块的开发\n2. 修复了 5 个 Bug\n3. 进行了代码审查\n\n## 遇到的问题\n- 数据库查询性能需要优化\n- 部分接口响应时间过长\n\n## 下周计划\n- 完成订单模块\n- 编写单元测试\n- 性能优化\n\n## 需要的支持\n- 需要增加一台测试服务器',
         'published', []),

        (kbs[1], '项目里程碑计划',
         '# 项目里程碑计划\n\n## 第一阶段：需求分析（第1-2周）\n- 完成需求收集\n- 输出需求文档\n- 需求评审\n\n## 第二阶段：开发阶段（第3-8周）\n- 第3-4周：基础框架搭建\n- 第5-6周：核心功能开发\n- 第7-8周：功能完善\n\n## 第三阶段：测试阶段（第9-10周）\n- 单元测试\n- 集成测试\n- 用户验收测试\n\n## 第四阶段：上线（第11周）\n- 部署上线\n- 监控运维\n- 迭代规划',
         'published', []),

        (kbs[2], 'Prompt Engineering 指南',
         '# Prompt Engineering 指南\n\n## 基本原则\n1. 清晰明确：指令要具体\n2. 提供上下文：让 AI 了解背景\n3. 分步骤：复杂任务分解\n4. 示例引导：给出输入输出示例\n\n## 常用技巧\n### 角色设定\n"你是一个专业的 Python 开发者"\n\n### 格式控制\n"请以 JSON 格式输出"\n\n### 思维链\n"请一步一步思考"\n\n## 进阶策略\n- Few-shot：给出几个示例\n- Chain-of-Thought：引导推理过程\n- Self-Consistency：多次采样取多数\n- ReAct：推理+行动循环',
         'published', [tags['AI'].id, tags['教程'].id]),

        (kbs[2], 'Vue3 核心概念',
         '# Vue3 核心概念\n\n## Composition API\nVue3 引入了 Composition API，让逻辑复用更加方便。\n\n## 响应式系统\n- ref：定义基本类型的响应式数据\n- reactive：定义对象的响应式数据\n- computed：计算属性\n- watch：监听数据变化\n\n## 生命周期\n- onMounted：组件挂载后\n- onUpdated：组件更新后\n- onUnmounted：组件卸载前\n\n## 模板语法\n{{ 变量 }}\nv-for="item in items"\nv-if / v-else\n@click="handleClick"\n:class="{ active: isActive }"\n\n## 组件通信\n- props：父传子\n- emit：子传父\n- provide/inject：跨层级',
         'published', [tags['前端'].id, tags['教程'].id]),
    ]

    created_docs = []
    for kb, title, content, status, tag_ids in doc_specs:
        doc = crud.create_document(db, schemas.DocumentCreate(
            knowledge_base_id=kb.id,
            title=title,
            content=content,
            status=status,
            tag_ids=tag_ids
        ))
        created_docs.append(doc)
    print(f'[OK] 创建了 {len(created_docs)} 篇示例文档')

    # 4. 创建示例对话
    conv = crud.create_conversation(db, schemas.ConversationCreate(title='欢迎使用知源'))
    print('[OK] 创建了示例对话')

    # 5. 索引文档到 RAG 向量库
    print('[INDEX] 正在索引文档到知识库...')
    indexed_count = 0
    for doc in created_docs:
        if doc.content:
            try:
                index_document(doc.id, doc.title, doc.content, db)
                indexed_count += 1
                print(f'   [OK] 已索引: {doc.title}')
            except Exception as e:
                print(f'   [ERR] 索引失败: {doc.title} - {e}')

    db.close()

    print(f'''
[SUCCESS] 种子数据创建完成！
数据统计:
   - 标签: {len(tags)} 个
   - 知识库: {len(kbs)} 个
   - 文档: {len(created_docs)} 篇
   - 对话: 1 个
   - RAG 已索引: {indexed_count} 篇
''')


if __name__ == '__main__':
    init_db()
    create_seed_data()
