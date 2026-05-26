/**
 * Axios请求封装
 * 统一处理token注入、错误提示和401自动跳转登录
 */
import axios from 'axios'
import Taro from '@tarojs/taro'
import { API_BASE_URL } from '../utils/constants'

/** Axios实例，baseURL从常量读取，超时10秒 */
const request = axios.create({
  baseURL: API_BASE_URL, // API基础地址
  timeout: 10000, // 请求超时时间（毫秒）
  headers: { 'Content-Type': 'application/json' } // 默认请求头
})

/**
 * 请求拦截器 - 自动注入Bearer Token
 * 从本地存储读取token并添加到Authorization头
 */
request.interceptors.request.use((config) => {
  const token = Taro.getStorageSync('token') // 从本地存储获取token
  if (token) {
    config.headers.Authorization = `Bearer ${token}` // 注入Bearer认证头
  }
  return config
})

/**
 * 响应拦截器 - 统一错误处理
 * 成功时直接返回data，失败时根据状态码处理：
 * - 401：清除token并跳转登录页
 * - 其他：显示错误提示Toast
 */
request.interceptors.response.use(
  (response) => response.data, // 成功响应，直接返回数据体
  (error) => {
    const status = error.response?.status // HTTP状态码
    if (status === 401) { // 未授权，token过期或无效
      Taro.removeStorageSync('token') // 清除本地存储的token
      Taro.redirectTo({ url: '/pages/login/index' }) // 跳转到登录页
    }
    const message = error.response?.data?.message || '请求失败' // 错误提示信息，默认"请求失败"
    Taro.showToast({ title: message, icon: 'none' }) // 显示错误提示Toast
    return Promise.reject(error) // 返回rejected Promise
  }
)

export default request
