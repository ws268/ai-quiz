<template>
  <div>
    <el-row :gutter="20" style="margin-bottom: 20px">
      <el-col :span="6" v-if="userStore.isAdmin">
        <el-card shadow="hover">
          <div class="stat-card">
            <el-icon size="40" color="#409eff"><User /></el-icon>
            <div>
              <div class="stat-value">{{ overview.totalUsers }}</div>
              <div class="stat-label">用户总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <el-icon size="40" color="#67c23a"><Document /></el-icon>
            <div>
              <div class="stat-value">{{ overview.totalQuestions }}</div>
              <div class="stat-label">题目总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <el-icon size="40" color="#e6a23c"><Notebook /></el-icon>
            <div>
              <div class="stat-value">{{ overview.totalExams }}</div>
              <div class="stat-label">试卷总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <el-icon size="40" color="#f56c6c"><TrendCharts /></el-icon>
            <div>
              <div class="stat-value">{{ progress.totalAttempts }}</div>
              <div class="stat-label">我的答题次数</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- Student: Pending Exams -->
    <el-row v-if="userStore.isStudent" :gutter="20" style="margin-bottom: 20px">
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center">
              <span>待完成考试</span>
              <el-button type="primary" size="small" @click="$router.push('/exams')">查看全部</el-button>
            </div>
          </template>
          <el-table :data="pendingExams" v-loading="pendingExamLoading" stripe style="width: 100%">
            <el-table-column prop="examTitle" label="考试标题" />
            <el-table-column prop="className" label="班级" width="180" />
            <el-table-column prop="subject" label="科目" width="120" />
            <el-table-column prop="duration" label="时长(分钟)" width="100" />
            <el-table-column label="截止时间" width="180">
              <template #default="{ row }">
                <span v-if="row.deadline"
                  :style="{ color: new Date(row.deadline) < new Date() ? '#f56c6c' : '#606266' }">
                  {{ row.deadline }}
                </span>
                <el-tag v-else type="info" size="small">无截止</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120">
              <template #default="{ row }">
                <el-button size="small" type="primary" @click="startPendingExam(row)">去完成</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!pendingExamLoading && pendingExams.length === 0" description="暂无待完成考试" />
        </el-card>
      </el-col>
    </el-row>

    <!-- Student: Pending Homework -->
    <el-row v-if="userStore.isStudent" :gutter="20" style="margin-bottom: 20px">
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center">
              <span>待完成作业</span>
              <el-button type="primary" size="small" @click="$router.push('/student/classes')">查看全部</el-button>
            </div>
          </template>
          <el-table :data="pendingHomeworks" v-loading="pendingLoading" stripe style="width: 100%">
            <el-table-column prop="title" label="作业标题" />
            <el-table-column prop="className" label="班级" width="180" />
            <el-table-column prop="subject" label="科目" width="120" />
            <el-table-column label="截止时间" width="180">
              <template #default="{ row }">
                <span :style="{ color: new Date(row.deadline) < new Date() ? '#f56c6c' : '#606266' }">
                  {{ row.deadline }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="120">
              <template #default="{ row }">
                <el-tag :type="row.status === 'IN_PROGRESS' ? 'warning' : 'info'">
                  {{ row.status === 'IN_PROGRESS' ? '进行中' : '未开始' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120">
              <template #default="{ row }">
                <el-button size="small" type="primary" @click="$router.push(`/homework/${row.id}`)">去完成</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!pendingLoading && pendingHomeworks.length === 0" description="暂无待完成作业" />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>我的学习进度</template>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="平均分">{{ progress.avgScore }}</el-descriptions-item>
            <el-descriptions-item label="最高分">{{ progress.maxScore }}</el-descriptions-item>
            <el-descriptions-item label="最低分">{{ progress.minScore }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>快速入口</template>
          <el-row :gutter="10">
            <!-- Admin -->
            <template v-if="userStore.isAdmin">
              <el-col :span="12" style="margin-bottom: 10px">
                <el-button type="primary" @click="$router.push('/ai-generate')" style="width: 100%" size="large">
                  <el-icon><MagicStick /></el-icon> AI出题
                </el-button>
              </el-col>
              <el-col :span="12" style="margin-bottom: 10px">
                <el-button type="warning" @click="$router.push('/questions')" style="width: 100%" size="large">
                  <el-icon><Document /></el-icon> 题库管理
                </el-button>
              </el-col>
              <el-col :span="12">
                <el-button type="info" @click="$router.push('/admin/users')" style="width: 100%" size="large">
                  <el-icon><User /></el-icon> 用户管理
                </el-button>
              </el-col>
            </template>
            <!-- Teacher -->
            <template v-if="userStore.isTeacher">
              <el-col :span="12" style="margin-bottom: 10px">
                <el-button type="primary" @click="$router.push('/ai-generate')" style="width: 100%" size="large">
                  <el-icon><MagicStick /></el-icon> AI出题
                </el-button>
              </el-col>
              <el-col :span="12" style="margin-bottom: 10px">
                <el-button type="success" @click="$router.push('/teacher/classes')" style="width: 100%" size="large">
                  <el-icon><School /></el-icon> 班级管理
                </el-button>
              </el-col>
              <el-col :span="12" style="margin-bottom: 10px">
                <el-button type="warning" @click="$router.push('/teacher/homework')" style="width: 100%" size="large">
                  <el-icon><Tickets /></el-icon> 作业管理
                </el-button>
              </el-col>
              <el-col :span="12">
                <el-button type="info" @click="$router.push('/exams')" style="width: 100%" size="large">
                  <el-icon><Notebook /></el-icon> 试卷管理
                </el-button>
              </el-col>
            </template>
            <!-- Student -->
            <template v-if="userStore.isStudent">
              <el-col :span="12" style="margin-bottom: 10px">
                <el-button type="success" @click="$router.push('/student/join-class')" style="width: 100%" size="large">
                  <el-icon><Plus /></el-icon> 加入班级
                </el-button>
              </el-col>
              <el-col :span="12" style="margin-bottom: 10px">
                <el-button type="primary" @click="$router.push('/student/classes')" style="width: 100%" size="large">
                  <el-icon><School /></el-icon> 我的班级
                </el-button>
              </el-col>
              <el-col :span="12" style="margin-bottom: 10px">
                <el-button type="warning" @click="$router.push('/exams')" style="width: 100%" size="large">
                  <el-icon><Notebook /></el-icon> 试卷列表
                </el-button>
              </el-col>
              <el-col :span="12" style="margin-bottom: 10px">
                <el-button type="info" @click="$router.push('/records')" style="width: 100%" size="large">
                  <el-icon><List /></el-icon> 答题记录
                </el-button>
              </el-col>
              <el-col :span="12">
                <el-button type="danger" @click="$router.push('/student/my-profile')" style="width: 100%" size="large">
                  <el-icon><TrendCharts /></el-icon> 我的画像
                </el-button>
              </el-col>
              <el-col :span="12">
                <el-button type="primary" @click="$router.push('/ai-search')" style="width: 100%" size="large">
                  <el-icon><Search /></el-icon> AI搜题
                </el-button>
              </el-col>
            </template>
          </el-row>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { statisticsApi, homeworkApi, examApi, examRecordApi } from '../api'
import { useUserStore } from '../stores/user'
import { useRouter } from 'vue-router'
import { MagicStick, Search, Document, Notebook, List, User, School, Tickets, Plus, TrendCharts } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const overview = ref({ totalUsers: 0, totalQuestions: 0, totalExams: 0 })
const progress = ref({ totalAttempts: 0, avgScore: 0, maxScore: 0, minScore: 0 })
const pendingExams = ref([])
const pendingExamLoading = ref(false)
const pendingHomeworks = ref([])
const pendingLoading = ref(false)

onMounted(async () => {
  try {
    const res = await statisticsApi.getOverview()
    overview.value = res.data
  } catch (e) {}
  try {
    const res = await statisticsApi.getUserProgress()
    progress.value = res.data
  } catch (e) {}
  if (userStore.isStudent) {
    pendingExamLoading.value = true
    pendingLoading.value = true
    try {
      const examRes = await examApi.getPending()
      pendingExams.value = examRes.data || []
    } catch (e) {} finally {
      pendingExamLoading.value = false
    }
    try {
      const res = await homeworkApi.getPending()
      pendingHomeworks.value = res.data || []
    } catch (e) {} finally {
      pendingLoading.value = false
    }
  }
})

const startPendingExam = async (row) => {
  const res = await examRecordApi.start(row.examId)
  router.push(`/exam/${row.examId}?recordId=${res.data.id}`)
}
</script>

<style scoped>
.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
}
.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}
.stat-label {
  font-size: 14px;
  color: #909399;
}
</style>
