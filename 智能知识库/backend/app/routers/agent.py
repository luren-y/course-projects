import os
from datetime import datetime
from fastapi import APIRouter, Depends, HTTPException, UploadFile, File
from fastapi.responses import FileResponse
from sqlalchemy.orm import Session
from app import crud, schemas, models
from app.database import get_db
from app.config import settings
from app.agent_engine import ZhiYuanAgent
from app.routers.auth import get_current_user

router = APIRouter(prefix='/api/agent', tags=['AI 助手'])

# 全局 Agent 实例
agent_engine = None


def get_agent():
    global agent_engine
    if agent_engine is None:
        agent_engine = ZhiYuanAgent()
    return agent_engine


# ==================== 对话接口 ====================

@router.get('/conversations', response_model=list[schemas.ConversationResponse])
def list_conversations(
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user)
):
    """获取当前用户的对话列表"""
    return crud.get_conversations(db, current_user.id)


@router.post('/conversations', response_model=schemas.ConversationResponse, status_code=201)
def create_conversation(
    data: schemas.ConversationCreate,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user)
):
    """创建新对话"""
    return crud.create_conversation(db, data, current_user.id)


@router.put('/conversations/{conv_id}', response_model=schemas.ConversationResponse)
def update_conversation(
    conv_id: int,
    data: schemas.ConversationUpdate,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user)
):
    """更新对话信息（如标题）"""
    conv = crud.get_conversation(db, conv_id)
    if not conv or conv.user_id != current_user.id:
        raise HTTPException(status_code=404, detail='对话不存在')
    return crud.update_conversation(db, conv_id, data)


@router.delete('/conversations/{conv_id}')
def delete_conversation(
    conv_id: int,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user)
):
    """删除对话"""
    conv = crud.get_conversation(db, conv_id)
    if not conv or conv.user_id != current_user.id:
        raise HTTPException(status_code=404, detail='对话不存在')
    crud.delete_conversation(db, conv_id)
    return {'message': '删除成功'}


@router.delete('/conversations/{conv_id}/messages')
def clear_conversation_messages(
    conv_id: int,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user)
):
    """清空对话的所有消息"""
    conv = crud.get_conversation(db, conv_id)
    if not conv or conv.user_id != current_user.id:
        raise HTTPException(status_code=404, detail='对话不存在')
    # 删除所有消息
    db.query(models.Message).filter(models.Message.conversation_id == conv_id).delete()
    # 也清空生成的文件记录
    db.query(models.GeneratedFile).filter(models.GeneratedFile.conversation_id == conv_id).delete()
    db.commit()
    return {'message': '已清空所有聊天记录'}


@router.get('/conversations/{conv_id}/messages', response_model=list[schemas.MessageResponse])
def list_messages(
    conv_id: int,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user)
):
    """获取对话的所有消息"""
    conv = crud.get_conversation(db, conv_id)
    if not conv or conv.user_id != current_user.id:
        raise HTTPException(status_code=404, detail='对话不存在')
    return crud.get_messages(db, conv_id)


@router.get('/conversations/{conv_id}/files', response_model=list[schemas.GeneratedFileResponse])
def list_generated_files(
    conv_id: int,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user)
):
    """获取对话中生成的文件列表"""
    conv = crud.get_conversation(db, conv_id)
    if not conv or conv.user_id != current_user.id:
        raise HTTPException(status_code=404, detail='对话不存在')
    return crud.get_generated_files(db, conv_id)


@router.post('/chat', response_model=schemas.AgentChatResponse)
def agent_chat(
    request: schemas.AgentChatRequest,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user)
):
    """与 AI 助手对话（Agent 自动调用工具）"""
    # 检查对话是否存在且属于当前用户
    conversation = crud.get_conversation(db, request.conversation_id)
    if not conversation or conversation.user_id != current_user.id:
        raise HTTPException(status_code=404, detail='对话不存在')

    # 保存用户消息
    crud.create_message(db, schemas.MessageCreate(
        conversation_id=request.conversation_id,
        role='user',
        content=request.message
    ))

    # 获取历史消息
    history = crud.get_messages(db, request.conversation_id)

    try:
        # 调用 Agent 处理
        agent = get_agent()
        result = agent.run(request.message, history, db)

        reply = result.get('reply', '')
        generated_files = result.get('generated_files', [])

        # 保存文件记录
        for file_info in generated_files:
            crud.create_generated_file(
                db,
                conversation_id=request.conversation_id,
                file_name=file_info.get('file_name', ''),
                file_path=file_info.get('file_path', ''),
                file_type=file_info.get('file_type', ''),
                file_size=file_info.get('file_size', 0)
            )

        # 保存助手回复
        crud.create_message(db, schemas.MessageCreate(
            conversation_id=request.conversation_id,
            role='assistant',
            content=reply
        ))

        return schemas.AgentChatResponse(
            reply=reply,
            generated_files=generated_files
        )
    except Exception as e:
        raise HTTPException(status_code=500, detail=f'AI 处理出错: {str(e)}')


# ==================== 文件下载 ====================

@router.get('/files/{file_id}/download')
def download_file(
    file_id: int,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(get_current_user)
):
    """下载生成的 PPT 或 Word 文件"""
    gf = db.query(models.GeneratedFile).filter(models.GeneratedFile.id == file_id).first()
    if not gf:
        raise HTTPException(status_code=404, detail='文件不存在')

    # 验证文件属于当前用户的对话
    if gf.conversation_id is not None:
        conv = crud.get_conversation(db, gf.conversation_id)
        if not conv or conv.user_id != current_user.id:
            raise HTTPException(status_code=404, detail='文件不存在')

    # 确保路径是绝对路径
    file_path = gf.file_path
    if not os.path.isabs(file_path):
        file_path = os.path.join(os.getcwd(), file_path)

    if not os.path.exists(file_path):
        raise HTTPException(status_code=404, detail='文件已丢失')

    # 根据文件类型设置正确的 MIME type
    mime_map = {
        'pptx': 'application/vnd.openxmlformats-officedocument.presentationml.presentation',
        'docx': 'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
        'xlsx': 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
    }
    media_type = mime_map.get(gf.file_type, 'application/octet-stream')

    return FileResponse(
        path=file_path,
        filename=gf.file_name,
        media_type=media_type
    )


# ==================== 图片上传（供 OCR 识别） ====================

SUPPORTED_IMAGE_EXT = {'.png', '.jpg', '.jpeg', '.bmp', '.tiff', '.tif', '.webp'}

@router.post('/upload-image')
async def upload_chat_image(
    file: UploadFile = File(...),
    current_user: models.User = Depends(get_current_user)
):
    """上传图片供 AI 识别文字使用"""
    ext = os.path.splitext(file.filename)[1].lower()
    if ext not in SUPPORTED_IMAGE_EXT:
        raise HTTPException(status_code=400, detail=f'不支持的图片格式: {ext}，支持 png/jpg/bmp/tiff/webp')

    # 保存文件
    os.makedirs(settings.UPLOAD_DIR, exist_ok=True)
    safe_name = f'chat_img_{datetime.now().strftime("%Y%m%d_%H%M%S")}_{file.filename}'
    file_path = os.path.join(settings.UPLOAD_DIR, safe_name)

    content = await file.read()
    with open(file_path, 'wb') as f:
        f.write(content)

    return {'path': file_path, 'file_name': safe_name, 'size': len(content)}
