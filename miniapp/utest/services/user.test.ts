/**
 * 用户服务接口单元测试
 * 测试login、getUserInfo、updateUserInfo、getSitterList四个接口的调用参数和返回值
 */
import { login, getUserInfo, updateUserInfo, getSitterList } from '../../src/services/user'
import request from '../../src/services/request'

jest.mock('../../src/services/request') // Mock axios请求模块

/** request模块的Mocked类型，用于断言调用参数 */
const mockedRequest = request as jest.Mocked<typeof request>

describe('user service', () => {
  beforeEach(() => {
    jest.clearAllMocks() // 每个测试前清除所有mock
  })

  /** 测试登录接口：验证调用路径、参数和返回值 */
  test('login', async () => {
    mockedRequest.post.mockResolvedValue({ data: { token: 'xxx' } }) // Mock返回token
    const res = await login('wx_code', 'user') // 调用登录
    expect(mockedRequest.post).toHaveBeenCalledWith('/api/auth/login', { code: 'wx_code', role: 'user' }) // 验证调用参数
    expect(res.data.token).toBe('xxx') // 验证返回token
  })

  /** 测试获取用户信息接口 */
  test('getUserInfo', async () => {
    mockedRequest.get.mockResolvedValue({ data: { nickname: 'test' } }) // Mock返回用户信息
    const res = await getUserInfo()
    expect(mockedRequest.get).toHaveBeenCalledWith('/api/user/info') // 验证调用路径
    expect(res.data.nickname).toBe('test') // 验证返回昵称
  })

  /** 测试更新用户信息接口 */
  test('updateUserInfo', async () => {
    mockedRequest.put.mockResolvedValue({ data: {} }) // Mock返回空数据
    await updateUserInfo({ nickname: 'new' })
    expect(mockedRequest.put).toHaveBeenCalledWith('/api/user/info', { nickname: 'new' }) // 验证调用参数
  })

  /** 测试获取伴宠师列表接口 */
  test('getSitterList', async () => {
    mockedRequest.get.mockResolvedValue({ data: { list: [] } }) // Mock返回空列表
    await getSitterList({ page: 1 })
    expect(mockedRequest.get).toHaveBeenCalledWith('/api/sitter/list', { params: { page: 1 } }) // 验证分页参数
  })
})
