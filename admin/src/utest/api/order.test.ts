/**
 * 订单API单元测试
 * 测试getOrderList接口调用是否传入正确的参数和路径
 */
import { describe, it, expect, vi } from 'vitest'
import request from '@/api/request'

/** Mock axios请求实例，避免真实网络请求 */
vi.mock('@/api/request', () => ({
  default: {
    get: vi.fn(), // Mock GET方法
  },
}))

import { getOrderList } from '@/api/order'

describe('order api', () => {
  /** 测试getOrderList是否以正确参数调用GET请求 */
  it('getOrderList should call get with correct params', async () => {
    const params = { page: 1, pageSize: 10, keyword: '', status: '' } // 完整查询参数
    vi.mocked(request.get).mockResolvedValue({ data: { list: [], total: 0 } }) // Mock返回空列表
    await getOrderList(params)
    expect(request.get).toHaveBeenCalledWith('/admin/orders', { params }) // 验证调用路径和参数
  })
})
