import axios from 'axios'
import router from '../router'
import { useUserStore } from '../stores/user'

const request = axios.create({
  baseURL: '/api',
  timeout: 15000
})

// 请求拦截:携带token
request.interceptors.request.use(config => {
  const token = localStorage.getItem('wedding_token')
  if (token) {
    config.headers.satoken = token
  }
  return config
})

// 响应拦截
request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code === 200) {
      return res.data
    }
    if (res.code === 401) {
      const store = useUserStore()
      store.logout()
      router.push('/login')
      showToast('登录已过期,请重新登录', 'error')
      return Promise.reject(new Error(res.msg || '未登录'))
    }
    showToast(res.msg || '操作失败', 'error')
    return Promise.reject(new Error(res.msg || '操作失败'))
  },
  error => {
    const msg = error.response?.status === 401 ? '登录已过期' : (error.message || '网络异常')
    showToast(msg, 'error')
    return Promise.reject(error)
  }
)

// 轻量toast(无第三方UI库)
let toastTimer = null
export function showToast(msg, type = '') {
  const old = document.querySelector('.toast')
  if (old) old.remove()
  const el = document.createElement('div')
  el.className = `toast ${type}`
  el.textContent = msg
  document.body.appendChild(el)
  clearTimeout(toastTimer)
  toastTimer = setTimeout(() => el.remove(), 2200)
}

export default request
