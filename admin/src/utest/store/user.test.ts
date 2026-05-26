/**
 * 用户状态管理单元测试
 * 测试Pinia用户store的login和logout方法是否正确更新状态
 */
import { describe, it, expect, vi } from 'vitest'
import { createPinia, setActivePinia } from 'pinia'

/** Mock请求实例，模拟登录接口返回测试数据 */
vi.mock('@/api/request', () => ({
  default: {
    post: vi.fn().mockResolvedValue({
      data: { token: 'test-token', adminInfo: { username: 'admin' } }, // Mock登录响应数据
    }),
  },
}))

import { useUserStore } from '@/store/user'

describe('user store', () => {
  /** 测试login方法：登录后应正确设置token和adminInfo */
  it('login should set token and adminInfo', async () => {
    setActivePinia(createPinia()) // 创建新的Pinia实例
    const store = useUserStore()
    await store.login('admin', '123456') // 执行登录
    expect(store.token).toBe('test-token') // 验证令牌已设置
    expect(store.adminInfo.username).toBe('admin') // 验证管理员信息已设置
  })

  /** 测试logout方法：登出后应清空token和adminInfo */
  it('logout should clear token and adminInfo', () => {
    setActivePinia(createPinia()) // 创建新的Pinia实例
    const store = useUserStore()
    store.token = 'test-token' // 手动设置令牌
    store.adminInfo = { username: 'admin' } // 手动设置管理员信息
    store.logout() // 执行登出
    expect(store.token).toBe('') // 验证令牌已清空
    expect(store.adminInfo).toEqual({}) // 验证管理员信息已清空
  })
})
