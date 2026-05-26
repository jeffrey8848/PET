/**
 * 应用根组件
 * Taro小程序入口文件，包裹所有页面子组件
 */
import { PropsWithChildren } from 'react'
import './app.scss' // 全局样式

/**
 * 根组件 - 直接渲染子组件（页面内容）
 * @param children - 子页面组件
 * @returns 子组件内容
 */
function App({ children }: PropsWithChildren<any>) {
  return children
}

export default App
