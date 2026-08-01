<template>
  <div style="max-width: 800px; margin: 0 auto; padding: 20px">
    <el-card v-loading="loading">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>{{ result.homeworkTitle }}</span>
          <el-button @click="$router.push('/student/classes')">返回</el-button>
        </div>
      </template>
      <div style="text-align: center; padding: 20px">
        <div style="font-size: 48px; font-weight: bold" :style="{ color: result.score >= result.totalScore * 0.6 ? '#67c23a' : '#f56c6c' }">
          {{ result.score }} / {{ result.totalScore }}
        </div>
      </div>
      <div v-for="d in result.details" :key="d.questionId" style="margin-bottom: 16px; border: 1px solid #eee; padding: 12px; border-radius: 8px">
        <div style="display: flex; gap: 8px; margin-bottom: 8px">
          <el-tag :type="d.type === 'SINGLE_CHOICE' ? 'primary' : d.type === 'MULTI_CHOICE' ? 'success' : d.type === 'TRUE_FALSE' ? 'warning' : 'info'" size="small">
            {{ { SINGLE_CHOICE: '单选', MULTI_CHOICE: '多选', TRUE_FALSE: '判断', SHORT_ANSWER: '简答' }[d.type] }}
          </el-tag>
          <el-tag :type="d.isCorrect === 1 ? 'success' : 'danger'" size="small">
            {{ d.isCorrect === 1 ? '正确' : '错误' }}
          </el-tag>
          <span style="color: #909399">得分: {{ d.score }}</span>
        </div>
        <div style="font-weight: bold; margin-bottom: 4px">{{ d.content }}</div>
        <div style="color: #67c23a">正确答案: {{ d.correctAnswer }}</div>
        <div style="color: #f56c6c" v-if="d.userAnswer">你的答案: {{ d.userAnswer }}</div>
        <div v-if="d.analysis" style="color: #909399; margin-top: 4px">{{ d.analysis }}</div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { homeworkApi } from '../../api'

const route = useRoute()
const loading = ref(false)
const result = ref({ details: [], score: 0, totalScore: 0, homeworkTitle: '' })

onMounted(async () => {
  loading.value = true
  try { const res = await homeworkApi.getResult(route.params.recordId); result.value = res.data } catch (e) {} finally { loading.value = false }
})
</script>
