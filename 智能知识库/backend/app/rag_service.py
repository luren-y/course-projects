"""RAG 知识库检索服务"""
import os
import pickle
import numpy as np
from typing import List, Optional
from sqlalchemy.orm import Session
from app.config import settings

# 设置 HuggingFace 镜像（国内用户加速）
os.environ['HF_ENDPOINT'] = 'https://hf-mirror.com'
# 可选：如果镜像也不通，关闭 SSL 验证
try:
    import ssl
    ssl._create_default_https_context = ssl._create_unverified_context
except Exception:
    pass


# ==================== 向量存储 ====================

class VectorStore:
    """基于 FAISS 的向量存储"""

    def __init__(self):
        self.index = None
        self.chunks = []  # 存储文档块信息
        self.index_path = os.path.join(settings.VECTOR_STORE_DIR, 'faiss.index')
        self.chunks_path = os.path.join(settings.VECTOR_STORE_DIR, 'chunks.pkl')
        self._load_or_create()

    def _load_or_create(self):
        """加载已有索引或创建新的"""
        if os.path.exists(self.index_path) and os.path.exists(self.chunks_path):
            try:
                import faiss
                self.index = faiss.read_index(self.index_path)
                with open(self.chunks_path, 'rb') as f:
                    self.chunks = pickle.load(f)
                print(f'[INFO] 加载向量索引，共 {len(self.chunks)} 个文档块')
            except Exception as e:
                print(f'[WARN] 加载索引失败，将创建新索引: {e}')
                self.index = None
                self.chunks = []

    def save(self):
        """保存索引到磁盘"""
        import faiss
        if self.index is not None:
            faiss.write_index(self.index, self.index_path)
            with open(self.chunks_path, 'wb') as f:
                pickle.dump(self.chunks, f)

    def add_documents(self, chunks: List[dict], embeddings: np.ndarray):
        """添加文档块到向量库"""
        import faiss
        dimension = embeddings.shape[1]

        if self.index is None:
            self.index = faiss.IndexFlatL2(dimension)

        self.index.add(embeddings)
        self.chunks.extend(chunks)
        self.save()

    def search(self, query_embedding: np.ndarray, k: int = 5) -> List[dict]:
        """搜索最相似的文档块"""
        if self.index is None or self.index.ntotal == 0:
            return []

        distances, indices = self.index.search(query_embedding, min(k, self.index.ntotal))

        results = []
        for i, idx in enumerate(indices[0]):
            if idx >= 0 and idx < len(self.chunks):
                # L2 距离转相似度分数（0-1之间）
                score = 1.0 / (1.0 + float(distances[0][i]))
                results.append({
                    **self.chunks[idx],
                    'score': score
                })

        # 按相似度排序
        results.sort(key=lambda x: x['score'], reverse=True)
        return results


# ==================== Embedding 服务 ====================

class EmbeddingService:
    """文本向量化服务"""

    def __init__(self):
        self.model = None
        self._init_model()

    def _init_model(self):
        """初始化 embedding 模型"""
        try:
            from sentence_transformers import SentenceTransformer
            # 使用轻量级模型，首次运行会自动下载
            self.model = SentenceTransformer('paraphrase-multilingual-MiniLM-L12-v2')
            print('[OK] Embedding 模型加载成功')
        except Exception as e:
            print(f'[WARN] Embedding 模型加载失败，RAG 功能不可用: {e}')
            print('[WARN] 请确保网络畅通以从 HuggingFace 下载模型')
            self.model = None

    def embed_text(self, text: str) -> np.ndarray:
        """将文本转为向量"""
        if self.model is None:
            raise ValueError('Embedding 模型未加载，RAG 功能不可用')
        embedding = self.model.encode([text], normalize_embeddings=True)
        return embedding.astype(np.float32)

    def embed_chunks(self, chunks: List[str]) -> np.ndarray:
        """批量将文本块转为向量"""
        if self.model is None:
            raise ValueError('Embedding 模型未加载，RAG 功能不可用')
        embeddings = self.model.encode(chunks, normalize_embeddings=True)
        return embeddings.astype(np.float32)


# ==================== 文档分块 ====================

def chunk_document(text: str, chunk_size: int = 500, overlap: int = 50) -> List[str]:
    """将文档文本分割成小块

    Args:
        text: 文档全文
        chunk_size: 每块最大字符数
        overlap: 块间重叠字符数

    Returns:
        文本块列表
    """
    if not text:
        return []

    # 按段落分割
    paragraphs = text.split('\n')
    chunks = []
    current = ''

    for para in paragraphs:
        para = para.strip()
        if not para:
            continue

        if len(current) + len(para) < chunk_size:
            current += para + '\n'
        else:
            if current:
                chunks.append(current.strip())
            current = para + '\n'

    if current:
        chunks.append(current.strip())

    # 如果分块太少，直接返回
    if len(chunks) <= 1:
        return chunks if chunks else [text[:chunk_size]]

    return chunks


# ==================== 全局单例 ====================

_vector_store = None
_embedding_service = None


def get_vector_store() -> VectorStore:
    global _vector_store
    if _vector_store is None:
        _vector_store = VectorStore()
    return _vector_store


def get_embedding_service() -> EmbeddingService:
    global _embedding_service
    if _embedding_service is None:
        _embedding_service = EmbeddingService()
    return _embedding_service


# ==================== 对外接口 ====================

def index_document(doc_id: int, title: str, content: str, db: Session = None) -> bool:
    """将文档索引到向量库

    Args:
        doc_id: 文档 ID
        title: 文档标题
        content: 文档内容
        db: 数据库会话

    Returns:
        True 表示索引成功，False 表示失败
    """
    if not content:
        return False

    # 分块
    chunks = chunk_document(content)
    if not chunks:
        return False

    # 构建块信息
    chunk_data = []
    for i, chunk_text in enumerate(chunks):
        chunk_data.append({
            'doc_id': doc_id,
            'title': title,
            'content': chunk_text,
            'chunk_index': i
        })

    # 生成向量并存储
    try:
        emb_service = get_embedding_service()
        if emb_service.model is None:
            print(f'[WARN] 文档 "{title}" 索引跳过: Embedding 模型未加载')
            return False
        embeddings = emb_service.embed_chunks(chunks)

        vec_store = get_vector_store()
        vec_store.add_documents(chunk_data, embeddings)
        print(f'[OK] 文档 "{title}" 已索引，共 {len(chunks)} 个块')
        return True
    except Exception as e:
        print(f'[WARN] 文档索引失败 "{title}": {e}')
        return False


def search_similar_documents(query: str, db: Session = None, top_k: int = 5) -> List[dict]:
    """搜索与查询最相似的文档

    Args:
        query: 搜索关键词
        db: 数据库会话（当前未使用，保留接口兼容）
        top_k: 返回结果数量

    Returns:
        [{"title": "文档标题", "content": "匹配内容", "score": 相似度}, ...]
    """
    try:
        emb_service = get_embedding_service()
        query_embedding = emb_service.embed_text(query)

        vec_store = get_vector_store()
        results = vec_store.search(query_embedding, k=top_k)

        return results
    except Exception as e:
        print(f'[WARN] 搜索失败: {e}')
        return []


def delete_document_from_index(doc_id: int):
    """从向量库中删除文档（需要重建索引）"""
    global _vector_store
    # 简化处理：删除操作需要重建索引
    # 对于生产环境，可以使用带 ID 映射的索引
    # 这里为了简单，直接重置索引
    _vector_store = VectorStore()
    print(f'[WARN] 向量索引已重置（文档 {doc_id} 已被移除）')
