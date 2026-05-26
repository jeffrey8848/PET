/**
 * 应用全局配置
 * 定义页面路由、底部Tab栏、导航栏样式等小程序全局设置
 */
export default defineAppConfig({
  pages: [ // 页面路由列表，第一个为首页
    'pages/index/index', // 首页
    'pages/login/index', // 登录页
    'pages/order-create/index', // 创建订单页
    'pages/order-detail/index', // 订单详情页
    'pages/order-list/index', // 订单列表页
    'pages/order-hall/index', // 订单大厅页
    'pages/service/index', // 服务页
    'pages/pet/index', // 宠物页
    'pages/chat/index', // 聊天页
    'pages/profile/index' // 个人中心页
  ],
  tabBar: { // 底部Tab栏配置
    color: '#999999', // Tab文字默认颜色（灰色）
    selectedColor: '#FF6B35', // Tab文字选中颜色（主题橙色）
    backgroundColor: '#ffffff', // Tab栏背景色（白色）
    borderStyle: 'black', // Tab栏上边框样式
    list: [ // Tab项列表，最多5个
      {
        pagePath: 'pages/index/index', // 首页路径
        text: '首页', // Tab文字
        iconPath: 'assets/tab-home.png', // 默认图标
        selectedIconPath: 'assets/tab-home-active.png' // 选中图标
      },
      {
        pagePath: 'pages/order-list/index', // 订单列表路径
        text: '订单', // Tab文字
        iconPath: 'assets/tab-list.png', // 默认图标
        selectedIconPath: 'assets/tab-list-active.png' // 选中图标
      },
      {
        pagePath: 'pages/profile/index', // 个人中心路径
        text: '我的', // Tab文字
        iconPath: 'assets/tab-user.png', // 默认图标
        selectedIconPath: 'assets/tab-user-active.png' // 选中图标
      }
    ]
  },
  window: { // 全局窗口样式配置
    backgroundTextStyle: 'light', // 下拉刷新loading样式
    navigationBarBackgroundColor: '#FF6B35', // 导航栏背景色（主题橙色）
    navigationBarTitleText: '伴宠', // 导航栏默认标题
    navigationBarTextStyle: 'white' // 导航栏文字颜色（白色）
  }
})
