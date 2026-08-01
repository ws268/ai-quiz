<template>
  <div>
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>作业提交情况</span>
          <el-button @click="$router.push('/teacher/homework')">返回作业列表</el-button>
        </div>
      </template>
      <el-table :data="students" v-loading="loading" stripe>
        <el-table-column prop="studentName" label="学生姓名" />
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="row.status === 'SUBMITTED' ? 'success' : 'info'">
              {{ row.status === 'SUBMITTED' ? '已提交' : '未提交' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="得分" width="120">
          <template #default="{ row }">
            <span :style="{ color: row.score >= row.totalScore * 0.6 ? '#67c23a' : '#f56c6c' }">
              {{ row.score }} / {{ row.totalScore }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="correctCount" label="正确" width="80" />
        <el-table-column prop="wrongCount" label="错误" width="80" />
        <el-table-column label="提交时间" width="180">
          <template #default="{ row }">{{ row.submitTime || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" :disabled="row.status !== 'SUBMITTED'" @click="viewResult(row)">查看详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="showResult" title="作业详情" width="700px">
      <div v-for="d in resultDetails" :key="d.questionId" style="margin-bottom: 16px; border: 1px solid #eee; padding: 12px; border-radius: 8px">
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
        <div style="color: #f56c6c" v-if="d.userAnswer">学生答案: {{ d.userAnswer }}</div>
        <div v-if="d.analysis" style="color: #909399; margin-top: 4px">{{ d.analysis }}</div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { homeworkApi } from '../../api'

const route = useRoute()
const homeworkId = route.params.id
const loading = ref(false)
const students = ref([])
const showResult = ref(false)
const resultDetails = ref([])

onMounted(() => { loadReview() })

const loadReview = async () => {
  loading.value = true
  try { const res = await homeworkApi.getReview(homeworkId); students.value = res.data } catch (e) {} finally { loading.value = false }
}

const viewResult = async (row) => {
  try {
    const res = await homeworkApi.getResult(row.recordId)
    resultDetails.value = res.data.details
    showResult.value = true
  } catch (e) {}
}
</script>
