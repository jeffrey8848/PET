/**
 * Axios请求封装
 * 创建带拦截器的axios实例，统一处理令牌注入和错误响应（401自动跳转登录）
 */
import axios from 'axios'
import { getToken, removeToken } from '@/utils/auth' // 令牌存取工具
import { ElMessage } from 'element-plus' // ElementPlus消息提示
import router from '@/router' // 路由实例，用于401跳转

/** 创建axios实例，配置基础URL和超时时间 */
const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL, // 从环境变量读取API基础地址
  timeout: 10000, // 请求超时时间：10秒
})

/** 请求拦截器 - 自动在请求头中注入JWT令牌 */
request.interceptors.request.use(
  (config) => {
    const token = getToken() // 从本地存储获取令牌
    if (token) {
      /** 在Authorization头中注入Bearer令牌，用于后端鉴权 */
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

/** 响应拦截器 - 统一处理响应数据和错误 */
request.interceptors.response.use(
  /** 成功响应：直接返回data层数据，简化调用方取值 */
  (response) => response.data,
  /** 错误响应：401自动登出跳转，其他错误显示提示消息 */
  (error) => {
    if (error.response?.status === 401) {
      /** 令牌过期或无效：清除本地令牌并跳转到登录页 */
      removeToken()
      router.push('/login')
      ElMessage.error('登录已过期，请重新登录')
    } else {
      /** 其他错误：显示后端返回的错误消息或默认提示 */
      ElMessage.error(error.response?.data?.message || '请求失败')
    }
    return Promise.reject(error)
  }
)

export default request
