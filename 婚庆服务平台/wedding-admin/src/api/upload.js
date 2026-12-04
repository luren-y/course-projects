import request from './request'

/**
 * 上传图片(action 方式用于 el-upload)
 * 返回 {url}
 */
export function uploadImageUrl() {
  return '/api/admin/upload/image'
}
