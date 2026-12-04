<template>
  <router-view v-if="isAuthPage" />
  <AppLayout v-else />
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import AppLayout from './components/AppLayout.vue'

const route = useRoute()
const isAuthPage = computed(() => {
  return route.name === 'Login' || route.name === 'Register'
})

// 清空可能的暗色主题残留
onMounted(() => {
  document.documentElement.classList.remove('dark')
  document.documentElement.removeAttribute('data-theme')
  localStorage.removeItem('zhiyuan_theme')
})
</script>

<style>
/* ===== 全局重置 ===== */
* { margin: 0; padding: 0; box-sizing: border-box; }
html, body, #app { height: 100%; font-family: 'Microsoft YaHei', -apple-system, sans-serif; }

/* ===== 亮色模式（默认） ===== */
:root {
  --bg-primary: #f5f7fa;
  --bg-secondary: #ffffff;
  --bg-tertiary: #fafafa;
  --text-primary: #1a1a2e;
  --text-secondary: #666666;
  --text-tertiary: #999999;
  --border-color: #e8e8e8;
  --border-light: #f0f0f0;
  --shadow-sm: 0 1px 3px rgba(0,0,0,0.04);
  --shadow-md: 0 4px 12px rgba(0,0,0,0.06);
  --shadow-lg: 0 8px 24px rgba(0,0,0,0.08);
  --hover-bg: #f5f7fa;
  --card-bg: #ffffff;
  --sidebar-bg: #ffffff;
  --header-bg: #ffffff;
}


/* ===== 主题切换过渡（仅根级别，避免子元素闪烁） ===== */
html {
  transition: background-color 0.3s ease, color 0.3s ease;
}
html .el-card,
html .el-menu,
html .el-dialog,
html .el-message-box,
html .el-dropdown-menu {
  transition: background-color 0.3s ease, border-color 0.3s ease;
}
/* 图标和小型元素不参与过渡，避免闪烁 */
html .el-icon,
html .el-tag,
html .el-button,
html [class*="el-icon"],
html .stat-icon,
html .kb-icon,
html .logo-icon {
  transition: none !important;
}

/* ===== 移动端响应式 ===== */
@media (max-width: 768px) {
  html, body { overflow-x: hidden; }

  /* 修复 Element Plus 对话框在移动端过宽 */
  .el-dialog {
    --el-dialog-width: 92% !important;
    max-width: 92% !important;
  }

  /* 修复表格等组件在小屏溢出 */
  .el-table { display: block; overflow-x: auto; }

  /* 卡片间距调整 */
  .el-card { margin-bottom: 12px; }

  /* 修复 el-container 在小屏上的问题 */
  .el-container { height: auto !important; min-height: 100vh; }
}

/* ===== PWA 安全区域适配 ===== */
@supports (padding-top: env(safe-area-inset-top)) {
  body { padding-top: env(safe-area-inset-top); padding-bottom: env(safe-area-inset-bottom); }
}
</style>
