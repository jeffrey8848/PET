/**
 * 用户相关API接口
 * 提供登录、获取/更新用户信息、获取伴宠师列表等接口
 */
import request from './request'

/**
 * 用户登录
 * @param code - 微信登录凭证code
 * @param role - 用户角色（owner/sitter）
 * @returns 登录结果（含token和用户信息）
 */
export const login = (code: string, role: string) =>
  request.post('/api/auth/login', { code, role })

/**
 * 获取当前用户信息
 * @returns 用户详细信息
 */
export const getUserInfo = () =>
  request.get('/api/user/info')

/**
 * 更新用户信息
 * @param data - 需要更新的用户字段
 * @param data.nickname - 昵称
 * @param data.avatar - 头像URL
 * @param data.phone - 手机号
 * @returns 更新结果
 */
export const updateUserInfo = (data: { nickname?: string; avatar?: string; phone?: string }) =>
  request.put('/api/user/info', data)

/**
 * 获取伴宠师列表
 * @param params - 分页参数
 * @param params.page - 页码
 * @param params.pageSize - 每页数量
 * @returns 伴宠师列表
 */
export const getSitterList = (params?: { page?: number; pageSize?: number }) =>
  request.get('/api/sitter/list', { params })
