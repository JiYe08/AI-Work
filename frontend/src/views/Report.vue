<template>
  <div>
    <el-menu mode="horizontal" :ellipsis="false">
      <el-menu-item index="back" @click="$router.push('/dashboard')">
        <el-icon><ArrowLeft /></el-icon> 返回
      </el-menu-item>
      <div class="flex-grow" />
      <el-menu-item index="title" disabled><b>面试报告 · {{ report.position }}</b></el-menu-item>
      <div class="flex-grow" />
    </el-menu>

    <div class="page-container" style="max-width:800px" v-loading="loading">
      <!-- 总览 -->
      <el-row :gutter="16" style="margin-bottom:20px">
        <el-col :span="6">
          <el-statistic title="总分" :value="report.averageScore" :precision="1">
            <template #suffix>/10</template>
          </el-statistic>
        </el-col>
        <el-col :span="6">
          <el-statistic title="已回答" :value="report.answeredQuestions" />
        </el-col>
        <el-col :span="6">
          <el-statistic title="总题数" :value="report.totalQuestions" />
        </el-col>
        <el-col :span="6">
          <el-statistic title="状态" :value="report.status === 'COMPLETED' ? '已完成' : '进行中'" />
        </el-col>
      </el-row>

      <el-card v-if="report.company" shadow="never" style="margin-bottom:16px">
        <el-tag>目标公司: {{ report.company }}</el-tag>
      </el-card>

      <!-- 每道题 -->
      <el-card shadow="never" style="margin-bottom:16px" v-for="(q, i) in questions" :key="i">
        <template #header>
          <div style="display:flex;align-items:center;justify-content:space-between">
            <span style="font-weight:600">第 {{ i + 1 }} 题</span>
            <el-tag v-if="q.score" :type="q.score >= 7 ? 'success' : q.score >= 4 ? 'warning' : 'danger'" size="small">
              {{ q.score }}/10
            </el-tag>
          </div>
        </template>
        <p style="margin-bottom:12px;line-height:1.6">{{ q.questionText }}</p>
        <el-divider />
        <div v-if="q.feedback" style="white-space:pre-wrap;line-height:1.6;font-size:14px;background:#f9f9f9;padding:12px;border-radius:8px">
          {{ q.feedback }}
        </div>
        <el-empty v-else description="该题尚未回答" :image-size="60" />
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { interviewApi } from '../api/index.js'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const loading = ref(true)
const report = reactive({
  sessionId: '', position: '', company: '', status: '',
  totalQuestions: 0, answeredQuestions: 0, averageScore: 0
})
const questions = ref([])

onMounted(async () => {
  try {
    const res = await interviewApi.getReport(route.params.sessionId)
    const data = res.data.data
    Object.assign(report, data)
    questions.value = data.questions || []
  } catch (e) {
    ElMessage.error('加载报告失败')
  } finally {
    loading.value = false
  }
})
</script>
