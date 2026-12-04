<template>
  <div class="login-page">
    <ParticleBackground />

    <div class="login-container">
      <!-- Logo 区域 -->
      <div class="login-brand">
        <div class="brand-logo">
          <svg width="44" height="44" viewBox="0 0 44 44" fill="none">
            <rect width="44" height="44" rx="11" fill="url(#brand-grad)"/>
            <!-- 打开的书本 -->
            <path d="M12 14V30L22 24L32 30V14L22 20L12 14Z" fill="white" fill-opacity="0.95"/>
            <!-- 书脊 -->
            <path d="M22 20V30" stroke="url(#brand-grad)" stroke-width="1.5"/>
            <!-- 左侧书页线 -->
            <line x1="14" y1="17" x2="18" y2="19.5" stroke="url(#brand-grad)" stroke-width="0.8" stroke-opacity="0.4"/>
            <line x1="14" y1="20" x2="18" y2="22.5" stroke="url(#brand-grad)" stroke-width="0.8" stroke-opacity="0.3"/>
            <!-- 右侧书页线 -->
            <line x1="26" y1="19.5" x2="30" y2="17" stroke="url(#brand-grad)" stroke-width="0.8" stroke-opacity="0.4"/>
            <line x1="26" y1="22.5" x2="30" y2="20" stroke="url(#brand-grad)" stroke-width="0.8" stroke-opacity="0.3"/>
            <!-- 星星（知→智慧） -->
            <path d="M31 10L32.5 13.5L36 14L33.5 16.5L34 20L31 18L28 20L28.5 16.5L26 14L29.5 13.5L31 10Z" fill="#FCD34D" stroke="#F59E0B" stroke-width="0.5"/>
            <defs>
              <linearGradient id="brand-grad" x1="0" y1="0" x2="44" y2="44">
                <stop stop-color="#3b82f6"/>
                <stop offset="1" stop-color="#1d4ed8"/>
              </linearGradient>
            </defs>
          </svg>
        </div>
        <h1 class="brand-title">知源</h1>
        <p class="brand-subtitle">AI 智能知识管理平台</p>
      </div>

      <!-- 登录卡片 -->
      <div class="login-card">
        <h2 class="card-title">欢迎回来</h2>
        <p class="card-desc">登录以继续使用知源服务</p>

        <el-form :model="form" label-position="top" @keyup.enter="handleLogin">
          <el-form-item label="用户名">
            <el-input
              v-model="form.username"
              placeholder="请输入用户名"
              size="large"
              class="custom-input"
            >
              <template #prefix>
                <el-icon><User /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item label="密码">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              size="large"
              show-password
              class="custom-input"
            >
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              size="large"
              class="login-btn"
              :loading="loading"
              @click="handleLogin"
            >
              {{ loading ? '登录中...' : '登 录' }}
            </el-button>
          </el-form-item>
        </el-form>

        <div class="login-footer">
          还没有账号？
          <el-button text type="primary" @click="$router.push('/register')" class="link-btn">
            立即注册
          </el-button>
        </div>
      </div>

      <!-- 底部信息 -->
      <div class="login-copyright">
        © 2026 知源 · 让知识更有价值
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { authApi } from '../api/index.js'
import ParticleBackground from '../components/ParticleBackground.vue'

const router = useRouter()
const form = ref({ username: 'admin', password: 'admin123' })
const loading = ref(false)

onMounted(() => {
  // 如果有 token，先验证是否有效再跳转，避免过期 token 导致 401 重定向循环
  const token = localStorage.getItem('zhiyuan_token')
  if (token) {
    // 不做自动跳转，让用户手动登录（登录时会自动清除旧 token）
    // 同时清空可能已过期的旧 token，避免自动重定向到 dashboard 后 ChatPanel 报 401
    localStorage.removeItem('zhiyuan_token')
    localStorage.removeItem('zhiyuan_user')
  }
})

const handleLogin = async () => {
  if (!form.value.username || !form.value.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    const result = await authApi.login(form.value)
    localStorage.setItem('zhiyuan_token', result.token)
    localStorage.setItem('zhiyuan_user', JSON.stringify(result.user))
    ElMessage.success(`欢迎回来，${result.user.nickname || result.user.username}！`)
    router.push('/dashboard')
  } catch (e) {
    // 错误已在拦截器中处理
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.login-container {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 100%;
  max-width: 420px;
  padding: 20px;
}

/* 品牌区 */
.login-brand {
  text-align: center;
  margin-bottom: 32px;
}
.brand-logo {
  margin-bottom: 16px;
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

/* 登录卡片 */
.login-card {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 16px;
  padding: 36px 32px;
  width: 100%;
  box-shadow:
    0 20px 60px rgba(0, 0, 0, 0.3),
    0 0 40px rgba(59, 130, 246, 0.15);
  animation: cardIn 0.6s ease-out;
}

@keyframes cardIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.card-title {
  font-size: 22px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 4px;
}
.card-desc {
  font-size: 14px;
  color: #999;
  margin-bottom: 28px;
}

/* 表单样式 */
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
  height: 44px;
  font-size: 14px;
}
.custom-input :deep(.el-input__prefix) {
  margin-right: 8px;
  color: #bbb;
}

.login-btn {
  width: 100%;
  height: 48px;
  border-radius: 10px;
  font-size: 16px;
  font-weight: 500;
  background: linear-gradient(135deg, #3b82f6, #1d4ed8);
  border: none;
  margin-top: 4px;
  transition: all 0.3s;
}
.login-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 8px 24px rgba(59, 130, 246, 0.4);
}

/* 底部 */
.login-footer {
  text-align: center;
  font-size: 14px;
  color: #666;
  margin-top: 20px;
}
.link-btn {
  font-size: 14px;
  font-weight: 500;
}

.login-copyright {
  margin-top: 32px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.4);
  text-align: center;
}
</style>
