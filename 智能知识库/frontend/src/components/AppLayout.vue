<template>
  <el-container style="height: 100vh;">
    <!-- 移动端顶部导航栏 -->
    <div class="mobile-header">
      <el-button text :icon="Operation" @click="mobileMenuOpen = !mobileMenuOpen" style="font-size: 22px; color: var(--text-primary);" />
      <div class="mobile-logo" @click="$router.push('/dashboard')">
        <div class="mobile-logo-icon">
          <svg width="18" height="18" viewBox="0 0 44 44" fill="none" style="flex-shrink:0">
  <rect width="44" height="44" rx="11" fill="url(#brand-grad)"/>
  <path d="M12 14V30L22 24L32 30V14L22 20L12 14Z" fill="white" fill-opacity="0.95"/>
  <path d="M22 20V30" stroke="url(#brand-grad)" stroke-width="1.5"/>
  <line x1="14" y1="17" x2="18" y2="19.5" stroke="url(#brand-grad)" stroke-width="0.8" stroke-opacity="0.4"/>
  <line x1="14" y1="20" x2="18" y2="22.5" stroke="url(#brand-grad)" stroke-width="0.8" stroke-opacity="0.3"/>
  <line x1="26" y1="19.5" x2="30" y2="17" stroke="url(#brand-grad)" stroke-width="0.8" stroke-opacity="0.4"/>
  <line x1="26" y1="22.5" x2="30" y2="20" stroke="url(#brand-grad)" stroke-width="0.8" stroke-opacity="0.3"/>
  <path d="M31 10L32.5 13.5L36 14L33.5 16.5L34 20L31 18L28 20L28.5 16.5L26 14L29.5 13.5L31 10Z" fill="#FCD34D" stroke="#F59E0B" stroke-width="0.5"/>
  <defs><linearGradient id="brand-grad" x1="0" y1="0" x2="44" y2="44"><stop stop-color="#3b82f6"/><stop offset="1" stop-color="#1d4ed8"/></linearGradient></defs>
</svg>
        </div>
        <span class="mobile-logo-text">知源</span>
      </div>
      <div></div>
    </div>

    <!-- 移动端遮罩层 -->
    <div v-if="mobileMenuOpen && isMobile" class="mobile-overlay" @click="mobileMenuOpen = false" />

    <!-- 左侧面板（PC固定显示，移动端滑动抽屉） -->
    <el-aside :class="['app-aside', { 'mobile-show': mobileMenuOpen }]" id="mainSidebar">
      <div class="logo" @click="$router.push('/dashboard')">
        <div class="logo-icon">
          <svg width="22" height="22" viewBox="0 0 44 44" fill="none" style="flex-shrink:0">
  <rect width="44" height="44" rx="11" fill="url(#brand-grad)"/>
  <path d="M12 14V30L22 24L32 30V14L22 20L12 14Z" fill="white" fill-opacity="0.95"/>
  <path d="M22 20V30" stroke="url(#brand-grad)" stroke-width="1.5"/>
  <line x1="14" y1="17" x2="18" y2="19.5" stroke="url(#brand-grad)" stroke-width="0.8" stroke-opacity="0.4"/>
  <line x1="14" y1="20" x2="18" y2="22.5" stroke="url(#brand-grad)" stroke-width="0.8" stroke-opacity="0.3"/>
  <line x1="26" y1="19.5" x2="30" y2="17" stroke="url(#brand-grad)" stroke-width="0.8" stroke-opacity="0.4"/>
  <line x1="26" y1="22.5" x2="30" y2="20" stroke="url(#brand-grad)" stroke-width="0.8" stroke-opacity="0.3"/>
  <path d="M31 10L32.5 13.5L36 14L33.5 16.5L34 20L31 18L28 20L28.5 16.5L26 14L29.5 13.5L31 10Z" fill="#FCD34D" stroke="#F59E0B" stroke-width="0.5"/>
  <defs><linearGradient id="brand-grad" x1="0" y1="0" x2="44" y2="44"><stop stop-color="#3b82f6"/><stop offset="1" stop-color="#1d4ed8"/></linearGradient></defs>
