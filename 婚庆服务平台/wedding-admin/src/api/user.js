import request from './request'

// 用户列表
export function getUserList(params) {
  return request.get('/user/list', { params })
}

// 启用/禁用
export function changeUserStatus(id, status) {
  return request.put(`/user/status/${id}`, null, { params: { status } })
}
