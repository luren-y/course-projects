"""Agent 的工具集：PPT 生成、Word 生成、知识库 RAG 搜索"""
import os
from datetime import datetime
from typing import Optional
from app.config import settings


# ==================== PPT 生成工具 ====================

def generate_pptx(title: str, sections: list) -> dict:
    """根据标题和章节列表生成 PPT 文件

    Args:
        title: PPT 标题
        sections: 章节列表，每项为 {"heading": "章节名", "content": "内容"}

    Returns:
        {"file_name": "xxx.pptx", "file_path": "xxx", "success": True}
    """
    from pptx import Presentation
    from pptx.util import Inches, Pt
    from pptx.dml.color import RGBColor
    from pptx.enum.text import PP_ALIGN

    prs = Presentation()
    prs.slide_width = Inches(13.333)
    prs.slide_height = Inches(7.5)

    # 封面
    slide = prs.slides.add_slide(prs.slide_layouts[6])  # 空白布局
    bg = slide.background
    fill = bg.fill
    fill.solid()
    fill.fore_color.rgb = RGBColor(0x1A, 0x1A, 0x2E)

    txBox = slide.shapes.add_textbox(Inches(1), Inches(2.5), Inches(11), Inches(2))
    tf = txBox.text_frame
    tf.word_wrap = True
    p = tf.paragraphs[0]
    p.text = title
    p.font.size = Pt(44)
    p.font.color.rgb = RGBColor(0xFF, 0xFF, 0xFF)
    p.font.bold = True
    p.alignment = PP_ALIGN.CENTER

    p2 = tf.add_paragraph()
    p2.text = f'生成时间：{datetime.now().strftime("%Y-%m-%d")}'
    p2.font.size = Pt(18)
    p2.font.color.rgb = RGBColor(0xAA, 0xAA, 0xAA)
    p2.alignment = PP_ALIGN.CENTER

    # 内容页
    for section in sections:
        slide = prs.slides.add_slide(prs.slide_layouts[6])

        # 标题
        txBox = slide.shapes.add_textbox(Inches(0.8), Inches(0.5), Inches(11.5), Inches(1))
        tf = txBox.text_frame
        p = tf.paragraphs[0]
        p.text = section.get('heading', '')
        p.font.size = Pt(32)
        p.font.bold = True
        p.font.color.rgb = RGBColor(0x1A, 0x1A, 0x2E)

        # 内容
        txBox = slide.shapes.add_textbox(Inches(0.8), Inches(1.8), Inches(11.5), Inches(5))
        tf = txBox.text_frame
        tf.word_wrap = True
        content = section.get('content', '')
        for i, line in enumerate(content.split('\n')):
            if i == 0:
                p = tf.paragraphs[0]
            else:
                p = tf.add_paragraph()
            p.text = line
            p.font.size = Pt(20)
            p.font.color.rgb = RGBColor(0x33, 0x33, 0x33)
            p.space_after = Pt(8)

    # 保存文件
    timestamp = datetime.now().strftime('%Y%m%d_%H%M%S')
    safe_title = title.replace(' ', '_').replace('/', '_')[:30]
    file_name = f'{safe_title}_{timestamp}.pptx'
    file_path = os.path.join(settings.GENERATED_DIR, file_name)
    prs.save(file_path)
    file_size = os.path.getsize(file_path)

    return {
        'file_name': file_name,
        'file_path': file_path,
        'file_type': 'pptx',
        'file_size': file_size,
        'success': True
    }


# ==================== Word 生成工具 ====================

def generate_docx(title: str, content: str) -> dict:
    """生成 Word 文档

    Args:
        title: 文档标题
        content: 文档内容（支持 Markdown 格式的段落）

    Returns:
        {"file_name": "xxx.docx", "file_path": "xxx", "success": True}
    """
    from docx import Document
    from docx.shared import Pt, Inches, RGBColor
    from docx.enum.text import WD_ALIGN_PARAGRAPH

    doc = Document()

    # 设置默认字体
    style = doc.styles['Normal']
    font = style.font
    font.name = 'Microsoft YaHei'
    font.size = Pt(11)

    # 标题
    title_para = doc.add_heading(title, level=0)
    title_para.alignment = WD_ALIGN_PARAGRAPH.CENTER

    # 时间
    time_para = doc.add_paragraph()
    time_para.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = time_para.add_run(f'生成时间：{datetime.now().strftime("%Y-%m-%d %H:%M")}')
    run.font.size = Pt(10)
    run.font.color.rgb = RGBColor(0x99, 0x99, 0x99)

    doc.add_paragraph()  # 空行

    # 内容部分
    lines = content.split('\n')
    for line in lines:
        line = line.strip()
        if not line:
            continue

        # 识别 Markdown 标题
        if line.startswith('# '):
            doc.add_heading(line[2:], level=1)
        elif line.startswith('## '):
            doc.add_heading(line[3:], level=2)
        elif line.startswith('### '):
            doc.add_heading(line[4:], level=3)
        elif line.startswith('- '):
            doc.add_paragraph(line[2:], style='List Bullet')
        elif line.startswith('1. '):
            doc.add_paragraph(line[3:], style='List Number')
        else:
            p = doc.add_paragraph(line)

    # 保存
    timestamp = datetime.now().strftime('%Y%m%d_%H%M%S')
    safe_title = title.replace(' ', '_').replace('/', '_')[:30]
    file_name = f'{safe_title}_{timestamp}.docx'
    file_path = os.path.join(settings.GENERATED_DIR, file_name)
    doc.save(file_path)
    file_size = os.path.getsize(file_path)

    return {
        'file_name': file_name,
        'file_path': file_path,
        'file_type': 'docx',
        'file_size': file_size,
        'success': True
    }


