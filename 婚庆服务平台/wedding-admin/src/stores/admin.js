import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import * as authApi from '../api/auth'

export const useAdminStore = defineStore('admin', () => {
  const token = ref(localStorage.getItem('admin_token') || '')
  const adminInfo = ref(null)

  const isLogin = computed(() => !!token.value)

  function setToken(t) {
    token.value = t
    localStorage.setItem('admin_token', t)
  }

  async function fetchInfo() {
    if (!token.value) return null
    try {
      adminInfo.value = await authApi.getInfo()
      return adminInfo.value
    } catch (e) {
      return null
    }
  }

  function logout() {
    token.value = ''
    adminInfo.value = null
    localStorage.removeItem('admin_token')
  }

  return { token, adminInfo, isLogin, setToken, fetchInfo, logout }
})
