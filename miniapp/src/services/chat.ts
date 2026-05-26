/**
 * 聊天相关API接口
 * 提供订单内聊天历史查询、发送消息和未读计数等接口
 */
import request from './request'

/**
 * 获取订单聊天历史记录
 * @param orderId - 订单ID
 * @param params - 分页参数
 * @param params.page - 页码
 * @param params.pageSize - 每页数量
 * @returns 聊天消息列表（分页）
 */
export const getChatHistory = (orderId: string, params?: { page?: number; pageSize?: number }) =>
  request.get(`/api/chat/history/${orderId}`, { params })

/**
 * 发送聊天消息
 * @param orderId - 订单ID
 * @param data - 消息内容
 * @param data.content - 消息文本内容
 * @param data.type - 消息类型（默认text，可选image等）
 * @returns 发送结果
 */
export const sendMessage = (orderId: string, data: { content: string; type?: string }) =>
  request.post(`/api/chat/send/${orderId}`, data)

/**
 * 获取订单聊天未读消息数
 * @param orderId - 订单ID
 * @returns 未读消息数量
 */
export const getUnreadCount = (orderId: string) =>
  request.get(`/api/chat/unread/${orderId}`)
