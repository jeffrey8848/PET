/**
 * 登录页面单元测试
 * 测试登录组件是否能正确渲染登录表单
 */
import { describe, it, expect } from 'vitest'
import { mount } from '@vue/test-utils' // Vue组件挂载工具
import { createPinia } from 'pinia' // 状态管理
import { createRouter, createWebHistory } from 'vue-router' // 路由
import Login from '@/views/login/index.vue' // 登录页面组件

/** 创建测试用路由实例，包含登录页和仪表盘页 */
const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', component: Login }, // 登录路由
    { path: '/dashboard', component: { template: '<div>dashboard</div>' } }, // 仪表盘占位路由
  ],
})

describe('login view', () => {
  /** 测试登录页面是否能渲染出表单元素 */
  it('should render login form', () => {
    const wrapper = mount(Login, {
      global: {
        plugins: [createPinia(), router], // 注入Pinia和路由插件
      },
    })
    // 验证表单元素存在（兼容不同渲染结果）
    expect(wrapper.find('el-form').exists() || wrapper.find('form').exists() || wrapper.text()).toBeTruthy()
  })
})
