<template>
  <div>
    <el-card shadow="never" style="margin-bottom: 20px">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="题型">
          <el-select v-model="queryParams.type" clearable placeholder="全部" style="width: 140px">
            <el-option label="单选题" value="SINGLE_CHOICE" />
            <el-option label="多选题" value="MULTI_CHOICE" />
            <el-option label="判断题" value="TRUE_FALSE" />
            <el-option label="简答题" value="SHORT_ANSWER" />
          </el-select>
        </el-form-item>
        <el-form-item label="科目">
          <el-input v-model="queryParams.subject" placeholder="科目" clearable style="width: 140px" />
        </el-form-item>
        <el-form-item label="难度">
          <el-select v-model="queryParams.difficulty" clearable placeholder="全部" style="width: 120px">
            <el-option label="简单" :value="1" />
            <el-option label="中等" :value="2" />
            <el-option label="困难" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-input v-model="queryParams.keyword" placeholder="搜索题目" clearable @keyup.enter="loadData" style="width: 200px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>搜索</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="type" label="题型" width="100">
          <template #default="{ row }">
            <el-tag :type="typeTagMap[row.type]">{{ typeMap[row.type] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="subject" label="科目" width="120" />
        <el-table-column prop="content" label="题目内容" show-overflow-tooltip />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="viewDetail(row)">查看详情</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="difficulty" label="难度" width="80">
          <template #default="{ row }">
            <el-tag :type="['', 'success', 'warning', 'danger'][row.difficulty]">
              {{ ['', '简单', '中等', '困难'][row.difficulty] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="answer" label="答案" width="80" />
      </el-table>
      <div style="margin-top: 20px; display: flex; justify-content: flex-end">
        <el-pagination
          v-model:current-page="queryParams.page"
          v-model:page-size="queryParams.size"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @change="loadData"
        />
      </div>
    </el-card>

    <el-dialog v-model="detailVisible" title="题目详情" width="600px" destroy-on-close>
      <div v-if="detail" style="line-height: 2">
        <div style="margin-bottom: 12px">
          <el-tag size="small" style="margin-right: 8px">{{ typeMap[detail.type] }}</el-tag>
          <el-tag size="small" :type="['', 'success', 'warning', 'danger'][detail.difficulty]">
            {{ ['', '简单', '中等', '困难'][detail.difficulty] }}
          </el-tag>
          <el-tag size="small" type="info" style="margin-left: 8px">{{ detail.subject }}</el-tag>
        </div>
        <div style="margin-bottom: 16px; font-size: 16px">{{ detail.content }}</div>
        <div v-if="detail.optionsJson" style="margin-bottom: 16px">
          <div v-for="opt in parseOptions(detail.optionsJson)" :key="opt.label" style="margin: 6px 0; padding-left: 12px">
            {{ opt.label }}. {{ opt.text }}
          </div>
        </div>
        <div style="margin-bottom: 12px; padding: 12px; background: #f0f9eb; border-radius: 4px">
          <strong>正确答案：</strong><span style="color: #67c23a; font-weight: bold">{{ detail.answer }}</span>
        </div>
        <div v-if="detail.analysis" style="padding: 12px; background: #f4f4f5; border-radius: 4px">
          <strong>解析：</strong>{{ detail.analysis }}
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { questionApi } from '../api'

const typeMap = { SINGLE_CHOICE: '单选题', MULTI_CHOICE: '多选题', TRUE_FALSE: '判断题', SHORT_ANSWER: '简答题' }
const typeTagMap = { SINGLE_CHOICE: '', MULTI_CHOICE: 'warning', TRUE_FALSE: 'success', SHORT_ANSWER: 'danger' }

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const queryParams = ref({ type: '', subject: '', difficulty: null, keyword: '', page: 1, size: 10 })
const detailVisible = ref(false)
const detail = ref(null)

const parseOptions = (json) => {
  try { return JSON.parse(json) } catch { return [] }
}

const viewDetail = (row) => {
  detail.value = row
  detailVisible.value = true
}

onMounted(() => loadData())

const loadData = async () => {
  loading.value = true
  try {
    const res = await questionApi.getPage(queryParams.value)
    tableData.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}
</script>
