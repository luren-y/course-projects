<template>
  <div class="login-page">
    <div class="login-card">
      <h1 class="title">囍 婚庆服务平台</h1>
      <p class="subtitle">管理后台</p>
      <el-form @submit.prevent="handleLogin">
        <el-form-item>
          <el-input v-model="form.username" placeholder="用户名" size="large" :prefix-icon="User" />
        </el-form-item>
        <el-form-item>
          <el-input
            v-model="form.password"
            type="password"
            placeholder="密码"
            size="large"
            :prefix-icon="Lock"
            show-password
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        <el-button type="primary" size="large" style="width: 100%" :loading="loading" @click="handleLogin">
          登 录
        </el-button>
      </el-form>
      <p class="tip">默认账号:admin / 123456</p>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { login } from '../api/auth'
import { useAdminStore } from '../stores/admin'

const router = useRouter()
const adminStore = useAdminStore()
const loading = ref(false)
const form = reactive({ username: '', password: '' })

async function handleLogin() {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    const data = await login(form)
    adminStore.setToken(data.token)
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (e) {
    /* ElMessage 已在拦截器提示 */
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #fbeaf1 0%, #f5e3ec 100%);
}
.login-card {
  width: 380px;
  background: #fff;
  border-radius: 14px;
  padding: 40px 36px;
  box-shadow: 0 8px 30px rgba(216, 112, 147, 0.2);
}
.title {
  text-align: center;
  color: #d4789f;
  font-size: 24px;
}
.subtitle {
  text-align: center;
  color: #999;
  margin: 6px 0 26px;
  font-size: 14px;
}
.tip {
  text-align: center;
  margin-top: 16px;
  color: #aaa;
  font-size: 13px;
}
</style>
