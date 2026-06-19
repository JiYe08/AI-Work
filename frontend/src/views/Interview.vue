<template>
  <div>
    <el-menu mode="horizontal" :ellipsis="false">
      <el-menu-item index="back" @click="$router.push('/dashboard')">
        <el-icon><ArrowLeft /></el-icon> 返回
      </el-menu-item>
      <div class="flex-grow" />
      <el-menu-item index="title" disabled>
        <b>模拟面试 · {{ position }}</b>
      </el-menu-item>
      <div class="flex-grow" />
      <el-tag type="warning" v-if="questionCount < 5">第 {{ questionCount }}/5 题</el-tag>
      <el-tag type="success" v-else>已完成</el-tag>
    </el-menu>

    <div class="page-container" style="max-width:800px">
      <el-card v-if="currentQuestion && !showFeedback" shadow="never">
        <template #header>
          <div style="display:flex;align-items:center;gap:8px">
            <el-icon :size="20" color="#409EFF"><QuestionFilled /></el-icon>
            <span style="font-weight:600">第 {{ currentQuestion.orderIndex }} 题</span>
          </div>
        </template>
        <p style="font-size:16px;line-height:1.8;margin:16px 0;white-space:pre-wrap">
          {{ currentQuestion.question }}
        </p>
        <el-input
          v-model="userAnswer"
          type="textarea"
          :rows="6"
          placeholder="输入你的回答..."
          style="margin:16px 0"
        />
        <div style="text-align:right">
          <el-button type="primary" @click="submitAnswer" :loading="submitting" icon="Check">提交回答</el-button>
        </div>
      </el-card>

      <el-card v-if="showFeedback && feedback" shadow="never">
        <template #header>
          <div style="display:flex;align-items:center;gap:8px">
            <el-icon :size="20" color="#67C23A"><CircleCheckFilled /></el-icon>
            <span style="font-weight:600">AI 评价</span>
            <el-tag :type="scoreColor" style="margin-left:auto">
              得分: {{ feedbackScore }}/10
            </el-tag>
          </div>
        </template>
        <div style="white-space:pre-wrap;line-height:1.8;font-size:14px">{{ feedback }}</div>
        <div style="margin-top:20px;text-align:center">
          <el-button v-if="questionCount < 5" type="primary" @click="nextQuestion" icon="ArrowRight">
            下一题
          </el-button>
          <el-button v-else type="success" @click="viewReport" icon="DataAnalysis">
            查看报告
          </el-button>
        </div>
      </el-card>

      <el-card v-if="currentQuestion && currentQuestion.lastQuestion && !showFeedback" shadow="never">
        <el-empty description="面试已结束" />
        <div style="text-align:center">
          <el-button type="primary" @click="viewReport">查看报告</el-button>
        </div>
      </el-card>

      <el-skeleton :rows="6" animated v-if="loading" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { interviewApi } from '../api/index.js'
import { ElMessage } from 'element-plus'
import { ArrowLeft, QuestionFilled, CircleCheckFilled } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const sessionId = route.params.sessionId
const position = ref('')
const currentQuestion = ref(null)
const userAnswer = ref('')
const showFeedback = ref(false)
const feedback = ref('')
const feedbackScore = ref(0)
const questionCount = ref(0)
const loading = ref(true)
const submitting = ref(false)

const scoreColor = computed(() => {
  if (feedbackScore.value >= 7) return 'success'
  if (feedbackScore.value >= 4) return 'warning'
  return 'danger'
})

const loadSession = async () => {
  try {
    const res = await interviewApi.getReport(sessionId)
    const data = res.data.data
    position.value = data.position
    questionCount.value = data.totalQuestions
    if (data.questions && data.questions.length > 0) {
      const lastQ = data.questions[data.questions.length - 1]
      if (!lastQ.feedback) {
        currentQuestion.value = { questionId: lastQ.questionId, question: lastQ.question, orderIndex: data.questions.length }
        showFeedback.value = false
      }
    }
    if (!currentQuestion.value) {
      await fetchNextQuestion()
    }
  } catch (e) {
    ElMessage.error('加载面试失败')
  } finally {
    loading.value = false
  }
}

const fetchNextQuestion = async () => {
  try {
    const res = await interviewApi.next(sessionId)
    const data = res.data.data
    if (data.lastQuestion) {
      currentQuestion.value = { lastQuestion: true }
    } else {
      currentQuestion.value = data
    }
  } catch (e) {
    ElMessage.error('获取题目失败')
  }
}

const submitAnswer = async () => {
  if (!userAnswer.value.trim()) {
    ElMessage.warning('请先输入回答')
    return
  }
  submitting.value = true
  try {
    const res = await interviewApi.answer(sessionId, currentQuestion.value.questionId, { answer: userAnswer.value })
    const data = res.data.data
    feedback.value = data.feedback
    feedbackScore.value = data.score
    showFeedback.value = true
    questionCount.value++
  } catch (e) {
    ElMessage.error('提交失败')
  } finally {
    submitting.value = false
  }
}

const nextQuestion = async () => {
  showFeedback.value = false
  feedback.value = ''
  userAnswer.value = ''
  await fetchNextQuestion()
}

const viewReport = () => {
  router.push('/report/' + sessionId)
}

onMounted(loadSession)
</script>

<style scoped>
.flex-grow { flex: 1; }
</style>
