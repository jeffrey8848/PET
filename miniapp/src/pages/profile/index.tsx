/**
 * 个人中心页
 * 展示用户头像、昵称、角色，提供我的宠物、我的订单等菜单入口
 * 伴宠师额外显示收入中心菜单
 */
import { View, Text, Image } from '@tarojs/components'
import Taro from '@tarojs/taro'
import { useUserStore } from '../../store/userStore'
import { ROLE } from '../../utils/constants'

/**
 * 个人中心页组件
 * 根据角色显示不同的菜单项，提供登出功能
 */
export default function Profile() {
  const { userInfo, role, logout } = useUserStore() // 用户信息、角色、登出方法

  /**
   * 处理登出
   * 弹出确认框，确认后清除状态并跳转登录页
   */
  const handleLogout = () => {
    Taro.showModal({
      title: '提示',
      content: '确认退出登录？',
      success: (res) => {
        if (res.confirm) { // 用户点击确认
          logout() // 清除Store中的用户状态
          Taro.removeStorageSync('token') // 清除本地存储的token
          Taro.redirectTo({ url: '/pages/login/index' }) // 跳转登录页
        }
      }
    })
  }

  /** 通用页面跳转方法 */
  const navigateTo = (url: string) => Taro.navigateTo({ url })

  return (
    <View className='profile'>
      <View className='profile__header'>
        <Image className='profile__avatar' src={userInfo?.avatar || ''} mode='aspectFill' /> {/* 用户头像 */}
        <View className='profile__info'>
          <Text className='profile__nickname'>{userInfo?.nickname || '未登录'}</Text> {/* 昵称，未登录显示"未登录" */}
          <Text className='profile__role'>{role === ROLE.SITTER ? '伴宠师' : '用户'}</Text> {/* 角色标签 */}
        </View>
      </View>
      <View className='profile__menu'>
        <View className='profile__menu-item' onClick={() => navigateTo('/pages/pet/index')}>
          <Text>我的宠物</Text> {/* 宠物管理入口 */}
        </View>
        <View className='profile__menu-item' onClick={() => Taro.switchTab({ url: '/pages/order-list/index' })}>
          <Text>我的订单</Text> {/* 订单列表入口（Tab页用switchTab） */}
        </View>
        {role === ROLE.SITTER && ( // 伴宠师专属菜单
          <View className='profile__menu-item' onClick={() => navigateTo('/pages/order-hall/index')}>
            <Text>收入中心</Text> {/* 收入中心入口 */}
          </View>
        )}
        <View className='profile__menu-item'>
          <Text>设置</Text> {/* 设置入口（占位） */}
        </View>
        <View className='profile__menu-item'>
          <Text>关于我们</Text> {/* 关于入口（占位） */}
        </View>
      </View>
      <View className='profile__logout' onClick={handleLogout}>
        <Text>退出登录</Text> {/* 退出登录 */}
      </View>
    </View>
  )
}
