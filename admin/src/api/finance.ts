/**
 * 财务管理API
 * 提供财务记录列表查询和处理提现申请的接口
 */
import request from './request'

/**
 * 获取财务记录列表
 * 支持分页查询，包含收入和提现记录
 * @param params - 查询参数（page、pageSize等）
 */
export const getFinanceList = (params: any) => request.get('/admin/finances', { params })

/**
 * 处理提现申请
 * 将待处理的提现申请标记为已处理
 * @param id - 财务记录ID
 */
export const handleWithdraw = (id: number) => request.put(`/admin/finances/${id}/withdraw`)
