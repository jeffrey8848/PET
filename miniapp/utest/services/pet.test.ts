/**
 * 宠物服务接口单元测试
 * 测试getPetList、getPetDetail、addPet、updatePet、deletePet五个接口
 */
import { getPetList, getPetDetail, addPet, updatePet, deletePet } from '../../src/services/pet'
import request from '../../src/services/request'

jest.mock('../../src/services/request') // Mock axios请求模块

/** request模块的Mocked类型 */
const mockedRequest = request as jest.Mocked<typeof request>

describe('pet service', () => {
  beforeEach(() => {
    jest.clearAllMocks() // 每个测试前清除所有mock
  })

  /** 测试获取宠物列表接口 */
  test('getPetList', async () => {
    mockedRequest.get.mockResolvedValue({ data: { list: [] } })
    await getPetList()
    expect(mockedRequest.get).toHaveBeenCalledWith('/api/pet/list')
  })

  /** 测试获取宠物详情接口 */
  test('getPetDetail', async () => {
    mockedRequest.get.mockResolvedValue({ data: { id: '1' } })
    await getPetDetail('1')
    expect(mockedRequest.get).toHaveBeenCalledWith('/api/pet/detail/1') // 验证路径含宠物ID
  })

  /** 测试添加宠物接口 */
  test('addPet', async () => {
    mockedRequest.post.mockResolvedValue({ data: { id: '1' } })
    const data = { name: '旺财', type: 'dog', breed: '金毛', age: 2, weight: 25, gender: 'male' } // 测试宠物数据
    await addPet(data)
    expect(mockedRequest.post).toHaveBeenCalledWith('/api/pet/add', data) // 验证提交数据
  })

  /** 测试更新宠物信息接口 */
  test('updatePet', async () => {
    mockedRequest.put.mockResolvedValue({})
    await updatePet('1', { name: '新名字' })
    expect(mockedRequest.put).toHaveBeenCalledWith('/api/pet/update/1', { name: '新名字' }) // 验证更新字段
  })

  /** 测试删除宠物接口 */
  test('deletePet', async () => {
    mockedRequest.delete.mockResolvedValue({})
    await deletePet('1')
    expect(mockedRequest.delete).toHaveBeenCalledWith('/api/pet/delete/1')
  })
})
