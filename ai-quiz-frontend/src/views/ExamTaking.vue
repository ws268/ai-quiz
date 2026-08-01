<template>
  <div class="exam-taking-container" v-loading="loading">
    <el-card v-if="exam" shadow="never">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span style="font-size: 18px; font-weight: bold">{{ exam.title }}</span>
          <div style="display: flex; align-items: center; gap: 16px">
            <el-tag type="danger" size="large">
              <el-icon><Timer /></el-icon>
              剩余时间: {{ formatTime(remainingTime) }}
            </el-tag>
            <el-button type="primary" @click="handleSubmit" :loading="submitting">提交答卷</el-button>
          </div>
        </div>
      </template>

      <div v-for="(q, idx) in exam.questions" :key="q.id" class="question-block">
        <div class="question-header">
          <span class="question-number">第{{ idx + 1 }}题</span>
          <el-tag size="small" :type="['', 'success', 'warning', 'danger'][q.difficulty]">
            {{ typeMap[q.type] }}
          </el-tag>
        </div>
        <div class="question-content">{{ q.content }}</div>

        <div v-if="q.type === 'SINGLE_CHOICE'" class="question-options">
          <el-radio-group v-model="answers[q.id]">
            <el-radio v-for="opt in parseOptions(q.optionsJson)" :key="opt.label" :label="opt.label" style="display: block; margin: 8px 0">
              {{ opt.label }}. {{ opt.text }}
            </el-radio>
          </el-radio-group>
        </div>

        <div v-else-if="q.type === 'MULTI_CHOICE'" class="question-options">
          <el-checkbox-group v-model="answers[q.id]">
            <el-checkbox v-for="opt in parseOptions(q.optionsJson)" :key="opt.label" :label="opt.label" style="display: block; margin: 8px 0">
              {{ opt.label }}. {{ opt.text }}
            </el-checkbox>
          </el-checkbox-group>
        </div>

        <div v-else-if="q.type === 'TRUE_FALSE'" class="question-options">
          <el-radio-group v-model="answers[q.id]">
            <el-radio label="TRUE" style="display: block; margin: 8px 0">正确</el-radio>
            <el-radio label="FALSE" style="display: block; margin: 8px 0">错误</el-radio>
          </el-radio-group>
        </div>

        <div v-else-if="q.type === 'SHORT_ANSWER'" class="question-options">
          <el-input v-model="answers[q.id]" type="textarea" :rows="4" placeholder="请输入你的答案" />
        </div>

        <el-divider v-if="idx < exam.questions.length - 1" />
      </div>

      <div style="text-align: center; margin-top: 30px">
        <el-button type="primary" size="large" @click="handleSubmit" :loading="submitting">提交答卷</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { examApi, examRecordApi } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const typeMap = { SINGLE_CHOICE: '单选题', MULTI_CHOICE: '多选题', TRUE_FALSE: '判断题', SHORT_ANSWER: '简答题' }

const loading = ref(true)
const submitting = ref(false)
const exam = ref(null)
const answers = ref({})
const remainingTime = ref(0)
const recordId = ref(null)
let timer = null

onMounted(async () => {
  recordId.value = route.query.recordId
  try {
    const res = await examApi.getForTaking(route.params.id)
    exam.value = res.data
    remainingTime.value = res.data.duration * 60
    // Initialize answers
    res.data.questions.forEach(q => {
      if (q.type === 'MULTI_CHOICE') {
        answers.value[q.id] = []
      } else {
        answers.value[q.id] = ''
      }
    })
    // Start countdown
    timer = setInterval(() => {
      remainingTime.value--
      if (remainingTime.value <= 0) {
        clearInterval(timer)
        ElMessage.warning('考试时间到，自动提交！')
        handleSubmit()
      }
    }, 1000)
  } finally {
    loading.value = false
  }
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})

const formatTime = (seconds) => {
  const h = Math.floor(seconds / 3600)
  const m = Math.floor((seconds % 3600) / 60)
  const s = seconds % 60
  return `${h.toString().padStart(2, '0')}:${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}`
}

const parseOptions = (json) => {
  try { return JSON.parse(json) } catch { return [] }
}

const handleSubmit = async () => {
  try {
    await ElMessageBox.confirm('确定提交答卷吗？', '提示', { type: 'warning' })
  } catch { return }

  submitting.value = true
  clearInterval(timer)
  try {
    const answerList = Object.entries(answers.value).map(([questionId, answer]) => ({
      questionId: Number(questionId),
      userAnswer: Array.isArray(answer) ? answer.join(',') : String(answer)
    }))
    const res = await examRecordApi.submit(recordId.value, { answers: answerList })
    ElMessage.success('提交成功！')
    router.replace(`/result/${recordId.value}`)
  } catch (e) {
    ElMessage.error('提交失败')
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.exam-taking-container {
  max-width: 900px;
  margin: 0 auto;
}
.question-block {
  padding: 16px 0;
}
.question-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}
.question-number {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
}
.question-content {
  font-size: 15px;
  line-height: 1.8;
  margin-bottom: 12px;
  color: #606266;
}
.question-options {
  padding-left: 16px;
}
</style>
