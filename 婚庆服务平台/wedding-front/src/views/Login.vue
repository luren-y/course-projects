<template>
  <div class="auth-page">
    <div class="auth-box card">
      <h2 class="auth-title">欢迎回来</h2>
      <form @submit.prevent="handleLogin">
        <div class="form-group">
          <label>用户名</label>
          <input v-model="form.username" class="form-input" placeholder="请输入用户名" />
        </div>
        <div class="form-group">
          <label>密码</label>
          <input v-model="form.password" type="password" class="form-input" placeholder="请输入密码" @keyup.enter="handleLogin" />
        </div>
        <button class="btn" type="submit" :disabled="loading">{{ loading ? '登录中...' : '登 录' }}</button>
      </form>
      <div class="auth-links">
        <router-link to="/forget">忘记密码?</router-link>
        <router-link to="/register">没有账号?去注册</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { login } from '../api/user'
import { useUserStore } from '../stores/user'
import { showToast } from '../api/request'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const loading = ref(false)
const form = reactive({ username: '', password: '' })

async function handleLogin() {
  if (!form.username || !form.password) return showToast('请输入用户名和密码', 'error')
  loading.value = true
  try {
    const data = await login(form)
    userStore.setToken(data.token)
    showToast('登录成功', 'success')
    router.push(route.query.redirect || '/')
  } catch (e) {
    /* toast已提示 */
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page {
  display: flex;
  justify-content: center;
  padding: 60px 16px;
}
.auth-box {
  width: 100%;
  max-width: 400px;
  padding: 30px 28px;
}
.auth-title {
  text-align: center;
  margin-bottom: 22px;
  color: var(--primary-dark);
}
.auth-links {
  display: flex;
  justify-content: space-between;
  margin-top: 16px;
  font-size: 14px;
}
.auth-links a {
  color: var(--primary);
}
</style>
