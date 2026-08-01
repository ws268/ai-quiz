<template>
  <div>
    <el-card shadow="never" style="margin-bottom: 20px">
      <template #header>AI智能出题</template>
      <el-form :model="form" label-width="80px" style="max-width: 600px">
        <el-form-item label="科目" required>
          <el-input v-model="form.subject" placeholder="如：数学、英语、计算机网络" />
        </el-form-item>
        <el-form-item label="题型" required>
          <el-select v-model="form.type" placeholder="选择题型" style="width: 100%">
            <el-option label="单选题" value="SINGLE_CHOICE" />
            <el-option label="多选题" value="MULTI_CHOICE" />
            <el-option label="判断题" value="TRUE_FALSE" />
            <el-option label="简答题" value="SHORT_ANSWER" />
          </el-select>
        </el-form-item>
        <el-form-item label="知识点">
          <el-input v-model="form.knowledgePoint" placeholder="如：TCP三次握手、数据库事务ACID（可选）" />
        </el-form-item>
        <el-form-item label="数量" required>
          <el-input-number v-model="form.count" :min="1" :max="10" style="width: 100%" />
        </el-form-item>
        <el-form-item label="难度" required>
          <el-radio-group v-model="form.difficulty">
            <el-radio-button :label="1">简单</el-radio-button>
            <el-radio-button :label="2">中等</el-radio-button>
            <el-radio-button :label="3">困难</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleGenerate" :loading="generating" size="large">
            <el-icon><MagicStick /></el-icon> {{ generating ? loadingTip : '开始生成' }}
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- Self-check summary -->
    <el-card v-if="validationResults.length > 0" shadow="never" style="margin-bottom: 20px">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>AI质量自检报告</span>
          <el-tag :type="overallQuality >= 80 ? 'success' : overallQuality >= 60 ? 'warning' : 'danger'" size="large">
            综合质量: {{ overallQuality }}分
          </el-tag>
        </div>
      </template>
      <div v-for="vr in validationResults" :key="vr.questionIndex" style="margin-bottom: 8px; padding: 8px; border-radius: 6px" :style="{ background: vr.qualityScore >= 80 ? '#f0f9eb' : vr.qualityScore >= 60 ? '#fdf6ec' : '#fef0f0' }">
        <div style="display: flex; align-items: center; gap: 8px">
          <span>第{{ vr.questionIndex + 1 }}题</span>
          <el-tag :type="vr.qualityScore >= 80 ? 'success' : vr.qualityScore >= 60 ? 'warning' : 'danger'" size="small">{{ vr.qualityScore }}分</el-tag>
          <el-tag v-if="vr.isValid" type="success" size="small">合格</el-tag>
          <el-tag v-else type="danger" size="small">有问题</el-tag>
        </div>
        <div v-if="vr.suggestion" style="color: #909399; font-size: 13px; margin-top: 4px">{{ vr.suggestion }}</div>
        <div v-if="vr.issues && vr.issues.length" style="margin-top: 4px">
          <el-tag v-for="(issue, i) in vr.issues" :key="i" size="small" type="danger" style="margin-right: 4px; margin-bottom: 4px">{{ issue }}</el-tag>
        </div>
      </div>
    </el-card>

    <!-- Generated questions -->
    <el-card v-if="generatedQuestions.length > 0" shadow="never">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>生成结果 ({{ generatedQuestions.length }} 道)</span>
          <el-button type="success" @click="handleSaveAll" :loading="saving">
            <el-icon><Check /></el-icon> 全部保存到题库
          </el-button>
        </div>
      </template>
      <el-card v-for="(q, idx) in generatedQuestions" :key="idx" shadow="hover" style="margin-bottom: 16px"
        :class="{ 'question-warning': isQuestionInvalid(idx) }">
        <div style="margin-bottom: 10px">
          <el-tag size="small" style="margin-right: 8px">{{ typeMap[q.type] }}</el-tag>
          <el-tag size="small" type="warning">{{ ['', '简单', '中等', '困难'][q.difficulty] }}</el-tag>
          <span style="margin-left: 12px; font-weight: bold">第{{ idx + 1 }}题</span>
          <el-tag v-if="isQuestionInvalid(idx)" type="danger" size="small" style="margin-left: 8px">质量存疑</el-tag>
        </div>
        <div style="margin-bottom: 10px; line-height: 1.8">{{ q.content }}</div>
        <div v-if="q.optionsJson" style="margin-bottom: 10px">
          <div v-for="opt in parseOptions(q.optionsJson)" :key="opt.label" style="margin: 4px 0; padding-left: 16px">
            {{ opt.label }}. {{ opt.text }}
          </div>
        </div>
        <el-collapse>
          <el-collapse-item title="查看答案和解析">
            <p><strong>答案：</strong>{{ q.answer }}</p>
            <p v-if="q.analysis"><strong>解析：</strong>{{ q.analysis }}</p>
          </el-collapse-item>
        </el-collapse>
      </el-card>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { aiApi, questionApi } from '../api'