# ==================== Excel 生成工具 ====================

def generate_excel(title: str, headers: list, rows: list) -> dict:
    """根据标题、表头和行数据生成 Excel 文件（.xlsx）

    Args:
        title: 文件标题（用作工作表名）
        headers: 表头列表，如 ["姓名", "年龄", "部门"]
        rows: 数据行列表，如 [["张三", 28, "技术部"], ["李四", 32, "市场部"]]

    Returns:
        {"file_name": "xxx.xlsx", "file_path": "xxx", "success": True}
    """
    from openpyxl import Workbook
    from openpyxl.styles import Font, PatternFill, Alignment, Border, Side

    wb = Workbook()
    ws = wb.active
    ws.title = title[:31]  # Excel 工作表名最多 31 字符

    # 样式
    header_font = Font(name='Microsoft YaHei', bold=True, color='FFFFFF', size=12)
    header_fill = PatternFill(start_color='1A1A2E', end_color='1A1A2E', fill_type='solid')
    header_alignment = Alignment(horizontal='center', vertical='center')
    cell_font = Font(name='Microsoft YaHei', size=11)
    cell_alignment = Alignment(vertical='center', wrap_text=True)
    thin_border = Border(
        left=Side(style='thin', color='D0D0D0'),
        right=Side(style='thin', color='D0D0D0'),
        top=Side(style='thin', color='D0D0D0'),
        bottom=Side(style='thin', color='D0D0D0')
    )

    # 写入表头
    for col_idx, header in enumerate(headers, 1):
        cell = ws.cell(row=1, column=col_idx, value=header)
        cell.font = header_font
        cell.fill = header_fill
        cell.alignment = header_alignment
        cell.border = thin_border

    # 写入数据
    for row_idx, row in enumerate(rows, 2):
        for col_idx, value in enumerate(row, 1):
            cell = ws.cell(row=row_idx, column=col_idx, value=value)
            cell.font = cell_font
            cell.alignment = cell_alignment
            cell.border = thin_border

    # 自动调整列宽（最大 50 字符）
    for col in ws.columns:
        max_length = 0
        col_letter = col[0].column_letter
        for cell in col:
            if cell.value:
                max_length = max(max_length, len(str(cell.value)))
        ws.column_dimensions[col_letter].width = min(max_length + 4, 50)

    # 冻结首行
    ws.freeze_panes = 'A2'

    # 保存
    timestamp = datetime.now().strftime('%Y%m%d_%H%M%S')
    safe_title = title.replace(' ', '_').replace('/', '_')[:30]
    file_name = f'{safe_title}_{timestamp}.xlsx'
    file_path = os.path.join(settings.GENERATED_DIR, file_name)
    wb.save(file_path)
    file_size = os.path.getsize(file_path)

    return {
        'file_name': file_name,
        'file_path': file_path,
        'file_type': 'xlsx',
        'file_size': file_size,
        'success': True
    }


# ==================== 思维导图生成工具 ====================

def generate_mindmap(title: str, content: str) -> dict:
    """生成思维导图（返回 Markdown 格式）

    Args:
        title: 思维导图的中心主题
        content: 包含层级结构的 Markdown 文本（使用 # 标题表示层级）

    Returns:
        {"title": "xxx", "markdown": "xxx", "success": True}
    """
    # 构建标准格式的思维导图 Markdown
    md = f'# {title}\n\n{content}'
    # 确保内容不以 # 开头（避免重复的最顶级）
    if content.strip().startswith('# '):
        md = content

    return {
        'title': title,
        'markdown': md,
        'type': 'mindmap',
        'success': True
    }


# ==================== 文档读取工具 ====================

def read_knowledge_document(doc_id: int, db=None) -> dict:
    """从知识库读取文档内容

    Args:
        doc_id: 文档ID
        db: 数据库会话

    Returns:
        {"title": "xxx", "content": "xxx", "success": True}
    """
    if db is None:
        return {'success': False, 'error': '数据库连接不可用'}

    from app import models
    doc = db.query(models.Document).filter(models.Document.id == doc_id).first()
    if not doc:
        return {'success': False, 'error': f'文档 ID={doc_id} 不存在'}

    return {
        'title': doc.title,
        'content': doc.content or '',
        'summary': doc.summary or '',
        'file_type': doc.file_type or 'txt',
        'success': True
    }


