<template>
  <div>
    <el-card shadow="never" style="margin-bottom: 20px">
      <el-form :inline="true">
        <el-form-item label="科目">
          <el-input v-model="queryParams.subject" placeholder="科目" clearable style="width: 140px" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="queryParams.keyword" placeholder="搜索试卷" clearable @keyup.enter="loadData" style="width: 200px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>搜索</el-button>
          <el-button v-if="!isStudent" type="success" @click="openCreateDialog"><el-icon><Plus /></el-icon>创建试卷</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="试卷标题" />
        <el-table-column prop="subject" label="科目" width="120" />
        <el-table-column prop="totalScore" label="总分" width="80" />
        <el-table-column prop="duration" label="时长(分钟)" width="110" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" :width="isStudent ? 120 : 400" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="startExam(row)">开始答题</el-button>
            <template v-if="!isStudent">
              <el-button size="small" type="warning" @click="openEditDialog(row)">编辑</el-button>
              <el-button size="small" type="success" @click="openAssignDialog(row)">发布到班级</el-button>
              <el-popconfirm title="确定删除？" @confirm="handleDelete(row.id)">
                <template #reference><el-button size="small" type="danger">删除</el-button></template>
              </el-popconfirm>
            </template>
          </template>
        </el-table-column>
      </el-table>
      <div style="margin-top: 20px; display: flex; justify-content: flex-end">
        <el-pagination
          v-model:current-page="queryParams.page"
          v-model:page-size="queryParams.size"
          :total="total"
          :page-sizes="[10, 20]"
          layout="total, sizes, prev, pager, next"
          @change="loadData"
        />
      </div>
    </el-card>

    <!-- Create/Edit Dialog -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑试卷' : '创建试卷'" width="900px" destroy-on-close top="3vh">
      <el-form :model="form" label-width="90px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="试卷标题" required>
              <el-input v-model="form.title" placeholder="如：2024年计算机网络期中测试" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="科目">
              <el-input v-model="form.subject" placeholder="科目" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="考试时长">
              <el-input-number v-model="form.duration" :min="5" :max="300" style="width: 100%" />
              <span style="margin-left: 4px; color: #909399; font-size: 12px">分钟</span>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>

      <el-divider style="margin: 12px 0">题目管理（已选 {{ selectedQuestions.length }} 题，总分 {{ computedTotal }}）</el-divider>

      <el-tabs v-model="activeTab" type="card">
        <!-- Tab 1: Import from question bank -->
        <el-tab-pane label="从题库导入" name="import">
          <el-row :gutter="10" style="margin-bottom: 10px">
            <el-col :span="6">
              <el-select v-model="questionQuery.type" clearable placeholder="题型" style="width: 100%">
                <el-option label="单选题" value="SINGLE_CHOICE" />
                <el-option label="多选题" value="MULTI_CHOICE" />
                <el-option label="判断题" value="TRUE_FALSE" />
                <el-option label="简答题" value="SHORT_ANSWER" />
              </el-select>
            </el-col>
            <el-col :span="6">
              <el-input v-model="questionQuery.subject" placeholder="科目" clearable />
            </el-col>
            <el-col :span="6">
              <el-input v-model="questionQuery.keyword" placeholder="关键字搜索" clearable />
            </el-col>
            <el-col :span="6">
              <el-button type="primary" @click="loadQuestions">搜索</el-button>
            </el-col>
          </el-row>
          <el-table :data="availableQuestions" @selection-change="handleImportSelect" max-height="300" stripe ref="importTable">
            <el-table-column type="selection" width="50" />
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column prop="type" label="题型" width="90">
              <template #default="{ row }">{{ typeMap[row.type] }}</template>
            </el-table-column>
            <el-table-column prop="subject" label="科目" width="100" />
            <el-table-column prop="content" label="题目" show-overflow-tooltip />
            <el-table-column prop="answer" label="答案" width="80" />
          </el-table>
        </el-tab-pane>

        <!-- Tab 2: Manual input -->
        <el-tab-pane label="手动输入题目" name="manual">
          <el-form :model="manualForm" label-width="80px" style="padding: 0 10px">
            <el-row :gutter="16">
              <el-col :span="12">
                <el-form-item label="题型" required>
                  <el-select v-model="manualForm.type" style="width: 100%">
                    <el-option label="单选题" value="SINGLE_CHOICE" />
                    <el-option label="多选题" value="MULTI_CHOICE" />
                    <el-option label="判断题" value="TRUE_FALSE" />
                    <el-option label="简答题" value="SHORT_ANSWER" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="6">
                <el-form-item label="科目">
                  <el-input v-model="manualForm.subject" placeholder="科目" />
                </el-form-item>
              </el-col>
              <el-col :span="6">
                <el-form-item label="分值" required>
                  <el-input-number v-model="manualForm.score" :min="1" :max="100" style="width: 100%" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="题目内容" required>
              <el-input v-model="manualForm.content" type="textarea" :rows="3" placeholder="请输入题目内容" />
            </el-form-item>
            <!-- Options for choice questions -->
            <template v-if="manualForm.type === 'SINGLE_CHOICE' || manualForm.type === 'MULTI_CHOICE'">
              <el-form-item label="选项">
                <div v-for="(opt, idx) in manualOptions" :key="idx" style="display: flex; gap: 8px; margin-bottom: 8px; align-items: center">
                  <span style="font-weight: bold; width: 24px">{{ opt.label }}.</span>
                  <el-input v-model="opt.text" placeholder="选项内容" style="flex: 1" />
                  <el-button type="danger" :icon="Delete" circle size="small" @click="removeOption(idx)" :disabled="manualOptions.length <= 2" />
                </div>
                <el-button type="primary" link @click="addOption" :disabled="manualOptions.length >= 8">+ 添加选项</el-button>
              </el-form-item>
            </template>
            <el-form-item label="正确答案" required>
              <el-input v-model="manualForm.answer" placeholder="单选题填选项字母(如A)，多选题填逗号分隔(如A,C)，判断题填TRUE/FALSE，简答题填标准答案" />
            </el-form-item>
            <el-form-item label="解析">
              <el-input v-model="manualForm.analysis" type="textarea" :rows="2" placeholder="题目解析（可选）" />
            </el-form-item>
            <el-form-item>
              <el-button type="success" @click="addManualQuestion">
                <el-icon><Plus /></el-icon> 添加到试卷
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>

      <!-- Selected questions list with score editing -->
      <div v-if="selectedQuestions.length > 0" style="margin-top: 16px">
        <h4 style="margin-bottom: 8px">已选题目列表</h4>
        <el-table :data="selectedQuestions" max-height="300" stripe size="small">
          <el-table-column label="序号" width="50">
            <template #default="{ $index }">{{ $index + 1 }}</template>
          </el-table-column>
          <el-table-column label="来源" width="70">
            <template #default="{ row }">
              <el-tag size="small" :type="row._source === 'manual' ? 'success' : 'primary'">
                {{ row._source === 'manual' ? '手动' : '题库' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="type" label="题型" width="80">
            <template #default="{ row }">{{ typeMap[row.type] }}</template>
          </el-table-column>
          <el-table-column prop="content" label="题目内容" show-overflow-tooltip />
          <el-table-column prop="answer" label="答案" width="80" />
          <el-table-column label="分值" width="100">
            <template #default="{ row, $index }">
              <el-input-number v-model="row._score" :min="1" :max="100" size="small" style="width: 85px" @change="onScoreChange" />
            </template>
          </el-table-column>
          <el-table-column label="操作" width="60">
            <template #default="{ $index }">
              <el-button type="danger" :icon="Delete" circle size="small" @click="removeQuestion($index)" />
            </template>
          </el-table-column>
        </el-table>
        <div style="margin-top: 8px; text-align: right; color: #409eff; font-weight: bold">
          总分：{{ computedTotal }} 分
        </div>
      </div>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="saving">{{ isEdit ? '保存' : '创建' }}</el-button>
      </template>
    </el-dialog>
    <!-- Assign to Class Dialog -->
    <el-dialog v-model="assignDialogVisible" title="发布试卷到班级" width="500px" destroy-on-close>
      <el-form :model="assignForm" label-width="100px">
        <el-form-item label="试卷">
          <el-input :value="assignTarget?.title" disabled />
        </el-form-item>
        <el-form-item label="选择班级" required>
          <el-select v-model="assignForm.classId" placeholder="请选择班级" style="width: 100%">
            <el-option v-for="c in teacherClasses" :key="c.id"
              :label="c.className" :value="c.id"
              :disabled="assignedClassIds.includes(c.id)" />
          </el-select>
        </el-form-item>
        <el-form-item label="截止时间">
          <el-date-picker v-model="assignForm.deadline" type="datetime"
            placeholder="不填则无截止时间" format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
        </el-form-item>
      </el-form>

      <div v-if="assignedClasses.length > 0" style="margin-top: 16px">
        <h4 style="margin-bottom: 8px">已发布的班级</h4>
        <el-tag v-for="cls in assignedClasses" :key="cls.id"
          closable @close="handleUnassign(assignTarget?.id, cls.id)"
          style="margin-right: 8px; margin-bottom: 8px">
          {{ cls.className }}
        </el-tag>
      </div>

      <template #footer>
        <el-button @click="assignDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="handleAssign" :loading="assigning">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { examApi, questionApi, examRecordApi, classApi } from '../api'
import { ElMessage } from 'element-plus'
import { Delete } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const isStudent = userStore.isStudent
const typeMap = { SINGLE_CHOICE: '单选题', MULTI_CHOICE: '多选题', TRUE_FALSE: '判断题', SHORT_ANSWER: '简答题' }

const loading = ref(false)
const saving = ref(false)
const tableData = ref([])
const total = ref(0)
const queryParams = ref({ subject: '', keyword: '', page: 1, size: 10 })
const dialogVisible = ref(false)
const isEdit = ref(false)
const editExamId = ref(null)
const form = ref({ title: '', subject: '', totalScore: 100, duration: 60 })
const activeTab = ref('import')
const questionQuery = ref({ type: '', subject: '', keyword: '' })
const availableQuestions = ref([])
const selectedQuestions = ref([])

// Manual input form
const manualForm = ref({ type: 'SINGLE_CHOICE', subject: '', content: '', answer: '', analysis: '', score: 5 })
const manualOptions = ref([
  { label: 'A', text: '' },
  { label: 'B', text: '' },
  { label: 'C', text: '' },
  { label: 'D', text: '' }
])

const computedTotal = computed(() => {
  return selectedQuestions.value.reduce((sum, q) => sum + (q._score || 0), 0)
})

const onScoreChange = () => {
  form.value.totalScore = computedTotal.value
}

onMounted(() => loadData())

const loadData = async () => {
  loading.value = true
  try {
    const res = await examApi.getPage(queryParams.value)
    tableData.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}

const openCreateDialog = () => {
  isEdit.value = false
  editExamId.value = null
  form.value = { title: '', subject: '', totalScore: 100, duration: 60 }
  selectedQuestions.value = []
  availableQuestions.value = []
  activeTab.value = 'import'
  questionQuery.value = { type: '', subject: '', keyword: '' }
  resetManualForm()
  loadQuestions()
  dialogVisible.value = true
}

const openEditDialog = async (row) => {
  isEdit.value = true
  editExamId.value = row.id
  form.value = { title: row.title, subject: row.subject || '', totalScore: row.totalScore, duration: row.duration }
  selectedQuestions.value = []
  availableQuestions.value = []
  activeTab.value = 'import'
  questionQuery.value = { type: '', subject: '', keyword: '' }
  resetManualForm()
  try {
    const res = await examApi.getById(row.id)
    const examQuestions = res.data.questions || []
    await loadQuestions()
    // Pre-select and mark existing questions
    examQuestions.forEach(eq => {
      selectedQuestions.value.push({
        id: eq.id,
        type: eq.type,
        subject: eq.subject,
        content: eq.content,
        answer: eq.answer,
        optionsJson: eq.optionsJson,
        analysis: eq.analysis,
        _score: eq.score || 5,
        _source: 'bank'
      })
    })
  } catch (e) {
    await loadQuestions()
  }
  dialogVisible.value = true
}

const loadQuestions = async () => {
  try {
    const params = { page: 1, size: 100 }
    if (questionQuery.value.type) params.type = questionQuery.value.type
    if (questionQuery.value.subject) params.subject = questionQuery.value.subject
    if (questionQuery.value.keyword) params.keyword = questionQuery.value.keyword
    const res = await questionApi.getPage(params)
    // Filter out already selected questions
    const selectedIds = selectedQuestions.value.map(q => q.id).filter(Boolean)
    availableQuestions.value = (res.data.records || []).filter(q => !selectedIds.includes(q.id))
  } catch (e) {
    availableQuestions.value = []
  }
}

const handleImportSelect = (rows) => {
  for (const row of rows) {
    const alreadyExists = selectedQuestions.value.some(q => q.id === row.id || (q._source === 'bank' && q.id === row.id))
    if (!alreadyExists) {
      selectedQuestions.value.push({
        ...row,
        _score: 5,
        _source: 'bank'
      })
    }
  }
  // Clear selection
  if (rows.length > 0) {
    form.value.totalScore = computedTotal.value
  }
}

const resetManualForm = () => {
  manualForm.value = { type: 'SINGLE_CHOICE', subject: '', content: '', answer: '', analysis: '', score: 5 }
  manualOptions.value = [
    { label: 'A', text: '' },
    { label: 'B', text: '' },
    { label: 'C', text: '' },
    { label: 'D', text: '' }
  ]
}

const addOption = () => {
  const labels = 'ABCDEFGH'
  if (manualOptions.value.length < 8) {
    manualOptions.value.push({ label: labels[manualOptions.value.length], text: '' })
  }
}

const removeOption = (idx) => {
  manualOptions.value.splice(idx, 1)
  // Re-label
  const labels = 'ABCDEFGH'
  manualOptions.value.forEach((opt, i) => { opt.label = labels[i] })
}

const addManualQuestion = () => {
  if (!manualForm.value.content.trim()) return ElMessage.warning('请输入题目内容')
  if (!manualForm.value.answer.trim()) return ElMessage.warning('请输入正确答案')
  if (manualForm.value.type === 'TRUE_FALSE' && !['TRUE', 'FALSE'].includes(manualForm.value.answer.toUpperCase())) {
    return ElMessage.warning('判断题答案请输入 TRUE 或 FALSE')
  }

  let optionsJson = null
  if (manualForm.value.type === 'SINGLE_CHOICE' || manualForm.value.type === 'MULTI_CHOICE') {
    const filledOptions = manualOptions.value.filter(o => o.text.trim())
    if (filledOptions.length < 2) return ElMessage.warning('选择题至少需要2个选项')
    optionsJson = JSON.stringify(filledOptions.filter(o => o.text.trim()))
  }

  selectedQuestions.value.push({
    id: null,
    type: manualForm.value.type,
    subject: manualForm.value.subject || form.value.subject || '',
    content: manualForm.value.content.trim(),
    optionsJson: optionsJson,
    answer: manualForm.value.answer.trim().toUpperCase(),
    analysis: manualForm.value.analysis.trim(),
    _score: manualForm.value.score,
    _source: 'manual'
  })

  form.value.totalScore = computedTotal.value
  resetManualForm()
  manualForm.value.type = 'SINGLE_CHOICE'
  ElMessage.success('题目已添加到试卷')
}

const removeQuestion = (idx) => {
  selectedQuestions.value.splice(idx, 1)
  form.value.totalScore = computedTotal.value
}

const handleSave = async () => {
  if (!form.value.title) return ElMessage.warning('请填写试卷标题')
  if (selectedQuestions.value.length === 0) return ElMessage.warning('请至少添加一道题目')
  saving.value = true
  try {
    // First save all manual questions to question bank to get IDs
    const questions = []
    for (let i = 0; i < selectedQuestions.value.length; i++) {
      const q = selectedQuestions.value[i]
      if (q._source === 'manual' && !q.id) {
        // Save to question bank first
        const saved = await questionApi.add({
          type: q.type,
          subject: q.subject,
          difficulty: q.difficulty || 2,
          content: q.content,
          optionsJson: q.optionsJson,
          answer: q.answer,
          analysis: q.analysis || ''
        })
        questions.push({ questionId: saved.data.id, score: q._score, sortOrder: i })
      } else {
        questions.push({ questionId: q.id, score: q._score, sortOrder: i })
      }
    }

    const examData = {
      title: form.value.title,
      subject: form.value.subject,
      totalScore: computedTotal.value,
      duration: form.value.duration,
      questions
    }

    if (isEdit.value) {
      await examApi.update({ ...examData, id: editExamId.value })
      ElMessage.success('修改成功')
    } else {
      await examApi.create(examData)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e) {
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

const startExam = async (row) => {
  const res = await examRecordApi.start(row.id)
  router.push(`/exam/${row.id}?recordId=${res.data.id}`)
}

const handleDelete = async (id) => {
  await examApi.delete(id)
  ElMessage.success('删除成功')
  loadData()
}

// --- Assign to class ---
const assignDialogVisible = ref(false)
const assignTarget = ref(null)
const teacherClasses = ref([])
const assignedClasses = ref([])
const assignedClassIds = computed(() => assignedClasses.value.map(c => c.id))
const assigning = ref(false)
const assignForm = ref({ classId: null, deadline: '' })

const openAssignDialog = async (row) => {
  assignTarget.value = row
  assignForm.value = { classId: null, deadline: '' }
  assignedClasses.value = []
  try {
    const res = await classApi.getTeacherClasses()
    teacherClasses.value = res.data || []
  } catch (e) { teacherClasses.value = [] }
  try {
    const res = await examApi.getAssignedClasses(row.id)
    assignedClasses.value = res.data || []
  } catch (e) { assignedClasses.value = [] }
  assignDialogVisible.value = true
}

const handleAssign = async () => {
  if (!assignForm.value.classId) return ElMessage.warning('请选择班级')
  assigning.value = true
  try {
    await examApi.assignToClass({
      examId: assignTarget.value.id,
      classId: assignForm.value.classId,
      deadline: assignForm.value.deadline || null
    })
    ElMessage.success('发布成功')
    assignForm.value.classId = null
    assignForm.value.deadline = ''
    const res = await examApi.getAssignedClasses(assignTarget.value.id)
    assignedClasses.value = res.data || []
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '发布失败')
  } finally {
    assigning.value = false
  }
}

const handleUnassign = async (examId, classId) => {
  try {
    await examApi.unassignFromClass(examId, classId)
    ElMessage.success('已取消发布')
    assignedClasses.value = assignedClasses.value.filter(c => c.id !== classId)
  } catch (e) {
    ElMessage.error('操作失败')
  }
}
</script>
