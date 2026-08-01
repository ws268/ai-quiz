<template>
  <div>
    <!-- Basic info -->
    <el-card style="margin-bottom: 20px">
      <template #header><span>{{ isEdit ? '编辑作业' : '布置作业' }}</span></template>
      <el-form :model="form" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="班级">
              <el-select v-model="form.classId" placeholder="选择班级" :disabled="!!$route.query.classId" style="width: 100%">
                <el-option v-for="c in classes" :key="c.id" :label="c.className" :value="c.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="作业标题">
              <el-input v-model="form.title" placeholder="请输入作业标题" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="科目">
              <el-input v-model="form.subject" placeholder="科目" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="截止时间">
              <el-date-picker v-model="form.deadline" type="datetime" placeholder="选择截止时间" format="YYYY-MM-DD HH:mm" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </el-card>

    <!-- Question sources -->
    <el-card>
      <template #header>
        <span>添加题目（已选 {{ selectedQuestions.length }} 题）</span>
      </template>

      <el-tabs v-model="activeTab" type="border-card">
        <!-- Tab 1: Import from question bank -->
        <el-tab-pane label="从题库导入" name="import">
          <el-row :gutter="10" style="margin-bottom: 10px">
            <el-col :span="5">
              <el-select v-model="questionQuery.type" clearable placeholder="题型" style="width: 100%">
                <el-option label="单选题" value="SINGLE_CHOICE" />
                <el-option label="多选题" value="MULTI_CHOICE" />
                <el-option label="判断题" value="TRUE_FALSE" />
                <el-option label="简答题" value="SHORT_ANSWER" />
              </el-select>
            </el-col>
            <el-col :span="5">
              <el-input v-model="questionQuery.subject" placeholder="科目" clearable />
            </el-col>
            <el-col :span="5">
              <el-input v-model="questionQuery.keyword" placeholder="关键字" clearable @keyup.enter="loadQuestions" />
            </el-col>
            <el-col :span="4">
              <el-button type="primary" @click="loadQuestions">搜索</el-button>
            </el-col>
          </el-row>
          <el-table :data="availableQuestions" @selection-change="handleImportSelect" max-height="300" stripe size="small">
            <el-table-column type="selection" width="40" />
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column label="题型" width="80">
              <template #default="{ row }">{{ typeMap[row.type] }}</template>
            </el-table-column>
            <el-table-column prop="content" label="题目" show-overflow-tooltip />
            <el-table-column label="分值" width="80">
              <template #default="{ row }">
                <el-input-number v-model="scoreMap[row.id]" :min="1" :max="50" size="small" style="width: 70px" />
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- Tab 2: Manual input -->
        <el-tab-pane label="手动输入" name="manual">
          <el-form :model="manualForm" label-width="80px">
            <el-row :gutter="16">
              <el-col :span="8">
                <el-form-item label="题型">
                  <el-select v-model="manualForm.type" style="width: 100%">
                    <el-option label="单选题" value="SINGLE_CHOICE" />
                    <el-option label="多选题" value="MULTI_CHOICE" />
                    <el-option label="判断题" value="TRUE_FALSE" />
                    <el-option label="简答题" value="SHORT_ANSWER" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="科目">
                  <el-input v-model="manualForm.subject" placeholder="科目" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="分值">
                  <el-input-number v-model="manualForm.score" :min="1" :max="100" style="width: 100%" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="题目内容">
              <el-input v-model="manualForm.content" type="textarea" :rows="3" placeholder="请输入题目内容" />
            </el-form-item>
            <template v-if="manualForm.type === 'SINGLE_CHOICE' || manualForm.type === 'MULTI_CHOICE'">
              <el-form-item label="选项">
                <div v-for="(opt, idx) in manualOptions" :key="idx" style="display: flex; gap: 8px; margin-bottom: 6px; align-items: center">
                  <span style="font-weight: bold; width: 22px">{{ opt.label }}.</span>
                  <el-input v-model="opt.text" placeholder="选项内容" style="flex: 1" size="small" />
                  <el-button type="danger" :icon="Delete" circle size="small" @click="removeOption(idx)" :disabled="manualOptions.length <= 2" />
                </div>
                <el-button type="primary" link @click="addOption" :disabled="manualOptions.length >= 8">+ 添加选项</el-button>
              </el-form-item>
            </template>
            <el-form-item label="正确答案">
              <el-input v-model="manualForm.answer" placeholder="单选题填(A/B/C)，多选填(A,C)，判断填TRUE/FALSE，简答填标准答案" />
            </el-form-item>
            <el-form-item label="解析">
              <el-input v-model="manualForm.analysis" type="textarea" :rows="2" placeholder="题目解析（可选）" />
            </el-form-item>
            <el-form-item>
              <el-button type="success" @click="addManualQuestion"><el-icon><Plus /></el-icon> 添加到作业</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- Tab 3: AI智能生成 -->
        <el-tab-pane label="AI智能生成" name="ai">
          <el-form :model="aiForm" label-width="100px">
            <el-row :gutter="16">
              <el-col :span="8">
                <el-form-item label="科目">
                  <el-input v-model="aiForm.subject" placeholder="如：计算机网络" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="知识点">
                  <el-input v-model="aiForm.knowledgePoint" placeholder="如：TCP三次握手（可选）" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="难度">
                  <el-radio-group v-model="aiForm.difficulty">
                    <el-radio-button :label="1">简单</el-radio-button>
                    <el-radio-button :label="2">中等</el-radio-button>
                    <el-radio-button :label="3">困难</el-radio-button>
                  </el-radio-group>
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="16" style="margin-bottom: 12px">
              <el-col :span="6">
                <div style="display: flex; align-items: center; gap: 8px">
                  <span style="white-space: nowrap">单选题</span>
                  <el-input-number v-model="aiForm.singleCount" :min="0" :max="10" size="small" style="width: 70px" />
                  <span style="color: #909399; font-size: 12px">道</span>
                </div>
              </el-col>
              <el-col :span="6">
                <div style="display: flex; align-items: center; gap: 8px">
                  <span style="white-space: nowrap">多选题</span>
                  <el-input-number v-model="aiForm.multiCount" :min="0" :max="10" size="small" style="width: 70px" />
                  <span style="color: #909399; font-size: 12px">道</span>
                </div>
              </el-col>
              <el-col :span="6">
                <div style="display: flex; align-items: center; gap: 8px">
                  <span style="white-space: nowrap">判断题</span>
                  <el-input-number v-model="aiForm.trueFalseCount" :min="0" :max="10" size="small" style="width: 70px" />
                  <span style="color: #909399; font-size: 12px">道</span>
                </div>
              </el-col>
              <el-col :span="6">
                <div style="display: flex; align-items: center; gap: 8px">
                  <span style="white-space: nowrap">简答题</span>
                  <el-input-number v-model="aiForm.shortCount" :min="0" :max="10" size="small" style="width: 70px" />
                  <span style="color: #909399; font-size: 12px">道</span>
                </div>
              </el-col>
            </el-row>
            <el-form-item>
              <el-button type="primary" @click="handleAiGenerate" :loading="aiGenerating">
                <el-icon><MagicStick /></el-icon> {{ aiGenerating ? 'AI生成中...' : '开始生成' }}
              </el-button>
              <el-button v-if="aiQuestions.length > 0" type="success" @click="selectAllAiQuestions">全选</el-button>
              <el-button v-if="aiQuestions.length > 0" @click="deselectAllAiQuestions">取消全选</el-button>
            </el-form-item>
          </el-form>

          <!-- AI generated results -->
          <div v-if="aiQuestions.length > 0">
            <el-divider>AI生成结果（共 {{ aiQuestions.length }} 题，已选 {{ aiChecked.length }} 题）</el-divider>
            <div v-for="(q, idx) in aiQuestions" :key="idx" style="border: 1px solid #e4e7ed; padding: 14px; margin-bottom: 12px; border-radius: 8px">
              <div style="display: flex; align-items: center; gap: 10px; margin-bottom: 8px">
                <el-checkbox :model-value="aiChecked.includes(idx)" @change="(val) => toggleAiQuestion(idx, val)" />
                <el-tag size="small" :type="q.type === 'SINGLE_CHOICE' ? 'primary' : q.type === 'MULTI_CHOICE' ? 'success' : q.type === 'TRUE_FALSE' ? 'warning' : 'info'">
                  {{ typeMap[q.type] }}
                </el-tag>
                <span style="color: #909399; font-size: 13px">第{{ idx + 1 }}题</span>
                <span style="margin-left: auto; display: flex; align-items: center; gap: 6px">
                  分值 <el-input-number v-model="aiScoreMap[idx]" :min="1" :max="50" size="small" style="width: 75px" :disabled="!aiChecked.includes(idx)" />
                </span>
              </div>
              <div style="font-weight: bold; margin-bottom: 6px">{{ q.content }}</div>
              <div v-if="q.optionsJson" style="margin-bottom: 6px; padding-left: 16px; color: #606266">
                <div v-for="opt in parseOptions(q.optionsJson)" :key="opt.label">{{ opt.label }}. {{ opt.text }}</div>
              </div>
              <el-collapse>
                <el-collapse-item title="查看答案">
                  <p><strong>答案：</strong>{{ q.answer }}</p>
                  <p v-if="q.analysis"><strong>解析：</strong>{{ q.analysis }}</p>
                </el-collapse-item>
              </el-collapse>
            </div>
            <div style="text-align: right">
              <el-button type="primary" @click="addSelectedAiQuestions">添加选中题目到作业</el-button>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>

      <!-- Selected questions list -->
      <div v-if="selectedQuestions.length > 0" style="margin-top: 20px">
        <el-divider>已选题目列表</el-divider>
        <el-table :data="selectedQuestions" max-height="350" stripe size="small">
          <el-table-column label="序号" width="50">
            <template #default="{ $index }">{{ $index + 1 }}</template>
          </el-table-column>
          <el-table-column label="来源" width="75">
            <template #default="{ row }">
              <el-tag size="small" :type="row._source === 'manual' ? 'success' : row._source === 'ai' ? 'warning' : 'primary'">
                {{ row._source === 'manual' ? '手动' : row._source === 'ai' ? 'AI' : '题库' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="题型" width="80">
            <template #default="{ row }">{{ typeMap[row.type] }}</template>
          </el-table-column>
          <el-table-column prop="content" label="题目内容" show-overflow-tooltip />
          <el-table-column prop="answer" label="答案" width="80" />
          <el-table-column label="分值" width="95">
            <template #default="{ row, $index }">
              <el-input-number v-model="selectedQuestions[$index]._score" :min="1" :max="100" size="small" style="width: 80px" />
            </template>
          </el-table-column>
          <el-table-column label="操作" width="55">
            <template #default="{ $index }">
              <el-button type="danger" :icon="Delete" circle size="small" @click="selectedQuestions.splice($index, 1)" />
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>

    <div style="margin-top: 20px; text-align: right">
      <el-button @click="$router.back()">取消</el-button>
      <el-button type="primary" @click="handleSubmit" :loading="submitting">
        {{ isEdit ? '保存修改' : '布置作业' }}
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { classApi, homeworkApi, questionApi, aiApi } from '../../api'
import { ElMessage } from 'element-plus'
import { Delete } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const typeMap = { SINGLE_CHOICE: '单选题', MULTI_CHOICE: '多选题', TRUE_FALSE: '判断题', SHORT_ANSWER: '简答题' }

const isEdit = ref(false)
const classes = ref([])
const availableQuestions = ref([])
const selectedQuestions = ref([])
const scoreMap = reactive({})
const activeTab = ref('import')
const submitting = ref(false)

const form = ref({
  id: null,
  classId: route.query.classId ? Number(route.query.classId) : null,
  title: '',
  subject: '',
  deadline: ''
})

const questionQuery = ref({ type: '', subject: '', keyword: '' })

// Manual input
const manualForm = ref({ type: 'SINGLE_CHOICE', subject: '', content: '', answer: '', analysis: '', score: 5 })
const manualOptions = ref([
  { label: 'A', text: '' }, { label: 'B', text: '' }, { label: 'C', text: '' }, { label: 'D', text: '' }
])

// AI generation
const aiGenerating = ref(false)
const aiForm = reactive({ subject: '', knowledgePoint: '', difficulty: 2, singleCount: 3, multiCount: 2, trueFalseCount: 2, shortCount: 1 })
const aiQuestions = ref([])
const aiChecked = ref([])
const aiScoreMap = reactive({})

onMounted(async () => {
  try { const res = await classApi.getTeacherClasses(); classes.value = res.data } catch (e) {}

  // Check if editing existing homework
  const editId = route.query.id
  if (editId) {
    isEdit.value = true
    try {
      const res = await homeworkApi.getDetail(Number(editId))
      const hw = res.data
      form.value = {
        id: hw.id,
        classId: hw.classId,
        title: hw.title,
        subject: hw.subject || '',
        deadline: hw.deadline
      }
      // Pre-populate selected questions
      if (hw.questions && hw.questions.length > 0) {
        // Load the exam detail to get scores
        const eqList = hw.questions
        for (const q of eqList) {
          // Get score from homework-question mapping
          // The detail endpoint returns questions without scores, so we need the homework detail
          // Use the homework detail endpoint which includes questions
        }
        // Actually the getDetail already returns questions, but without scores
        // Let's load the questions and use default scores
        for (let i = 0; i < hw.questions.length; i++) {
          const q = hw.questions[i]
          selectedQuestions.value.push({
            id: q.id,
            type: q.type,
            subject: q.subject,
            content: q.content,
            optionsJson: q.optionsJson,
            answer: q.answer,
            analysis: q.analysis || '',
            _score: q.score || 5,
            _source: 'bank'
          })
        }
      }
    } catch (e) {
      ElMessage.error('加载作业信息失败')
    }
  }
  loadQuestions()
})

const loadQuestions = async () => {
  try {
    const params = { page: 1, size: 100 }
    if (questionQuery.value.type) params.type = questionQuery.value.type
    if (questionQuery.value.subject) params.subject = questionQuery.value.subject
    if (questionQuery.value.keyword) params.keyword = questionQuery.value.keyword
    const res = await questionApi.getPage(params)
    const selIds = selectedQuestions.value.filter(q => q._source === 'bank').map(q => q.id)
    availableQuestions.value = (res.data.records || []).filter(q => !selIds.includes(q.id))
  } catch (e) { availableQuestions.value = [] }
}

// --- Import from bank ---
const handleImportSelect = (rows) => {
  for (const row of rows) {
    if (!selectedQuestions.value.some(q => q._source === 'bank' && q.id === row.id)) {
      if (!scoreMap[row.id]) scoreMap[row.id] = 5
      selectedQuestions.value.push({ ...row, _score: scoreMap[row.id], _source: 'bank' })
    }
  }
}

// --- Manual input ---
const addOption = () => {
  const labels = 'ABCDEFGH'
  if (manualOptions.value.length < 8) {
    manualOptions.value.push({ label: labels[manualOptions.value.length], text: '' })
  }
}
const removeOption = (idx) => {
  manualOptions.value.splice(idx, 1)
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
    const filled = manualOptions.value.filter(o => o.text.trim())
    if (filled.length < 2) return ElMessage.warning('选择题至少需要2个选项')
    optionsJson = JSON.stringify(filled.filter(o => o.text.trim()))
  }
  selectedQuestions.value.push({
    id: null,
    type: manualForm.value.type,
    subject: manualForm.value.subject || form.value.subject || '',
    content: manualForm.value.content.trim(),
    optionsJson,
    answer: manualForm.value.answer.trim().toUpperCase(),
    analysis: manualForm.value.analysis?.trim() || '',
    _score: manualForm.value.score,
    _source: 'manual'
  })
  manualForm.value = { ...manualForm.value, content: '', answer: '', analysis: '', score: 5 }
  manualOptions.value = [{ label: 'A', text: '' }, { label: 'B', text: '' }, { label: 'C', text: '' }, { label: 'D', text: '' }]
  ElMessage.success('题目已添加')
}

// --- AI Generation ---
const handleAiGenerate = async () => {
  const total = aiForm.singleCount + aiForm.multiCount + aiForm.trueFalseCount + aiForm.shortCount
  if (total === 0) return ElMessage.warning('请至少指定一种题型的数量')
  if (!aiForm.subject.trim()) return ElMessage.warning('请输入科目')

  aiGenerating.value = true
  aiQuestions.value = []
  aiChecked.value = []

  try {
    // Generate each type separately
    const types = []
    if (aiForm.singleCount > 0) types.push({ type: 'SINGLE_CHOICE', count: aiForm.singleCount, label: '单选题' })
    if (aiForm.multiCount > 0) types.push({ type: 'MULTI_CHOICE', count: aiForm.multiCount, label: '多选题' })
    if (aiForm.trueFalseCount > 0) types.push({ type: 'TRUE_FALSE', count: aiForm.trueFalseCount, label: '判断题' })
    if (aiForm.shortCount > 0) types.push({ type: 'SHORT_ANSWER', count: aiForm.shortCount, label: '简答题' })

    const results = []
    for (const t of types) {
      const res = await aiApi.generate({
        subject: aiForm.subject,
        type: t.type,
        count: t.count,
        difficulty: aiForm.difficulty,
        knowledgePoint: aiForm.knowledgePoint || undefined
      })
      if (res.data && res.data.length > 0) {
        results.push(...res.data)
      }
    }

    aiQuestions.value = results
    aiChecked.value = results.map((_, i) => i)
    results.forEach((_, i) => { aiScoreMap[i] = 5 })
    ElMessage.success(`AI共生成 ${results.length} 道题目`)
  } catch (e) {
    ElMessage.error('AI生成失败，请重试')
  } finally {
    aiGenerating.value = false
  }
}

const toggleAiQuestion = (idx, val) => {
  if (val) {
    if (!aiChecked.value.includes(idx)) aiChecked.value.push(idx)
  } else {
    aiChecked.value = aiChecked.value.filter(i => i !== idx)
  }
}

const selectAllAiQuestions = () => {
  aiChecked.value = aiQuestions.value.map((_, i) => i)
}
const deselectAllAiQuestions = () => {
  aiChecked.value = []
}

const addSelectedAiQuestions = () => {
  if (aiChecked.value.length === 0) return ElMessage.warning('请至少选择一道题目')
  for (const idx of aiChecked.value) {
    const q = aiQuestions.value[idx]
    selectedQuestions.value.push({
      id: null,
      type: q.type,
      subject: q.subject || aiForm.subject,
      content: q.content,
      optionsJson: q.optionsJson,
      answer: q.answer,
      analysis: q.analysis || '',
      _score: aiScoreMap[idx] || 5,
      _source: 'ai'
    })
  }
  ElMessage.success(`已添加 ${aiChecked.value.length} 道AI题目到作业`)
  aiChecked.value = []
  aiQuestions.value = []
}

const parseOptions = (json) => {
  try { return JSON.parse(json) || [] } catch (e) { return [] }
}

// --- Submit ---
const handleSubmit = async () => {
  if (!form.value.classId || !form.value.title || !form.value.deadline) {
    return ElMessage.warning('请填写完整信息')
  }
  if (selectedQuestions.value.length === 0) {
    return ElMessage.warning('请至少添加一道题目')
  }
  submitting.value = true
  try {
    // Save manual/AI questions to bank first
    const questions = []
    for (let i = 0; i < selectedQuestions.value.length; i++) {
      const q = selectedQuestions.value[i]
      if ((q._source === 'manual' || q._source === 'ai') && !q.id) {
        const saved = await questionApi.add({
          type: q.type, subject: q.subject, difficulty: 2,
          content: q.content, optionsJson: q.optionsJson,
          answer: q.answer, analysis: q.analysis || ''
        })
        questions.push({ questionId: saved.data.id, score: q._score, sortOrder: i })
      } else {
        questions.push({ questionId: q.id, score: q._score, sortOrder: i })
      }
    }

    const data = {
      id: form.value.id,
      classId: form.value.classId,
      title: form.value.title,
      subject: form.value.subject,
      deadline: form.value.deadline,
      questions
    }
    if (isEdit.value) {
      await homeworkApi.update(data)
      ElMessage.success('修改成功')
    } else {
      await homeworkApi.create(data)
      ElMessage.success('作业已布置')
    }
    router.push('/teacher/homework')
  } catch (e) {
    ElMessage.error('保存失败')
  } finally {
    submitting.value = false
  }
}
</script>
