<template>
  <div class="auth-card">
    <h2>创建账号</h2>
    <el-form ref="formRef" :model="form" :rules="rules" label-width="0">
      <el-form-item prop="username">
        <el-input v-model="form.username" placeholder="用户名 (至少3位)" prefix-icon="User" size="large" />
      </el-form-item>
      <el-form-item prop="password">
        <el-input v-model="form.password" type="password" placeholder="密码 (至少6位)" prefix-icon="Lock" size="large" show-password />
      </el-form-item>
      <el-form-item prop="email">
        <el-input v-model="form.email" placeholder="邮箱 (选填)" prefix-icon="Message" size="large" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" size="large" style="width:100%" @click="handleRegister" :loading="loading">注册</el-button>
      </el-form-item>
    </el-form>
    <div class="text-center">
      <span style="color:#909399">已有账号？</span>
      <el-button link type="primary" @click="$router.push('/login')">去登录</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { authApi } from '../api/index.js'
import { ElMessage } from 'element-plus'

const router = useRouter()
const loading = ref(false)
const form = reactive({ username: '', password: '', email: '' })
const rules = {
  username: [{ required: true, min: 3, message: '用户名至少3位', trigger: 'blur' }],
  password: [{ required: true, min: 6, message: '密码至少6位', trigger: 'blur' }]
}

const handleRegister = async () => {
  loading.value = true
  try {
    const res = await authApi.register(form)
    const data = res.data.data
    localStorage.setItem('token', data.token)
    localStorage.setItem('username', data.username)
    localStorage.setItem('userId', String(data.userId))
    ElMessage.success('注册成功')
    router.push('/dashboard')
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '注册失败')
  } finally {
    loading.value = false
  }
}
</script>
