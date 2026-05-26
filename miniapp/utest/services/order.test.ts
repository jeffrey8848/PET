/**
 * 订单服务接口单元测试
 * 测试订单CRUD及接单、取消、支付、完成、大厅等全部接口
 */
import { createOrder, getOrderDetail, getOrderList, acceptOrder, cancelOrder, payOrder, completeOrder, getHallOrders } from '../../src/services/order'
import request from '../../src/services/request'

jest.mock('../../src/services/request') // Mock axios请求模块

/** request模块的Mocked类型 */
const mockedRequest = request as jest.Mocked<typeof request>

describe('order service', () => {
  beforeEach(() => {
    jest.clearAllMocks() // 每个测试前清除所有mock
  })

  /** 测试创建订单接口 */
  test('createOrder', async () => {
    mockedRequest.post.mockResolvedValue({ data: { id: '1' } }) // Mock返回订单ID
    const data = { petId: 'p1', serviceType: 'walk', address: 'addr', startTime: '2026-01-01', endTime: '2026-01-02', price: 30 } // 测试数据
    const res = await createOrder(data)
    expect(mockedRequest.post).toHaveBeenCalledWith('/api/order/create', data) // 验证调用参数
    expect(res.data.id).toBe('1') // 验证返回订单ID
  })

  /** 测试获取订单详情接口 */
  test('getOrderDetail', async () => {
    mockedRequest.get.mockResolvedValue({ data: { id: '1' } })
    await getOrderDetail('1')
    expect(mockedRequest.get).toHaveBeenCalledWith('/api/order/detail/1') // 验证路径含订单ID
  })

  /** 测试获取订单列表接口（带状态筛选） */
  test('getOrderList', async () => {
    mockedRequest.get.mockResolvedValue({ data: { list: [] } })
    await getOrderList({ status: 0 })
    expect(mockedRequest.get).toHaveBeenCalledWith('/api/order/list', { params: { status: 0 } }) // 验证状态参数
  })

  /** 测试接单接口 */
  test('acceptOrder', async () => {
    mockedRequest.post.mockResolvedValue({})
    await acceptOrder('1')
    expect(mockedRequest.post).toHaveBeenCalledWith('/api/order/accept/1')
  })

  /** 测试取消订单接口 */
  test('cancelOrder', async () => {
    mockedRequest.post.mockResolvedValue({})
    await cancelOrder('1')
    expect(mockedRequest.post).toHaveBeenCalledWith('/api/order/cancel/1')
  })

  /** 测试支付订单接口 */
  test('payOrder', async () => {
    mockedRequest.post.mockResolvedValue({})
    await payOrder('1')
    expect(mockedRequest.post).toHaveBeenCalledWith('/api/order/pay/1')
  })

  /** 测试完成订单接口（带评分） */
  test('completeOrder', async () => {
    mockedRequest.post.mockResolvedValue({})
    await completeOrder('1', { rating: 5 })
    expect(mockedRequest.post).toHaveBeenCalledWith('/api/order/complete/1', { rating: 5 }) // 验证评分参数
  })

  /** 测试获取大厅订单接口 */
  test('getHallOrders', async () => {
    mockedRequest.get.mockResolvedValue({ data: { list: [] } })
    await getHallOrders()
    expect(mockedRequest.get).toHaveBeenCalledWith('/api/order/hall', { params: undefined }) // 无分页参数
  })
})
