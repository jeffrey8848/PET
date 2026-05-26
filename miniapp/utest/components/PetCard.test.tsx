/**
 * PetCard组件单元测试
 * 测试宠物信息的渲染和点击回调
 */
import React from 'react'
import { render } from '@testing-library/react'
import PetCard from '../../src/components/PetCard'

// Mock Taro组件为原生HTML元素，方便在Jest环境中渲染
jest.mock('@tarojs/components', () => ({
  View: ({ children, ...props }: any) => React.createElement('div', props, children), // View -> div
  Text: ({ children, ...props }: any) => React.createElement('span', props, children), // Text -> span
  Image: (props: any) => React.createElement('img', props) // Image -> img
}))

describe('PetCard', () => {
  /** 测试用宠物数据 */
  const pet = {
    id: '1', // 宠物ID
    name: '旺财', // 宠物名称
    type: 'dog', // 宠物类型
    breed: '金毛', // 品种
    age: 2, // 年龄
    weight: 25, // 体重
    photo: 'https://example.com/photo.jpg' // 照片URL
  }

  /** 测试渲染宠物信息：名称、品种、年龄、体重 */
  test('renders pet info', () => {
    const { container } = render(<PetCard pet={pet} />)
    expect(container.textContent).toContain('旺财') // 宠物名称
    expect(container.textContent).toContain('金毛') // 品种
    expect(container.textContent).toContain('2岁') // 年龄
    expect(container.textContent).toContain('25kg') // 体重
  })

  /** 测试点击回调：点击卡片应调用onClick并传入宠物ID */
  test('calls onClick', () => {
    const onClick = jest.fn() // Mock回调函数
    render(<PetCard pet={pet} onClick={onClick} />)
    const div = document.querySelector('.pet-card') // 获取卡片DOM
    div?.dispatchEvent(new MouseEvent('click', { bubbles: true })) // 模拟点击
    expect(onClick).toHaveBeenCalledWith('1') // 验证回调参数为宠物ID
  })
})
