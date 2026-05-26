/**
 * 用户状态管理（Zustand）
 * 管理用户登录token、用户信息、角色等全局状态
 */
import { create } from 'zustand'
import { ROLE, type RoleType } from '../utils/constants'

/** 用户信息接口 */
interface UserInfo {
  id: string // 用户ID
  nickname: string // 昵称
  avatar: string // 头像URL
  phone: string // 手机号
}

/** 用户Store状态接口 */
interface UserState {
  token: string // 登录token，空字符串表示未登录
  userInfo: UserInfo | null // 用户信息，null表示未获取
  role: RoleType // 用户角色（user/sitter）
  setToken: (token: string) => void // 设置token
  setUserInfo: (info: UserInfo) => void // 设置用户信息
  setRole: (role: RoleType) => void // 设置角色
  logout: () => void // 登出，重置所有状态
}

/**
 * 用户状态Store
 * 使用Zustand管理全局用户状态
 */
export const useUserStore = create<UserState>((set) => ({
  token: '', // 初始token为空
  userInfo: null, // 初始用户信息为空
  role: ROLE.USER, // 默认角色为普通用户
  setToken: (token) => set({ token }), // 设置token
  setUserInfo: (userInfo) => set({ userInfo }), // 设置用户信息
  setRole: (role) => set({ role }), // 设置角色
  logout: () => set({ token: '', userInfo: null, role: ROLE.USER }) // 登出：清空token、信息，重置角色
}))
