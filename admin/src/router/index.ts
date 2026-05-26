/**
 * 路由配置文件
 * 定义后台管理系统的所有页面路由，包括登录页和需鉴权的业务页面
 */
import { createRouter, createWebHistory } from 'vue-router'
import { getToken } from '@/utils/auth' // 获取本地存储的令牌

/** 路由表定义 */
const routes = [
  {
    /** 登录页路由 - 不需要鉴权 */
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
  },
  {
    /** 主布局路由 - 包含侧边栏和顶栏的布局容器 */
    path: '/',
    component: () => import('@/views/layout/index.vue'),
    /** 默认重定向到仪表盘 */
    redirect: '/dashboard',
    /** 路由守卫：未登录则跳转到登录页 */
    beforeEnter: (_to: any, _from: any, next: any) => {
      if (!getToken()) {
        next('/login') // 无令牌，跳转登录
      } else {
        next() // 有令牌，放行
      }
    },
    /** 子路由 - 在主布局内渲染的业务页面 */
    children: [
      {
        /** 仪表盘 - 数据概览 */
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '仪表盘' },
      },
      {
        /** 用户管理 - 查看和封禁用户 */
        path: 'user',
        name: 'User',
        component: () => import('@/views/user/index.vue'),
        meta: { title: '用户管理' },
      },
      {
        /** 伴宠师审核 - 审核伴宠师资质 */
        path: 'sitter',
        name: 'Sitter',
        component: () => import('@/views/sitter/index.vue'),
        meta: { title: '伴宠师审核' },
      },
      {
        /** 订单管理 - 查看订单列表和状态 */
        path: 'order',
        name: 'Order',
        component: () => import('@/views/order/index.vue'),
        meta: { title: '订单管理' },
      },
      {
        /** 视频管理 - 管理用户上传的视频 */
        path: 'video',
        name: 'Video',
        component: () => import('@/views/video/index.vue'),
        meta: { title: '视频管理' },
      },
      {
        /** 财务管理 - 查看收支和处理提现 */
        path: 'finance',
        name: 'Finance',
        component: () => import('@/views/finance/index.vue'),
        meta: { title: '财务管理' },
      },
    ],
  },
]

/** 创建路由实例，使用HTML5 History模式 */
const router = createRouter({
  history: createWebHistory(),
  routes,
})

export default router
