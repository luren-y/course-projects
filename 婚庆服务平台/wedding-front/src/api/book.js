import request from './request'

// 提交预约
export function submitBook(data) {
  return request.post('/front/book', data)
}

// 我的预约
export function getMyBooks(params) {
  return request.get('/front/book/list', { params })
}

// 取消预约
export function cancelBook(id) {
  return request.put(`/front/book/cancel/${id}`)
}
