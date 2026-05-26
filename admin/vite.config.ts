/**
 * Vite构建配置文件
 * 配置Vue插件、ElementPlus自动导入、路径别名、开发代理和测试环境
 */
import { defineConfig } from 'vite'
import { resolve } from 'path'
import vue from '@vitejs/plugin-vue'
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'

export default defineConfig({
  /** 插件列表 */
  plugins: [
    /** Vue3单文件组件支持 */
    vue(),
    /** ElementPlus组件自动导入 - 按需加载，无需手动import */
    AutoImport({
      resolvers: [ElementPlusResolver()],
    }),
    /** ElementPlus组件自动注册 - 模板中直接使用无需注册 */
    Components({
      resolvers: [ElementPlusResolver()],
    }),
  ],
  /** 路径解析别名 */
  resolve: {
    alias: {
      /** @ 指向 src 目录，方便模块导入 */
      '@': resolve(__dirname, 'src'),
    },
  },
  /** 开发服务器配置 */
  server: {
    proxy: {
      /** 将 /api 请求代理到后端服务，解决开发环境跨域问题 */
      '/api': {
        target: 'http://localhost:8080', // 后端服务地址
        changeOrigin: true, // 修改请求头中的Origin字段
      },
    },
  },
  /** Vitest测试配置 */
  test: {
    globals: true, // 全局注入测试API（describe/it/expect等）
    environment: 'jsdom', // 使用jsdom模拟浏览器环境
  },
})
