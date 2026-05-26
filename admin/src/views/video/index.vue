<!-- 视频管理页面 - 查看用户上传的视频列表，支持删除视频 -->
<template>
  <div>
    <el-card>
      <!-- 视频数据表格 -->
      <el-table :data="tableData" v-loading="loading" stripe>
        <!-- 视频ID列 -->
        <el-table-column prop="id" label="ID" width="80" />
        <!-- 视频标题列 -->
        <el-table-column prop="title" label="标题" />
        <!-- 上传者用户名列 -->
        <el-table-column prop="userName" label="上传者" />
        <!-- 上传时间列 -->
        <el-table-column prop="createdAt" label="上传时间" />
        <!-- 操作列：删除视频按钮 -->
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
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
 * 视频管理页面逻辑
 * 处理视频列表查询和删除操作
 */
import { ref, reactive, onMounted } from 'vue'
import { getVideoList, deleteVideo } from '@/api/video' // 视频API
import { ElMessage, ElMessageBox } from 'element-plus' // 消息提示和确认框

/** 表格加载状态 */
const loading = ref(false)
/** 视频列表数据 */
const tableData = ref<any[]>([])
/** 分页信息 */
const pagination = reactive({ page: 1, pageSize: 10, total: 0 }) // 当前页、每页条数、总条数

/**
 * 获取视频列表数据
 * 根据当前分页条件请求后端接口
 */
const fetchData = async () => {
  loading.value = true
  try {
    const res = await getVideoList({ page: pagination.page, pageSize: pagination.pageSize })
    tableData.value = res.data.list // 更新表格数据
    pagination.total = res.data.total // 更新总数
  } finally {
    loading.value = false // 关闭加载状态
  }
}

/**
 * 处理删除视频
 * 弹出确认框 → 调用删除接口 → 刷新列表
 * @param row - 当前行视频数据
 */
const handleDelete = async (row: any) => {
  await ElMessageBox.confirm('确定删除该视频？', '提示', { type: 'warning' }) // 确认删除
  await deleteVideo(row.id) // 调用删除接口
  ElMessage.success('删除成功') // 提示成功
  fetchData() // 刷新列表
}

/** 页面挂载时加载视频列表 */
onMounted(fetchData)
</script>
