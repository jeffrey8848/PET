<!-- 伴宠师审核页面 - 查看待审核伴宠师列表并进行通过/拒绝操作 -->
<template>
  <div>
    <el-card>
      <!-- 伴宠师数据表格 -->
      <el-table :data="tableData" v-loading="loading" stripe>
        <!-- 伴宠师ID列 -->
        <el-table-column prop="id" label="ID" width="80" />
        <!-- 真实姓名列 -->
        <el-table-column prop="realName" label="姓名" />
        <!-- 手机号列 -->
        <el-table-column prop="phone" label="手机号" />
        <!-- 审核状态列：不同状态显示不同颜色标签 -->
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="statusMap[row.status]">{{ statusLabel[row.status] }}</el-tag>
          </template>
        </el-table-column>
        <!-- 申请时间列 -->
        <el-table-column prop="appliedAt" label="申请时间" />
        <!-- 操作列：待审核状态显示通过/拒绝按钮，其他状态显示状态文本 -->
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <!-- 待审核状态：显示通过和拒绝按钮 -->
            <template v-if="row.status === 'pending'">
              <el-button type="success" size="small" @click="handleAudit(row, 'approved')">通过</el-button>
              <el-button type="danger" size="small" @click="handleAudit(row, 'rejected')">拒绝</el-button>
            </template>
            <!-- 非待审核状态：显示当前状态文本 -->
            <span v-else>{{ statusLabel[row.status] }}</span>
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
 * 伴宠师审核页面逻辑
 * 处理伴宠师列表查询和审核（通过/拒绝）操作
 */
import { ref, reactive, onMounted } from 'vue'
import { getSitterList, auditSitter } from '@/api/sitter' // 伴宠师API
import { ElMessage, ElMessageBox } from 'element-plus' // 消息提示和确认框

/** 表格加载状态 */
const loading = ref(false)
/** 伴宠师列表数据 */
const tableData = ref<any[]>([])
/** 分页信息 */
const pagination = reactive({ page: 1, pageSize: 10, total: 0 }) // 当前页、每页条数、总条数

/** 状态到标签颜色的映射 */
const statusMap: Record<string, any> = { pending: 'warning', approved: 'success', rejected: 'danger' } // 待审核-黄色、已通过-绿色、已拒绝-红色
/** 状态到显示文本的映射 */
const statusLabel: Record<string, string> = { pending: '待审核', approved: '已通过', rejected: '已拒绝' }

/**
 * 获取伴宠师列表数据
 * 根据当前分页条件请求后端接口
 */
const fetchData = async () => {
  loading.value = true
  try {
    const res = await getSitterList({ page: pagination.page, pageSize: pagination.pageSize })
    tableData.value = res.data.list // 更新表格数据
    pagination.total = res.data.total // 更新总数
  } finally {
    loading.value = false // 关闭加载状态
  }
}

/**
 * 处理审核操作
 * 弹出确认框 → 调用审核接口 → 刷新列表
 * @param row - 当前行伴宠师数据
 * @param status - 审核结果：'approved'(通过) 或 'rejected'(拒绝)
 */
const handleAudit = async (row: any, status: string) => {
  const label = status === 'approved' ? '通过' : '拒绝' // 操作描述文本
  await ElMessageBox.confirm(`确定${label}该伴宠师？`, '提示', { type: 'warning' }) // 确认操作
  await auditSitter(row.id, status) // 调用审核接口
  ElMessage.success(`已${label}`) // 提示成功
  fetchData() // 刷新列表
}

/** 页面挂载时加载伴宠师列表 */
onMounted(fetchData)
</script>
