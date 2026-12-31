import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/login', name: 'Login', component: () => import('../views/Login.vue') },
  {
    path: '/',
    component: () => import('../layout/Layout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('../views/Dashboard.vue'), meta: { title: '工作台' } },
      { path: 'case', name: 'Case', component: () => import('../views/Case.vue'), meta: { title: '案件管理' } },
      { path: 'client', name: 'Client', component: () => import('../views/Client.vue'), meta: { title: '客户管理' } },
      { path: 'lawyer', name: 'Lawyer', component: () => import('../views/Lawyer.vue'), meta: { title: '律师管理' } },
      { path: 'document', name: 'Document', component: () => import('../views/Document.vue'), meta: { title: '案件文档' } },
      { path: 'task', name: 'Task', component: () => import('../views/Task.vue'), meta: { title: '任务日程' } },
      { path: 'fee', name: 'Fee', component: () => import('../views/Fee.vue'), meta: { title: '费用管理' } },
      { path: 'user', name: 'User', component: () => import('../views/User.vue'), meta: { title: '用户管理' } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/dashboard' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫：未登录跳转登录页
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path !== '/login' && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
