<template>
  <div class="result-container" v-loading="loading">
    <el-card v-if="result" shadow="never">
      <template #header>
        <div style="text-align: center">
          <h2 style="margin-bottom: 16px">{{ result.examTitle }} - 答题结果</h2>
          <div class="score-display">
            <span class="score-number" :style="{ color: result.score >= 60 ? '#67c23a' : '#f56c6c' }">
              {{ result.score }}
            </span>
            <span class="score-total">/ {{ result.totalScore }} 分</span>
          </div>
          <p style="color: #909399; margin-top: 8px">
            开始时间: {{ result.startTime }} &nbsp;|&nbsp; 结束时间: {{ result.endTime }}
          </p>
          <div style="margin-top: 16px">
            <el-button type="primary" @click="$router.push('/records')">返回记录</el-button>
            <el-button @click="$router.push('/exams')">继续答题</el-button>
          </div>
        </div>
      </template>

      <div v-for="(detail, idx) in result.details" :key="detail.questionId" class="question-block">
        <div class="question-header">
          <span class="question-number">第{{ idx + 1 }}题</span>
          <el-tag size="small" :type="['', 'success', 'warning', 'danger'][getTypeIndex(detail.type)]">
            {{ typeMap[detail.type] }}
          </el-tag>
          <el-tag size="small" :type="detail.isCorrect ? 'success' : 'danger'">
            {{ detail.isCorrect ? '正确' : '错误' }}
          </el-tag>
          <span style="margin-left: auto; color: #909399">得分: {{ detail.score }}</span>
        </div>
        <div class="question-content">{{ detail.content }}</div>

        <!-- 选择题选项展示：高亮正确选项 + 标红错误选择 -->
        <div v-if="detail.optionsJson" class="question-options">
          <div v-for="opt in parseOptions(detail.optionsJson)" :key="opt.label"
               class="option-item"
               :class="{
                 'option-correct': isCorrectOption(opt.label, detail.correctAnswer),
                 'option-wrong-selected': !detail.isCorrect && isUserSelected(opt.label, detail.userAnswer)
               }">
            <span class="option-label">{{ opt.label }}.</span>
            <span>{{ opt.text }}</span>
            <el-icon v-if="isCorrectOption(opt.label, detail.correctAnswer)" class="option-icon correct-icon">
              <CircleCheckFilled />
            </el-icon>
            <el-icon v-if="!detail.isCorrect && isUserSelected(opt.label, detail.userAnswer)" class="option-icon wrong-icon">
              <CircleCloseFilled />
            </el-icon>
          </div>
        </div>

        <div class="answer-info">
          <p>
            <strong>你的答案：</strong>
            <span :style="{ color: detail.isCorrect ? '#67c23a' : '#f56c6c' }">{{ detail.userAnswer || '未作答' }}</span>
          </p>
          <p>
            <strong>正确答案：</strong>
            <span style="color: #67c23a">{{ detail.correctAnswer }}</span>
          </p>
          <p v-if="detail.analysis">
            <strong>解析：</strong>{{ detail.analysis }}
          </p>
        </div>

        <!-- AI逐步骤分析（简答题） -->
        <div v-if="detail.aiAnalysis && detail.type === 'SHORT_ANSWER'" class="ai-analysis-block">
          <div class="ai-analysis-title">
            <el-icon><Document /></el-icon> AI 逐步骤评阅
          </div>
          <div v-if="parseAiAnalysis(detail.aiAnalysis).summary" class="ai-summary">
            {{ parseAiAnalysis(detail.aiAnalysis).summary }}
          </div>
          <div v-for="(step, si) in (parseAiAnalysis(detail.aiAnalysis).steps || [])" :key="si"
               class="step-item" :class="step.isCorrect ? 'step-correct' : 'step-wrong'">
            <div class="step-header">
              <el-tag size="small" :type="step.isCorrect ? 'success' : 'danger'">
                {{ step.isCorrect ? '正确' : '错误' }}
              </el-tag>
              <span class="step-content">{{ step.content }}</span>
            </div>
            <div v-if="step.comment" class="step-comment" :class="step.isCorrect ? 'comment-correct' : 'comment-wrong'">
              {{ step.comment }}
            </div>
          </div>
        </div>

        <!-- AI错误分析（选择题答错时） -->
        <div v-if="detail.aiAnalysis && !detail.isCorrect && detail.type !== 'SHORT_ANSWER'" class="ai-analysis-block">
          <div class="ai-analysis-title">
            <el-icon><Document /></el-icon> AI 错误分析
          </div>
          <div v-if="parseAiAnalysis(detail.aiAnalysis).correctExplanation" class="ai-correct-explanation">
            <strong>正确解释：</strong>{{ parseAiAnalysis(detail.aiAnalysis).correctExplanation }}
          </div>
          <div v-if="parseAiAnalysis(detail.aiAnalysis).knowledgePoint" class="ai-knowledge">
            <strong>知识点：</strong>{{ parseAiAnalysis(detail.aiAnalysis).knowledgePoint }}
          </div>
          <div v-for="(wo, wi) in (parseAiAnalysis(detail.aiAnalysis).wrongOptions || [])" :key="wi" class="wrong-option-analysis">
            <el-tag size="small" type="danger">{{ wo.label }}</el-tag>
            <span>{{ wo.reason }}</span>
          </div>
        </div>

        <el-divider v-if="idx < result.details.length - 1" />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { CircleCheckFilled, CircleCloseFilled, Document } from '@element-plus/icons-vue'
