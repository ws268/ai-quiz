<template>
  <div style="max-width: 900px; margin: 0 auto; padding: 20px">
    <el-card v-if="homework">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>{{ homework.title }}</span>
          <el-tag type="danger">截止: {{ homework.deadline }}</el-tag>
        </div>
      </template>
      <div v-for="(q, index) in homework.questions" :key="q.id" style="margin-bottom: 24px; border: 1px solid #eee; padding: 16px; border-radius: 8px">
        <div style="display: flex; gap: 8px; margin-bottom: 8px">
          <el-tag size="small">{{ index + 1 }}</el-tag>
          <el-tag :type="q.type === 'SINGLE_CHOICE' ? 'primary' : q.type === 'MULTI_CHOICE' ? 'success' : q.type === 'TRUE_FALSE' ? 'warning' : 'info'" size="small">
            {{ { SINGLE_CHOICE: '单选题', MULTI_CHOICE: '多选题', TRUE_FALSE: '判断题', SHORT_ANSWER: '简答题' }[q.type] }}
          </el-tag>
        </div>
        <div style="font-weight: bold; margin-bottom: 12px">{{ q.content }}</div>

        <el-radio-group v-if="q.type === 'SINGLE_CHOICE'" v-model="answers[q.id]" style="display: flex; flex-direction: column; gap: 8px">
          <el-radio v-for="opt in parseOptions(q.optionsJson)" :key="opt.label" :value="opt.label">{{ opt.label }}. {{ opt.text }}</el-radio>
        </el-radio-group>

        <el-checkbox-group v-else-if="q.type === 'MULTI_CHOICE'" v-model="multiAnswers[q.id]" style="display: flex; flex-direction: column; gap: 8px">
          <el-checkbox v-for="opt in parseOptions(q.optionsJson)" :key="opt.label" :label="opt.label">{{ opt.label }}. {{ opt.text }}</el-checkbox>
        </el-checkbox-group>

        <el-radio-group v-else-if="q.type === 'TRUE_FALSE'" v-model="answers[q.id]" style="display: flex; gap: 16px">
          <el-radio value="TRUE">正确</el-radio>
          <el-radio value="FALSE">错误</el-radio>
        </el-radio-group>

        <el-input v-else v-model="answers[q.id]" type="textarea" :rows="4" placeholder="请输入答案" />
      </div>
      <div style="text-align: center; margin-top: 20px">
        <el-button type="primary" @click="handleSubmit" :loading="submitting" size="large">提交作业</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { homeworkApi } from '../../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const homework = ref(null)
const recordId = ref(null)
const answers = reactive({})
const multiAnswers = reactive({})
const submitting = ref(false)

onMounted(async () => {
  try {
    const hwRes = await homeworkApi.getForTaking(route.params.id)
    homework.value = hwRes.data
    // Start homework
    const startRes = await homeworkApi.start(route.params.id)
    recordId.value = startRes.data.id
    // Initialize answers
    hwRes.data.questions.forEach(q => {
      if (q.type === 'MULTI_CHOICE') {
        multiAnswers[q.id] = []
      } else {
        answers[q.id] = ''
      }
    })
  } catch (e) {}
})

const parseOptions = (json) => {
  try { return JSON.parse(json) || [] } catch (e) { return [] }
}

const handleSubmit = async () => {
  await ElMessageBox.confirm('确定提交作业吗？', '提示', { type: 'warning' })
  submitting.value = true
  try {
    const answerList = homework.value.questions.map(q => ({
      questionId: q.id,
      userAnswer: q.type === 'MULTI_CHOICE' ? (multiAnswers[q.id] || []).join(',') : (answers[q.id] || '')
    }))
    await homeworkApi.submit(recordId.value, { answers: answerList })
    ElMessage.success('提交成功')
    router.push(`/homework-result/${recordId.value}`)
  } catch (e) {} finally { submitting.value = false }
}
</script>
