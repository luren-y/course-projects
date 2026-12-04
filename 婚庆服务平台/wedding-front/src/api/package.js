import request from './request'

// 套餐列表(分页+搜索)
export function getPackageList(params) {
  return request.get('/front/package/list', { params })
}

// 套餐详情
export function getPackageDetail(id) {
  return request.get(`/front/package/${id}`)
}

// 热门套餐
export function getHotPackages() {
  return request.get('/front/package/hot')
}
