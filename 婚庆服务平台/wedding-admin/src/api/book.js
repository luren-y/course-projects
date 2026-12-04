import request from './request'

// 订单列表
export function getBookList(params) {
  return request.get('/book/list', { params })
}

// 订单详情
export function getBookDetail(id) {
  return request.get(`/book/${id}`)
}

// 修改状态
export function changeBookStatus(id, status) {
  return request.put(`/book/status/${id}`, null, { params: { status } })
}

// 删除
export function deleteBook(id) {
  return request.delete(`/book/${id}`)
}
