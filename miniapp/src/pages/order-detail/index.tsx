/**
 * 订单详情页
 * 展示订单完整信息，根据订单状态提供支付、取消、确认完成等操作
 * 还可跳转查看录像和联系伴宠师
 */
import { View, Text, Button } from '@tarojs/components'
import Taro from '@tarojs/taro'
import { useState, useEffect } from 'react'
import { useOrderStore } from '../../store/orderStore'
import { getOrderDetail, payOrder, cancelOrder, completeOrder } from '../../services/order'
import { ORDER_STATUS_MAP } from '../../utils/constants'

/**
 * 订单详情页组件
 * 从路由参数获取订单ID，加载并展示订单详情，提供操作按钮
 */
export default function OrderDetail() {
  const { currentOrder, setCurrentOrder } = useOrderStore() // 当前订单及设置方法
  const [orderId, setOrderId] = useState('') // 当前订单ID

  /** 页面加载时从路由参数获取订单ID并加载详情 */
  useEffect(() => {
    const params = Taro.getCurrentInstance().router?.params // 获取路由参数
    if (params?.id) {
      setOrderId(params.id) // 保存订单ID
      loadOrder(params.id) // 加载订单详情
    }
  }, [])

  /** 加载订单详情 */
  const loadOrder = async (id: string) => {
    try {
      const res: any = await getOrderDetail(id)
      setCurrentOrder(res.data) // 更新Store中的当前订单
    } catch {}
  }

  const statusEntries = Object.entries(ORDER_STATUS_MAP) // 状态映射键值对数组
  const statusInfo = currentOrder ? statusEntries.find(([, v]) => v.value === currentOrder.status) : null // 当前状态映射信息

  /** 支付订单 */
  const handlePay = async () => {
    try {
      await payOrder(orderId)
      loadOrder(orderId) // 支付后刷新订单详情
    } catch {}
  }

  /** 取消订单 */
  const handleCancel = async () => {
    try {
      await cancelOrder(orderId)
      loadOrder(orderId) // 取消后刷新订单详情
    } catch {}
  }

  /** 确认完成订单 */
  const handleComplete = async () => {
    try {
      await completeOrder(orderId)
      loadOrder(orderId) // 完成后刷新订单详情
    } catch {}
  }

  /** 订单数据未加载时显示loading */
  if (!currentOrder) return <View className='order-detail'><Text>加载中...</Text></View>

  return (
    <View className='order-detail'>
      <View className='order-detail__status'>
        <Text style={{ color: statusInfo?.[1].color }}>{statusInfo?.[1].label || '未知'}</Text> {/* 状态标签（带颜色） */}
      </View>
      <View className='order-detail__info'>
        <Text>宠物：{currentOrder.petName}</Text> {/* 宠物名称 */}
        <Text>服务：{currentOrder.serviceType}</Text> {/* 服务类型 */}
        <Text>地址：{currentOrder.address}</Text> {/* 服务地址 */}
        <Text>开始：{currentOrder.startTime}</Text> {/* 开始时间 */}
        <Text>费用：¥{currentOrder.price}</Text> {/* 订单费用 */}
        {currentOrder.sitterName && <Text>伴宠师：{currentOrder.sitterName}</Text>} {/* 伴宠师名称，有值时显示 */}
      </View>
      <View className='order-detail__actions'>
        {currentOrder.status === ORDER_STATUS_MAP.PAID.value && ( // 已支付状态可取消
          <Button onClick={handleCancel}>取消订单</Button>
        )}
        {currentOrder.status === ORDER_STATUS_MAP.PENDING.value && ( // 待接单状态可支付
          <Button onClick={handlePay}>去支付</Button>
        )}
        {currentOrder.status === ORDER_STATUS_MAP.IN_SERVICE.value && ( // 服务中状态可确认完成
          <Button onClick={handleComplete}>确认完成</Button>
        )}
        {currentOrder.videoUrl && ( // 有视频时显示查看录像按钮
          <Button onClick={() => Taro.navigateTo({ url: `/pages/service/index?id=${orderId}` })}>查看录像</Button>
        )}
        {currentOrder.sitterId && ( // 有伴宠师时显示联系按钮
          <Button onClick={() => Taro.navigateTo({ url: `/pages/chat/index?orderId=${orderId}` })}>联系伴宠师</Button>
        )}
      </View>
    </View>
  )
}
