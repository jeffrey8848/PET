/**
 * 视频录制工具类
 * 封装Taro录制管理器，提供视频录制、停止、压缩和上传功能
 */
import Taro from '@tarojs/taro'

/**
 * 视频录制工具类
 * 封装小程序原生录制API，支持录制、停止、压缩和上传
 */
class RecorderUtil {
  private recorderManager: any = null // Taro录制管理器实例（懒初始化）
  private videoPath: string = '' // 最近一次录制的视频临时路径

  /**
   * 获取录制管理器实例（懒初始化）
   * @returns Taro录制管理器
   */
  getManager() {
    if (!this.recorderManager) {
      this.recorderManager = Taro.getRecorderManager() // 首次调用时创建管理器
    }
    return this.recorderManager
  }

  /**
   * 开始录制视频
   * @param options - 录制选项
   * @param options.duration - 最大录制时长（秒），默认600秒
   * @param options.format - 输出格式，默认mp4
   */
  start(options?: { duration?: number; format?: string }) {
    const manager = this.getManager()
    manager.start({
      duration: options?.duration || 600, // 最大录制时长
      format: options?.format || 'mp4', // 输出格式
      recordDuration: 600 // 录制时长参数
    })
  }

  /**
   * 停止录制
   * @returns Promise，resolve为录制视频的临时路径
   */
  stop(): Promise<string> {
    return new Promise((resolve) => {
      const manager = this.getManager()
      manager.onStop((res: any) => { // 监听录制停止事件
        this.videoPath = res.tempVideoPath || res.tempFilePath // 保存视频临时路径
        resolve(this.videoPath)
      })
      manager.stop() // 触发停止
    })
  }

  /**
   * 压缩视频文件
   * @param filePath - 视频文件路径，默认使用最近录制的路径
   * @returns 压缩后的临时文件路径，压缩失败返回原路径，无路径返回空串
   */
  async compressVideo(filePath?: string): Promise<string> {
    const path = filePath || this.videoPath // 优先使用传入路径
    if (!path) return '' // 无路径返回空串
    try {
      const res = await Taro.compressVideo({
        src: path, // 源文件路径
        quality: 'medium' // 中等质量压缩
      })
      return res.tempFilePath // 返回压缩后临时路径
    } catch {
      return path // 压缩失败返回原路径
    }
  }

  /**
   * 上传视频到服务器
   * @param filePath - 视频文件路径，默认使用最近录制的路径
   * @param orderId - 关联订单ID
   * @returns 上传后的视频URL，失败返回空串
   */
  async uploadVideo(filePath?: string, orderId?: string): Promise<string> {
    const path = filePath || this.videoPath // 优先使用传入路径
    if (!path) return '' // 无路径返回空串
    try {
      const res = await Taro.uploadFile({
        url: `${require('../utils/constants').API_BASE_URL}/api/video/upload`, // 上传接口地址
        filePath: path, // 待上传文件路径
        name: 'video', // 表单文件字段名
        header: {
          Authorization: `Bearer ${Taro.getStorageSync('token')}` // Bearer认证头
        },
        formData: { orderId: orderId || '' } // 附带订单ID
      })
      const data = JSON.parse(res.data) // 解析上传响应
      return data.url || '' // 返回视频URL
    } catch {
      return '' // 上传失败返回空串
    }
  }
}

/** 录制工具单例，全局使用 */
export const recorder = new RecorderUtil()
