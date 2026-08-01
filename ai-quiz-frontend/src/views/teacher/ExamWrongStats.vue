<template>
  <div>
    <el-card>
      <template #header><span>考试错题统计</span></template>
      <el-form inline>
        <el-form-item label="选择试卷">
          <el-select v-model="selectedExam" placeholder="选择试卷" @change="loadStats" filterable>
            <el-option v-for="e in exams" :key="e.id" :label="e.title" :value="e.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <el-table :data="stats" v-loading="loading" stripe v-if="stats.length">
        <el-table-column prop="questionId" label="题号" width="80" />
        <el-table-column prop="content" label="题目内容" show-overflow-tooltip />
        <el-table-column prop="answer" label="正确答案" width="120" />
        <el-table-column prop="wrongCount" label="错误人数" width="100" />
        <el-table-column prop="totalCount" label="总提交数" width="100" />
        <el-table-column label="错误率" width="150">
          <template #default="{ row }">
            <el-progress :percentage="Math.round(row.wrongRate)" :color="row.wrongRate > 50 ? '#f56c6c' : '#e6a23c'" />
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-else-if="!loading" description="请选择试卷查看错题统计" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { examApi, profileApi } from '../../api'

const loading = ref(false)
const exams = ref([])
const selectedExam = ref(null)
const stats = ref([])

onMounted(async () => {
  try { const res = await examApi.getPage({}); exams.value = res.data.records } catch (e) {}
})

const loadStats = async () => {
  if (!selectedExam.value) return
  loading.value = true
  try { const res = await profileApi.getExamWrongStats(selectedExam.value); stats.value = res.data } catch (e) {} finally { loading.value = false }
}
</script>
