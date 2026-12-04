import request from './request'

// 轮播图列表
export function getBannerList() {
  return request.get('/banner/list')
}

// 新增
export function addBanner(data) {
  return request.post('/banner', data)
}

// 编辑
export function updateBanner(data) {
  return request.put('/banner', data)
}

// 删除
export function deleteBanner(id) {
  return request.delete(`/banner/${id}`)
}

// 上下架
export function changeBannerStatus(id, status) {
  return request.put(`/banner/status/${id}`, null, { params: { status } })
}
