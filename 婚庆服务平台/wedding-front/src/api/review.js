import request from './request'

// 套餐评价列表(公开)
export function getReviews(packageId, params) {
  return request.get(`/front/package/${packageId}/reviews`, { params })
}

// 套餐评分统计
export function getReviewStats(packageId) {
  return request.get(`/front/package/${packageId}/review-stats`)
}

// 当前用户评价资格
export function checkReview(packageId) {
  return request.get('/front/review/check', { params: { packageId } })
}

// 发表评价
export function submitReview(data) {
  return request.post('/front/review', data)
}
