/**
 * 订单状态管理（Zustand）
 * 管理当前选中订单和订单列表的全局状态
 */
import { create } from 'zustand'

/** 订单数据接口 */
interface Order {
  id: string // 订单ID
  petId: string // 宠物ID
  petName: string // 宠物名称
  serviceType: string // 服务类型
  status: number // 订单状态码（对应ORDER_STATUS_MAP）
  address: string // 服务地址
  startTime: string // 服务开始时间
  endTime: string // 服务结束时间
  price: number // 订单价格
  sitterId?: string // 伴宠师ID（接单后填充）
  sitterName?: string // 伴宠师名称（接单后填充）
  userId: string // 下单用户ID
  userName: string // 下单用户名称
  videoUrl?: string // 服务视频URL（完成后填充）
  createdAt: string // 订单创建时间
}

/** 订单Store状态接口 */
interface OrderState {
  currentOrder: Order | null // 当前选中的订单，null表示未选中
  orderList: Order[] // 订单列表
  setCurrentOrder: (order: Order | null) => void // 设置当前选中订单
  setOrderList: (list: Order[]) => void // 设置订单列表（整体替换）
  addOrder: (order: Order) => void // 添加新订单到列表末尾
  updateOrder: (id: string, data: Partial<Order>) => void // 更新指定ID订单的部分字段
}

/**
 * 订单状态Store
 * 使用Zustand管理全局订单状态
 */
export const useOrderStore = create<OrderState>((set) => ({
  currentOrder: null, // 初始无选中订单
  orderList: [], // 初始订单列表为空
  setCurrentOrder: (currentOrder) => set({ currentOrder }), // 设置当前订单
  setOrderList: (orderList) => set({ orderList }), // 整体替换订单列表
  /** 添加订单到列表末尾 */
  addOrder: (order) => set((state) => ({ orderList: [...state.orderList, order] })),
  /**
   * 更新指定订单的部分字段
   * 同时更新列表中对应订单和当前选中订单（如ID匹配）
   */
  updateOrder: (id, data) =>
    set((state) => ({
      orderList: state.orderList.map((o) => (o.id === id ? { ...o, ...data } : o)), // 更新列表中的匹配订单
      currentOrder: state.currentOrder?.id === id ? { ...state.currentOrder, ...data } : state.currentOrder // 如当前订单匹配也更新
    }))
}))
