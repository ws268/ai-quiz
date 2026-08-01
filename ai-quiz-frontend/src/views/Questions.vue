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
          <el-button type="success" @click="openDialog()"><el-icon><Plus /></el-icon>新增题目</el-button>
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
        <el-table-column prop="difficulty" label="难度" width="80">
          <template #default="{ row }">
            <el-tag :type="['', 'success', 'warning', 'danger'][row.difficulty]">
              {{ ['', '简单', '中等', '困难'][row.difficulty] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="answer" label="答案" width="80" show-overflow-tooltip />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="openDialog(row)">编辑</el-button>
            <el-popconfirm title="确定删除？" @confirm="handleDelete(row.id)">
              <template #reference><el-button size="small" type="danger">删除</el-button></template>
            </el-popconfirm>
          </template>
        </el-table-column>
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑题目' : '新增题目'" width="700px" destroy-on-close>
      <el-form :model="form" label-width="80px">
        <el-form-item label="题型" required>
          <el-select v-model="form.type" placeholder="选择题型" style="width: 100%">
            <el-option label="单选题" value="SINGLE_CHOICE" />
            <el-option label="多选题" value="MULTI_CHOICE" />
            <el-option label="判断题" value="TRUE_FALSE" />
            <el-option label="简答题" value="SHORT_ANSWER" />
          </el-select>
        </el-form-item>
        <el-form-item label="科目" required>
          <el-input v-model="form.subject" placeholder="如：数学、英语" />
        </el-form-item>
        <el-form-item label="难度" required>
          <el-radio-group v-model="form.difficulty">
            <el-radio-button :label="1">简单</el-radio-button>
            <el-radio-button :label="2">中等</el-radio-button>
            <el-radio-button :label="3">困难</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="题目内容" required>
          <el-input v-model="form.content" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item v-if="form.type === 'SINGLE_CHOICE' || form.type === 'MULTI_CHOICE'" label="选项">
          <div v-for="(opt, idx) in options" :key="idx" style="display: flex; margin-bottom: 8px; gap: 8px">
            <el-input :model-value="opt.label" disabled style="width: 60px" />
            <el-input v-model="opt.text" placeholder="选项内容" />
            <el-button type="danger" @click="options.splice(idx, 1)" :disabled="options.length <= 2">删除</el-button>
          </div>
          <el-button type="primary" plain @click="addOption" :disabled="options.length >= 6">添加选项</el-button>
        </el-form-item>
        <el-form-item label="正确答案" required>
          <el-input v-model="form.answer" placeholder="单选填A，多选填A,B，判断填TRUE/FALSE" />
        </el-form-item>
        <el-form-item label="解析">
          <el-input v-model="form.analysis" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { questionApi } from '../api'
import { ElMessage } from 'element-plus'

const typeMap = { SINGLE_CHOICE: '单选题', MULTI_CHOICE: '多选题', TRUE_FALSE: '判断题', SHORT_ANSWER: '简答题' }
const typeTagMap = { SINGLE_CHOICE: '', MULTI_CHOICE: 'warning', TRUE_FALSE: 'success', SHORT_ANSWER: 'danger' }

const loading = ref(false)
const saving = ref(false)
const tableData = ref([])
const total = ref(0)
const queryParams = ref({ type: '', subject: '', difficulty: null, keyword: '', page: 1, size: 10 })
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = ref({})
const options = ref([])

const defaultForm = { id: null, type: 'SINGLE_CHOICE', subject: '', difficulty: 2, content: '', answer: '', analysis: '' }

onMounted(() => loadData())

watch(() => form.value.type, (val) => {
  if (val === 'SINGLE_CHOICE' || val === 'MULTI_CHOICE') {
    if (options.value.length === 0) {
      options.value = [
        { label: 'A', text: '' }, { label: 'B', text: '' },
        { label: 'C', text: '' }, { label: 'D', text: '' }
      ]
    }
  }
})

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

const openDialog = (row) => {
  isEdit.value = !!row
  if (row) {
    form.value = { ...row }
    if (row.optionsJson) {
      try { options.value = JSON.parse(row.optionsJson) } catch { options.value = [] }
    } else {
      options.value = []
    }
  } else {
    form.value = { ...defaultForm }
    options.value = [
      { label: 'A', text: '' }, { label: 'B', text: '' },
      { label: 'C', text: '' }, { label: 'D', text: '' }
    ]
  }
  dialogVisible.value = true
}

const addOption = () => {
  const labels = ['A', 'B', 'C', 'D', 'E', 'F']
  options.value.push({ label: labels[options.value.length], text: '' })
}

const handleSave = async () => {
  if (!form.value.content || !form.value.answer || !form.value.subject) {
    return ElMessage.warning('请填写必填项')
  }
  saving.value = true
  try {
    const data = { ...form.value }
    if (form.value.type === 'SINGLE_CHOICE' || form.value.type === 'MULTI_CHOICE') {
      data.optionsJson = JSON.stringify(options.value)
    }
    if (isEdit.value) {
      await questionApi.update(data)
    } else {
      await questionApi.add(data)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadData()
  } finally {
    saving.value = false
  }
}

const handleDelete = async (id) => {
  await questionApi.delete(id)
  ElMessage.success('删除成功')
  loadData()
}
</script>
