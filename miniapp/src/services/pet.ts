/**
 * 宠物相关API接口
 * 提供宠物的增删改查等接口
 */
import request from './request'

/**
 * 获取当前用户的宠物列表
 * @returns 宠物列表
 */
export const getPetList = () =>
  request.get('/api/pet/list')

/**
 * 获取宠物详情
 * @param id - 宠物ID
 * @returns 宠物详细信息
 */
export const getPetDetail = (id: string) =>
  request.get(`/api/pet/detail/${id}`)

/**
 * 添加宠物
 * @param data - 宠物信息
 * @param data.name - 宠物名称
 * @param data.type - 宠物类型（猫/狗等）
 * @param data.breed - 品种
 * @param data.age - 年龄
 * @param data.weight - 体重（kg）
 * @param data.gender - 性别
 * @param data.photo - 照片URL（可选）
 * @param data.note - 备注（可选）
 * @returns 添加结果（含宠物ID）
 */
export const addPet = (data: {
  name: string
  type: string
  breed: string
  age: number
  weight: number
  gender: string
  photo?: string
  note?: string
}) => request.post('/api/pet/add', data)

/**
 * 更新宠物信息
 * @param id - 宠物ID
 * @param data - 需要更新的字段（键值对）
 * @returns 更新结果
 */
export const updatePet = (id: string, data: Record<string, any>) =>
  request.put(`/api/pet/update/${id}`, data)

/**
 * 删除宠物
 * @param id - 宠物ID
 * @returns 删除结果
 */
export const deletePet = (id: string) =>
  request.delete(`/api/pet/delete/${id}`)
