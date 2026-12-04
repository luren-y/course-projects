import request from './request'

// 看板统计(含趋势)
export function getStats() {
  return request.get('/dashboard/stats')
}
