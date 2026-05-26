/**
 * 聊天页
 * 订单内的即时通讯页面，支持WebSocket实时收发消息
 * 有发送次数限制（MAX_CHAT_COUNT）
 */
import { View, Text, Input, Button } from '@tarojs/components'
import Taro from '@tarojs/taro'
import { useState, useEffect, useRef } from 'react'
import { getChatHistory, sendMessage } from '../../services/chat'
import { useUserStore } from '../../store/userStore'
import { MAX_CHAT_COUNT } from '../../utils/constants'

/** 聊天消息接口 */
interface Message {
  id: string // 消息ID
  content: string // 消息内容
  senderId: string // 发送者ID
  type: string // 消息类型（text/image等）
  createdAt: string // 发送时间
}

/**
 * 聊天页组件
 * 从路由参数获取orderId，加载历史消息并通过WebSocket实时接收新消息
 */
export default function Chat() {
  const [orderId, setOrderId] = useState('') // 当前订单ID
  const [messages, setMessages] = useState<Message[]>([]) // 消息列表
  const [input, setInput] = useState('') // 输入框内容
  const [socket, setSocket] = useState<any>(null) // WebSocket连接任务
  const [sentCount, setSentCount] = useState(0) // 已发送消息计数
  const { token } = useUserStore() // 用户token
  const remaining = MAX_CHAT_COUNT - sentCount // 剩余可发送条数

  /** 页面加载时获取orderId、加载历史消息、建立WebSocket连接 */
  useEffect(() => {
    const params = Taro.getCurrentInstance().router?.params // 获取路由参数
    if (params?.orderId) {
      setOrderId(params.orderId) // 保存订单ID
      loadHistory(params.orderId) // 加载聊天历史
      connectWs(params.orderId) // 建立WebSocket连接
    }
    return () => { // 组件卸载时关闭WebSocket
      if (socket) socket.close({})
    }
  }, [])

  /**
   * 加载聊天历史消息
   * @param oid - 订单ID
   */
  const loadHistory = async (oid: string) => {
    try {
      const res: any = await getChatHistory(oid)
      setMessages(res.data?.list || []) // 设置历史消息列表
    } catch {}
  }

  /**
   * 建立WebSocket连接
   * @param oid - 订单ID
   */
  const connectWs = (oid: string) => {
    const wsUrl = `wss://api.petcare.com/ws/chat?orderId=${oid}&token=${token}` // WebSocket地址
    const task = Taro.connectSocket({ url: wsUrl }) // 建立连接
    task.onMessage((res: any) => { // 监听消息
      try {
        const msg = JSON.parse(res.data) // 解析消息JSON
        setMessages((prev) => [...prev, msg]) // 追加到消息列表
      } catch {}
    })
    setSocket(task) // 保存WebSocket任务引用
  }

  /**
   * 发送消息
   * 校验输入非空且未达发送上限后发送
   */
  const handleSend = async () => {
    if (!input.trim() || remaining <= 0) return // 输入为空或已达上限则不发送
    try {
      const res: any = await sendMessage(orderId, { content: input.trim() }) // 发送消息
      setMessages((prev) => [...prev, res.data]) // 追加到消息列表
      setSentCount((c) => c + 1) // 增加发送计数
      setInput('') // 清空输入框
    } catch {}
  }

  return (
    <View className='chat'>
      <View className='chat__header'>
        <Text className='chat__remaining'>还可发送 {remaining} 条</Text> {/* 剩余发送条数 */}
      </View>
      <View className='chat__messages'>
        {messages.map((msg) => (
          <View key={msg.id} className='chat__message'>
            <Text className='chat__message-text'>{msg.content}</Text> {/* 消息内容 */}
            <Text className='chat__message-time'>{msg.createdAt}</Text> {/* 发送时间 */}
          </View>
        ))}
      </View>
      <View className='chat__input-bar'>
        <Input
          className='chat__input'
          placeholder={remaining > 0 ? '输入消息' : '已达发送上限'} // 动态placeholder
          value={input}
          onInput={(e) => setInput(e.detail.value)}
          disabled={remaining <= 0} // 达上限时禁用输入
        />
        <Button className='chat__send-btn' size='mini' onClick={handleSend} disabled={remaining <= 0}>
          发送 {/* 发送按钮 */}
        </Button>
      </View>
    </View>
  )
}
