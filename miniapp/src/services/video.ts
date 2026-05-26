/**
 * 视频相关API接口
 * 提供视频上传、列表查询和播放地址获取等接口
 * 视频上传使用Taro原生uploadFile（支持小程序文件上传）
 */
import request from './request'
import Taro from '@tarojs/taro'

/**
 * 上传视频文件
 * 使用Taro原生上传接口，非axios，以支持小程序文件上传
 * @param filePath - 本地视频文件临时路径
 * @param orderId - 关联订单ID
 * @returns 上传任务Promise
 */
export const uploadVideo = (filePath: string, orderId: string) =>
  Taro.uploadFile({
    url: `${require('../utils/constants').API_BASE_URL}/api/video/upload`, // 上传接口完整地址
    filePath, // 本地文件路径
    name: 'video', // 表单文件字段名
    header: { Authorization: `Bearer ${Taro.getStorageSync('token')}` }, // 认证头
    formData: { orderId } // 附带订单ID
  })

/**
 * 获取订单关联的视频列表
 * @param orderId - 订单ID
 * @returns 视频信息列表
 */
export const getVideoList = (orderId: string) =>
  request.get(`/api/video/list/${orderId}`)

/**
 * 获取视频播放地址
 * @param videoId - 视频ID
 * @returns 视频播放URL信息
 */
export const getVideoUrl = (videoId: string) =>
  request.get(`/api/video/url/${videoId}`)
