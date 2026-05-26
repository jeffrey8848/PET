/**
 * 生产环境配置
 * 设置生产环境变量和API基础地址，与基础配置合并后使用
 */
import type { UserConfigExport } from '@tarojs/cli'
import merge from 'lodash/merge'

/** 生产环境专属配置 */
const prodConfig: UserConfigExport = {
  env: {
    NODE_ENV: '"production"' // Node环境标识：生产环境
  },
  defineConstants: {
    API_BASE_URL: '"https://api.petcare.com"' // 生产环境API基础地址
  },
  mini: {}, // 小程序端额外配置（暂无）
  h5: {} // H5端额外配置（暂无）
}

/**
 * 导出生产环境配置合并函数
 * @param mergeConfig - 基础配置对象
 * @returns 合并后的完整生产环境配置
 */
export default function (mergeConfig) {
  return merge({}, mergeConfig, prodConfig)
}
