# 婚庆服务平台 AI Agent 子服务

Python + FastAPI + DeepSeek 大模型,为 Java 后端提供**套餐推荐**与**备婚问答**两个 AI 能力。

## 设计原则

- **不连接数据库**:只接收 SpringBoot 传入的数据,不访问 MySQL
- **只做推理应用**:调用公有大模型 API(DeepSeek),不训练模型
- **共享密钥鉴权**:所有业务接口校验 `X-Agent-Token`
- **仅内网监听**:默认 `127.0.0.1:8000`,不暴露公网
- **三层兜底**:大模型失败 → 重试1次 → 本地规则兜底,保证 Java 端永不收到 5xx

## 快速启动

```bash
# 1. 创建虚拟环境
python -m venv .venv

# 2. 安装依赖
.venv\Scripts\pip install -r requirements.txt

# 3. 配置(可选)
# 复制 .env.example 为 .env,填入真实 DeepSeek API Key
# 未填写 Key 时,Agent 自动走本地规则兜底,链路依然可用

# 4. 启动
.venv\Scripts\python main.py
# 或:.venv\Scripts\python -m uvicorn main:app --host 127.0.0.1 --port 8000
```

## 接口列表

| 方法 | 路径 | 说明 | 鉴权 |
|------|------|------|------|
| GET | `/health` | 健康检查,返回 llm_enabled 状态 | 否 |
| POST | `/api/agent/recommend` | 套餐推荐(Top3 + 匹配分) | `X-Agent-Token` |
| POST | `/api/agent/knowledge_chat` | 备婚问答(基于知识库润色) | `X-Agent-Token` |
| GET | `/docs` | Swagger 交互文档 | 否 |

### 接口1:套餐推荐

请求(Java 发送 camelCase):

```json
{
  "budget": 30000,
  "style": "中式",
  "guestCount": 200,
  "candidates": [
    {"id": 1, "name": "龙凤呈祥·中式婚礼套餐", "price": 28888, "minGuests": 100, "maxGuests": 300, "styleTag": "中式"}
  ]
}
```

响应(snake_case,对齐 Java `@JsonProperty`):

```json
{
  "recommend_ids": [1],
  "reason": "预算匹配度高、宾客人数适配、风格契合",
  "match_score": [95]
}
```

### 接口2:备婚问答

请求:

```json
{
  "question": "婚礼当天流程怎么安排?",
  "fragments": [
    {"question": "婚礼当天流程", "answer": "婚礼当天流程一般分为迎亲、仪式、宴席三个阶段..."}
  ]
}
```

响应:

```json
{ "answer": "根据知识库,婚礼当天流程一般分为三个阶段:①迎亲..." }
```

## 与 Java 后端对接

Java 端 `application.yml`:

```yaml
agent:
  base-url: http://127.0.0.1:8000
  token: your-shared-secret-key   # 必须与本服务 .env 的 AGENT_TOKEN 一致
  timeout: 3000                   # Java 调用 Agent 的超时(毫秒)
```

**联动行为**:

| Agent 状态 | Java 端表现 |
|------------|-------------|
| 未启动 | 连接拒绝 → Java 降级规则算法(前端 `fallback=true`) |
| 已启动 + 未配 API Key | Agent 本地规则兜底 → Java 正常接收(`fallback=false`) |
| 已启动 + 已配 API Key | 真实大模型推理 → Java 正常接收(`fallback=false`) |

## 大模型行为说明

- 模型:`deepseek-chat`,`response_format={"type":"json_object"}` 强制 JSON 输出
- 温度:推荐 0.3(稳定)/ 问答 0.5
- `max_retries=0`:关闭 SDK 内部重试,由业务层控制,避免拖过 Java 3 秒超时
- 输出校验:剥离 markdown 包裹 → 提取 JSON → **过滤幻觉套餐ID** → 分数限制 0-100 并对齐数量

## 输入注入防护

- 用户问题长度截断(≤500 字)
- 移除 "忽略以上"、"ignore previous"、"system:" 等指令覆盖关键词
- 问答请求强约束:仅基于知识片段回答,不足时回复"知识库中暂无相关信息"

## 目录结构

```
wedding-agent/
├── main.py         # FastAPI 入口 + 两个接口 + 鉴权 + 本地兜底
├── config.py       # 配置读取 + llm_enabled 判断
├── models.py       # Pydantic 模型(camelCase 请求 / snake_case 响应)
├── llm.py          # DeepSeek 调用封装
├── prompts.py      # 请求模板 + 注入清洗
├── validator.py    # JSON 提取 + 幻觉ID过滤 + 分数校验
├── requirements.txt
├── .env / .env.example
└── README.md
```
