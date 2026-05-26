/**
 * 登录页
 * 提供角色选择（宠主/伴宠师）和微信一键登录功能
 */
import { View, Text, Button } from '@tarojs/components'
import Taro from '@tarojs/taro'
import { useState } from 'react'
import { useUserStore } from '../../store/userStore'
import { login } from '../../services/user'
import { ROLE, type RoleType } from '../../utils/constants'

/**
 * 登录页组件
 * 用户选择角色后点击微信登录，登录成功后跳转首页
 */
export default function Login() {
  const { setToken, setUserInfo, setRole } = useUserStore() // 用户Store操作方法
  const [selectedRole, setSelectedRole] = useState<RoleType>(ROLE.USER) // 当前选择的角色，默认宠主
  const [loading, setLoading] = useState(false) // 登录中状态

  /**
   * 处理微信登录
   * 1. 调用Taro.login获取微信code
   * 2. 将code和角色发送后端换取token
   * 3. 存储token到Store和本地存储
   * 4. 跳转首页
   */
  const handleLogin = async () => {
    try {
      setLoading(true) // 设置加载中
      const wxRes = await Taro.login() // 获取微信登录code
      const res: any = await login(wxRes.code, selectedRole) // 调用后端登录接口
      setToken(res.data.token) // 存储token到Store
      setUserInfo(res.data.userInfo) // 存储用户信息到Store
      setRole(selectedRole) // 存储角色到Store
      Taro.setStorageSync('token', res.data.token) // 持久化token到本地存储
      Taro.switchTab({ url: '/pages/index/index' }) // 跳转首页（Tab页用switchTab）
    } catch {
      Taro.showToast({ title: '登录失败', icon: 'none' }) // 登录失败提示
    } finally {
      setLoading(false) // 恢复加载状态
    }
  }

  return (
    <View className='login'>
      <View className='login__logo'>
        <Text className='login__logo-text'>伴宠</Text> {/* 应用名称 */}
        <Text className='login__logo-sub'>宠物代遛代喂平台</Text> {/* 应用副标题 */}
      </View>
      <View className='login__role'>
        <Text className='login__role-title'>选择角色</Text>
        <View className='login__role-options'>
          <View
            className={`login__role-option ${selectedRole === ROLE.USER ? 'active' : ''}`}
            onClick={() => setSelectedRole(ROLE.USER)} // 选择宠主角色
          >
            <Text>我是用户</Text>
          </View>
          <View
            className={`login__role-option ${selectedRole === ROLE.SITTER ? 'active' : ''}`}
            onClick={() => setSelectedRole(ROLE.SITTER)} // 选择伴宠师角色
          >
            <Text>我是伴宠师</Text>
          </View>
        </View>
      </View>
      <Button className='login__btn' onClick={handleLogin} disabled={loading}>
        微信一键登录 {/* 登录按钮，加载中禁用 */}
      </Button>
    </View>
  )
}
