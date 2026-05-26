/**
 * 令牌认证工具
 * 封装JWT令牌在localStorage中的存取操作，用于维持管理员登录状态
 */

/** localStorage中存储令牌的键名 */
const TOKEN_KEY = 'pet_admin_token'

/**
 * 获取令牌
 * 从localStorage读取JWT令牌，不存在则返回空字符串
 * @returns 令牌字符串
 */
export const getToken = (): string => localStorage.getItem(TOKEN_KEY) || ''

/**
 * 设置令牌
 * 将JWT令牌保存到localStorage，用于登录后持久化登录态
 * @param token - JWT令牌字符串
 */
export const setToken = (token: string) => localStorage.setItem(TOKEN_KEY, token)

/**
 * 移除令牌
 * 从localStorage删除JWT令牌，用于登出时清除登录态
 */
export const removeToken = () => localStorage.removeItem(TOKEN_KEY)
