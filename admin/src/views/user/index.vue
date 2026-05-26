<!-- 用户管理页面 - 查看用户列表、搜索用户、封禁/解封用户 -->
<template>
  <div>
    <el-card>
      <!-- 搜索表单：按用户名关键词搜索 -->
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="用户名">
          <el-input v-model="searchForm.keyword" placeholder="搜索用户名" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
        </el-form-item>
      </el-form>
      <!-- 用户数据表格 -->
      <el-table :data="tableData" v-loading="loading" stripe>
        <!-- 用户ID列 -->
        <el-table-column prop="id" label="ID" width="80" />
        <!-- 用户名列 -->
        <el-table-column prop="username" label="用户名" />
        <!-- 手机号列 -->
        <el-table-column prop="phone" label="手机号" />
        <!-- 状态列：正常显示绿色标签，封禁显示红色标签 -->
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 'normal' ? 'success' : 'danger'">{{ row.status === 'normal' ? '正常' : '封禁' }}</el-tag>
          </template>
        </el-table-column>
        <!-- 注册时间列 -->
        <el-table-column prop="createdAt" label="注册时间" />
        <!-- 操作列：封禁或解封按钮 -->
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <!-- 正常用户显示封禁按钮 -->
            <el-button v-if="row.status === 'normal'" type="danger" size="small" @click="handleBan(row)">封禁</el-button>
            <!-- 封禁用户显示解封按钮 -->
            <el-button v-else type="success" size="small" @click="handleBan(row)">解封</el-button>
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
 * 用户管理页面逻辑
 * 处理用户列表查询、搜索、封禁/解封操作
 */
import { ref, reactive, onMounted } from 'vue'
import { getUserList, banUser } from '@/api/user' // 用户API
import { ElMessage, ElMessageBox } from 'element-plus' // 消息提示和确认框

/** 表格加载状态 */
const loading = ref(false)
/** 用户列表数据 */
const tableData = ref<any[]>([])
/** 搜索表单数据 */
const searchForm = reactive({ keyword: '' }) // 搜索关键词
/** 分页信息 */
const pagination = reactive({ page: 1, pageSize: 10, total: 0 }) // 当前页、每页条数、总条数

/**
 * 获取用户列表数据
 * 根据当前分页和搜索条件请求后端接口
 */
const fetchData = async () => {
  loading.value = true
  try {
    const res = await getUserList({ page: pagination.page, pageSize: pagination.pageSize, keyword: searchForm.keyword })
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

/**
 * 处理封禁/解封用户
 * 弹出确认框 → 调用接口 → 刷新列表
 * @param row - 当前行用户数据
 */
const handleBan = async (row: any) => {
  const action = row.status === 'normal' ? '封禁' : '解封' // 根据当前状态判断操作类型
  await ElMessageBox.confirm(`确定${action}该用户？`, '提示', { type: 'warning' }) // 确认操作
  await banUser(row.id) // 调用封禁/解封接口
  ElMessage.success(`${action}成功`) // 提示成功
  fetchData() // 刷新列表
}

/** 页面挂载时加载用户列表 */
onMounted(fetchData)
</script>
