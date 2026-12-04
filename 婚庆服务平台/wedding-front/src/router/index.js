import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', name: 'home', component: () => import('../views/Home.vue') },
  { path: '/login', name: 'login', component: () => import('../views/Login.vue') },
  { path: '/register', name: 'register', component: () => import('../views/Register.vue') },
  { path: '/forget', name: 'forget', component: () => import('../views/ForgetPassword.vue') },
  { path: '/package', name: 'packageList', component: () => import('../views/PackageList.vue') },
  { path: '/package/:id', name: 'packageDetail', component: () => import('../views/PackageDetail.vue') },
  { path: '/case', name: 'caseList', component: () => import('../views/CaseList.vue') },
  { path: '/case/:id', name: 'caseDetail', component: () => import('../views/CaseDetail.vue') },
  { path: '/ai/recommend', name: 'aiRecommend', component: () => import('../views/AiRecommend.vue'), meta: { requiresAuth: true } },
  { path: '/knowledge/chat', name: 'knowledgeChat', component: () => import('../views/KnowledgeChat.vue'), meta: { requiresAuth: true } },
  { path: '/profile', name: 'profile', component: () => import('../views/Profile.vue'), meta: { requiresAuth: true } },
  { path: '/mybook', name: 'myBook', component: () => import('../views/MyBook.vue'), meta: { requiresAuth: true } },
  { path: '/mycollect', name: 'myCollect', component: () => import('../views/MyCollect.vue'), meta: { requiresAuth: true } },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 登录守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('wedding_token')
  if (to.meta.requiresAuth && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