import { ElMessage } from 'element-plus'

const typeMap = { SINGLE_CHOICE: '单选题', MULTI_CHOICE: '多选题', TRUE_FALSE: '判断题', SHORT_ANSWER: '简答题' }

const form = ref({ subject: '', type: 'SINGLE_CHOICE', count: 3, difficulty: 2, knowledgePoint: '' })
const generating = ref(false)
const saving = ref(false)
const generatedQuestions = ref([])
const validationResults = ref([])
const loadingTip = ref('AI正在思考中...')
const overallQuality = ref(0)

const loadingTips = [
  'AI正在思考中...',
  '正在分析题目要求...',
  '正在构建题目内容...',
  '正在生成答案和解析...',
  '正在执行质量自检...',
  '马上就好...'
]

const handleGenerate = async () => {
  if (!form.value.subject) return ElMessage.warning('请输入科目')
  generating.value = true
  validationResults.value = []
  loadingTip.value = loadingTips[0]

  let tipIdx = 0
  const tipTimer = setInterval(() => {
    tipIdx = (tipIdx + 1) % loadingTips.length
    loadingTip.value = loadingTips[tipIdx]
  }, 3000)

  try {
    // Step 1: Generate questions
    const res = await aiApi.generate(form.value)
    generatedQuestions.value = res.data
    if (res.data.length === 0) {
      ElMessage.warning('AI未生成任何题目，请重试')
      return
    }
    ElMessage.success(`成功生成 ${res.data.length} 道题目`)

    // Step 2: AI self-check validation
    loadingTip.value = '正在执行AI质量自检...'
    try {
      const questionsJson = JSON.stringify(res.data.map(q => ({
        content: q.content,
        optionsJson: q.optionsJson,
        answer: q.answer,
        analysis: q.analysis
      })))
      const checkRes = await aiApi.validateGenerated({
        ...form.value,
        generatedQuestions: questionsJson
      })
      validationResults.value = checkRes.data
      if (checkRes.data && checkRes.data.length) {
        const avgScore = checkRes.data.reduce((sum, v) => sum + (v.qualityScore || 0), 0) / checkRes.data.length
        overallQuality.value = Math.round(avgScore)
        const invalidCount = checkRes.data.filter(v => !v.isValid).length
        if (invalidCount === 0) {
          ElMessage.success(`质量自检通过，综合评分: ${overallQuality.value}分`)
        } else {
          ElMessage.warning(`检测到 ${invalidCount} 道题目可能存在问题，综合评分: ${overallQuality.value}分`)
        }
      }
    } catch (e) {
      // Self-check failed silently - questions are still usable
      console.error('AI自检失败:', e)
    }
  } catch (e) {
    ElMessage.error('生成失败，请检查API配置')
  } finally {
    clearInterval(tipTimer)
    generating.value = false
  }
}

const isQuestionInvalid = (idx) => {
  const vr = validationResults.value.find(v => v.questionIndex === idx)
  return vr && !vr.isValid
}

const parseOptions = (json) => {
  try { return JSON.parse(json) } catch { return [] }
}

const handleSaveAll = async () => {
  saving.value = true
  try {
    const dtos = generatedQuestions.value.map(q => ({
      type: q.type, subject: q.subject, difficulty: q.difficulty,
      content: q.content, optionsJson: q.optionsJson, answer: q.answer, analysis: q.analysis
    }))
    for (const dto of dtos) {
      await questionApi.add(dto)
    }
    ElMessage.success('全部保存成功')
    generatedQuestions.value = []
    validationResults.value = []
  } catch (e) {
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.question-warning {
  border-left: 4px solid #f56c6c;
}
</style>
