"""视频管理路由：上传、播放、管理"""
import os
from datetime import datetime
from fastapi import APIRouter, Depends, HTTPException, UploadFile, File, Form, Query, Header
from fastapi.responses import FileResponse
from sqlalchemy.orm import Session
from typing import Optional
from app import models, schemas, crud
from app.database import get_db
from app.config import settings
from app.routers.auth import get_current_user

router = APIRouter(prefix='/api/video', tags=['视频管理'])

SUPPORTED_VIDEO_EXT = {'.mp4', '.webm', '.avi', '.mov', '.mkv', '.flv'}
SUPPORTED_VIDEO_MIME = {
    '.mp4': 'video/mp4',
    '.webm': 'video/webm',
    '.avi': 'video/x-msvideo',
    '.mov': 'video/quicktime',
    '.mkv': 'video/x-matroska',
    '.flv': 'video/x-flv',
}


@router.get('/list', response_model=list[schemas.VideoResponse])
def list_videos(
    knowledge_base_id: int,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user)
):
    """获取知识库下的视频列表"""
    kb = crud.get_knowledge_base(db, knowledge_base_id)
    if not kb or kb.user_id != current_user.id:
        raise HTTPException(status_code=404, detail='知识库不存在')
    return crud.get_videos(db, knowledge_base_id)


@router.post('/upload', response_model=schemas.VideoResponse, status_code=201)
async def upload_video(
    knowledge_base_id: int = Form(...),
    title: str = Form(...),
    description: Optional[str] = Form(None),
    file: UploadFile = File(...),
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user)
):
    """上传视频文件"""
    # 检查知识库归属
    kb = db.query(models.KnowledgeBase).filter(models.KnowledgeBase.id == knowledge_base_id).first()
    if not kb or kb.user_id != current_user.id:
        raise HTTPException(status_code=404, detail='知识库不存在')

    # 校验扩展名
    ext = os.path.splitext(file.filename)[1].lower()
    if ext not in SUPPORTED_VIDEO_EXT:
        raise HTTPException(
            status_code=400,
            detail=f'不支持的视频格式: {ext}，支持: {", ".join(SUPPORTED_VIDEO_EXT)}'
        )

    # 保存文件
    os.makedirs(settings.UPLOAD_DIR, exist_ok=True)
    safe_name = f'video_{datetime.now().strftime("%Y%m%d_%H%M%S")}_{file.filename}'
    file_path = os.path.join(settings.UPLOAD_DIR, safe_name)

    content = await file.read()
    with open(file_path, 'wb') as f:
        f.write(content)

    file_size = len(content)

    # 尝试获取视频时长（如果没有 ffmpeg 则跳过）
    duration = None
    try:
        import subprocess
        result = subprocess.run(
            ['ffprobe', '-v', 'error', '-show_entries', 'format=duration',
             '-of', 'default=noprint_wrappers=1:nokey=1', file_path],
            capture_output=True, text=True, timeout=10
        )
        if result.returncode == 0 and result.stdout.strip():
            duration = int(float(result.stdout.strip()))
    except Exception:
        pass  # 没有 ffprobe 也没关系

    # 创建记录
    video = crud.create_video(
        db,
        schemas.VideoCreate(
            knowledge_base_id=knowledge_base_id,
            title=title,
            description=description
        ),
        file_path=file_path,
        file_size=file_size,
        duration=duration
    )

    return video


@router.put('/{video_id}', response_model=schemas.VideoResponse)
def update_video(
    video_id: int,
    data: schemas.VideoUpdate,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user)
):
    """更新视频信息"""
    video = crud.get_video(db, video_id)
    if not video:
        raise HTTPException(status_code=404, detail='视频不存在')
    kb = crud.get_knowledge_base(db, video.knowledge_base_id)
    if not kb or kb.user_id != current_user.id:
        raise HTTPException(status_code=404, detail='视频不存在')
    video = crud.update_video(db, video_id, data)
    return video


@router.delete('/{video_id}')
def delete_video(
    video_id: int,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user)
):
    """删除视频"""
    video = crud.get_video(db, video_id)
    if not video:
        raise HTTPException(status_code=404, detail='视频不存在')
    kb = crud.get_knowledge_base(db, video.knowledge_base_id)
    if not kb or kb.user_id != current_user.id:
        raise HTTPException(status_code=404, detail='视频不存在')
    # 删除文件
    if video.file_path and os.path.exists(video.file_path):
        os.remove(video.file_path)
    crud.delete_video(db, video_id)
    return {'message': '删除成功'}


@router.get('/stream/{video_id}')
def stream_video(
    video_id: int,
    token: str = Query(None, description='JWT Token（可选，用于浏览器<video>标签无法发送Authorization头的情况）'),
    authorization: str = Header(None),
    db: Session = Depends(get_db)
):
    """流式播放视频（支持拖拽进度条）

    浏览器 <video> 标签无法发送 Authorization 头，
    因此支持通过 token 查询参数或 Authorization 头两种方式认证。
    """
    # 认证：优先用 Authorization 头，其次用 token 查询参数
    auth_token = authorization.replace('Bearer ', '') if authorization else (token or '')
    if not auth_token:
        raise HTTPException(status_code=401, detail='未登录')

    from app.routers.auth import get_current_user
    try:
        import jwt
        payload = jwt.decode(
            auth_token, settings.JWT_SECRET_KEY,
            algorithms=[settings.JWT_ALGORITHM]
        )
        user = db.query(models.User).filter(models.User.id == payload['user_id']).first()
        if not user:
            raise HTTPException(status_code=401, detail='用户不存在')
    except Exception:
        raise HTTPException(status_code=401, detail='无效的登录凭证')

    video = db.query(models.Video).filter(models.Video.id == video_id).first()
    if not video:
        raise HTTPException(status_code=404, detail='视频不存在')

    kb = crud.get_knowledge_base(db, video.knowledge_base_id)
    if not kb or kb.user_id != user.id:
        raise HTTPException(status_code=404, detail='视频不存在')

    file_path = video.file_path
    if not os.path.isabs(file_path):
        file_path = os.path.join(os.getcwd(), file_path)

    if not os.path.exists(file_path):
        raise HTTPException(status_code=404, detail='视频文件已丢失')

    ext = os.path.splitext(file_path)[1].lower()
    media_type = SUPPORTED_VIDEO_MIME.get(ext, 'video/mp4')

    from fastapi.responses import StreamingResponse

    def file_iterator():
        with open(file_path, 'rb') as f:
            chunk_size = 64 * 1024
            while True:
                chunk = f.read(chunk_size)
                if not chunk:
                    break
                yield chunk

    return StreamingResponse(
        file_iterator(),
        media_type=media_type,
        headers={
            "Content-Disposition": "inline",
            "Accept-Ranges": "bytes",
            "Content-Length": str(os.path.getsize(file_path))
        }
    )
