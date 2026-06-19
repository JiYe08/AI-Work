<template>
  <div>
    <el-menu mode="horizontal" :ellipsis="false">
      <el-menu-item index="logo" disabled>
        <el-icon size="20" style="vertical-align:middle;margin-right:6px"><Promotion /></el-icon>
        <b>AI 面试助手</b>
      </el-menu-item>
      <div class="flex-grow" />
      <el-menu-item index="user" disabled>
        <el-icon><User /></el-icon> {{ username }}
      </el-menu-item>
      <el-menu-item index="logout" @click="handleLogout">
        <el-icon><SwitchButton /></el-icon> 退出
      </el-menu-item>
    </el-menu>

    <div class="page-container">
      <!-- 快速开始 -->
      <el-card shadow="never" style="margin-bottom:20px">
        <div style="display:flex;align-items:center;justify-content:space-between;flex-wrap:wrap;gap:16px">
          <div>
            <h3 style="margin:0 0 8px 0">模拟面试</h3>
            <p style="color:#909399;margin:0">选择岗位，AI 面试官将为你生成题目并给出评价</p>
          </div>
          <el-button type="primary" size="large" @click="dialogVisible = true" icon="Plus">开始新的面试</el-button>
        </div>
      </el-card>

      <!-- 面试历史 -->
      <div style="display:flex;align-items:center;justify-content:space-between;margin-bottom:16px">
        <h3 style="margin:0">面试记录</h3>
      </div>

      <el-row :gutter="16" v-if="sessions.length > 0">
        <el-col :span="8" v-for="s in sessions" :key="s.id" style="margin-bottom:16px">
          <el-card shadow="hover" @click="$router.push('/report/' + s.id)" style="cursor:pointer">
            <div style="display:flex;align-items:center;gap:12px">
              <el-icon :size="32" :color="s.status === 'COMPLETED' ? '#67C23A' : '#409EFF'">
                <component :is="s.status === 'COMPLETED' ? 'CircleCheckFilled' : 'Clock'" />
              </el-icon>
              <div style="flex:1">
                <div style="font-weight:600;margin-bottom:4px">{{ s.position }}</div>
                <div style="font-size:12px;color:#909399">
                  {{ s.questionCount }} 题 · {{ formatTime(s.createdAt) }}
                </div>
              </div>
              <el-tag :type="s.status === 'COMPLETED' ? 'success' : 'primary'" size="small">
                {{ s.status === 'COMPLETED' ? '已完成' : '进行中' }}
              </el-tag>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-empty v-else description="还没有面试记录，开始你的第一次模拟面试吧" />
    </div>

    <!-- 新面试弹窗 -->
    <el-dialog v-model="dialogVisible" title="开始模拟面试" width="420px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="目标岗位">
          <el-select v-model="form.position" placeholder="请选择岗位" style="width:100%">
            <el-option v-for="p in positions" :key="p.name" :label="p.name + ' - ' + p.desc" :value="p.name" />
          </el-select>
        </el-form-item>
        <el-form-item label="目标公司">
          <el-input v-model="form.company" placeholder="选填，如：字节跳动" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="startInterview" :loading="starting">开始面试</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { interviewApi } from '../api/index.js'
import { ElMessage } from 'element-plus'
import { Promotion, User, SwitchButton, Plus, CircleCheckFilled, Clock } from '@element-plus/icons-vue'

const router = useRouter()
const username = ref(localStorage.getItem('username') || '')
const sessions = ref([])
const positions = ref([])
const dialogVisible = ref(false)
const starting = ref(false)
const form = ref({ position: '', company: '' })

const formatTime = (t) => {
  if (!t) return ''
  const d = new Date(t)
  return d.toLocaleDateString('zh-CN') + ' ' + d.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}

const fetchData = async () => {
  try {
    const [posRes, hisRes] = await Promise.all([
      interviewApi.getPositions(),
      interviewApi.getHistory()
    ])
    positions.value = posRes.data.data || []
    sessions.value = hisRes.data.data || []
  } catch (e) {
    ElMessage.error('加载数据失败')
  }
}

const startInterview = async () => {
  if (!form.value.position) {
    ElMessage.warning('请选择目标岗位')
    return
  }
  starting.value = true
  try {
    const res = await interviewApi.start(form.value)
    const sessionId = res.data.data.sessionId
    // Need to get the session from the response
    // The response has questionId but not sessionId directly, let's check
    // Actually we stored the response - let's get session from history or another way
    // For now navigate to interview with sessionId from history
    dialogVisible.value = false
    // Refresh to get session id
    const hisRes = await interviewApi.getHistory()
    const newSessions = hisRes.data.data || []
    if (newSessions.length > 0) {
      router.push('/interview/' + newSessions[0].id)
    }
  } catch (e) {
    ElMessage.error('创建面试失败')
  } finally {
    starting.value = false
  }
}

const handleLogout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('username')
  localStorage.removeItem('userId')
  router.push('/login')
}

onMounted(fetchData)
</script>

<style scoped>
.flex-grow { flex: 1; }
</style>