# ==================== 图片文字识别工具 ====================

def extract_image_text(image_path: str) -> dict:
    """使用 OCR 识别图片中的文字

    Args:
        image_path: 图片文件路径

    Returns:
        {"text": "识别出的文字", "success": True}
    """
    if not os.path.exists(image_path):
        return {'success': False, 'error': f'图片文件不存在: {image_path}'}

    # 检查文件是否为支持的图片格式
    ext = os.path.splitext(image_path)[1].lower()
    if ext not in ('.png', '.jpg', '.jpeg', '.bmp', '.tiff', '.tif', '.webp'):
        return {'success': False, 'error': f'不支持的图片格式: {ext}，支持 png/jpg/bmp/tiff/webp'}

    try:
        import easyocr
        import numpy as np
        from PIL import Image

        # 用 PIL 读取图片（兼容 RGBA + 中文路径）
        pil_img = Image.open(image_path)
        if pil_img.mode == 'RGBA':
            pil_img = pil_img.convert('RGB')
        img_array = np.array(pil_img)

        reader = easyocr.Reader(['ch_sim', 'en'], gpu=False)
        result = reader.readtext(img_array)

        if not result:
            return {
                'success': True,
                'text': '未能从图片中识别出文字。图片可能不包含文字，或文字不够清晰。'
            }

        # 合并识别结果
        lines = []
        for (bbox, text, confidence) in result:
            if confidence > 0.3:  # 过滤低置信度结果
                lines.append(text)

        full_text = '\n'.join(lines)
        return {
            'success': True,
            'text': full_text,
            'word_count': len(full_text),
            'confidence': f'{sum(r[2] for r in result)/len(result):.0%}' if result else '0%'
        }
    except ImportError:
        return {'success': False, 'error': 'OCR 引擎未安装，请执行: pip install easyocr'}
    except Exception as e:
        return {'success': False, 'error': f'图片识别失败: {str(e)}'}


# ==================== 工具注册信息 ====================

def get_tool_descriptions() -> list:
    """返回所有工具的描述信息，供 Agent 识别使用"""
    return [
        {
            'name': 'generate_ppt',
            'description': '根据标题和章节大纲生成 PowerPoint 演示文稿（.pptx 文件）。当用户要求"生成PPT"或"做演示文稿"时使用此工具。',
            'parameters': {
                'title': 'PPT 标题（字符串）',
                'sections': '章节列表，格式为 [{"heading": "章节标题", "content": "章节内容"}]'
            }
        },
        {
            'name': 'generate_docx',
            'description': '根据标题和正文内容生成 Word 文档（.docx 文件）。当用户要求"生成文档"或"写报告"时使用此工具。',
            'parameters': {
                'title': '文档标题（字符串）',
                'content': '文档正文内容（字符串，支持 Markdown 格式）'
            }
        },
        {
            'name': 'search_knowledge',
            'description': '从知识库中搜索与用户问题相关的内容。当用户询问知识库中的信息时使用此工具。',
            'parameters': {
                'query': '搜索关键词或问题（字符串）'
            }
        },
        {
            'name': 'list_knowledge_bases',
            'description': '获取所有知识库列表。当用户问"有哪些知识库"时使用。',
            'parameters': {}
        },
        {
            'name': 'generate_mindmap',
            'description': '根据主题生成思维导图。当用户要求"生成思维导图"或"脑图"时使用此工具。',
            'parameters': {
                'title': '思维导图的中心主题（字符串）',
                'content': '层级内容，使用 Markdown 标题表示层级（# 一级 ## 二级 ### 三级），每行一个节点'
            }
        },
        {
            'name': 'generate_excel',
            'description': '根据标题、表头和数据行生成 Excel 表格（.xlsx 文件）。当用户要求"生成Excel"或"生成表格"时使用此工具。',
            'parameters': {
                'title': '表格标题/工作表名称（字符串）',
                'headers': '表头列表，格式为 ["列名1", "列名2", "列名3"]',
                'rows': '数据行列表，格式为 [["值1", "值2"], ["值3", "值4"]]，每行数据长度需与表头一致'
            }
        },
        {
            'name': 'read_knowledge_document',
            'description': '从知识库中根据文档ID读取完整的文档内容。当用户要求"查看文档内容"或"读一下xxx文档"时使用此工具。',
            'parameters': {
                'doc_id': '文档ID（整数），从知识库列表或搜索结果中获取'
            }
        },
        {
            'name': 'extract_image_text',
            'description': '使用OCR技术识别图片中的文字内容。当用户上传图片或要求"读取图片中的文字"时使用此工具。支持中英文识别。',
            'parameters': {
                'image_path': '图片文件的完整路径（字符串）'
            }
        }
    ]