import { examRecordApi } from '../api'

const route = useRoute()
const typeMap = { SINGLE_CHOICE: '单选题', MULTI_CHOICE: '多选题', TRUE_FALSE: '判断题', SHORT_ANSWER: '简答题' }
const loading = ref(true)
const result = ref(null)

onMounted(async () => {
  try {
    const res = await examRecordApi.getResult(route.params.recordId)
    result.value = res.data
  } finally {
    loading.value = false
  }
})

const parseOptions = (json) => {
  try { return JSON.parse(json) } catch { return [] }
}

const getTypeIndex = (type) => {
  return { SINGLE_CHOICE: 1, MULTI_CHOICE: 2, TRUE_FALSE: 3, SHORT_ANSWER: 4 }[type] || 0
}

const isCorrectOption = (label, correctAnswer) => {
  if (!correctAnswer) return false
  return correctAnswer.includes(label)
}

const isUserSelected = (label, userAnswer) => {
  if (!userAnswer) return false
  return userAnswer.includes(label)
}

const parseAiAnalysis = (jsonStr) => {
  if (!jsonStr) return {}
  try { return JSON.parse(jsonStr) } catch { return {} }
}
</script>

<style scoped>
.result-container {
  max-width: 900px;
  margin: 0 auto;
}
.score-display {
  margin: 16px 0;
}
.score-number {
  font-size: 48px;
  font-weight: bold;
}
.score-total {
  font-size: 20px;
  color: #909399;
}
.question-block {
  padding: 16px 0;
}
.question-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}
.question-number {
  font-size: 16px;
  font-weight: bold;
}
.question-content {
  font-size: 15px;
  line-height: 1.8;
  margin-bottom: 12px;
  color: #606266;
}
.question-options {
  padding: 8px 0;
  margin-bottom: 12px;
}
.option-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 12px;
  margin: 4px 0;
  border-radius: 4px;
  background: #f5f7fa;
  position: relative;
}
.option-item.option-correct {
  background: #f0f9eb;
  color: #67c23a;
  font-weight: 500;
}
.option-item.option-wrong-selected {
  background: #fef0f0;
  color: #f56c6c;
  text-decoration: line-through;
}
.option-label {
  font-weight: bold;
  min-width: 20px;
}
.option-icon {
  margin-left: auto;
  font-size: 16px;
}
.correct-icon {
  color: #67c23a;
}
.wrong-icon {
  color: #f56c6c;
}
.answer-info {
  padding: 12px 16px;
  background: #fafafa;
  border-radius: 4px;
  line-height: 1.8;
}
.ai-analysis-block {
  margin-top: 12px;
  padding: 16px;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  background: #fafcff;
}
.ai-analysis-title {
  font-size: 15px;
  font-weight: bold;
  color: #409eff;
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  gap: 6px;
}
.ai-summary {
  padding: 8px 12px;
  background: #ecf5ff;
  border-radius: 4px;
  color: #409eff;
  margin-bottom: 12px;
  line-height: 1.6;
}
.step-item {
  padding: 10px 12px;
  margin: 8px 0;
  border-radius: 6px;
  border-left: 4px solid;
}
.step-item.step-correct {
  border-left-color: #67c23a;
  background: #f0f9eb;
}
.step-item.step-wrong {
  border-left-color: #f56c6c;
  background: #fef0f0;
}
.step-header {
  display: flex;
  align-items: center;
  gap: 8px;
}
.step-content {
  line-height: 1.6;
}
.step-comment {
  margin-top: 6px;
  padding: 6px 10px;
  border-radius: 4px;
  font-size: 13px;
  line-height: 1.6;
}
.comment-correct {
  background: rgba(103, 194, 58, 0.1);
  color: #67c23a;
}
.comment-wrong {
  background: rgba(245, 108, 108, 0.1);
  color: #f56c6c;
}
.ai-correct-explanation {
  padding: 8px 12px;
  background: #f0f9eb;
  border-radius: 4px;
  margin-bottom: 8px;
  line-height: 1.6;
  color: #606266;
}
.ai-knowledge {
  padding: 8px 12px;
  background: #ecf5ff;
  border-radius: 4px;
  margin-bottom: 8px;
  color: #409eff;
}
.wrong-option-analysis {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 6px 0;
  line-height: 1.6;
  color: #f56c6c;
}
</style>
