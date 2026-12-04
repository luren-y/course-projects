# 婚庆服务平台

基于大模型智能体的婚庆服务平台，采用四端架构：Java 后端 + Vue3 前台 + Vue3 管理后台 + Python AI Agent。提供套餐/案例/轮播图管理、在线预约、收藏评价、知识库问答与 AI 智能推荐等功能。

## 模块与技术栈

| 目录 | 说明 | 技术 |
| --- | --- | --- |
| `wedding-server/` | 后端服务，端口 8080 | Spring Boot 2.7、MyBatis-Plus、Sa-Token、MySQL 8、Knife4j |
| `wedding-front/` | 前台（新人端），端口 5173 | Vue 3、Vite、Pinia、Vue Router |
| `wedding-admin/` | 管理后台，端口 5174 | Vue 3、Element Plus、Vite |
| `wedding-agent/` | AI Agent，端口 8000 | FastAPI、DeepSeek API |
| `docs/` | 项目企划书、使用手册、增量 SQL | Markdown / SQL |
| `scripts/` | 数据抓取与测试辅助脚本 | Python |
| `wedding_db.sql` | 数据库初始化脚本 | MySQL |

## 运行步骤

1. 用 MySQL 8 导入 `wedding_db.sql`，创建 `wedding_db` 库。
2. 后端：进入 `wedding-server`，设置数据库密码后运行 `mvn package`，再执行 `java -jar target/wedding-server-1.0.0.jar`，或直接在 IDEA 中运行 `WeddingApplication`。
3. AI Agent：
   ```bash
   cd wedding-agent
   python -m venv .venv
   pip install -r requirements.txt
   cp .env.example .env      # Windows: copy .env.example .env
   # 在 .env 中填入 DEEPSEEK_API_KEY
   python main.py
   ```
4. 前台：`cd wedding-front && npm install && npm run dev`
5. 后台：`cd wedding-admin && npm install && npm run dev`

访问地址：前台 `http://localhost:5173`，后台 `http://localhost:5174`，接口文档 `http://localhost:8080/doc.html`。

## 演示账号

- 管理后台：`admin / 123456`
- 前台用户：`testuser01 / 123456`、`fronttest / newpass888`（含已完成订单，可体验评价功能）

## 配置与安全

- 数据库密码通过环境变量 `DB_PASSWORD` 注入，默认值为 `CHANGE_ME`，请在 `.env` 或系统环境中设置。
- AI 密钥通过 `wedding-agent/.env` 中的 `DEEPSEEK_API_KEY` 或系统环境变量提供；`.env` 不入库，仅提交 `.env.example`。
- `wedding-agent/.env` 与后端 `application.yml` 中的 `agent.token` 需保持一致。
- 若此前提交或分享过真实密钥，请及时到平台撤销并重新生成。

## 已清理内容

已剔除 `node_modules`、`.venv`、`target`、`dist` 等可再生产物，以及预览截图、爬取缓存、工作区记录，和含姓名学号的课程报告文档。仓库仅保留源码、配置模板、SQL、文档与演示所需图片资源。
