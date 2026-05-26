<!-- 财务管理页面 - 查看财务记录列表（收入/提现），处理提现申请 -->
<template>
  <div>
    <el-card>
      <!-- 财务记录数据表格 -->
      <el-table :data="tableData" v-loading="loading" stripe>
        <!-- 记录ID列 -->
        <el-table-column prop="id" label="ID" width="80" />
        <!-- 用户名列 -->
        <el-table-column prop="userName" label="用户" />
        <!-- 类型列：提现或收入 -->
        <el-table-column prop="type" label="类型">
          <template #default="{ row }">
            <el-tag>{{ row.type === 'withdraw' ? '提现' : '收入' }}</el-tag>
          </template>
        </el-table-column>
        <!-- 金额列 -->
        <el-table-column prop="amount" label="金额" />
        <!-- 处理状态列：待处理显示黄色，已处理显示绿色 -->
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 'pending' ? 'warning' : 'success'">{{ row.status === 'pending' ? '待处理' : '已处理' }}</el-tag>
          </template>
        </el-table-column>
        <!-- 创建时间列 -->
        <el-table-column prop="createdAt" label="时间" />
        <!-- 操作列：待处理的提现记录显示处理按钮 -->
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <!-- 待处理状态：显示处理提现按钮 -->
            <el-button v-if="row.status === 'pending'" type="primary" size="small" @click="handleWithdrawAction(row)">处理提现</el-button>
            <!-- 已处理状态：显示横杠 -->
            <span v-else>-</span>
          </template>
        </el-table-column>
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
 * 财务管理页面逻辑
 * 处理财务记录列表查询和提现申请处理
 */
import { ref, reactive, onMounted } from 'vue'
import { getFinanceList, handleWithdraw } from '@/api/finance' // 财务API
import { ElMessage, ElMessageBox } from 'element-plus' // 消息提示和确认框

/** 表格加载状态 */
const loading = ref(false)
/** 财务记录列表数据 */
const tableData = ref<any[]>([])
/** 分页信息 */
const pagination = reactive({ page: 1, pageSize: 10, total: 0 }) // 当前页、每页条数、总条数

/**
 * 获取财务记录列表数据
 * 根据当前分页条件请求后端接口
 */
const fetchData = async () => {
  loading.value = true
  try {
    const res = await getFinanceList({ page: pagination.page, pageSize: pagination.pageSize })
    tableData.value = res.data.list // 更新表格数据
    pagination.total = res.data.total // 更新总数
  } finally {
    loading.value = false // 关闭加载状态
  }
}

/**
 * 处理提现申请
 * 弹出确认框 → 调用处理提现接口 → 刷新列表
 * @param row - 当前行财务记录数据
 */
const handleWithdrawAction = async (row: any) => {
  await ElMessageBox.confirm('确定处理该提现？', '提示', { type: 'warning' }) // 确认操作
  await handleWithdraw(row.id) // 调用处理提现接口
  ElMessage.success('处理成功') // 提示成功
  fetchData() // 刷新列表
}

/** 页面挂载时加载财务记录列表 */
onMounted(fetchData)
</script>
