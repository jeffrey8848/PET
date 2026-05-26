/**
 * 应用入口文件
 * 初始化Vue3应用，注册ElementPlus、Pinia状态管理和路由
 */
import { createApp } from 'vue'
import ElementPlus from 'element-plus' // ElementPlus UI组件库
import 'element-plus/dist/index.css' // ElementPlus样式
import { createPinia } from 'pinia' // Pinia状态管理
import router from './router' // 路由实例
import App from './App.vue' // 根组件

/** 创建Vue应用实例 */
const app = createApp(App)

/** 注册ElementPlus UI组件库 */
app.use(ElementPlus)
/** 注册Pinia状态管理 */
app.use(createPinia())
/** 注册路由 */
app.use(router)

/** 挂载应用到 #app DOM节点 */
app.mount('#app')
