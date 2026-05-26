/**
 * Taro项目基础配置
 * 定义项目名称、设计稿尺寸、编译选项、框架等核心构建参数
 */
import type { UserConfigExport } from '@tarojs/cli'

export default {
  projectName: 'pet-miniapp', // 项目名称：宠物伴护小程序
  date: '2026-5-26', // 配置创建日期
  designWidth: 750, // 设计稿宽度（单位px），小程序标准750
  deviceRatio: { // 不同设计稿宽度对应的缩放比率
    640: 2.34 / 2, // 640px设计稿比率
    750: 1, // 750px设计稿比率（标准）
    375: 2, // 375px设计稿比率（H5常用）
    828: 1.81 / 2 // 828px设计稿比率
  },
  sourceRoot: 'src', // 源码根目录
  outputRoot: 'dist', // 编译输出目录
  plugins: [], // Taro插件列表，暂无
  defineConstants: {}, // 编译期常量定义
  copy: { patterns: [], options: {} }, // 文件拷贝配置
  framework: 'react', // 使用React框架
  compiler: 'webpack5', // 使用Webpack5编译器
  mini: { // 小程序端配置
    postcss: { // PostCSS配置
      pxtransform: { enable: true, config: {} }, // px转rpx/rem转换插件
      cssModules: { enable: false, config: { namingPattern: 'as-is', transform: '' } } // CSS Modules配置，默认关闭
    }
  },
  h5: { // H5端配置
    publicPath: '/', // 公共路径
    staticDirectory: 'static', // 静态资源目录
    postcss: { // PostCSS配置
      autoprefixer: { enable: true, config: {} }, // 自动添加浏览器前缀
      cssModules: { enable: false, config: { namingPattern: 'as-is', transform: '' } } // CSS Modules配置，默认关闭
    }
  },
  alias: { // 路径别名
    '@': './src' // @指向src目录
  }
} satisfies UserConfigExport
