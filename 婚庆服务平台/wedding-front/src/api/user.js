import request from './request'

// 注册
export function register(data) {
  return request.post('/front/user/register', data)
}

// 登录
export function login(data) {
  return request.post('/front/user/login', data)
}

// 获取密保问题
export function getSecurityQuestions(username) {
  return request.get('/front/user/forget/questions', { params: { username } })
}

// 找回密码
export function forgetPassword(data) {
  return request.post('/front/user/forget', data)
}

// 个人信息
export function getInfo() {
  return request.get('/front/user/info')
}

// 修改密码
export function changePassword(data) {
  return request.put('/front/user/password', data)
}

// 修改资料
export function updateProfile(data) {
  return request.put('/front/user/profile', data)
}
