import request from './request'

// AI 套餐推荐
export function aiRecommend(data) {
  return request.post('/front/ai/recommend', data)
}

// AI 备婚问答
export function aiChat(data) {
  return request.post('/front/ai/chat', data)
}
