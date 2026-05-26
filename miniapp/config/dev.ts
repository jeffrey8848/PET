/**
 * 开发环境配置
 * 设置开发环境变量和API基础地址，与基础配置合并后使用
 */
import type { UserConfigExport } from '@tarojs/cli'
import merge from 'lodash/merge'

/** 开发环境专属配置 */
const devConfig: UserConfigExport = {
  env: {
    NODE_ENV: '"development"' // Node环境标识：开发环境
  },
  defineConstants: {
    API_BASE_URL: '"https://dev-api.petcare.com"' // 开发环境API基础地址
  },
  mini: {}, // 小程序端额外配置（暂无）
  h5: {} // H5端额外配置（暂无）
}

/**
 * 导出开发环境配置合并函数
 * @param mergeConfig - 基础配置对象
 * @returns 合并后的完整开发环境配置
 */
export default function (mergeConfig) {
  return merge({}, mergeConfig, devConfig)
}
