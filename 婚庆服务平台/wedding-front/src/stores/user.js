import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import * as userApi from '../api/user'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('wedding_token') || '')
  const userInfo = ref(null)

  const isLogin = computed(() => !!token.value)

  function setToken(t) {
    token.value = t
    localStorage.setItem('wedding_token', t)
  }

  function setUserInfo(info) {
    userInfo.value = info
  }

  async function fetchInfo() {
    if (!token.value) return null
    try {
      const info = await userApi.getInfo()
      userInfo.value = info
      return info
    } catch (e) {
      return null
    }
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('wedding_token')
  }

  return { token, userInfo, isLogin, setToken, setUserInfo, fetchInfo, logout }
})