</svg>
        </div>
        <span class="logo-text">知源</span>
      </div>

      <!-- 搜索框 -->
      <div class="search-box">
        <el-input
          v-model="searchQuery"
          placeholder="搜索文档..."
          :prefix-icon="Search"
          size="small"
          clearable
          @clear="searchResults = []"
          @keyup.enter="handleSearch"
        />
        <!-- 搜索结果下拉 -->
        <div v-if="searchResults.length > 0" class="search-results">
          <div v-for="r in searchResults" :key="r.id" class="search-item" @click="goToDoc(r)">
            <el-tag size="small" :type="getTagType(r.file_type)" style="margin-right: 6px;">{{ r.file_type || 'text' }}</el-tag>
            <div class="search-item-text">
              <div class="search-item-title">{{ r.title }}</div>
              <div class="search-item-preview">{{ r.content_preview }}</div>
            </div>
          </div>
        </div>
      </div>

      <el-menu
        :default-active="currentRoute"
        class="aside-menu"
        @select="handleMenuSelect"
      >
        <el-menu-item index="/dashboard">
          <el-icon><HomeFilled /></el-icon>
          <span>首页</span>
        </el-menu-item>
        <el-menu-item index="/knowledge">
          <el-icon><Folder /></el-icon>
          <span>知识库</span>
        </el-menu-item>
        <el-menu-item index="ai-chat">
          <el-icon><ChatDotRound /></el-icon>
          <span>AI 助手</span>
        </el-menu-item>
        <el-menu-item index="/profile">
          <el-icon><User /></el-icon>
          <span>个人设置</span>
        </el-menu-item>
      </el-menu>

      <div class="aside-footer">
        <div class="user-info" v-if="user">
          <el-avatar :size="32" :src="avatarUrl" icon="UserFilled" :style="{ background: '#3b82f6' }" />
          <div class="user-text">
            <span class="user-name">{{ user.nickname || user.username }}</span>
            <span class="user-role">管理员</span>
          </div>
        </div>
        <div class="footer-actions">
          <el-tooltip content="退出登录" placement="top">
            <el-button text :icon="SwitchButton" @click="handleLogout" style="color: #999; font-size: 16px;" />
          </el-tooltip>
        </div>
      </div>
    </el-aside>

    <!-- 右侧内容 -->
    <el-container>
      <el-main class="app-main">
        <router-view />
      </el-main>
      <ChatPanel />
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, ref, watch, onMounted, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  HomeFilled, Folder, User, UserFilled,
  SwitchButton, Search, ChatDotRound,
  Operation
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { systemApi } from '../api/index.js'
import ChatPanel from './ChatPanel.vue'

const route = useRoute()
const router = useRouter()
const currentRoute = computed(() => route.path)

const user = ref(JSON.parse(localStorage.getItem('zhiyuan_user') || 'null'))
const searchQuery = ref('')
const searchResults = ref([])
const isMobile = ref(window.innerWidth <= 768)
const mobileMenuOpen = ref(false)


const avatarUrl = computed(() => {
  const u = JSON.parse(localStorage.getItem('zhiyuan_user') || '{}')
  return u.avatar ? `${window.location.protocol}//${window.location.hostname}:${window.location.port}${u.avatar}` : ''
})

// 移动端检测
const checkMobile = () => {
  isMobile.value = window.innerWidth <= 768
  if (!isMobile.value) mobileMenuOpen.value = false
}
onMounted(() => window.addEventListener('resize', checkMobile))
onBeforeUnmount(() => window.removeEventListener('resize', checkMobile))

// 监听用户信息更新
watch(() => localStorage.getItem('zhiyuan_user'), () => {
  user.value = JSON.parse(localStorage.getItem('zhiyuan_user') || 'null')
})

const getTagType = (ft) => {
  if (!ft || ft === 'md' || ft === 'txt') return 'info'
  if (ft === 'pdf') return 'danger'
  if (ft === 'docx') return 'success'
  return 'info'
}

const handleSearch = async () => {
  if (!searchQuery.value.trim()) return
  try {
    searchResults.value = await systemApi.search(searchQuery.value)
  } catch (e) {
    console.error(e)
  }
}

const goToDoc = (doc) => {
  searchQuery.value = ''
  searchResults.value = []
  router.push('/knowledge')
}

