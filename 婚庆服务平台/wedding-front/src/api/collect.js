import request from './request'

// 收藏
export function collect(data) {
  return request.post('/front/collect', data)
}

// 取消收藏
export function uncollect(data) {
  return request.delete('/front/collect', { data })
}

// 我的收藏
export function getMyCollects(params) {
  return request.get('/front/collect/list', { params })
}

// 是否已收藏
export function isCollected(params) {
  return request.get('/front/collect/check', { params })
}
