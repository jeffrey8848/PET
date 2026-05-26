/**
 * OrderCard组件单元测试
 * 测试订单信息的渲染和点击回调
 */
import React from 'react'
import { render } from '@testing-library/react'
import OrderCard from '../../src/components/OrderCard'

// Mock Taro组件为原生HTML元素，方便在Jest环境中渲染
jest.mock('@tarojs/components', () => ({
  View: ({ children, ...props }: any) => React.createElement('div', props, children), // View -> div
  Text: ({ children, ...props }: any) => React.createElement('span', props, children) // Text -> span
}))

describe('OrderCard', () => {
  /** 测试用订单数据 */
  const order = {
    id: '1', // 订单ID
    petName: '旺财', // 宠物名称
    serviceType: '代遛', // 服务类型
    status: 0, // 待接单状态
    startTime: '2026-01-01', // 开始时间
    price: 30, // 价格
    sitterName: '伴宠师A' // 伴宠师名称
  }

  /** 测试渲染订单信息：宠物名、服务类型、价格、伴宠师名 */
  test('renders order info', () => {
    const { container } = render(<OrderCard order={order} />)
    expect(container.textContent).toContain('旺财') // 宠物名称
    expect(container.textContent).toContain('代遛') // 服务类型
    expect(container.textContent).toContain('¥30') // 价格
    expect(container.textContent).toContain('伴宠师A') // 伴宠师名称
  })

  /** 测试渲染待接单状态标签 */
  test('renders pending status', () => {
    const { container } = render(<OrderCard order={order} />)
    expect(container.textContent).toContain('待接单') // 状态0对应"待接单"
  })

  /** 测试点击回调：点击卡片应调用onClick并传入订单ID */
  test('calls onClick', () => {
    const onClick = jest.fn() // Mock回调函数
    render(<OrderCard order={order} onClick={onClick} />)
    const div = document.querySelector('.order-card') // 获取卡片DOM
    div?.dispatchEvent(new MouseEvent('click', { bubbles: true })) // 模拟点击
    expect(onClick).toHaveBeenCalledWith('1') // 验证回调参数为订单ID
  })
})
