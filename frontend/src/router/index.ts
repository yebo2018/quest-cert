import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/LoginView.vue'),
    meta: { requiresAuth: false },
  },
  {
    path: '/admin-login',
    name: 'AdminLogin',
    component: () => import('@/views/login/AdminLoginView.vue'),
    meta: { requiresAuth: false },
  },
  {
    path: '/',
    component: () => import('@/layouts/DefaultLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: '',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/DashboardView.vue'),
        meta: { title: '仪表盘' },
      },
      {
        path: 'admin/users',
        name: 'UserManagement',
        component: () => import('@/views/admin/UserManagement.vue'),
        meta: { title: '用户管理', roles: ['SUPER_ADMIN'] },
      },
      {
        path: 'admin/backup',
        name: 'DataBackup',
        component: () => import('@/views/admin/DataBackup.vue'),
        meta: { title: '数据备份', roles: ['SUPER_ADMIN'] },
      },
      {
        path: 'admin/pay-config',
        name: 'PayConfig',
        component: () => import('@/views/admin/PayConfig.vue'),
        meta: { title: '支付配置', roles: ['SUPER_ADMIN'] },
      },
      {
        path: 'question/bank',
        name: 'QuestionBank',
        component: () => import('@/views/question/QuestionBank.vue'),
        meta: { title: '题库管理', roles: ['SUPER_ADMIN', 'TEACHER'] },
      },
      {
        path: 'question/categories',
        name: 'CategoryManagement',
        component: () => import('@/views/question/CategoryManagement.vue'),
        meta: { title: '分类管理', roles: ['SUPER_ADMIN', 'TEACHER'] },
      },
      {
        path: 'paper/list',
        name: 'PaperList',
        component: () => import('@/views/paper/PaperList.vue'),
        meta: { title: '试卷管理', roles: ['SUPER_ADMIN', 'TEACHER'] },
      },
      {
        path: 'paper/compose',
        name: 'PaperCompose',
        component: () => import('@/views/paper/PaperCompose.vue'),
        meta: { title: '组卷', roles: ['SUPER_ADMIN', 'TEACHER'] },
      },
      {
        path: 'paper/preview/:id',
        name: 'PaperPreview',
        component: () => import('@/views/paper/PaperPreview.vue'),
        meta: { title: '试卷预览', roles: ['SUPER_ADMIN', 'TEACHER'] },
      },
      {
        path: 'exam/manage',
        name: 'ExamManagement',
        component: () => import('@/views/exam/ExamManagement.vue'),
        meta: { title: '考试管理', roles: ['SUPER_ADMIN', 'TEACHER'] },
      },
      {
        path: 'exam/list',
        name: 'ExamList',
        component: () => import('@/views/exam/ExamList.vue'),
        meta: { title: '我的考试' },
      },
      {
        path: 'exam/take/:recordId',
        name: 'ExamTake',
        component: () => import('@/views/exam/ExamTake.vue'),
        meta: { title: '在线考试' },
      },
      {
        path: 'exam/result/:recordId',
        name: 'ExamResult',
        component: () => import('@/views/exam/ExamResult.vue'),
        meta: { title: '考试结果' },
      },
      {
        path: 'exam/grading',
        name: 'GradingList',
        component: () => import('@/views/exam/GradingList.vue'),
        meta: { title: '阅卷管理', roles: ['SUPER_ADMIN', 'TEACHER'] },
      },
      {
        path: 'exam/grading/:recordId',
        name: 'GradingDetail',
        component: () => import('@/views/exam/GradingDetail.vue'),
        meta: { title: '阅卷评分', roles: ['SUPER_ADMIN', 'TEACHER'] },
      },
      {
        path: 'exam/statistics',
        name: 'ExamStatistics',
        component: () => import('@/views/exam/ExamStatistics.vue'),
        meta: { title: '考试统计', roles: ['SUPER_ADMIN', 'TEACHER'] },
      },
      {
        path: 'exam/my-records',
        name: 'MyRecords',
        component: () => import('@/views/exam/MyRecords.vue'),
        meta: { title: '我的成绩' },
      },
      {
        path: 'exam/wrong-questions',
        name: 'WrongQuestions',
        component: () => import('@/views/exam/WrongQuestions.vue'),
        meta: { title: '错题本' },
      },
      {
        path: 'payment/wallet',
        name: 'MyWallet',
        component: () => import('@/views/payment/MyWallet.vue'),
        meta: { title: '我的钱包' },
      },
      {
        path: 'payment/orders',
        name: 'OrderList',
        component: () => import('@/views/payment/OrderList.vue'),
        meta: { title: '我的订单' },
      },
      {
        path: 'finance/overview',
        name: 'FinanceOverview',
        component: () => import('@/views/finance/FinanceOverview.vue'),
        meta: { title: '财务总览', roles: ['SUPER_ADMIN', 'FINANCE'] },
      },
      {
        path: 'finance/orders',
        name: 'AllOrders',
        component: () => import('@/views/finance/AllOrders.vue'),
        meta: { title: '全部订单', roles: ['SUPER_ADMIN', 'FINANCE'] },
      },
      {
        path: 'finance/transactions',
        name: 'TransactionLog',
        component: () => import('@/views/finance/TransactionLog.vue'),
        meta: { title: '交易流水', roles: ['SUPER_ADMIN', 'FINANCE'] },
      },
      {
        path: 'finance/refund-audit',
        name: 'RefundAudit',
        component: () => import('@/views/finance/RefundAudit.vue'),
        meta: { title: '退款审核', roles: ['SUPER_ADMIN'] },
      },
      {
        path: 'exam/classes',
        name: 'ClassManagement',
        component: () => import('@/views/exam/ClassManagement.vue'),
        meta: { title: '班级管理', roles: ['SUPER_ADMIN', 'TEACHER'] },
      },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach(async (to, _from, next) => {
  const userStore = useUserStore()
  const requiresAuth = to.meta.requiresAuth !== false

  if (requiresAuth && !userStore.token) {
    next('/login')
    return
  }

  if (to.path === '/login' && userStore.token) {
    next('/')
    return
  }

  // 已登录但无用户信息，获取一次
  if (userStore.token && !userStore.userInfo.id) {
    await userStore.fetchUserInfo()
  }

  // 角色权限检查
  const requiredRoles = to.meta.roles as string[] | undefined
  if (requiredRoles && requiredRoles.length > 0) {
    const hasRole = requiredRoles.some((role) => userStore.hasRole(role))
    if (!hasRole) {
      next('/')
      return
    }
  }

  next()
})

export default router
