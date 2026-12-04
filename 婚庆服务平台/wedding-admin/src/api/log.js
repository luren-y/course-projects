import request from './request'

// 日志列表
export function getLogList(params) {
  return request.get('/log/list', { params })
}
