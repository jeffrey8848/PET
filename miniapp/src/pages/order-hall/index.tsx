/**
 * 订单大厅页（伴宠师端）
 * 展示公开的待接单订单列表，伴宠师可点击接单
 */
import { View, Text, Button } from '@tarojs/components'
import Taro from '@tarojs/taro'
import { useState, useEffect } from 'react'
import { getHallOrders, acceptOrder } from '../../services/order'
import { SERVICE_TYPE_MAP } from '../../utils/constants'

/**
 * 订单大厅页组件
 * 加载待接单订单列表，提供接单操作
 */
export default function OrderHall() {
  const [orders, setOrders] = useState<any[]>([]) // 大厅待接单订单列表
  const [loading, setLoading] = useState(false) // 接单中状态

  /** 页面加载时获取大厅订单 */
  useEffect(() => {
    loadOrders()
  }, [])

  /** 加载大厅订单列表 */
  const loadOrders = async () => {
    try {
      const res: any = await getHallOrders()
      setOrders(res.data?.list || []) // 设置大厅订单列表
    } catch {}
  }

  /**
   * 接单操作
   * @param id - 订单ID
   */
  const handleAccept = async (id: string) => {
    try {
      setLoading(true) // 设置接单中
      await acceptOrder(id) // 调用接单接口
      Taro.showToast({ title: '接单成功', icon: 'success' }) // 成功提示
      loadOrders() // 刷新列表
    } catch {
    } finally {
      setLoading(false) // 恢复状态
    }
  }

  /** 服务类型值到中文标签的映射表 */
  const serviceLabelMap: Record<string, string> = {}
  Object.values(SERVICE_TYPE_MAP).forEach((s) => {
    serviceLabelMap[s.value] = s.label // 构建映射：walk -> 代遛 等
  })

  return (
    <View className='order-hall'>
      {orders.map((order) => (
        <View key={order.id} className='order-hall__item'>
          <View className='order-hall__info'>
            <Text className='order-hall__pet'>{order.petName}</Text> {/* 宠物名称 */}
            <Text className='order-hall__type'>{serviceLabelMap[order.serviceType] || order.serviceType}</Text> {/* 服务类型（中文标签或原值） */}
            <Text className='order-hall__time'>{order.startTime}</Text> {/* 开始时间 */}
            <Text className='order-hall__address'>{order.address}</Text> {/* 服务地址 */}
          </View>
          <View className='order-hall__footer'>
            <Text className='order-hall__price'>¥{order.price}</Text> {/* 订单价格 */}
            <Button className='order-hall__btn' size='mini' onClick={() => handleAccept(order.id)} disabled={loading}>
              接单 {/* 接单按钮 */}
            </Button>
          </View>
        </View>
      ))}
      {orders.length === 0 && <Text className='order-hall__empty'>暂无待接单订单</Text>} {/* 空列表提示 */}
    </View>
  )
}
