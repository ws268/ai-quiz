<template>
  <div>
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>作业错题统计</span>
          <el-button @click="$router.push('/teacher/homework')">返回作业列表</el-button>
        </div>
      </template>
      <el-table :data="stats" v-loading="loading" stripe>
        <el-table-column prop="questionId" label="题号" width="80" />
        <el-table-column label="题型" width="100">
          <template #default="{ row }">
            <el-tag size="small">{{ { SINGLE_CHOICE: '单选', MULTI_CHOICE: '多选', TRUE_FALSE: '判断', SHORT_ANSWER: '简答' }[row.type] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="题目内容" show-overflow-tooltip />
        <el-table-column prop="answer" label="正确答案" width="120" />
        <el-table-column prop="wrongCount" label="错误人数" width="100" />
        <el-table-column prop="totalCount" label="总提交数" width="100" />
        <el-table-column label="错误率" width="120">
          <template #default="{ row }">
            <el-progress :percentage="Math.round(row.wrongRate)" :color="row.wrongRate > 50 ? '#f56c6c' : '#e6a23c'" />
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { homeworkApi } from '../../api'

const route = useRoute()
const homeworkId = route.params.id
const loading = ref(false)
const stats = ref([])

onMounted(async () => {
  loading.value = true
  try { const res = await homeworkApi.getWrongStats(homeworkId); stats.value = res.data } catch (e) {} finally { loading.value = false }
})
</script>
