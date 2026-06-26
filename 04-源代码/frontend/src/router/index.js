import { createRouter, createWebHashHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { public: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { public: true }
  },
  {
    path: '/',
    name: 'Layout',
    component: () => import('@/views/Layout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'interview/start',
        name: 'InterviewStart',
        component: () => import('@/views/interview/InterviewStart.vue'),
        meta: { title: '开始面试' }
      },
      {
        path: 'interview/chat/:id',
        name: 'InterviewChat',
        component: () => import('@/views/interview/InterviewChat.vue'),
        meta: { title: '面试中' }
      },
      {
        path: 'report/:id',
        name: 'Report',
        component: () => import('@/views/report/Report.vue'),
        meta: { title: '评估报告' }
      },
      {
        path: 'improve/history',
        name: 'History',
        component: () => import('@/views/improve/History.vue'),
        meta: { title: '面试历史' }
      },
      {
        path: 'improve/growth',
        name: 'Growth',
        component: () => import('@/views/improve/Growth.vue'),
        meta: { title: '成长曲线' }
      },
      {
        path: 'improve/weakness',
        name: 'Weakness',
        component: () => import('@/views/improve/Weakness.vue'),
        meta: { title: '薄弱点诊断' }
      },
      {
        path: 'admin/questions',
        name: 'AdminQuestions',
        component: () => import('@/views/admin/Questions.vue'),
        meta: { title: '题库管理', admin: true }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  
  if (!to.meta.public && !userStore.token) {
    next('/login')
    return
  }
  
  if (to.meta.admin && userStore.userInfo?.role !== 1) {
    next('/dashboard')
    return
  }
  
  next()
})

export default router
