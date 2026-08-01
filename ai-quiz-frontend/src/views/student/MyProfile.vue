<template>
  <div>
    <el-card v-loading="loading">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>我的学习画像</span>
          <el-button type="primary" @click="$router.push('/student/self-improvement')">弱项提升练习</el-button>
        </div>
      </template>
      <div style="display: flex; gap: 20px; flex-wrap: wrap; margin-bottom: 20px">
        <el-statistic title="总做题数" :value="profile.totalQuestions" />
        <el-statistic title="正确数" :value="profile.correctQuestions" />
        <el-statistic title="平均分" :value="profile.avgScore" />
      </div>
      <div v-if="profile.knowledgePoints && profile.knowledgePoints.length">
        <h4 style="margin-bottom: 12px">知识点掌握度</h4>
        <div v-for="kp in profile.knowledgePoints" :key="kp.pointName" style="margin-bottom: 12px">
          <div style="display: flex; justify-content: space-between; margin-bottom: 4px">
            <span>{{ kp.pointName }}</span>
            <span :style="{ color: kp.masteryRate >= 60 ? '#67c23a' : kp.masteryRate >= 30 ? '#e6a23c' : '#f56c6c' }">
              {{ kp.correctCount }}/{{ kp.totalCount }} ({{ Math.round(kp.masteryRate) }}%)
            </span>
          </div>
          <el-progress :percentage="Math.round(kp.masteryRate)" :color="kp.masteryRate >= 60 ? '#67c23a' : kp.masteryRate >= 30 ? '#e6a23c' : '#f56c6c'" />
        </div>
      </div>
      <el-empty v-else description="暂无答题数据，先去完成一些考试或作业吧" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { profileApi } from '../../api'

const loading = ref(false)
const profile = ref({ knowledgePoints: [] })

onMounted(async () => {
  loading.value = true
  try { const res = await profileApi.getMy(); profile.value = res.data } catch (e) {} finally { loading.value = false }
})
</script>