const handleMenuSelect = (index) => {
  if (index === 'ai-chat') {
    window.dispatchEvent(new CustomEvent('toggle-ai-chat'))
    // 保持当前路由不变（ai-chat 不是实际路由）
  } else {
    router.push(index)
  }
}

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定退出登录吗？', '退出确认')
    localStorage.removeItem('zhiyuan_token')
    localStorage.removeItem('zhiyuan_user')
    user.value = null
    ElMessage.success('已退出登录')
    router.push('/login')
  } catch { /* 取消 */ }
}
</script>

<style scoped>
.app-aside {
  background: var(--sidebar-bg);
  border-right: 1px solid var(--border-color);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.logo {
  height: 60px;
  display: flex;
  align-items: center;
  padding: 0 20px;
  gap: 10px;
  cursor: pointer;
  border-bottom: 1px solid var(--border-color);
}
.logo-icon {
  width: 34px; height: 34px; border-radius: 10px;
  background: linear-gradient(135deg, #3b82f6, #1d4ed8);
  display: flex; align-items: center; justify-content: center;
}
.logo-text {
  font-size: 20px; font-weight: 700;
  background: linear-gradient(135deg, #3b82f6, #1d4ed8);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.search-box {
  padding: 12px 16px; position: relative;
}
.search-results {
  position: absolute; top: 52px; left: 12px; right: 12px;
  background: var(--bg-secondary); border-radius: 8px;
  box-shadow: 0 8px 24px rgba(0,0,0,0.12);
  z-index: 100; max-height: 300px; overflow-y: auto;
}
.search-item {
  display: flex; align-items: flex-start;
  padding: 10px 12px; cursor: pointer; gap: 6px;
  border-bottom: 1px solid var(--border-light);
}
.search-item:last-child { border-bottom: none; }
.search-item:hover { background: #f5f7fa; }
.search-item-text { flex: 1; overflow: hidden; }
.search-item-title { font-size: 13px; font-weight: 500; }
.search-item-preview {
  font-size: 11px; color: #999;
  overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
}

.aside-menu {
  flex: 1;
  border-right: none;
  padding: 8px;
}
.aside-menu :deep(.el-menu-item) {
  border-radius: 8px; margin-bottom: 2px;
  height: 44px; line-height: 44px;
}
.aside-menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(135deg, #e8ecf5, #d6e0f5);
  color: #3b82f6;
  font-weight: 500;
}

.aside-footer {
  padding: 12px 16px;
  border-top: 1px solid var(--border-color);
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.user-info {
  display: flex; align-items: center; gap: 8px; overflow: hidden; flex: 1;
}
.user-text {
  display: flex; flex-direction: column; overflow: hidden;
}
.user-name {
  font-size: 13px; color: #333; font-weight: 500;
  overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
}
.user-role {
  font-size: 11px; color: #999;
}
.footer-actions { display: flex; gap: 2px; }
.app-main {
  background: var(--bg-color);
  padding: 28px;
  overflow-y: auto;
}

/* ===== 移动端响应式 ===== */
.mobile-header {
  display: none;
}
.mobile-overlay {
  display: none;
}
@media (max-width: 768px) {
  .mobile-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 8px 12px;
    background: var(--sidebar-bg);
    border-bottom: 1px solid var(--border-color);
    position: sticky;
    top: 0;
    z-index: 100;
    height: 50px;
  }
  .mobile-logo {
    display: flex;
    align-items: center;
    gap: 8px;
    cursor: pointer;
  }
  .mobile-logo-icon {
    width: 28px; height: 28px; border-radius: 6px;
    background: linear-gradient(135deg, #3b82f6, #1d4ed8);
    display: flex; align-items: center; justify-content: center;
  }
  .mobile-logo-text {
    font-size: 16px; font-weight: 700;
    background: linear-gradient(135deg, #3b82f6, #1d4ed8);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
  }
  .mobile-overlay {
    display: block;
    position: fixed;
    top: 0; left: 0; right: 0; bottom: 0;
    background: rgba(0,0,0,0.5);
    z-index: 199;
  }
  .app-aside {
    position: fixed !important;
    top: 0;
    left: -280px !important;
    height: 100vh !important;
    z-index: 200;
    transition: left 0.3s ease;
    width: 260px !important;
  }
  .app-aside.mobile-show {
    left: 0 !important;
  }
  .app-main {
    padding: 16px !important;
  }
}
</style>
