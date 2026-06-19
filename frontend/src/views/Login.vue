<template>
  <div class="auth-card">
    <h2><el-icon size="24" style="vertical-align:middle;margin-right:8px"><Promotion /></el-icon>AI 面试助手</h2>
    <p class="text-center mb20" style="color:#909399;font-size:14px">智能面试练习平台，助力 offer 到手</p>
    <el-form ref="formRef" :model="form" :rules="rules" label-width="0">
      <el-form-item prop="username">
        <el-input v-model="form.username" placeholder="用户名" prefix-icon="User" size="large" />
      </el-form-item>
      <el-form-item prop="password">
        <el-input v-model="form.password" type="password" placeholder="密码" prefix-icon="Lock" size="large" show-password />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" size="large" style="width:100%" @click="handleLogin" :loading="loading">登录</el-button>
      </el-form-item>
    </el-form>
    <div class="text-center">
      <span style="color:#909399">还没有账号？</span>
      <el-button link type="primary" @click="$router.push('/register')">立即注册</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { authApi } from '../api/index.js'
import { ElMessage } from 'element-plus'
import { Promotion } from '@element-plus/icons-vue'

const router = useRouter()
const loading = ref(false)
const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  loading.value = true
  try {
    const res = await authApi.login(form)
    const data = res.data.data
    localStorage.setItem('token', data.token)
    localStorage.setItem('username', data.username)
    localStorage.setItem('userId', String(data.userId))
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '登录失败')
  } finally {
    loading.value = false
  }
}
</script>
