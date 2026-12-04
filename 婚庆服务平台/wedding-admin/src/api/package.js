import request from './request'

// 套餐列表
export function getPackageList(params) {
  return request.get('/package/list', { params })
}

// 套餐详情
export function getPackageDetail(id) {
  return request.get(`/package/${id}`)
}

// 新增
export function addPackage(data) {
  return request.post('/package', data)
}

// 编辑
export function updatePackage(data) {
  return request.put('/package', data)
}

// 删除
export function deletePackage(id) {
  return request.delete(`/package/${id}`)
}

// 上下架
export function changePackageStatus(id, status) {
  return request.put(`/package/status/${id}`, null, { params: { status } })
}
