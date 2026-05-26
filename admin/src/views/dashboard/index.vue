<!-- 仪表盘页面 - 展示系统核心运营数据统计概览 -->
<template>
  <div class="dashboard">
    <!-- 统计卡片行，4列等宽布局 -->
    <el-row :gutter="20">
      <!-- 今日订单数 -->
      <el-col :span="6">
        <el-card shadow="hover">
          <el-statistic title="今日订单" :value="stats.todayOrders" />
        </el-card>
      </el-col>
      <!-- 待审核伴宠师数量 -->
      <el-col :span="6">
        <el-card shadow="hover">
          <el-statistic title="待审核" :value="stats.pendingAudit" />
        </el-card>
      </el-col>
      <!-- 总收入金额 -->
      <el-col :span="6">
        <el-card shadow="hover">
          <el-statistic title="总收入" :value="stats.totalIncome" prefix="¥" />
        </el-card>
      </el-col>
      <!-- 活跃用户数 -->
      <el-col :span="6">
        <el-card shadow="hover">
          <el-statistic title="活跃用户" :value="stats.activeUsers" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
/**
 * 仪表盘逻辑
 * 页面加载时从后端获取统计数据
 */
import { ref, onMounted } from 'vue'
import request from '@/api/request' // HTTP请求实例

/** 统计数据对象 */
const stats = ref({
  todayOrders: 0, // 今日订单数
  pendingAudit: 0, // 待审核数
  totalIncome: 0, // 总收入
  activeUsers: 0, // 活跃用户数
})

/**
 * 组件挂载时获取仪表盘统计数据
 * 调用后端接口获取各项运营指标
 */
onMounted(async () => {
  try {
    const res = await request.get('/admin/dashboard/stats') // 请求统计数据接口
    stats.value = res.data // 更新统计数据
  } catch {}
})
</script>

<style scoped>
/* 仪表盘内边距 */
.dashboard {
  padding: 20px 0;
}
</style>
