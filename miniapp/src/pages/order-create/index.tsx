/**
 * 创建订单页
 * 用户选择宠物、服务类型、时间、地址后提交创建订单
 */
import { View, Text, Picker, Input, Button } from '@tarojs/components'
import Taro from '@tarojs/taro'
import { useState, useEffect } from 'react'
import { createOrder } from '../../services/order'
import { getPetList } from '../../services/pet'
import { SERVICE_TYPE_MAP } from '../../utils/constants'

/**
 * 创建订单页组件
 * 表单填写订单信息并提交，成功后跳转订单详情
 */
export default function OrderCreate() {
  const [pets, setPets] = useState<any[]>([]) // 用户宠物列表
  const [selectedPet, setSelectedPet] = useState(0) // 选中的宠物索引
  const [serviceType, setServiceType] = useState(0) // 选中的服务类型索引
  const [address, setAddress] = useState('') // 服务地址
  const [startTime, setStartTime] = useState('') // 服务开始时间
  const [endTime, setEndTime] = useState('') // 服务结束时间
  const [loading, setLoading] = useState(false) // 提交中状态

  const serviceList = Object.values(SERVICE_TYPE_MAP) // 服务类型列表
  const petNames = pets.map((p) => p.name) // 宠物名称数组（Picker用）
  const serviceLabels = serviceList.map((s) => s.label) // 服务类型标签数组（Picker用）

  /** 页面加载时获取宠物列表 */
  useEffect(() => {
    loadPets()
  }, [])

  /** 加载用户宠物列表 */
  const loadPets = async () => {
    try {
      const res: any = await getPetList()
      setPets(res.data?.list || []) // 设置宠物列表
    } catch {}
  }

  /**
   * 提交订单
   * 校验必填字段后调用创建订单接口，成功后跳转详情页
   */
  const handleSubmit = async () => {
    if (!pets[selectedPet] || !serviceList[serviceType] || !address || !startTime) {
      Taro.showToast({ title: '请填写完整信息', icon: 'none' }) // 校验不通过提示
      return
    }
    try {
      setLoading(true) // 设置提交中
      const res: any = await createOrder({
        petId: pets[selectedPet].id, // 选中宠物的ID
        serviceType: serviceList[serviceType].value, // 选中服务类型值
        address, // 服务地址
        startTime, // 开始时间
        endTime, // 结束时间
        price: serviceList[serviceType].price // 价格取服务类型默认价
      })
      Taro.showToast({ title: '下单成功', icon: 'success' }) // 成功提示
      setTimeout(() => {
        Taro.navigateTo({ url: `/pages/order-detail/index?id=${res.data.id}` }) // 延迟跳转订单详情
      }, 1500)
    } catch {
    } finally {
      setLoading(false) // 恢复提交状态
    }
  }

  return (
    <View className='order-create'>
      <View className='order-create__field'>
        <Text className='order-create__label'>选择宠物</Text>
        <Picker mode='selector' range={petNames} value={selectedPet} onChange={(e) => setSelectedPet(e.detail.value)}>
          <View className='order-create__picker'>{petNames[selectedPet] || '请选择'}</View> {/* 宠物选择器 */}
        </Picker>
      </View>
      <View className='order-create__field'>
        <Text className='order-create__label'>服务类型</Text>
        <Picker mode='selector' range={serviceLabels} value={serviceType} onChange={(e) => setServiceType(e.detail.value)}>
          <View className='order-create__picker'>{serviceLabels[serviceType] || '请选择'}</View> {/* 服务类型选择器 */}
        </Picker>
      </View>
      <View className='order-create__field'>
        <Text className='order-create__label'>服务时间</Text>
        <Picker mode='date' value={startTime} onChange={(e) => setStartTime(e.detail.value)}>
          <View className='order-create__picker'>{startTime || '请选择日期'}</View> {/* 开始日期选择器 */}
        </Picker>
      </View>
      <View className='order-create__field'>
        <Text className='order-create__label'>结束时间</Text>
        <Picker mode='date' value={endTime} onChange={(e) => setEndTime(e.detail.value)}>
          <View className='order-create__picker'>{endTime || '请选择日期'}</View> {/* 结束日期选择器 */}
        </Picker>
      </View>
      <View className='order-create__field'>
        <Text className='order-create__label'>服务地址</Text>
        <Input className='order-create__input' placeholder='请输入地址' value={address} onInput={(e) => setAddress(e.detail.value)} /> {/* 地址输入框 */}
      </View>
      <View className='order-create__price'>
        <Text className='order-create__price-label'>服务费用</Text>
        <Text className='order-create__price-value'>¥{serviceList[serviceType]?.price || 0}</Text> {/* 根据服务类型显示价格 */}
      </View>
      <Button className='order-create__btn' onClick={handleSubmit} disabled={loading}>
        提交订单 {/* 提交按钮，加载中禁用 */}
      </Button>
    </View>
  )
}
