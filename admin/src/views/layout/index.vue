<!-- 主布局页面 - 侧边栏导航 + 顶栏用户信息 + 内容区路由出口 -->
<template>
  <el-container class="layout-container">
    <!-- 侧边栏：系统Logo和导航菜单 -->
    <el-aside width="220px">
      <!-- 系统Logo文字 -->
      <div class="logo">宠物代遛代喂</div>
      <!-- 导航菜单：根据路由路径高亮当前菜单项 -->
      <el-menu :default-active="route.path" router background-color="#304156" text-color="#bfcbd9" active-text-color="#409eff">
        <!-- 仪表盘菜单项 -->
        <el-menu-item index="/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <span>仪表盘</span>
        </el-menu-item>
        <!-- 用户管理菜单项 -->
        <el-menu-item index="/user">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        <!-- 伴宠师审核菜单项 -->
        <el-menu-item index="/sitter">
          <el-icon><Avatar /></el-icon>
          <span>伴宠师审核</span>
        </el-menu-item>
        <!-- 订单管理菜单项 -->
        <el-menu-item index="/order">
          <el-icon><List /></el-icon>
          <span>订单管理</span>
        </el-menu-item>
        <!-- 视频管理菜单项 -->
        <el-menu-item index="/video">
          <el-icon><VideoCamera /></el-icon>
          <span>视频管理</span>
        </el-menu-item>
        <!-- 财务管理菜单项 -->
        <el-menu-item index="/finance">
          <el-icon><Money /></el-icon>
          <span>财务管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <!-- 右侧区域：顶栏 + 主内容 -->
    <el-container>
      <!-- 顶栏：显示管理员名称和退出按钮 -->
      <el-header>
        <div class="header-right">
          <!-- 管理员用户名，未获取到则显示"管理员" -->
          <span>{{ userStore.adminInfo.username || '管理员' }}</span>
          <!-- 退出登录按钮 -->
          <el-button type="text" @click="handleLogout">退出</el-button>
        </div>
      </el-header>
      <!-- 主内容区：渲染子路由页面 -->
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
/**
 * 主布局逻辑
 * 提供导航菜单和退出登录功能
 */
import { useRouter, useRoute } from 'vue-router' // 路由实例
import { useUserStore } from '@/store/user' // 用户状态管理
import { DataAnalysis, User, Avatar, List, VideoCamera, Money } from '@element-plus/icons-vue' // 菜单图标

/** 路由实例，用于退出后跳转登录页 */
const router = useRouter()
/** 当前路由信息，用于菜单高亮 */
const route = useRoute()
/** 用户状态存储，用于获取管理员信息和执行登出 */
const userStore = useUserStore()

/**
 * 处理退出登录
 * 清除登录状态并跳转到登录页
 */
const handleLogout = () => {
  userStore.logout() // 清除令牌和管理员信息
  router.push('/login') // 跳转到登录页
}
</script>

<style scoped>
/* 布局容器：全屏高度 */
.layout-container {
  height: 100vh;
}
/* 侧边栏：深色背景 */
.el-aside {
  background: #304156;
}
/* Logo区域：居中白色文字 */
.logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  color: #fff;
  font-size: 18px;
  font-weight: bold;
  border-bottom: 1px solid #3a4a5b;
}
/* 顶栏：右对齐内容 */
.el-header {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  background: #fff;
  border-bottom: 1px solid #e6e6e6;
}
/* 顶栏右侧：用户名和退出按钮 */
.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}
</style>
