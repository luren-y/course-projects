import request from './request'

// 登录
export function login(data) {
  return request.post('/login', data)
}

// 退出
export function logout() {
  return request.post('/logout')
}

// 当前管理员信息
export function getInfo() {
  return request.get('/info')
}
