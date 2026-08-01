<template>
  <div>
    <el-tabs v-model="activeTab" @tab-change="handleTabChange">
      <el-tab-pane label="答题记录" name="exam">
        <el-card shadow="never">
          <el-table :data="examRecords" v-loading="loading" stripe>
            <el-table-column prop="id" label="记录ID" width="80" />
            <el-table-column prop="examTitle" label="试卷名称" />
            <el-table-column prop="totalScore" label="总分" width="80" />
            <el-table-column label="得分" width="100">
              <template #default="{ row }">
                <span :style="{ color: row.score != null ? (row.score >= 60 ? '#67c23a' : '#f56c6c') : '#909399', fontWeight: 'bold' }">
                  {{ row.score != null ? row.score : '-' }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 'SUBMITTED' ? 'success' : 'warning'">
                  {{ row.status === 'SUBMITTED' ? '已提交' : '答题中' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="startTime" label="开始时间" width="180" />
            <el-table-column prop="endTime" label="结束时间" width="180">
              <template #default="{ row }">{{ row.endTime || '-' }}</template>
            </el-table-column>
            <el-table-column label="操作" width="120" fixed="right">
              <template #default="{ row }">
                <el-button v-if="row.status === 'SUBMITTED'" size="small" type="primary" @click="viewExamResult(row)">
                  查看结果
                </el-button>
                <el-tag v-else type="info">进行中</el-tag>
              </template>
            </el-table-column>
          </el-table>
          <div style="margin-top: 20px; display: flex; justify-content: flex-end">
            <el-pagination
              v-model:current-page="examQuery.page"
              v-model:page-size="examQuery.size"
              :total="examTotal"
              :page-sizes="[10, 20]"
              layout="total, sizes, prev, pager, next"
              @change="loadExamRecords"
            />
          </div>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="搜题记录" name="search">
        <el-card shadow="never">
          <el-table :data="searchRecords" v-loading="loading" stripe>
            <el-table-column prop="id" label="记录ID" width="80" />
            <el-table-column label="输入内容" min-width="200">
              <template #default="{ row }">
                <span v-if="row.inputText">{{ row.inputText.substring(0, 50) }}{{ row.inputText.length > 50 ? '...' : '' }}</span>
                <el-tag v-if="row.imageBase64" size="small" type="warning" style="margin-left: 8px">含图片</el-tag>
                <span v-if="!row.inputText && row.imageBase64" style="color: #909399">图片搜题</span>
              </template>
            </el-table-column>
            <el-table-column prop="questionCount" label="识别题目数" width="100" />
            <el-table-column prop="createTime" label="搜题时间" width="180" />
            <el-table-column label="操作" width="120" fixed="right">
              <template #default="{ row }">
                <el-button size="small" type="primary" @click="viewSearchResult(row)">
                  查看解析
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          <div style="margin-top: 20px; display: flex; justify-content: flex-end">
            <el-pagination
              v-model:current-page="searchQuery.page"
              v-model:page-size="searchQuery.size"
              :total="searchTotal"
              :page-sizes="[10, 20]"
              layout="total, sizes, prev, pager, next"
              @change="loadSearchRecords"
            />
          </div>
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <!-- Search result detail dialog -->
    <el-dialog v-model="detailVisible" title="搜题解析详情" width="800px" destroy-on-close>
      <div v-if="detailLoading" style="text-align: center; padding: 40px">
        <el-icon class="is-loading" style="font-size: 30px; color: #409eff"><Loading /></el-icon>
      </div>
      <div v-else-if="detailResults.length > 0">
        <el-card v-for="(item, idx) in detailResults" :key="idx" shadow="hover" style="margin-bottom: 16px">
          <template #header>
            <div style="display: flex; align-items: center; gap: 8px">
              <span style="font-weight: bold">第{{ item.questionNumber }}题</span>
              <el-tag size="small" :type="typeTagMap[item.type]">{{ typeMap[item.type] || item.type }}</el-tag>
              <el-tag v-if="item.hasError" size="small" type="danger">有错误</el-tag>
              <el-tag v-else size="small" type="success">无错误</el-tag>
            </div>
          </template>

          <div style="margin-bottom: 12px">
            <div style="color: #909399; font-size: 13px; margin-bottom: 4px">原始题目：</div>
            <div style="line-height: 1.8; white-space: pre-wrap">{{ item.originalText }}</div>
          </div>

          <div v-if="item.hasError" style="margin-bottom: 12px">
            <el-alert type="warning" :closable="false" show-icon>
              <template #title>纠错提示</template>
              {{ item.errorDescription }}
            </el-alert>
            <div style="margin-top: 8px">
              <div style="color: #909399; font-size: 13px; margin-bottom: 4px">修正后：</div>
              <div style="line-height: 1.8; white-space: pre-wrap; color: #e6a23c">{{ item.correctedText }}</div>
            </div>
          </div>

          <div style="margin-bottom: 12px; padding: 12px; background: #f0f9eb; border-radius: 4px">
            <div style="color: #909399; font-size: 13px; margin-bottom: 4px">正确答案：</div>
            <div style="font-weight: bold; color: #67c23a">{{ item.answer }}</div>
          </div>

          <div style="margin-bottom: 12px">
            <div style="color: #909399; font-size: 13px; margin-bottom: 4px">详细解析：</div>
            <div style="line-height: 1.8; white-space: pre-wrap">{{ item.analysis }}</div>
          </div>

          <div v-if="item.knowledgePoints && item.knowledgePoints.length > 0">
            <div style="color: #909399; font-size: 13px; margin-bottom: 4px">涉及知识点：</div>
            <el-tag
              v-for="(kp, kidx) in item.knowledgePoints"
              :key="kidx"
              style="margin-right: 8px; margin-bottom: 4px"
              type="info"
            >{{ kp }}</el-tag>
          </div>
        </el-card>
      </div>
      <div v-else style="text-align: center; color: #909399; padding: 20px">暂无数据</div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { examRecordApi, aiApi } from '../api'

const router = useRouter()
const activeTab = ref('exam')
const loading = ref(false)

// Exam records
const examRecords = ref([])
const examTotal = ref(0)
const examQuery = ref({ page: 1, size: 10 })

// Search records
const searchRecords = ref([])
const searchTotal = ref(0)
const searchQuery = ref({ page: 1, size: 10 })

// Detail dialog
const detailVisible = ref(false)
const detailLoading = ref(false)
const detailResults = ref([])

const typeMap = {
  SINGLE_CHOICE: '单选题',
  MULTI_CHOICE: '多选题',
  TRUE_FALSE: '判断题',
  SHORT_ANSWER: '简答题'
}
const typeTagMap = {
  SINGLE_CHOICE: '',
  MULTI_CHOICE: 'warning',
  TRUE_FALSE: 'success',
  SHORT_ANSWER: 'info'
}

onMounted(() => loadExamRecords())

const handleTabChange = (tab) => {
  if (tab === 'exam') loadExamRecords()
  else if (tab === 'search') loadSearchRecords()
}

const loadExamRecords = async () => {
  loading.value = true
  try {
    const res = await examRecordApi.getMy(examQuery.value)
    examRecords.value = res.data.records
    examTotal.value = res.data.total
  } finally { loading.value = false }
}

const loadSearchRecords = async () => {
  loading.value = true
  try {
    const res = await aiApi.getSearchRecords(searchQuery.value)
    searchRecords.value = res.data.records
    searchTotal.value = res.data.total
  } finally { loading.value = false }
}

const viewExamResult = (row) => {
  router.push(`/result/${row.id}`)
}

const parseAiResult = (raw) => {
  if (typeof raw === 'string') {
    let jsonStr = raw.trim()
    if (jsonStr.startsWith('```')) {
      jsonStr = jsonStr.replace(/```json?/g, '').replace(/```/g, '').trim()
    }
    const start = jsonStr.indexOf('[')
    const end = jsonStr.lastIndexOf(']')
    if (start >= 0 && end > start) {
      jsonStr = jsonStr.substring(start, end + 1)
    }
    return JSON.parse(jsonStr)
  } else if (Array.isArray(raw)) {
    return raw
  }
  return []
}

const viewSearchResult = async (row) => {
  detailVisible.value = true
  detailLoading.value = true
  detailResults.value = []
  try {
    const res = await aiApi.getSearchRecord(row.id)
    detailResults.value = parseAiResult(res.data.resultJson)
  } catch (e) {
    detailResults.value = []
  } finally {
    detailLoading.value = false
  }
}
</script>
