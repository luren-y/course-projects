import axios from 'axios'
import { ElMessage } from 'element-plus'

// API 地址：走 Vite 代理端口（与前端同端口），避免直连后端
const API_BASE = window.location.protocol + '//' + window.location.hostname + ':' + window.location.port
export { API_BASE }

const api = axios.create({
  baseURL: `${API_BASE}/api`,
  timeout: 60000,
  headers: { 'Content-Type': 'application/json' }
})

// 请求拦截器：自动附加 Token
api.interceptors.request.use(config => {
  const token = localStorage.getItem('zhiyuan_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 响应拦截器
api.interceptors.response.use(
  response => response.data,
  error => {
    const message = error.response?.data?.detail || error.message || '请求失败'
    // 401 未授权：清理 token 后跳转到登录页（使用 location.replace 避免浏览器历史栈堆积）
    if (error.response?.status === 401) {
      localStorage.removeItem('zhiyuan_token')
      localStorage.removeItem('zhiyuan_user')
      // 只有当不在登录页时才跳转，避免无限循环
      if (!window.location.pathname.startsWith('/login')) {
        window.location.replace('/login')
      }
      return Promise.reject(error)
    }
    ElMessage.error(message)
    return Promise.reject(error)
  }
)

// ===== 知识库 API =====
export const knowledgeApi = {
  getBases: () => api.get('/knowledge/bases'),
  getBase: (id) => api.get(`/knowledge/bases/${id}`),
  createBase: (data) => api.post('/knowledge/bases', data),
  updateBase: (id, data) => api.put(`/knowledge/bases/${id}`, data),
  deleteBase: (id) => api.delete(`/knowledge/bases/${id}`)
}

// ===== 文档 API =====
export const documentApi = {
  getList: (params) => api.get('/knowledge/documents', { params }),
  getDetail: (id) => api.get(`/knowledge/documents/${id}`),
  create: (data) => api.post('/knowledge/documents', data),
  update: (id, data) => api.put(`/knowledge/documents/${id}`, data),
  delete: (id) => api.delete(`/knowledge/documents/${id}`),
  indexForRag: (id) => api.post(`/knowledge/documents/${id}/index`),
  summarize: (id) => api.post(`/knowledge/documents/${id}/summarize`),
  export: (id) => api.get(`/knowledge/documents/${id}/export`, { responseType: 'blob' })
}

// ===== 文件上传 API =====
export const uploadApi = {
  uploadDocument: (formData) => api.post('/knowledge/documents/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
    timeout: 120000
  })
}

// ===== 视频 API =====
export const videoApi = {
  getList: (knowledgeBaseId) => api.get('/video/list', { params: { knowledge_base_id: knowledgeBaseId } }),
  upload: (formData) => api.post('/video/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
    timeout: 300000
  }),
  delete: (id) => api.delete(`/video/${id}`)
}

// ===== 标签 API =====
export const tagApi = {
  getList: () => api.get('/knowledge/tags'),
  create: (data) => api.post('/knowledge/tags', data)
}

// ===== 对话 API =====
export const conversationApi = {
  getList: () => api.get('/agent/conversations'),
  create: (data) => api.post('/agent/conversations', data),
  update: (id, data) => api.put(`/agent/conversations/${id}`, data),
  delete: (id) => api.delete(`/agent/conversations/${id}`),
  getMessages: (id) => api.get(`/agent/conversations/${id}/messages`),
  getFiles: (id) => api.get(`/agent/conversations/${id}/files`),
  clearMessages: (id) => api.delete(`/agent/conversations/${id}/messages`)
}

// ===== Agent API =====
export const agentApi = {
  chat: (data) => api.post('/agent/chat', data)
}

// ===== 认证 API =====
export const authApi = {
  login: (data) => api.post('/auth/login', data),
  register: (data) => api.post('/auth/register', data),
  getMe: () => api.get('/auth/me'),
  updateProfile: (data) => api.put('/auth/profile', data),
  changePassword: (data) => api.put('/auth/password', data),
  uploadAvatar: (formData) => api.post('/auth/avatar', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
    timeout: 30000
  })
}

// ===== 系统 API =====
export const systemApi = {
  getStats: () => api.get('/system/stats'),
  search: (q) => api.get('/system/search', { params: { q } }),
  getRecentDocs: (limit) => api.get('/system/recent-documents', { params: { limit } })
}

// ===== 文件下载 URL =====
export const getFileDownloadUrl = (fileId) => {
  return `${window.location.protocol}//${window.location.hostname}:${window.location.port}/api/agent/files/${fileId}/download`
}

export const getVideoStreamUrl = (videoId) => {
  const token = localStorage.getItem('zhiyuan_token') || ''
  return `${window.location.protocol}//${window.location.hostname}:${window.location.port}/api/video/stream/${videoId}?token=${encodeURIComponent(token)}`
}

export default api
