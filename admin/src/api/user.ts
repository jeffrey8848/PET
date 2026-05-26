/**
 * 用户管理API
 * 提供用户列表查询和封禁/解封用户的接口
 */
import request from './request'

/**
 * 获取用户列表
 * 支持分页和关键词搜索
 * @param params - 查询参数（page、pageSize、keyword等）
 */
export const getUserList = (params: any) => request.get('/admin/users', { params })

/**
 * 封禁/解封用户
 * 切换用户的封禁状态（正常↔封禁）
 * @param id - 用户ID
 */
export const banUser = (id: number) => request.put(`/admin/users/${id}/ban`)
