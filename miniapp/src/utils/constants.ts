/**
 * 全局常量定义
 * 包含API地址、订单状态映射、服务类型映射、角色定义等
 */

/** API基础地址，作为请求的默认baseURL */
export const API_BASE_URL = 'https://api.petcare.com'

/**
 * 订单状态映射表
 * 每个状态包含数值(value)、中文标签(label)和展示颜色(color)
 */
export const ORDER_STATUS_MAP = {
  PENDING: { value: 0, label: '待接单', color: '#FF9500' }, // 待接单 - 橙色
  ACCEPTED: { value: 1, label: '已接单', color: '#007AFF' }, // 已接单 - 蓝色
  IN_SERVICE: { value: 2, label: '服务中', color: '#34C759' }, // 服务中 - 绿色
  COMPLETED: { value: 3, label: '已完成', color: '#8E8E93' }, // 已完成 - 灰色
  CANCELLED: { value: 4, label: '已取消', color: '#FF3B30' }, // 已取消 - 红色
  PAID: { value: 5, label: '已支付', color: '#5856D6' } // 已支付 - 紫色
} as const

/**
 * 服务类型映射表
 * 每个类型包含值(value)、中文标签(label)、图标(icon)和单价(price)
 */
export const SERVICE_TYPE_MAP = {
  WALK: { value: 'walk', label: '代遛', icon: '🦮', price: 30 }, // 代遛服务 - 30元
  FEED: { value: 'feed', label: '代喂', icon: '🍖', price: 20 }, // 代喂服务 - 20元
  WALK_AND_FEED: { value: 'walk_feed', label: '遛+喂', icon: '🐾', price: 45 }, // 遛喂组合 - 45元
  BOARD: { value: 'board', label: '寄养', icon: '🏠', price: 80 } // 寄养服务 - 80元
} as const

/** 聊天消息每页最大加载数量 */
export const MAX_CHAT_COUNT = 10

/**
 * 用户角色常量
 * USER: 宠主（下单方）
 * SITTER: 伴宠师（接单方）
 */
export const ROLE = {
  USER: 'user', // 宠主角色
  SITTER: 'sitter' // 伴宠师角色
} as const

/** 角色类型：'user' | 'sitter' */
export type RoleType = typeof ROLE[keyof typeof ROLE]
/** 订单状态键类型：'PENDING' | 'ACCEPTED' | ... */
export type OrderStatusKey = keyof typeof ORDER_STATUS_MAP
/** 服务类型键类型：'WALK' | 'FEED' | 'WALK_AND_FEED' | 'BOARD' */
export type ServiceTypeKey = keyof typeof SERVICE_TYPE_MAP
