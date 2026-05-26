/**
 * 订单相关API接口
 * 提供订单的创建、查询、接受、取消、支付、完成及大厅列表等接口
 */
import request from './request'

/**
 * 创建订单
 * @param data - 订单创建参数
 * @param data.petId - 宠物ID
 * @param data.serviceType - 服务类型
 * @param data.address - 服务地址
 * @param data.startTime - 服务开始时间
 * @param data.endTime - 服务结束时间
 * @param data.price - 订单价格
 * @returns 创建结果（含订单ID）
 */
export const createOrder = (data: {
  petId: string
  serviceType: string
  address: string
  startTime: string
  endTime: string
  price: number
}) => request.post('/api/order/create', data)

/**
 * 获取订单详情
 * @param id - 订单ID
 * @returns 订单详细信息
 */
export const getOrderDetail = (id: string) =>
  request.get(`/api/order/detail/${id}`)

/**
 * 获取订单列表
 * @param params - 查询参数
 * @param params.status - 订单状态筛选
 * @param params.page - 页码
 * @param params.pageSize - 每页数量
 * @returns 订单列表（分页）
 */
export const getOrderList = (params?: { status?: number; page?: number; pageSize?: number }) =>
  request.get('/api/order/list', { params })

/**
 * 伴宠师接受订单
 * @param id - 订单ID
 * @returns 接受结果
 */
export const acceptOrder = (id: string) =>
  request.post(`/api/order/accept/${id}`)

/**
 * 取消订单
 * @param id - 订单ID
 * @returns 取消结果
 */
export const cancelOrder = (id: string) =>
  request.post(`/api/order/cancel/${id}`)

/**
 * 支付订单
 * @param id - 订单ID
 * @returns 支付结果
 */
export const payOrder = (id: string) =>
  request.post(`/api/order/pay/${id}`)

/**
 * 完成订单（含评价）
 * @param id - 订单ID
 * @param data - 完成订单附加数据
 * @param data.rating - 评分（1-5）
 * @param data.comment - 评价内容
 * @returns 完成结果
 */
export const completeOrder = (id: string, data?: { rating?: number; comment?: string }) =>
  request.post(`/api/order/complete/${id}`, data)

/**
 * 获取订单大厅列表（公开待接单订单）
 * @param params - 分页参数
 * @param params.page - 页码
 * @param params.pageSize - 每页数量
 * @returns 大厅订单列表
 */
export const getHallOrders = (params?: { page?: number; pageSize?: number }) =>
  request.get('/api/order/hall', { params })
