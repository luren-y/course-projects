import os
import sys
import io

# 修复 Windows 终端中文乱码
if sys.stdout.encoding and sys.stdout.encoding.upper() not in ('UTF-8', 'UTF8'):
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')
if sys.stderr.encoding and sys.stderr.encoding.upper() not in ('UTF-8', 'UTF8'):
    sys.stderr = io.TextIOWrapper(sys.stderr.buffer, encoding='utf-8')

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from fastapi.staticfiles import StaticFiles
from app.config import settings
from app.database import init_db
from app.routers import knowledge, agent, auth, system, video
from fastapi.staticfiles import StaticFiles

# 创建应用
app = FastAPI(
    title=settings.APP_NAME,
    version=settings.APP_VERSION,
    description='内置 AI Agent 的智能知识管理平台'
)

# CORS 配置（允许前端跨域访问）
app.add_middleware(
    CORSMiddleware,
    allow_origins=['*'],  # 开发阶段允许所有来源
    allow_credentials=True,
    allow_methods=['*'],
    allow_headers=['*'],
)

# 注册路由
app.include_router(knowledge.router)
app.include_router(agent.router)
app.include_router(auth.router)
app.include_router(system.router)
app.include_router(video.router)

# 静态文件服务（头像等）
app.mount('/uploads', StaticFiles(directory=settings.UPLOAD_DIR), name='uploads')


@app.on_event('startup')
def startup():
    """应用启动时的初始化"""
    # 确保目录存在
    os.makedirs(settings.UPLOAD_DIR, exist_ok=True)
    os.makedirs(settings.GENERATED_DIR, exist_ok=True)
    os.makedirs(settings.VECTOR_STORE_DIR, exist_ok=True)
    # 初始化数据库
    init_db()
    print(f'[OK] {settings.APP_NAME} v{settings.APP_VERSION} 启动成功')


@app.get('/')
def root():
    """根路径健康检查"""
    return {
        'app': settings.APP_NAME,
        'version': settings.APP_VERSION,
        'status': 'running'
    }
