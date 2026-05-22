import Vue from 'vue'
import VueRouter from 'vue-router'
import { hasAnyRole } from '@/utils/permission'

Vue.use(VueRouter)

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录', noAuth: true }
  },
  {
    path: '/',
    redirect: '/dashboard'
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('../views/Dashboard.vue'),
    meta: { title: '月度看板' }
  },
  {
    path: '/review',
    name: 'Review',
    component: () => import('../views/Review.vue'),
    meta: { title: '评审统计' }
  },
  {
    path: '/training',
    name: 'Training',
    component: () => import('../views/Training.vue'),
    meta: { title: '转培上报' }
  },
  {
    path: '/experimenter',
    name: 'Experimenter',
    component: () => import('../views/Experimenter.vue'),
    meta: { title: '体验官管理' }
  },
  {
    path: '/workorder',
    name: 'WorkOrder',
    component: () => import('../views/WorkOrder.vue'),
    meta: { title: '需求提单' }
  },
  {
    path: '/model-config',
    name: 'ModelConfig',
    component: () => import('../views/ModelConfig.vue'),
    meta: { title: '大模型设置', roles: ['SYSTEM_ADMIN'] }
  },
  {
    path: '/agent-config',
    name: 'AgentConfig',
    component: () => import('../views/AgentConfig.vue'),
    meta: { title: '智能体参数', roles: ['SYSTEM_ADMIN'] }
  },
  {
    path: '/workload/requirement',
    name: 'RequirementManage',
    component: () => import('../views/workload/RequirementManage.vue'),
    meta: { title: '需求管理', roles: ['DEVELOPER_ADMIN', 'SYSTEM_ADMIN'] }
  },
  {
    path: '/workload/todo',
    name: 'WorkloadTodo',
    component: () => import('../views/workload/WorkloadTodo.vue'),
    meta: { title: '我的待办', roles: ['PRODUCT_MANAGER', 'SYSTEM_ADMIN'] }
  },
  {
    path: '/user-manage',
    name: 'UserManage',
    component: () => import('../views/UserManage.vue'),
    meta: { title: '用户管理', roles: ['SYSTEM_ADMIN'] }
  }
]

const router = new VueRouter({
  routes
})

router.beforeEach((to, from, next) => {
  if (to.meta.title) {
    document.title = to.meta.title + ' - 一线体验官专项数据分析系统'
  }

  const token = localStorage.getItem('yxtyg_token')

  if (to.path === '/login') {
    if (token) {
      next('/dashboard')
    } else {
      next()
    }
    return
  }

  if (!token && !to.meta.noAuth) {
    next('/login')
    return
  }

  if (to.meta.roles && !hasAnyRole(to.meta.roles)) {
    setTimeout(() => {
      if (Vue.prototype.$message) {
        Vue.prototype.$message.warning('暂无权限访问该页面')
      }
    }, 0)
    next('/dashboard')
    return
  }

  next()
})

export default router
