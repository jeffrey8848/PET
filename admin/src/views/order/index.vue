<!-- 订单管理页面 - 查看订单列表，支持按关键词和状态搜索筛选 -->
<template>
  <div>
    <el-card>
      <!-- 搜索表单：按订单号关键词和订单状态搜索 -->
      <el-form :inline="true" :model="searchForm">
        <!-- 订单号搜索输入框 -->
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="搜索订单号" clearable />
        </el-form-item>
        <!-- 订单状态筛选下拉框 -->
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable>
            <el-option label="待支付" value="pending" />
            <el-option label="进行中" value="ongoing" />
            <el-option label="已完成" value="completed" />
            <el-option label="已取消" value="cancelled" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
        </el-form-item>
      </el-form>
      <!-- 订单数据表格 -->
      <el-table :data="tableData" v-loading="loading" stripe>
        <!-- 订单ID列 -->
        <el-table-column prop="id" label="ID" width="80" />
        <!-- 订单号列 -->
        <el-table-column prop="orderNo" label="订单号" />
        <!-- 用户名列 -->
        <el-table-column prop="userName" label="用户" />
        <!-- 伴宠师名列 -->
        <el-table-column prop="sitterName" label="伴宠师" />
        <!-- 服务类型列 -->
        <el-table-column prop="serviceType" label="服务类型" />
        <!-- 金额列 -->
        <el-table-column prop="amount" label="金额" />
        <!-- 订单状态列：不同状态显示不同颜色标签 -->
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="statusMap[row.status]">{{ statusLabel[row.status] }}</el-tag>
          </template>
        </el-table-column>
        <!-- 创建时间列 -->
        <el-table-column prop="createdAt" label="创建时间" />
      </el-table>
      <!-- 分页器 -->
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.pageSize"
        :total="pagination.total"
        layout="total, prev, pager, next"
        @current-change="fetchData"
        style="margin-top: 16px; justify-content: flex-end"
      />
    </el-card>
  </div>
</template>

<script setup lang="ts">
/**
 * 订单管理页面逻辑
 * 处理订单列表查询和搜索筛选
 */
import { ref, reactive, onMounted } from 'vue'
import { getOrderList } from '@/api/order' // 订单API

/** 表格加载状态 */
const loading = ref(false)
/** 订单列表数据 */
const tableData = ref<any[]>([])
/** 搜索表单数据 */
const searchForm = reactive({ keyword: '', status: '' }) // 搜索关键词、订单状态
/** 分页信息 */
const pagination = reactive({ page: 1, pageSize: 10, total: 0 }) // 当前页、每页条数、总条数

/** 状态到标签颜色的映射 */
const statusMap: Record<string, any> = { pending: 'warning', ongoing: 'primary', completed: 'success', cancelled: 'info' } // 待支付-黄色、进行中-蓝色、已完成-绿色、已取消-灰色
/** 状态到显示文本的映射 */
const statusLabel: Record<string, string> = { pending: '待支付', ongoing: '进行中', completed: '已完成', cancelled: '已取消' }

/**
 * 获取订单列表数据
 * 根据当前分页和搜索条件请求后端接口
 */
const fetchData = async () => {
  loading.value = true
  try {
    const res = await getOrderList({ page: pagination.page, pageSize: pagination.pageSize, ...searchForm })
    tableData.value = res.data.list // 更新表格数据
    pagination.total = res.data.total // 更新总数
  } finally {
    loading.value = false // 关闭加载状态
  }
}

/**
 * 处理搜索
 * 重置页码到第1页并重新获取数据
 */
const handleSearch = () => {
  pagination.page = 1 // 搜索时回到第1页
  fetchData()
}

/** 页面挂载时加载订单列表 */
onMounted(fetchData)
</script>
