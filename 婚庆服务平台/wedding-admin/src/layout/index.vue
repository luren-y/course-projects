<template>
  <el-container class="layout">
    <el-aside width="210px" class="aside">
      <div class="logo">囍 婚庆管理后台</div>
      <el-menu
        :default-active="activeMenu"
        router
        background-color="#2b2b3a"
        text-color="#c8c8d0"
        active-text-color="#e8a0bf"
      >
        <el-menu-item index="/dashboard"><el-icon><DataLine /></el-icon>数据看板</el-menu-item>
        <el-menu-item index="/user"><el-icon><User /></el-icon>用户管理</el-menu-item>
        <el-menu-item index="/package"><el-icon><Present /></el-icon>婚庆套餐管理</el-menu-item>
        <el-menu-item index="/case"><el-icon><Picture /></el-icon>婚礼案例管理</el-menu-item>
        <el-menu-item index="/book"><el-icon><Tickets /></el-icon>预约订单管理</el-menu-item>
        <el-menu-item index="/knowledge"><el-icon><Reading /></el-icon>备婚知识库</el-menu-item>
        <el-menu-item index="/banner"><el-icon><Monitor /></el-icon>轮播图管理</el-menu-item>
        <el-menu-item index="/log"><el-icon><Document /></el-icon>操作审计日志</el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <span class="page-title">{{ currentTitle }}</span>
        <div class="user-area">
          <span class="admin-name">{{ adminInfo?.nickname || adminInfo?.username || '管理员' }}</span>
          <el-button size="small" @click="handleLogout">退出登录</el-button>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAdminStore } from '../stores/admin'
import { ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const adminStore = useAdminStore()

const activeMenu = computed(() => route.path)
const currentTitle = computed(() => route.meta?.title || '')

onMounted(() => {
  adminStore.fetchInfo()
})

async function handleLogout() {
  await ElMessageBox.confirm('确定退出登录吗?', '提示', { type: 'warning' })
  adminStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.layout {
  height: 100vh;
}
.aside {
  background: #2b2b3a;
}
.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #e8a0bf;
  font-size: 17px;
  font-weight: 700;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}
.aside :deep(.el-menu) {
  border-right: none;
}
.header {
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.05);
}
.page-title {
  font-size: 16px;
  font-weight: 600;
}
.user-area {
  display: flex;
  align-items: center;
  gap: 12px;
}
.admin-name {
  font-size: 14px;
  color: #606266;
}
.main {
  background: #f5f7fa;
}
</style>
