import request from './request'

// 案例列表
export function getCaseList(params) {
  return request.get('/case/list', { params })
}

// 案例详情
export function getCaseDetail(id) {
  return request.get(`/case/${id}`)
}

// 新增
export function addCase(data) {
  return request.post('/case', data)
}

// 编辑
export function updateCase(data) {
  return request.put('/case', data)
}

// 删除
export function deleteCase(id) {
  return request.delete(`/case/${id}`)
}

// 发布/取消发布
export function changeCaseStatus(id, status) {
  return request.put(`/case/status/${id}`, null, { params: { status } })
}
