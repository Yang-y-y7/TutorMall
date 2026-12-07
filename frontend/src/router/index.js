import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

/** 常量路由：无需登录即可访问 */
export const constantRoutes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', public: true }
  },
  {
    path: '/404',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue'),
    meta: { title: '页面不存在', public: true }
  }
]

/**
 * 动态路由：登录后按 userType 过滤再 addRoute
 * roles: 1 家长（学生端），2 家教老师（老师端），3 管理员（管理端）
 */
export const asyncRoutes = [
  {
    path: '/parent',
    component: () => import('@/layout/ParentLayout.vue'),
    redirect: '/parent/home',
    meta: { roles: [1], title: '家长端' },
    children: [
      {
        path: 'home',
        name: 'ParentHome',
        component: () => import('@/views/parent/home.vue'),
        meta: { title: '首页', icon: 'HomeFilled' }
      },
      {
        path: 'teachers',
        name: 'ParentTeachers',
        component: () => import('@/views/parent/teacher/index.vue'),
        meta: { title: '找老师', icon: 'Search' }
      },
      {
        path: 'teachers/:id',
        name: 'ParentTeacherDetail',
        component: () => import('@/views/parent/teacher/detail.vue'),
        meta: { title: '老师主页', hidden: true }
      },
      {
        path: 'orders',
        name: 'ParentOrders',
        component: () => import('@/views/parent/order/index.vue'),
        meta: { title: '我的订单', icon: 'Tickets' }
      },
      {
        path: 'favorites',
        name: 'ParentFavorites',
        component: () => import('@/views/parent/favorite/index.vue'),
        meta: { title: '我的收藏', icon: 'Star' }
      },
      {
        path: 'reviews',
        name: 'ParentReviews',
        component: () => import('@/views/parent/review/index.vue'),
        meta: { title: '我的评价', icon: 'ChatDotRound' }
      },
      {
        path: 'messages',
        name: 'ParentMessages',
        component: () => import('@/views/common/message/index.vue'),
        meta: { title: '消息', icon: 'Bell' }
      },
      {
        path: 'students',
        name: 'ParentStudents',
        component: () => import('@/views/parent/student/index.vue'),
        meta: { title: '我的孩子', icon: 'User' }
      }
    ]
  },
  {
    path: '/teacher',
    component: () => import('@/layout/TeacherLayout.vue'),
    redirect: '/teacher/home',
    meta: { roles: [2], title: '老师端' },
    children: [
      {
        path: 'home',
        name: 'TeacherHome',
        component: () => import('@/views/teacher/home.vue'),
        meta: { title: '工作台', icon: 'HomeFilled' }
      },
      {
        path: 'orders',
        name: 'TeacherOrders',
        component: () => import('@/views/teacher/order/index.vue'),
        meta: { title: '接单与履约', icon: 'Tickets' }
      },
      {
        path: 'courses',
        name: 'TeacherCourses',
        component: () => import('@/views/teacher/course/index.vue'),
        meta: { title: '课程管理', icon: 'Reading' }
      },
      {
        path: 'schedules',
        name: 'TeacherSchedules',
        component: () => import('@/views/teacher/schedule/index.vue'),
        meta: { title: '排课', icon: 'Calendar' }
      },
      {
        path: 'profile',
        name: 'TeacherProfile',
        component: () => import('@/views/teacher/profile/index.vue'),
        meta: { title: '入驻资料', icon: 'Document' }
      },
      {
        path: 'messages',
        name: 'TeacherMessages',
        component: () => import('@/views/common/message/index.vue'),
        meta: { title: '消息', icon: 'Bell' }
      },
      {
        path: 'reviews',
        name: 'TeacherReviews',
        component: () => import('@/views/teacher/review/index.vue'),
        meta: { title: '评价与收入', icon: 'ChatDotRound' }
      }
    ]
  },
  {
    path: '/admin',
    component: () => import('@/layout/AdminLayout.vue'),
    redirect: '/admin/dashboard',
    meta: { roles: [3], title: '管理端' },
    children: [
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/dashboard/index.vue'),
        meta: { title: '数据看板', icon: 'DataLine' }
      },
      {
        path: 'users',
        name: 'AdminUsers',
        component: () => import('@/views/admin/user/index.vue'),
        meta: { title: '用户管理', icon: 'User' }
      },
      {
        path: 'reviews',
        name: 'AdminReviews',
        component: () => import('@/views/admin/review/index.vue'),
        meta: { title: '评价管理', icon: 'ChatDotRound' }
      },
      {
        path: 'teacher-audit',
        name: 'AdminTeacherAudit',
        component: () => import('@/views/admin/teacher-audit/index.vue'),
        meta: { title: '老师审核', icon: 'Stamp' }
      },
      {
        path: 'orders',
        name: 'AdminOrders',
        component: () => import('@/views/admin/order/index.vue'),
        meta: { title: '订单管理', icon: 'Tickets' }
      },
      {
        path: 'refunds',
        name: 'AdminRefunds',
        component: () => import('@/views/admin/refund/index.vue'),
        meta: { title: '退款审核', icon: 'RefreshLeft' }
      },
      {
        path: 'dict',
        name: 'AdminDict',
        component: () => import('@/views/admin/dict/index.vue'),
        meta: { title: '字典管理', icon: 'Collection' }
      },
      {
        path: 'logs',
        name: 'AdminLogs',
        component: () => import('@/views/admin/log/index.vue'),
        meta: { title: '操作日志', icon: 'Document' }
      },
      {
        path: 'messages',
        name: 'AdminMessages',
        component: () => import('@/views/common/message/index.vue'),
        meta: { title: '消息', icon: 'Bell' }
      }
    ]
  }
]

