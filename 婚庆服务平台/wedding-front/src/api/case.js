import request from './request'

// 案例列表
export function getCaseList(params) {
  return request.get('/front/case/list', { params })
}

// 案例详情
export function getCaseDetail(id) {
  return request.get(`/front/case/${id}`)
}
