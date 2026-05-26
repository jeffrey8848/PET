/**
 * 用户API单元测试
 * 测试getUserList和banUser接口调用是否传入正确的参数和路径
 */
import { describe, it, expect, vi } from 'vitest'
import request from '@/api/request'

/** Mock axios请求实例，避免真实网络请求 */
vi.mock('@/api/request', () => ({
  default: {
    get: vi.fn(), // Mock GET方法
    put: vi.fn(), // Mock PUT方法
  },
}))

import { getUserList, banUser } from '@/api/user'

describe('user api', () => {
  /** 测试getUserList是否以正确参数调用GET请求 */
  it('getUserList should call get with correct params', async () => {
    const params = { page: 1, pageSize: 10 } // 分页参数
    vi.mocked(request.get).mockResolvedValue({ data: { list: [], total: 0 } }) // Mock返回空列表
    await getUserList(params)
    expect(request.get).toHaveBeenCalledWith('/admin/users', { params }) // 验证调用路径和参数
  })

  /** 测试banUser是否以正确ID调用PUT请求 */
  it('banUser should call put with correct id', async () => {
    vi.mocked(request.put).mockResolvedValue({ data: {} }) // Mock返回空对象
    await banUser(1)
    expect(request.put).toHaveBeenCalledWith('/admin/users/1/ban') // 验证调用路径包含正确ID
  })
})