/** 不同角色的首页 */
export function homePathOf(userType) {
  switch (userType) {
    case 1:
      return '/parent/home'
    case 2:
      return '/teacher/home'
    case 3:
      return '/admin/dashboard'
    default:
      return '/login'
  }
}

/**
 * 取某个角色可访问的菜单（用于侧边栏渲染）
 * 动态路由 addRoute 后 router.options.routes 里没有它们，因此直接从配置过滤
 */
export function menuRoutesOf(userType) {
  return asyncRoutes
    .filter((route) => !route.meta?.roles || route.meta.roles.includes(userType))
    .flatMap((route) =>
      (route.children || [])
        .filter((child) => !child.meta?.hidden)
        .map((child) => ({
          path: child.path.startsWith('/') ? child.path : `${route.path}/${child.path}`,
          title: child.meta?.title || '',
          icon: child.meta?.icon || 'Menu'
        }))
    )
}

function filterRoutes(routes, userType) {
  return routes
    .filter((route) => !route.meta?.roles || route.meta.roles.includes(userType))
    .map((route) => ({
      ...route,
      children: route.children ? filterRoutes(route.children, userType) : undefined
    }))
}

const router = createRouter({
  history: createWebHistory(),
  routes: constantRoutes,
  scrollBehavior: () => ({ top: 0 })
})

router.beforeEach(async (to) => {
  const userStore = useUserStore()

  if (to.meta.public) {
    if (to.path === '/login' && userStore.token) {
      if (!userStore.userInfo) {
        try {
          await userStore.fetchUserInfo()
        } catch (e) {
          userStore.reset()
          return true
        }
      }
      return homePathOf(userStore.userType)
    }
    return true
  }

  if (!userStore.token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }

  // 首次进入：拉取用户信息 -> 生成该角色可访问的路由
  if (!userStore.routesLoaded) {
    try {
      await userStore.fetchUserInfo()
      filterRoutes(asyncRoutes, userStore.userType).forEach((route) => router.addRoute(route))
      router.addRoute({ path: '/:pathMatch(.*)*', redirect: '/404' })
      userStore.routesLoaded = true
      return { path: to.path, query: to.query, hash: to.hash, replace: true }
    } catch (e) {
      userStore.reset()
      return { path: '/login', query: { redirect: to.fullPath } }
    }
  }

  if (to.path === '/') {
    return homePathOf(userStore.userType)
  }
  if (to.meta.roles && !to.meta.roles.includes(userStore.userType)) {
    return homePathOf(userStore.userType)
  }
  return true
})

router.afterEach((to) => {
  const base = '家教预约管理系统'
  document.title = to.meta?.title ? `${to.meta.title} - ${base}` : base
})

export default router
