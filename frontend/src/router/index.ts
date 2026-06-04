import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import { useUserStore } from '@/store/modules/user'

/** 静态路由 */
export const constantRoutes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', requiresAuth: false },
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/register/index.vue'),
    meta: { title: '注册', requiresAuth: false },
  },
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/home/index.vue'),
    meta: { title: '首页', requiresAuth: false },
  },
  {
    path: '/portal',
    component: () => import('@/views/layout/index.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/portal/dashboard/index.vue'),
        meta: { title: '工作台', requiresAuth: true },
      },
      {
        path: 'notifications',
        name: 'Notifications',
        component: () => import('@/views/portal/notifications/index.vue'),
        meta: { title: '消息中心', requiresAuth: true },
      },
      {
        path: 'dramas',
        name: 'Dramas',
        component: () => import('@/views/portal/dramas/index.vue'),
        meta: { title: '短剧管理', requiresAuth: true },
      },
      {
        path: 'submissions',
        name: 'Submissions',
        component: () => import('@/views/portal/submissions/index.vue'),
        meta: { title: '剧本投稿', requiresAuth: true }
      },
      {
        path: 'submissions/upload',
        name: 'SubmissionsUpload',
        component: () => import('@/views/portal/submissions/upload.vue'),
        meta: { title: '投递剧本', requiresAuth: true }
      },
      {
        path: 'dramas/upload',
        name: 'DramasUpload',
        component: () => import('@/views/portal/dramas/upload.vue'),
        meta: { title: '上传短剧', requiresAuth: true },
      },
      {
        path: 'settlement-data',
        name: 'SettlementData',
        component: () => import('@/views/portal/settlement-data/index.vue'),
        meta: { title: '结算数据', requiresAuth: true },
      },
      {
        path: 'contracts',
        name: 'Contracts',
        component: () => import('@/views/portal/contracts/index.vue'),
        meta: { title: '合同管理', requiresAuth: true },
      },
      {
        path: 'contracts/:id',
        name: 'ContractsDetail',
        component: () => import('@/views/portal/contracts/detail.vue'),
        meta: { title: '合同详情', requiresAuth: true },
      },
      {
        path: 'settlements',
        name: 'Settlements',
        component: () => import('@/views/portal/settlements/index.vue'),
        meta: { title: '我的结算', requiresAuth: true },
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/portal/profile/index.vue'),
        meta: { title: '个人中心', requiresAuth: true },
      },
    ],
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    redirect: '/',
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes: constantRoutes,
  scrollBehavior: () => ({ top: 0 }),
})

// 路由守卫
router.beforeEach(async (to, _from, next) => {
  const userStore = useUserStore()

  // 需要认证但未登录
  if (to.meta.requiresAuth && !userStore.token) {
    next('/')
    return
  }

  // 已登录访问登录/注册页或首页，重定向到工作台
  if (
    (to.path === '/login' || to.path === '/register' || to.path === '/') &&
    userStore.token
  ) {
    next('/portal/dashboard')
    return
  }

  // 已登录但未获取用户信息
  if (userStore.token && !userStore.userInfo) {
    try {
      await userStore.fetchUserInfo()
    } catch {
      userStore.doLogout()
      next('/')
      return
    }
  }

  if (to.path.startsWith('/portal/submissions') && userStore.userInfo?.memberType !== 'scriptwriter') {
    next('/portal/dashboard')
    return
  }

  if (to.meta.title) {
    document.title = `${to.meta.title} - ${import.meta.env.VITE_APP_TITLE}`
  }

  next()
})

export default router
