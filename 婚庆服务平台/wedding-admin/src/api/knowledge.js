import request from './request'

// 知识库列表
export function getKnowledgeList(params) {
  return request.get('/knowledge/list', { params })
}

// 新增
export function addKnowledge(data) {
  return request.post('/knowledge', data)
}

// 编辑
export function updateKnowledge(data) {
  return request.put('/knowledge', data)
}

// 删除
export function deleteKnowledge(id) {
  return request.delete(`/knowledge/${id}`)
}

// 启用/禁用
export function changeKnowledgeStatus(id, status) {
  return request.put(`/knowledge/status/${id}`, null, { params: { status } })
}
