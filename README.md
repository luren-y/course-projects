# 课程设计作品集（Course Projects）

> 本仓库用于存放我平时完成的课程设计项目，持续更新中。

## 关于

这里是我的课程设计作品分享仓库。每个项目都是学习过程中的完整实践，涵盖需求分析、系统设计、编码实现到部署运行的全过程。项目以 Web 应用为主，后续会逐步补充嵌入式、边缘 AI 等方向的课程设计。

所有项目均保留源码、数据库脚本与必要文档，力求「克隆即可复现」。

## 项目一览

| 项目 | 技术栈 | 简介 | 状态 |
| --- | --- | --- | --- |
| [大棚管理系统](#大棚管理系统greenhouse-management-system) | SSM + MySQL + Thymeleaf | 大棚/农场综合管理平台，集成 DeepSeek AI 问答助手 | 已完成 |
| [婚庆服务平台](#婚庆服务平台wedding-service-platform) | Spring Boot + Vue3 + FastAPI | 四端架构婚庆平台，集成 AI Agent 智能推荐与知识库问答 | 已完成 |
| [智能知识库](#智能知识库zhiyuan) | FastAPI + Vue3 + RAG | 基于检索增强生成的智能问答系统，支持多轮对话与知识管理 | 已完成 |
| [Python 练习脚本](#python-练习脚本) | Python | 日常 Python 学习与练手代码合集 | 持续更新 |

> 每个项目独立成目录，内含各自的 README / 依赖清单 / 数据库脚本，可进入目录查看详细运行说明。

## 项目详情

### 大棚管理系统（Greenhouse Management System）

基于 SSM（Spring + SpringMVC + MyBatis）的大棚/农场综合管理平台，曾作为 E 流杯软件作品类参赛项目。系统覆盖农田、土壤、库存、财务、员工、土地利用等日常管理场景，并集成 DeepSeek 大模型提供中文农业问答与系统功能导航。

#### 技术栈

| 层次 | 技术 |
| --- | --- |
| 后端 | Spring 5.3、SpringMVC、MyBatis 3.5、Spring JDBC、PageHelper |
| 前端 | Thymeleaf、HTML/CSS/JavaScript |
| 数据库 | MySQL 8（驱动 mysql-connector-java 8.0.16） |
| 构建 | Maven（war 打包） |
| 运行环境 | JDK 17 + Tomcat 9 |
| AI 能力 | DeepSeek Chat API |

#### 功能模块

- 用户登录、注册（BCrypt 密码加密）
- 农田信息管理、土地利用管理
- 土壤检测记录与改良建议
- 农资库存、入库单、出库单、仓库与物料分类管理
- 财务收支记录、预算与报表配置
- 员工信息管理
- AI 智能助手：农业问答 + 系统功能导航，支持多轮上下文会话

#### 本地运行

1. 安装 JDK 17、Maven 和 Tomcat 9（Tomcat 10+ 与 Spring 5 的 javax 包不兼容）。
2. 新建 MySQL 数据库 `ssm`，然后依次执行 `sql/` 目录下的建表语句。
3. 配置数据库连接，二选一：
   - 修改 `src/main/resources/jdbc.properties` 中的 `jdbc.username`、`jdbc.password`；
   - 或设置环境变量 `DB_PASSWORD`（推荐，避免把密码写进仓库）。
4. 配置 AI 助手密钥（可选，不配置则 AI 问答不可用）：
   ```bash
   export DEEPSEEK_API_KEY=你的密钥      # Windows PowerShell: $env:DEEPSEEK_API_KEY="你的密钥"
   ```
5. 构建并部署：
   ```bash
   mvn clean package
   ```
   将 `target/ssm-1.0-SNAPSHOT.war` 放入 Tomcat 的 `webapps` 目录，启动后访问 `http://localhost:8080/ssm`。

#### 目录结构

```
.
├── pom.xml                     # Maven 配置
├── src/main/java/              # Java 源码（controller / service / mapper / pojo / util）
├── src/main/resources/         # Spring 配置、MyBatis 映射、属性文件
├── src/main/webapp/            # Thymeleaf 页面与 web.xml
├── sql/                        # MySQL 建表语句（14 张表）
└── docs/                       # 技术文档 PDF
```

### 婚庆服务平台（Wedding Service Platform）

基于大模型智能体的四端架构婚庆服务平台，涵盖套餐/案例/轮播图管理、在线预约、收藏评价、知识库问答与 AI 智能推荐等功能，曾作为课程设计完整实践。

| 目录 | 说明 | 技术 |
| --- | --- | --- |
| `wedding-server/` | 后端服务（8080） | Spring Boot 2.7、MyBatis-Plus、Sa-Token、MySQL 8、Knife4j |
| `wedding-front/` | 前台新人端（5173） | Vue 3、Vite、Pinia、Vue Router |
| `wedding-admin/` | 管理后台（5174） | Vue 3、Element Plus、Vite |
| `wedding-agent/` | AI Agent（8000） | FastAPI、DeepSeek API |
| `docs/` / `scripts/` | 企划书、使用手册、SQL 与辅助脚本 | Markdown / SQL / Python |

运行方式：导入 `wedding_db.sql` → 启动后端与 AI Agent（密钥走 `.env`）→ 分别启动前台和后台，详见目录内 README。

### 智能知识库（ZhiYuan）

基于 RAG（检索增强生成）的智能问答系统，后端 FastAPI + 前端 Vue3，支持多轮对话、知识库管理、思维导图展示与视频资源管理。

```
智能知识库/
├── backend/app/          # FastAPI 应用（routers / crud / rag_service / agent_engine）
├── backend/requirements.txt
├── backend/.env.example  # 密钥配置模板（真实 .env 不入库）
└── frontend/src/         # Vue3 前端（views / components / stores / api）
```

> 已排除 `node_modules`、`.venv`、矢量库缓存与数据库文件，仅保留源码与配置模板。

### Python 练习脚本

日常 Python 学习与练手代码合集，涵盖文件读写、CSV/JSON 处理、字典操作、FastAPI 入门、简单游戏等主题（`BookManger.py`、`ai_friend.py`、`fastAPI.py`、`函数.py` 等）。

## 安全说明

- 仓库中不包含任何真实 API Key、数据库密码。
- 各项目密钥均通过环境变量或 `.env` 文件注入（仅提交 `.env.example` 模板），数据库密码可通过 `DB_PASSWORD` 注入。
- 已剔除 `node_modules`、`.venv`、`target/`、`dist/`、数据库文件、演示视频与含个人信息的文档等非必要内容。
- 如果你在此前的版本中提交过真实密钥，请先到对应平台**撤销并重新生成**，仅从仓库删除文件并不能让旧密钥失效。

