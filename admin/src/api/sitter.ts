/**
 * 伴宠师管理API
 * 提供伴宠师列表查询和审核操作的接口
 */
import request from './request'

/**
 * 获取伴宠师列表
 * 支持分页查询
 * @param params - 查询参数（page、pageSize等）
 */
export const getSitterList = (params: any) => request.get('/admin/sitters', { params })

/**
 * 审核伴宠师
 * 将伴宠师申请标记为通过或拒绝
 * @param id - 伴宠师ID
 * @param status - 审核状态：'approved'(通过) 或 'rejected'(拒绝)
 */
export const auditSitter = (id: number, status: string) => request.put(`/admin/sitters/${id}/audit`, { status })
