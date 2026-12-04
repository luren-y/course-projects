<template>
  <div class="register-page">
    <ParticleBackground />

    <div class="register-container">
      <!-- Logo 区域 -->
      <div class="register-brand">
        <div class="brand-logo">
          <svg width="40" height="40" viewBox="0 0 40 40" fill="none">
            <rect width="44" height="44" rx="11" fill="url(#brand-grad)"/>
            <path d="M12 14V30L22 24L32 30V14L22 20L12 14Z" fill="white" fill-opacity="0.95"/><path d="M22 20V30" stroke="url(#brand-grad)" stroke-width="1.5"/><line x1="14" y1="17" x2="18" y2="19.5" stroke="url(#brand-grad)" stroke-width="0.8" stroke-opacity="0.4"/><line x1="14" y1="20" x2="18" y2="22.5" stroke="url(#brand-grad)" stroke-width="0.8" stroke-opacity="0.3"/><line x1="26" y1="19.5" x2="30" y2="17" stroke="url(#brand-grad)" stroke-width="0.8" stroke-opacity="0.4"/><line x1="26" y1="22.5" x2="30" y2="20" stroke="url(#brand-grad)" stroke-width="0.8" stroke-opacity="0.3"/><path d="M31 10L32.5 13.5L36 14L33.5 16.5L34 20L31 18L28 20L28.5 16.5L26 14L29.5 13.5L31 10Z" fill="#FCD34D" stroke="#F59E0B" stroke-width="0.5"/>
            <defs>
              <linearGradient id="brand-grad" x1="0" y1="0" x2="40" y2="40">
                <stop stop-color="#3b82f6"/>
                <stop offset="1" stop-color="#1d4ed8"/>
              </linearGradient>
            </defs>
          </svg>
        </div>
        <h1 class="brand-title">创建账号</h1>
        <p class="brand-subtitle">加入知源，开启智能知识管理之旅</p>
      </div>

      <!-- 注册卡片 -->
      <div class="register-card">
        <h2 class="card-title">注册新用户</h2>
        <p class="card-desc">填写以下信息完成注册</p>

        <el-form :model="form" label-position="top" @keyup.enter="handleRegister">
          <el-form-item label="用户名">
            <el-input
              v-model="form.username"
              placeholder="3位以上字母或数字"
              size="large"
              class="custom-input"
            >
              <template #prefix><el-icon><User /></el-icon></template>
            </el-input>
          </el-form-item>

          <div class="form-row">
            <el-form-item label="昵称" class="flex-item">
              <el-input
                v-model="form.nickname"
                placeholder="可选"
                size="large"
                class="custom-input"
              >
                <template #prefix><el-icon><EditPen /></el-icon></template>
              </el-input>
            </el-form-item>
            <el-form-item label="邮箱" class="flex-item">
              <el-input
                v-model="form.email"
                placeholder="可选"
                size="large"
                class="custom-input"
              >
                <template #prefix><el-icon><Message /></el-icon></template>
              </el-input>
            </el-form-item>
          </div>

          <el-form-item label="密码">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="至少6位密码"
              size="large"
              show-password
              class="custom-input"
            >
              <template #prefix><el-icon><Lock /></el-icon></template>
            </el-input>
          </el-form-item>

          <el-form-item label="确认密码">
            <el-input
              v-model="form.confirmPassword"
              type="password"
              placeholder="再次输入密码"
              size="large"
              show-password
              class="custom-input"
            >
              <template #prefix><el-icon><Lock /></el-icon></template>
            </el-input>
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              size="large"
              class="register-btn"
              :loading="loading"
              @click="handleRegister"
            >
              {{ loading ? '注册中...' : '注 册' }}
            </el-button>
          </el-form-item>
        </el-form>

        <div class="register-footer">
          已有账号？
          <el-button text type="primary" @click="$router.push('/login')" class="link-btn">
            返回登录
          </el-button>
        </div>
      </div>

      <div class="register-copyright">
        © 2026 知源 · 让知识更有价值
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock, Message, EditPen } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { authApi } from '../api/index.js'
import ParticleBackground from '../components/ParticleBackground.vue'

const router = useRouter()
const form = ref({ username: '', nickname: '', email: '', password: '', confirmPassword: '' })
const loading = ref(false)

const handleRegister = async () => {
  if (!form.value.username || form.value.username.length < 3) {
    ElMessage.warning('用户名至少3位')
    return
  }
  if (!form.value.password || form.value.password.length < 6) {
    ElMessage.warning('密码至少6位')
    return
  }
  if (form.value.password !== form.value.confirmPassword) {
    ElMessage.warning('两次密码输入不一致')
    return
  }
  loading.value = true
  try {
    const result = await authApi.register({
      username: form.value.username,
      password: form.value.password,
      nickname: form.value.nickname || undefined,
      email: form.value.email || undefined
    })
    localStorage.setItem('zhiyuan_token', result.token)
    localStorage.setItem('zhiyuan_user', JSON.stringify(result.user))
    ElMessage.success(`注册成功！欢迎 ${result.user.nickname || result.user.username}`)
    router.push('/dashboard')
  } catch (e) {
    // 错误已在前端拦截
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.register-container {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 100%;
  max-width: 460px;
  padding: 20px;
}

/* 品牌区 */
.register-brand {
  text-align: center;
  margin-bottom: 28px;
}
.brand-logo {
  margin-bottom: 14px;
  display: flex;
  justify-content: center;
}
.brand-title {
  font-size: 28px;
  font-weight: 700;
  color: #fff;
  letter-spacing: 2px;
  margin-bottom: 6px;
}
.brand-subtitle {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.6);
}

/* 注册卡片 */
.register-card {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 16px;
  padding: 32px 28px;
  width: 100%;
  box-shadow:
    0 20px 60px rgba(0, 0, 0, 0.3),
    0 0 40px rgba(99, 102, 241, 0.1);
  animation: cardIn 0.6s ease-out;
}

@keyframes cardIn {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

.card-title {
  font-size: 20px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 4px;
}
.card-desc {
  font-size: 13px;
  color: #999;
  margin-bottom: 24px;
}

/* 表单双列 */
.form-row {
  display: flex; gap: 12px;
}
.flex-item {
  flex: 1;
}

/* 字段样式 */
.custom-input :deep(.el-input__wrapper) {
  background: #f5f7fa;
  border: none;
  box-shadow: none;
  border-radius: 10px;
  padding: 4px 12px;
  transition: all 0.3s;
}
.custom-input :deep(.el-input__wrapper:hover) {
  background: #e8ecf5;
}
.custom-input :deep(.el-input__wrapper.is-focus) {
  background: #fff;
  box-shadow: 0 0 0 2px rgba(59, 130, 246, 0.3);
}
.custom-input :deep(.el-input__inner) {
  height: 42px;
  font-size: 14px;
}
.custom-input :deep(.el-input__prefix) {
  margin-right: 6px;
  color: #bbb;
}

.register-btn {
  width: 100%;
  height: 46px;
  border-radius: 10px;
  font-size: 16px;
  font-weight: 500;
  background: linear-gradient(135deg, #3b82f6, #1d4ed8);
  border: none;
  margin-top: 4px;
  transition: all 0.3s;
}
.register-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 8px 24px rgba(99, 102, 241, 0.4);
}

.register-footer {
  text-align: center;
  font-size: 14px;
  color: #666;
  margin-top: 18px;
}
.link-btn {
  font-size: 14px;
  font-weight: 500;
}

.register-copyright {
  margin-top: 28px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.4);
  text-align: center;
}
</style>
