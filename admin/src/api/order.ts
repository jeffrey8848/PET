/**
 * 订单管理API
 * 提供订单列表查询接口
 */
import request from './request'

/**
 * 获取订单列表
 * 支持分页、关键词搜索和状态筛选
 * @param params - 查询参数（page、pageSize、keyword、status等）
 */
export const getOrderList = (params: any) => request.get('/admin/orders', { params })
