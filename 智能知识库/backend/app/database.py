from sqlalchemy import create_engine
from sqlalchemy.orm import sessionmaker, declarative_base
from app.config import settings

# 判断是否为 SQLite
IS_SQLITE = settings.DATABASE_URL.startswith("sqlite")

# 创建引擎
engine = create_engine(
    settings.DATABASE_URL,
    echo=False,
    connect_args={"check_same_thread": False} if IS_SQLITE else {}
)

# 会话工厂
SessionLocal = sessionmaker(autocommit=False, autoflush=False, bind=engine)

# 模型基类
Base = declarative_base()


def get_db():
    """FastAPI 依赖注入：获取数据库会话"""
    db = SessionLocal()
    try:
        yield db
    finally:
        db.close()


def init_db():
    """初始化数据库，创建所有表"""
    from app import models  # 确保模型已导入
    Base.metadata.create_all(bind=engine)
    print(f"[OK] 数据库初始化成功（{settings.DATABASE_URL}）")
