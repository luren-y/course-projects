import request from './request'

// 首页轮播图
export function getBanners() {
  return request.get('/front/banner/list')
}
