import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/login', name: 'login', component: () => import('../views/Login.vue') },
  {
    path: '/',
    component: () => import('../layout/index.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'dashboard', component: () => import('../views/Dashboard.vue'), meta: { title: '数据看板' } },
      { path: 'user', name: 'user', component: () => import('../views/UserManage.vue'), meta: { title: '用户管理' } },
      { path: 'package', name: 'package', component: () => import('../views/PackageManage.vue'), meta: { title: '婚庆套餐管理' } },
      { path: 'case', name: 'case', component: () => import('../views/CaseManage.vue'), meta: { title: '婚礼案例管理' } },
      { path: 'book', name: 'book', component: () => import('../views/BookManage.vue'), meta: { title: '预约订单管理' } },
      { path: 'knowledge', name: 'knowledge', component: () => import('../views/KnowledgeManage.vue'), meta: { title: '备婚知识库' } },
      { path: 'banner', name: 'banner', component: () => import('../views/BannerManage.vue'), meta: { title: '轮播图管理' } },
      { path: 'log', name: 'log', component: () => import('../views/LogManage.vue'), meta: { title: '操作审计日志' } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/dashboard' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 登录守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('admin_token')
  if (to.path !== '/login' && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
