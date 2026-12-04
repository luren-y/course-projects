import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/dashboard'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('../views/Dashboard.vue'),
    meta: { title: '首页', requiresAuth: true }
  },
  {
    path: '/knowledge',
    name: 'KnowledgeBase',
    component: () => import('../views/KnowledgeBase.vue'),
    meta: { title: '知识库', requiresAuth: true }
  },
  {
    path: '/knowledge/:id/documents',
    name: 'Documents',
    component: () => import('../views/Documents.vue'),
    meta: { title: '文档列表', requiresAuth: true }
  },
  {
    path: '/knowledge/:id/videos',
    name: 'Videos',
    component: () => import('../views/Videos.vue'),
    meta: { title: '视频学习', requiresAuth: true }
  },
  {
    path: '/knowledge/:kbId/documents/:docId',
    name: 'DocumentDetail',
    component: () => import('../views/DocumentDetail.vue'),
    meta: { title: '文档详情', requiresAuth: true }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('../views/Profile.vue'),
    meta: { title: '个人设置', requiresAuth: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫：未登录跳转到登录页
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('zhiyuan_token')
  if (to.meta.requiresAuth && !token) {
    next('/login')
  } else {
    // 已登录但访问登录/注册页，跳转到首页
    if (token && (to.name === 'Login' || to.name === 'Register')) {
      next('/dashboard')
    } else {
      next()
    }
  }
})

export default router
