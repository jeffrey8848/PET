<!-- 登录页面 - 管理员通过用户名密码登录后台管理系统 -->
<template>
  <div class="login-container">
    <!-- 登录卡片容器 -->
    <el-card class="login-card">
      <!-- 卡片头部：系统标题 -->
      <template #header>
        <h2>宠物代遛代喂平台 - 后台管理</h2>
      </template>
      <!-- 登录表单：包含用户名和密码字段 -->
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <!-- 用户名输入项 -->
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <!-- 密码输入项，支持显示/隐藏密码 -->
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <!-- 登录按钮，提交时显示loading状态 -->
        <el-form-item>
          <el-button type="primary" :loading="loading" style="width: 100%" @click="handleLogin">登录</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
/**
 * 登录页面逻辑
 * 处理表单验证、登录请求和页面跳转
 */
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router' // 路由跳转
import { useUserStore } from '@/store/user' // 用户状态管理
import type { FormInstance, FormRules } from 'element-plus' // 表单类型

/** 路由实例，用于登录成功后跳转 */
const router = useRouter()
/** 用户状态存储，用于调用登录方法 */
const userStore = useUserStore()
/** 表单组件引用，用于触发表单验证 */
const formRef = ref<FormInstance>()
/** 登录按钮加载状态，防止重复提交 */
const loading = ref(false)

/** 登录表单数据 */
const form = reactive({
  username: '', // 用户名
  password: '', // 密码
})

/** 表单验证规则 - 用户名和密码均为必填 */
const rules: FormRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

/**
 * 处理登录
 * 验证表单 → 调用登录接口 → 跳转仪表盘页面
 */
const handleLogin = async () => {
  const valid = await formRef.value?.validate().catch(() => false) // 触发表单验证
  if (!valid) return // 验证不通过则返回
  loading.value = true // 显示按钮加载状态
  try {
    await userStore.login(form.username, form.password) // 调用登录接口
    router.push('/dashboard') // 登录成功，跳转到仪表盘
  } finally {
    loading.value = false // 无论成功失败都关闭加载状态
  }
}
</script>

<style scoped>
/* 登录容器：全屏居中布局 */
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background: #f0f2f5;
}
/* 登录卡片：固定宽度 */
.login-card {
  width: 420px;
}
/* 标题居中 */
.login-card h2 {
  text-align: center;
  margin: 0;
}
</style>
