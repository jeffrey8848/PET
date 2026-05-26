/**
 * 订单卡片组件
 * 展示订单摘要信息：宠物名、服务类型、状态、时间、价格等
 * 点击时触发回调并传递订单ID
 */
import { View, Text } from '@tarojs/components'
import { ORDER_STATUS_MAP } from '../../utils/constants'
import './index.scss'

/** OrderCard组件属性接口 */
interface OrderCardProps {
  order: { // 订单摘要数据
    id: string // 订单ID
    petName: string // 宠物名称
    serviceType: string // 服务类型
    status: number // 订单状态码
    startTime: string // 服务开始时间
    price: number // 订单价格
    sitterName?: string // 伴宠师名称（接单后才有）
  }
  onClick?: (id: string) => void // 点击回调，参数为订单ID
}

/** 将订单状态映射表转为键值对数组，用于按状态码查找 */
const statusEntries = Object.entries(ORDER_STATUS_MAP)

/**
 * 订单卡片组件
 * 根据订单状态码匹配中文标签和颜色，渲染卡片内容
 * @param props - 组件属性
 * @param props.order - 订单数据
 * @param props.onClick - 点击回调
 */
function OrderCard({ order, onClick }: OrderCardProps) {
  const statusInfo = statusEntries.find(([, v]) => v.value === order.status) // 根据状态码查找映射条目
  const statusLabel = statusInfo ? statusInfo[1].label : '未知' // 状态中文标签，未匹配则为"未知"
  const statusColor = statusInfo ? statusInfo[1].color : '#999' // 状态颜色，未匹配则灰色

  return (
    <View className='order-card' onClick={() => onClick?.(order.id)}>
      <View className='order-card__header'>
        <Text className='order-card__pet'>{order.petName}</Text> {/* 宠物名称 */}
        <Text className='order-card__status' style={{ color: statusColor }}>{statusLabel}</Text> {/* 状态标签 */}
      </View>
      <View className='order-card__body'>
        <Text className='order-card__type'>服务：{order.serviceType}</Text> {/* 服务类型 */}
        <Text className='order-card__time'>时间：{order.startTime}</Text> {/* 服务时间 */}
        {order.sitterName && <Text className='order-card__sitter'>伴宠师：{order.sitterName}</Text>} {/* 伴宠师名称，有值时显示 */}
      </View>
      <View className='order-card__footer'>
        <Text className='order-card__price'>¥{order.price}</Text> {/* 订单价格 */}
      </View>
    </View>
  )
}

export default OrderCard
