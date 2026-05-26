/**
 * Pinia用户状态管理
 * 管理管理员登录态（令牌）和个人信息，提供登录/登出操作
 */
import { defineStore } from 'pinia'
import { ref } from 'vue'
import { setToken, removeToken } from '@/utils/auth' // 令牌本地存储操作
import request from '@/api/request' // HTTP请求实例

export const useUserStore = defineStore('user', () => {
  /** JWT令牌 - 用于接口鉴权 */
  const token = ref('')
  /** 管理员信息 - 包含用户名等基本信息 */
  const adminInfo = ref<Record<string, any>>({})

  /**
   * 管理员登录
   * 调用后端登录接口，保存令牌和管理员信息到状态和本地存储
   * @param username - 用户名
   * @param password - 密码
   */
  const login = async (username: string, password: string) => {
    const res = await request.post('/admin/login', { username, password })
    token.value = res.data.token // 保存令牌到状态
    adminInfo.value = res.data.adminInfo // 保存管理员信息到状态
    setToken(res.data.token) // 持久化令牌到localStorage
  }

  /**
   * 管理员登出
   * 清除状态中的令牌和管理员信息，移除本地存储的令牌
   */
  const logout = () => {
    token.value = '' // 清空令牌
    adminInfo.value = {} // 清空管理员信息
    removeToken() // 移除本地存储的令牌
  }

  return { token, adminInfo, login, logout }
})
