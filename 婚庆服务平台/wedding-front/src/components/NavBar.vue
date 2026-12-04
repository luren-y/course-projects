<template>
  <header class="navbar">
    <div class="nav-inner">
      <router-link to="/" class="logo">囍 婚庆服务平台</router-link>
      <nav class="nav-links" :class="{ open: menuOpen }">
        <router-link to="/">首页</router-link>
        <router-link to="/package">婚庆套餐</router-link>
        <router-link to="/case">婚礼案例</router-link>
        <router-link to="/ai/recommend">AI智能推荐</router-link>
        <router-link to="/knowledge/chat">备婚问答</router-link>
        <template v-if="userStore.isLogin">
          <router-link to="/mybook">我的预约</router-link>
          <router-link to="/mycollect">我的收藏</router-link>
          <router-link to="/profile">个人中心</router-link>
          <a href="javascript:;" @click="handleLogout">退出</a>
        </template>
        <template v-else>
          <router-link to="/login">登录</router-link>
          <router-link to="/register">注册</router-link>
        </template>
      </nav>
      <button class="nav-toggle" @click="menuOpen = !menuOpen">☰</button>
    </div>
  </header>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { showToast } from '../api/request'

const userStore = useUserStore()
const router = useRouter()
const menuOpen = ref(false)

function handleLogout() {
  userStore.logout()
  showToast('已退出登录')
  router.push('/')
}
</script>

<style scoped>
.navbar {
  background: #fff;
  box-shadow: 0 2px 8px rgba(216, 112, 147, 0.1);
  position: sticky;
  top: 0;
  z-index: 100;
}
.nav-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 16px;
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  position: relative;
}
.logo {
  font-size: 20px;
  font-weight: 700;
  color: var(--primary-dark);
}
.nav-links {
  display: flex;
  align-items: center;
  gap: 4px;
}
.nav-links a {
  padding: 8px 12px;
  border-radius: 8px;
  font-size: 14px;
  color: var(--text-main);
  transition: all 0.2s;
}
.nav-links a:hover {
  background: var(--primary-light);
  color: var(--primary-dark);
}
.nav-links a.router-link-active {
  color: var(--primary-dark);
  font-weight: 600;
}
.nav-toggle {
  display: none;
  background: none;
  border: none;
  font-size: 22px;
  cursor: pointer;
  color: var(--text-main);
}
/* 窄屏菜单:未点☰时必须收起,否则绝对定位的菜单会盖住页面内容 */
@media (max-width: 768px) {
  .nav-links {
    display: none;
    flex-direction: column;
    position: absolute;
    top: 56px;
    left: 0;
    right: 0;
    background: #fff;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
    padding: 10px 0;
  }
  .nav-links.open {
    display: flex;
  }
  .nav-links a {
    padding: 12px 20px;
  }
  .nav-toggle {
    display: block;
  }
}
</style>
