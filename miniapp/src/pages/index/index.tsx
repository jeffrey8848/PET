/**
 * 首页
 * 根据用户角色展示不同内容：
 * - 宠主：轮播Banner、服务分类入口、推荐伴宠师列表
 * - 伴宠师：欢迎语、接单大厅入口、统计数据
 */
import { View, Text, Swiper, SwiperItem } from '@tarojs/components'
import Taro from '@tarojs/taro'
import { useUserStore } from '../../store/userStore'
import { ROLE, SERVICE_TYPE_MAP } from '../../utils/constants'
import { getSitterList } from '../../services/user'
import { useState, useEffect } from 'react'
import './index.scss'

/**
 * 首页组件
 * 根据角色渲染宠主首页或伴宠师首页
 */
export default function Index() {
  const { role } = useUserStore() // 当前用户角色
  const [sitterList, setSitterList] = useState<any[]>([]) // 推荐伴宠师列表
  const serviceTypes = Object.values(SERVICE_TYPE_MAP) // 服务类型列表（从常量映射获取）

  /** 角色为宠主时加载推荐伴宠师 */
  useEffect(() => {
    if (role === ROLE.USER) {
      loadSitters()
    }
  }, [role])

  /** 加载推荐伴宠师列表 */
  const loadSitters = async () => {
    try {
      const res: any = await getSitterList()
      setSitterList(res.data?.list || []) // 设置伴宠师列表
    } catch {}
  }

  return (
    <View className='index'>
      {role === ROLE.USER ? (
        /* 宠主首页 */
        <View className='index__user'>
          <Swiper className='index__banner' autoplay circular indicatorDots>
            <SwiperItem><View className='index__banner-item banner-1'>专业伴宠 宠爱有加</View></SwiperItem> {/* Banner1 */}
            <SwiperItem><View className='index__banner-item banner-2'>安全放心 透明服务</View></SwiperItem> {/* Banner2 */}
          </Swiper>
          <View className='index__section'>
            <Text className='index__section-title'>服务分类</Text>
            <View className='index__services'>
              {serviceTypes.map((s) => (
                <View
                  key={s.value}
                  className='index__service-item'
                  onClick={() => Taro.navigateTo({ url: `/pages/order-create/index?type=${s.value}` })} // 点击跳转创建订单页，传递服务类型
                >
                  <Text className='index__service-icon'>{s.icon}</Text> {/* 服务图标 */}
                  <Text className='index__service-label'>{s.label}</Text> {/* 服务名称 */}
                </View>
              ))}
            </View>
          </View>
          <View className='index__section'>
            <Text className='index__section-title'>推荐伴宠师</Text>
            {sitterList.map((s) => (
              <View key={s.id} className='index__sitter-item'>
                <Text className='index__sitter-name'>{s.nickname}</Text> {/* 伴宠师昵称 */}
                <Text className='index__sitter-rating'>{s.rating}分</Text> {/* 评分 */}
              </View>
            ))}
          </View>
        </View>
      ) : (
        /* 伴宠师首页 */
        <View className='index__sitter'>
          <View className='index__sitter-welcome'>
            <Text className='index__sitter-greeting'>欢迎回来，伴宠师</Text> {/* 欢迎语 */}
          </View>
          <View className='index__sitter-entry' onClick={() => Taro.navigateTo({ url: '/pages/order-hall/index' })}>
            <Text className='index__sitter-entry-text'>接单大厅</Text> {/* 接单大厅入口 */}
          </View>
          <View className='index__sitter-stats'>
            <View className='index__sitter-stat'>
              <Text className='index__sitter-stat-value'>0</Text> {/* 今日接单数（占位） */}
              <Text className='index__sitter-stat-label'>今日接单</Text>
            </View>
            <View className='index__sitter-stat'>
              <Text className='index__sitter-stat-value'>¥0</Text> {/* 累计收入（占位） */}
              <Text className='index__sitter-stat-label'>累计收入</Text>
            </View>
          </View>
        </View>
      )}
    </View>
  )
}
