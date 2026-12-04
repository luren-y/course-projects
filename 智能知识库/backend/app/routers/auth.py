"""用户认证路由"""
import os
import jwt
import bcrypt
import aiofiles
from datetime import datetime, timedelta
from fastapi import APIRouter, Depends, HTTPException, Header, UploadFile, File
from sqlalchemy.orm import Session
from app.database import get_db
from app.config import settings
from app import models, schemas

router = APIRouter(prefix='/api/auth', tags=['用户认证'])


def hash_password(password: str) -> str:
    """使用 bcrypt 哈希密码"""
    salt = bcrypt.gensalt()
    return bcrypt.hashpw(password.encode('utf-8'), salt).decode('utf-8')


def verify_password(password: str, password_hash: str) -> bool:
    """验证密码"""
    return bcrypt.checkpw(password.encode('utf-8'), password_hash.encode('utf-8'))


def create_token(user: models.User) -> str:
    """生成 JWT token"""
    payload = {
        'user_id': user.id,
        'username': user.username,
        'exp': datetime.utcnow() + timedelta(hours=settings.JWT_EXPIRE_HOURS)
    }
    return jwt.encode(payload, settings.JWT_SECRET_KEY, algorithm=settings.JWT_ALGORITHM)


def get_current_user(
    authorization: str = Header(None),
    db: Session = Depends(get_db)
) -> models.User:
    """从请求头解析当前用户"""
    if not authorization:
        raise HTTPException(status_code=401, detail='未登录')

    token = authorization.replace('Bearer ', '')
    try:
        payload = jwt.decode(
            token, settings.JWT_SECRET_KEY,
            algorithms=[settings.JWT_ALGORITHM]
        )
        user = db.query(models.User).filter(models.User.id == payload['user_id']).first()
        if not user:
            raise HTTPException(status_code=401, detail='用户不存在')
        return user
    except jwt.ExpiredSignatureError:
        raise HTTPException(status_code=401, detail='登录已过期，请重新登录')
    except jwt.InvalidTokenError:
        raise HTTPException(status_code=401, detail='无效的登录凭证')


@router.post('/register', response_model=schemas.TokenResponse)
def register(data: schemas.UserRegister, db: Session = Depends(get_db)):
    """注册新用户"""
    # 检查用户名是否已存在
    existing = db.query(models.User).filter(models.User.username == data.username).first()
    if existing:
        raise HTTPException(status_code=400, detail='用户名已被注册')

    # 创建用户
    user = models.User(
        username=data.username,
        password_hash=hash_password(data.password),
        nickname=data.nickname or data.username,
        email=data.email
    )
    db.add(user)
    db.commit()
    db.refresh(user)

    token = create_token(user)
    return schemas.TokenResponse(
        token=token,
        user=schemas.UserResponse.model_validate(user)
    )


@router.post('/login', response_model=schemas.TokenResponse)
def login(data: schemas.UserLogin, db: Session = Depends(get_db)):
    """用户登录"""
    user = db.query(models.User).filter(models.User.username == data.username).first()
    if not user:
        raise HTTPException(status_code=400, detail='用户名或密码错误')

    if not verify_password(data.password, user.password_hash):
        raise HTTPException(status_code=400, detail='用户名或密码错误')

    token = create_token(user)
    return schemas.TokenResponse(
        token=token,
        user=schemas.UserResponse.model_validate(user)
    )


@router.get('/me', response_model=schemas.UserResponse)
def get_me(current_user: models.User = Depends(get_current_user)):
    """获取当前用户信息"""
    return current_user


@router.put('/profile', response_model=schemas.UserResponse)
def update_profile(
    data: schemas.UserUpdate,
    current_user: models.User = Depends(get_current_user),
    db: Session = Depends(get_db)
):
    """更新个人信息"""
    if data.nickname is not None:
        current_user.nickname = data.nickname
    if data.email is not None:
        current_user.email = data.email
    db.commit()
    db.refresh(current_user)
    return current_user


@router.put('/password')
def change_password(
    data: schemas.PasswordChange,
    current_user: models.User = Depends(get_current_user),
    db: Session = Depends(get_db)
):
    """修改密码"""
    if not verify_password(data.old_password, current_user.password_hash):
        raise HTTPException(status_code=400, detail='当前密码不正确')
    current_user.password_hash = hash_password(data.new_password)
    db.commit()
    return {'message': '密码修改成功'}


@router.post('/avatar', response_model=schemas.UserResponse)
async def upload_avatar(
    file: UploadFile = File(...),
    current_user: models.User = Depends(get_current_user),
    db: Session = Depends(get_db)
):
    """上传用户头像"""
    import aiofiles

    # 校验文件类型
    ext = os.path.splitext(file.filename)[1].lower()
    if ext not in ('.jpg', '.jpeg', '.png', '.gif', '.webp'):
        raise HTTPException(status_code=400, detail='仅支持 jpg/png/gif/webp 格式')

    # 保存文件
    avatar_dir = os.path.join(settings.UPLOAD_DIR, 'avatars')
    os.makedirs(avatar_dir, exist_ok=True)
    safe_name = f'user_{current_user.id}_{datetime.now().strftime("%Y%m%d_%H%M%S")}{ext}'
    file_path = os.path.join(avatar_dir, safe_name)

    content = await file.read()
    async with aiofiles.open(file_path, 'wb') as f:
        await f.write(content)

    # 更新用户头像
    current_user.avatar = f'/uploads/avatars/{safe_name}'
    db.commit()
    db.refresh(current_user)
    return current_user
