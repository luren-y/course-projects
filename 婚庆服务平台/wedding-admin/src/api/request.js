import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'
import { useAdminStore } from '../stores/admin'

const request = axios.create({
  baseURL: '/api/admin',
  timeout: 15000
})

// 请求拦截:携带token
request.interceptors.request.use(config => {
  const token = localStorage.getItem('admin_token')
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
      const store = useAdminStore()
      store.logout()
      ElMessage.error('登录已过期,请重新登录')
      router.push('/login')
      return Promise.reject(new Error(res.msg || '未登录'))
    }
    ElMessage.error(res.msg || '操作失败')
    return Promise.reject(new Error(res.msg || '操作失败'))
  },
  error => {
    const msg = error.response?.status === 401 ? '登录已过期' : (error.message || '网络异常')
    ElMessage.error(msg)
    return Promise.reject(error)
  }
)

export default request
