from pydantic_settings import BaseSettings
import os


class Settings(BaseSettings):
    # 应用配置
    APP_NAME: str = "知源 - AI知识管理平台"
    APP_VERSION: str = "1.0.0"

    # 数据库配置（从 .env 读取，格式见 .env.example）
    DATABASE_URL: str = "sqlite:///./zhiyuan.db"

    # DeepSeek API 配置（从 .env 读取）
    DEEPSEEK_API_KEY: str = ""
    DEEPSEEK_API_BASE: str = "https://api.deepseek.com"
    DEEPSEEK_MODEL: str = "deepseek-chat"

    # JWT 密钥（从 .env 读取）
    JWT_SECRET_KEY: str = "change-this-to-a-random-secret-key"
    JWT_ALGORITHM: str = "HS256"
    JWT_EXPIRE_HOURS: int = 24

    # 数据存储根目录（统一管理所有文件）
    DATA_DIR: str = "D:/ZhiYuanData"

    # 文件存储路径（基于 DATA_DIR 自动生成）
    UPLOAD_DIR: str = "D:/ZhiYuanData/uploads"
    GENERATED_DIR: str = "D:/ZhiYuanData/generated"
    VECTOR_STORE_DIR: str = "D:/ZhiYuanData/vector_store"

    class Config:
        env_file = ".env"
        env_file_encoding = "utf-8"


settings = Settings()
