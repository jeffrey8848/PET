/**
 * 订单状态Store单元测试
 * 测试useOrderStore的初始状态、setCurrentOrder、setOrderList、addOrder和updateOrder功能
 */
import { useOrderStore } from '../../src/store/orderStore'

describe('orderStore', () => {
  beforeEach(() => {
    // 每个测试前重置Store为初始状态
    useOrderStore.setState({
      currentOrder: null, // 无选中订单
      orderList: [] // 空订单列表
    })
  })

  /** 测试初始状态值 */
  test('initial state', () => {
    const state = useOrderStore.getState()
    expect(state.currentOrder).toBeNull() // 当前订单初始为null
    expect(state.orderList).toEqual([]) // 列表初始为空
  })

  /** 测试setCurrentOrder方法 */
  test('setCurrentOrder', () => {
    const order = { id: '1', petId: 'p1', petName: '旺财', serviceType: 'walk', status: 0, address: '', startTime: '', endTime: '', price: 30, userId: 'u1', userName: 'user', createdAt: '' } // 测试订单数据
    useOrderStore.getState().setCurrentOrder(order)
    expect(useOrderStore.getState().currentOrder).toEqual(order) // 验证当前订单已设置
  })

  /** 测试setOrderList方法（整体替换） */
  test('setOrderList', () => {
    const orders = [
      { id: '1', petId: 'p1', petName: '旺财', serviceType: 'walk', status: 0, address: '', startTime: '', endTime: '', price: 30, userId: 'u1', userName: 'user', createdAt: '' }
    ] // 测试订单列表
    useOrderStore.getState().setOrderList(orders)
    expect(useOrderStore.getState().orderList).toEqual(orders) // 验证列表已替换
  })

  /** 测试addOrder方法（追加到列表末尾） */
  test('addOrder', () => {
    const order = { id: '2', petId: 'p1', petName: '旺财', serviceType: 'walk', status: 0, address: '', startTime: '', endTime: '', price: 30, userId: 'u1', userName: 'user', createdAt: '' }
    useOrderStore.getState().addOrder(order) // 添加到空列表
    expect(useOrderStore.getState().orderList).toHaveLength(1) // 列表长度应为1
    expect(useOrderStore.getState().orderList[0].id).toBe('2') // ID应匹配
  })

  /** 测试updateOrder方法（更新列表和当前订单中的匹配项） */
  test('updateOrder', () => {
    const order = { id: '1', petId: 'p1', petName: '旺财', serviceType: 'walk', status: 0, address: '', startTime: '', endTime: '', price: 30, userId: 'u1', userName: 'user', createdAt: '' }
    useOrderStore.getState().setOrderList([order]) // 设置列表
    useOrderStore.getState().setCurrentOrder(order) // 设置当前订单
    useOrderStore.getState().updateOrder('1', { status: 1 }) // 更新状态为1
    expect(useOrderStore.getState().orderList[0].status).toBe(1) // 列表中状态已更新
    expect(useOrderStore.getState().currentOrder?.status).toBe(1) // 当前订单状态已更新
  })
})
