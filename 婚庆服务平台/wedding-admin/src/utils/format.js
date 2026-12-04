/**
 * 时间格式化
 */
export function formatTime(t, withTime = true) {
  if (!t) return '-'
  const d = new Date(String(t).replace(/-/g, '/').replace('T', ' '))
  if (isNaN(d.getTime())) return String(t)
  const pad = n => String(n).padStart(2, '0')
  const date = `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`
  if (!withTime) return date
  return `${date} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`
}

/**
 * 金额格式化
 */
export function formatPrice(v) {
  return Number(v || 0).toLocaleString('zh-CN')
}
