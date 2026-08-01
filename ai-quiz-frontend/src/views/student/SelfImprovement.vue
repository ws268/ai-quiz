<template>
  <div>
    <el-card v-loading="loading">
      <template #header><span>弱项知识点提升练习</span></template>
      <el-empty v-if="!questions.length && !loading" description="暂无弱项题目，你的表现很好！" />

      <div v-for="(q, index) in questions" :key="q.id" style="margin-bottom: 24px; border: 1px solid #eee; padding: 16px; border-radius: 8px">
        <div style="display: flex; gap: 8px; margin-bottom: 8px">
          <el-tag size="small">{{ index + 1 }}</el-tag>
          <el-tag :type="q.type === 'SINGLE_CHOICE' ? 'primary' : q.type === 'MULTI_CHOICE' ? 'success' : q.type === 'TRUE_FALSE' ? 'warning' : 'info'" size="small">
            {{ { SINGLE_CHOICE: '单选题', MULTI_CHOICE: '多选题', TRUE_FALSE: '判断题', SHORT_ANSWER: '简答题' }[q.type] }}
          </el-tag>
          <el-tag v-if="q.subject" size="small" type="info">{{ q.subject }}</el-tag>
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

      <div style="text-align: center; margin-top: 20px" v-if="questions.length">
        <el-button type="primary" @click="handleSubmit" :loading="submitting" size="large">提交练习</el-button>
        <el-button @click="$router.push('/student/my-profile')" size="large">查看画像</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { profileApi } from '../../api'
import { ElMessage } from 'element-plus'

const router = useRouter()
const loading = ref(false)
const submitting = ref(false)
const questions = ref([])
const answers = reactive({})
const multiAnswers = reactive({})

onMounted(async () => {
  loading.value = true
  try {
    const res = await profileApi.getWeakQuestions()
    questions.value = res.data
    res.data.forEach(q => {
      if (q.type === 'MULTI_CHOICE') {
        multiAnswers[q.id] = []
      } else {
        answers[q.id] = ''
      }
    })
  } catch (e) {} finally { loading.value = false }
})

const parseOptions = (json) => {
  try { return JSON.parse(json) || [] } catch (e) { return [] }
}

const handleSubmit = async () => {
  submitting.value = true
  try {
    const answerList = questions.value.map(q => ({
      questionId: q.id,
      userAnswer: q.type === 'MULTI_CHOICE' ? (multiAnswers[q.id] || []).join(',') : (answers[q.id] || '')
    }))
    await profileApi.submitPractice({ answers: answerList })
    ElMessage.success('练习提交成功！画像已更新')
    router.push('/student/my-profile')
  } catch (e) {} finally { submitting.value = false }
}
</script>
