import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'home',
      component: () => import('../views/Homepage.vue')
    },
    {
      path: '/login',
      name: 'login',
      component: () => import('../views/LoginView.vue')
    },
    {
      path: '/admin',
      name: 'admin',
      component: () => import('../views/AdminLayout.vue'),
      children: [
        {
          path: 'dashboard',
          name: 'dashboard',
          component: () => import('../views/DashboardView.vue')
        },
        {
          path: 'user',
          name: 'user',
          component: () => import('../views/UserManageView.vue')
        },
        {
          path: 'news',
          name: 'news',
          component: () => import('../views/NewsManageView.vue')
        },
        {
          path: 'check',
          name: 'check',
          component: () => import('../views/NewsCheckView.vue')
        },
        {
          path: 'statistics',
          name: 'statistics',
          component: () => import('../views/StatisticsView.vue')
        },
        {
          path: 'operationLog',
          name: 'operationLog',
          component: () => import('../views/OperationLogView.vue')
        }
      ]
    },
    {
      path: '/reporter',
      name: 'reporter',
      component: () => import('../views/ReporterLayout.vue'),
      children: [
        {
          path: 'news',
          name: 'reporter-news',
          component: () => import('../views/NewsManageView.vue')
        },
        {
          path: 'add',
          name: 'add-news',
          component: () => import('../views/AddNewsView.vue')
        },
        {
          path: 'edit/:id',
          name: 'edit-news',
          component: () => import('../views/EditNewsView.vue')
        }
      ]
    },
    {
      path: '/category/:categoryName',
      name: 'category',
      component: () => import('../views/CategoryView.vue')
    },
    {
      path: '/news/:id',
      name: 'news-detail',
      component: () => import('../views/NewsDetailView.vue')
    }
  ]
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  
  // 公开页面：首页、栏目、详情、登录页 - 不需要登录
  const publicPaths = ['/', '/home', '/login', '/category', '/news']
  const isPublicPath = publicPaths.some(path => to.path === path || to.path.startsWith(path + '/'))
  
  if (isPublicPath) {
    // 如果是登录页且已登录，跳转到数据统计（管理员）或我的新闻（记者）
    if (to.path === '/login' && token) {
      if (user.role === 'admin') {
        next('/admin/statistics')
      } else {
        next('/reporter/news')
      }
      return
    }
    // 其他公开页面直接放行
    next()
    return
  }
  
  // 后台管理页面需要登录
  if (!token) {
    next('/login')
    return
  }
  
  // 权限控制
  if (to.path.startsWith('/admin') && user.role !== 'admin') {
    next('/reporter/news')
    return
  }
  
  if (to.path.startsWith('/reporter') && user.role === 'admin') {
    next('/admin/statistics')
    return
  }
  
  next()
})

export default router

