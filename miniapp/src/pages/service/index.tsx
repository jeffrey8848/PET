/**
 * 服务页（伴宠师端）
 * 伴宠师执行服务的页面，支持录像和导航到服务地址
 * 流程：开始服务(开启录像) -> 结束服务(停止录像、压缩、上传)
 */
import { View, Text, Button } from '@tarojs/components'
import Taro from '@tarojs/taro'
import { useState, useEffect } from 'react'
import { recorder } from '../../utils/recorder'
import { getOrderDetail } from '../../services/order'

/**
 * 服务页组件
 * 从路由参数获取订单ID，提供开始/结束服务和地图导航功能
 */
export default function Service() {
  const [orderId, setOrderId] = useState('') // 当前订单ID
  const [isRecording, setIsRecording] = useState(false) // 是否正在录像
  const [isServicing, setIsServicing] = useState(false) // 是否正在服务中
  const [order, setOrder] = useState<any>(null) // 订单详情数据

  /** 页面加载时获取订单ID并加载订单详情 */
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
      setOrder(res.data) // 设置订单数据
    } catch {}
  }

  /**
   * 开始服务
   * 开启视频录像并标记服务状态
   */
  const handleStartService = () => {
    setIsServicing(true) // 标记服务开始
    recorder.start() // 开始录像
    setIsRecording(true) // 标记录像中
    Taro.showToast({ title: '服务开始，录像已开启', icon: 'none' }) // 提示
  }

  /**
   * 结束服务
   * 停止录像 -> 压缩视频 -> 上传视频 -> 标记服务完成
   */
  const handleStopService = async () => {
    try {
      const videoPath = await recorder.stop() // 停止录像，获取视频路径
      setIsRecording(false) // 标记录像结束
      Taro.showLoading({ title: '上传录像中...' }) // 显示上传loading
      const compressed = await recorder.compressVideo(videoPath) // 压缩视频
      await recorder.uploadVideo(compressed, orderId) // 上传视频
      Taro.hideLoading() // 隐藏loading
      setIsServicing(false) // 标记服务结束
      Taro.showToast({ title: '服务完成', icon: 'success' }) // 成功提示
    } catch {
      Taro.hideLoading() // 隐藏loading
      Taro.showToast({ title: '操作失败', icon: 'none' }) // 失败提示
    }
  }

  /**
   * 地图导航
   * 打开小程序内置地图并定位到服务地址（当前使用默认坐标占位）
   */
  const handleNavigation = () => {
    if (order?.address) {
      Taro.openLocation({
        latitude: 39.9042, // 纬度（默认北京占位）
        longitude: 116.4074, // 经度（默认北京占位）
        name: order.address, // 位置名称
        address: order.address // 详细地址
      })
    }
  }

  return (
    <View className='service'>
      <View className='service__order-info'>
        <Text>订单号：{orderId}</Text> {/* 订单ID */}
        {order && (
          <>
            <Text>宠物：{order.petName}</Text> {/* 宠物名称 */}
            <Text>地址：{order.address}</Text> {/* 服务地址 */}
          </>
        )}
      </View>
      <View className='service__status'>
        <Text className='service__status-text'>
          {isServicing ? (isRecording ? '服务中 - 录像中' : '服务中') : '待开始服务'} {/* 动态状态文本 */}
        </Text>
      </View>
      <View className='service__actions'>
        {!isServicing ? (
          <Button className='service__btn service__btn--start' onClick={handleStartService}>
            开始服务 {/* 开始服务按钮 */}
          </Button>
        ) : (
          <Button className='service__btn service__btn--stop' onClick={handleStopService}>
            结束服务 {/* 结束服务按钮 */}
          </Button>
        )}
        <Button className='service__btn' onClick={handleNavigation}>
          地图导航 {/* 导航按钮 */}
        </Button>
      </View>
    </View>
  )
}
