/**
 * 订单列表页
 * 按状态Tab筛选订单列表，使用OrderCard组件展示每个订单
 * 点击订单卡片跳转订单详情
 */
import { View, Text } from '@tarojs/components'
import Taro from '@tarojs/taro'
import { useState, useEffect } from 'react'
import { useOrderStore } from '../../store/orderStore'
import { getOrderList } from '../../services/order'
import { ORDER_STATUS_MAP } from '../../utils/constants'
import OrderCard from '../../components/OrderCard'

/** Tab列表：全部(-1) + 各状态筛选项 */
const tabs = [
  { key: -1, label: '全部' }, // 全部订单
  ...Object.entries(ORDER_STATUS_MAP).map(([, v]) => ({ key: v.value, label: v.label })) // 各状态Tab
]

/**
 * 订单列表页组件
 * Tab切换时按状态筛选并加载订单列表
 */
export default function OrderList() {
  const { orderList, setOrderList } = useOrderStore() // 订单列表及设置方法
  const [activeTab, setActiveTab] = useState(-1) // 当前选中Tab索引，-1表示全部

  /** Tab切换时重新加载订单列表 */
  useEffect(() => {
    loadOrders()
  }, [activeTab])

  /** 加载订单列表，根据选中Tab筛选状态 */
  const loadOrders = async () => {
    try {
      const params: any = {}
      if (activeTab >= 0) params.status = activeTab // 非全部Tab时传入状态筛选
      const res: any = await getOrderList(params)
      setOrderList(res.data?.list || []) // 更新订单列表
    } catch {}
  }

  /**
   * 订单卡片点击处理
   * @param id - 订单ID
   */
  const handleOrderClick = (id: string) => {
    Taro.navigateTo({ url: `/pages/order-detail/index?id=${id}` }) // 跳转订单详情
  }

  return (
    <View className='order-list'>
      <View className='order-list__tabs'>
        {tabs.map((tab) => (
          <Text
            key={tab.key}
            className={`order-list__tab ${activeTab === tab.key ? 'active' : ''}`}
            onClick={() => setActiveTab(tab.key)} // 切换Tab
          >
            {tab.label}
          </Text>
        ))}
      </View>
      <View className='order-list__content'>
        {orderList.map((order) => (
          <OrderCard key={order.id} order={order} onClick={handleOrderClick} /> // 渲染订单卡片
        ))}
        {orderList.length === 0 && <Text className='order-list__empty'>暂无订单</Text>} {/* 空列表提示 */}
      </View>
    </View>
  )
}
