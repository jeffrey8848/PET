/**
 * 用户状态Store单元测试
 * 测试useUserStore的初始状态、setToken、setUserInfo、setRole和logout功能
 */
import { useUserStore } from '../../src/store/userStore'
import { ROLE } from '../../src/utils/constants'

describe('userStore', () => {
  beforeEach(() => {
    // 每个测试前重置Store为初始状态
    useUserStore.setState({
      token: '', // 空token
      userInfo: null, // 无用户信息
      role: ROLE.USER // 默认宠主角色
    })
  })

  /** 测试初始状态值 */
  test('initial state', () => {
    const state = useUserStore.getState()
    expect(state.token).toBe('') // token初始为空
    expect(state.userInfo).toBeNull() // 用户信息初始为null
    expect(state.role).toBe(ROLE.USER) // 角色初始为user
  })

  /** 测试setToken方法 */
  test('setToken', () => {
    useUserStore.getState().setToken('test_token') // 设置token
    expect(useUserStore.getState().token).toBe('test_token') // 验证token已更新
  })

  /** 测试setUserInfo方法 */
  test('setUserInfo', () => {
    const info = { id: '1', nickname: 'test', avatar: '', phone: '' } // 测试用户信息
    useUserStore.getState().setUserInfo(info)
    expect(useUserStore.getState().userInfo).toEqual(info) // 验证用户信息已更新
  })

  /** 测试setRole方法 */
  test('setRole', () => {
    useUserStore.getState().setRole(ROLE.SITTER) // 设置为伴宠师角色
    expect(useUserStore.getState().role).toBe(ROLE.SITTER) // 验证角色已更新
  })

  /** 测试logout方法：重置所有状态 */
  test('logout', () => {
    useUserStore.getState().setToken('token') // 先设置token
    useUserStore.getState().setUserInfo({ id: '1', nickname: 'test', avatar: '', phone: '' }) // 先设置用户信息
    useUserStore.getState().setRole(ROLE.SITTER) // 先设置为伴宠师
    useUserStore.getState().logout() // 执行登出
    const state = useUserStore.getState()
    expect(state.token).toBe('') // token应被清空
    expect(state.userInfo).toBeNull() // 用户信息应为null
    expect(state.role).toBe(ROLE.USER) // 角色应重置为user
  })
})
