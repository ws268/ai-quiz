<template>
  <div>
    <el-card shadow="never" style="margin-bottom: 20px">
      <template #header>AI智能评分</template>
      <el-tabs v-model="activeTab" @tab-change="onTabChange">
        <!-- Tab 1: 手动输入 -->
        <el-tab-pane label="手动输入" name="manual">
          <el-form :model="form" label-width="100px" style="max-width: 700px">
            <el-form-item label="题目类型" required>
              <el-select v-model="form.type" placeholder="选择题型" style="width: 100%" @change="onTypeChange">
                <el-option label="单选题" value="SINGLE_CHOICE" />
                <el-option label="多选题" value="MULTI_CHOICE" />
                <el-option label="判断题" value="TRUE_FALSE" />
                <el-option label="简答题" value="SHORT_ANSWER" />
              </el-select>
            </el-form-item>
            <el-form-item label="题目内容" required>
              <el-input v-model="form.question" type="textarea" :rows="4" placeholder="请输入题目内容" />
            </el-form-item>
            <el-form-item v-if="isChoiceType" label="选项">
              <div style="width: 100%">
                <div v-for="(opt, idx) in options" :key="idx" style="display: flex; gap: 8px; margin-bottom: 8px">
                  <el-input v-model="opt.label" placeholder="标签" style="width: 80px" />
                  <el-input v-model="opt.text" placeholder="选项内容" />
                  <el-button type="danger" link @click="removeOption(idx)" :disabled="options.length <= 2">
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </div>
                <el-button type="primary" link @click="addOption">
                  <el-icon><Plus /></el-icon> 添加选项
                </el-button>
              </div>
            </el-form-item>
            <el-form-item label="标准答案" required>
              <el-input v-model="form.standardAnswer" type="textarea" :rows="2"
                :placeholder="form.type === 'SHORT_ANSWER' ? '请输入标准答案（参考要点）' : '如：A 或 A,B 或 TRUE'" />
            </el-form-item>
            <el-form-item label="学生答案" required>
              <el-input v-model="form.userAnswer" type="textarea" :rows="3" placeholder="请输入学生的作答内容" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleManualGrade" :loading="grading" size="large">
                <el-icon><MagicStick /></el-icon> {{ grading ? loadingTip : '开始评分' }}
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- Tab 2: 图片上传 -->
        <el-tab-pane label="图片上传" name="image">
          <el-form label-width="100px" style="max-width: 700px">
            <el-form-item label="科目（可选）">
              <el-input v-model="imageForm.subject" placeholder="如：数学、计算机网络，帮助AI更准确评分" />
            </el-form-item>
            <el-form-item label="作业图片" required>
              <div style="width: 100%">
                <el-upload
                  class="image-uploader"
                  drag
                  :auto-upload="false"
                  :show-file-list="false"
                  accept="image/*"
                  :on-change="handleImageChange"
                >
                  <div v-if="imagePreview" style="position: relative; display: inline-block">
                    <img :src="imagePreview" style="max-width: 100%; max-height: 300px; object-fit: contain" />
                    <el-icon
                      style="position: absolute; top: -8px; right: -8px; cursor: pointer; background: #f56c6c; color: #fff; border-radius: 50%; padding: 4px"
                      @click.stop="removeImage"
                    ><Close /></el-icon>
                  </div>
                  <div v-else>
                    <el-icon style="font-size: 40px; color: #c0c4cc"><Upload /></el-icon>
                    <div style="color: #909399; margin-top: 8px">拖拽或点击上传学生作业图片</div>
                    <div style="color: #c0c4cc; font-size: 12px; margin-top: 4px">支持 JPG/PNG 格式</div>
                  </div>
                </el-upload>
              </div>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleImageGrade" :loading="grading" size="large">
                <el-icon><MagicStick /></el-icon> {{ grading ? loadingTip : 'AI自动评分' }}
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 图片错误标注 -->
    <el-card v-if="activeTab === 'image' && imagePreview && errorBoxes.length > 0" shadow="never" style="margin-bottom: 20px">
      <template #header>
        <div style="display: flex; align-items: center; gap: 8px">
          <span>图片错误标注</span>
          <el-tag size="small" type="danger">{{ errorBoxes.length }} 处错误区域</el-tag>
        </div>
      </template>
      <div class="image-mark-container">
        <img ref="markedImageRef" :src="imagePreview" class="marked-image" @load="onImageLoad" />
        <canvas ref="canvasRef" class="overlay-canvas"></canvas>
        <div
          v-for="(box, bi) in errorBoxes"
          :key="bi"
          class="error-label"
          :style="{ left: box.dx + 'px', top: (box.dy - 20) + 'px' }"
        >第{{ box.qn }}题</div>
      </div>
    </el-card>

    <!-- 手动评分结果（单题） -->
    <el-card v-if="activeTab === 'manual' && manualResult" shadow="never">
      <template #header>
        <div style="display: flex; align-items: center; gap: 12px">
          <span>评分结果</span>
          <el-tag :type="manualResult.isCorrect ? 'success' : 'danger'" size="large">
            {{ manualResult.isCorrect ? '正确' : '错误' }}
          </el-tag>
        </div>
      </template>
      <div style="text-align: center; padding: 20px 0">
        <span class="score-number" :style="{ color: manualResult.score >= 60 ? '#67c23a' : '#f56c6c' }">
          {{ manualResult.score }}
        </span>
        <span class="score-unit">分</span>
      </div>
      <!-- 简答题逐步骤分析 -->
      <div v-if="form.type === 'SHORT_ANSWER' && manualResult.steps" class="ai-analysis-block">
        <div class="ai-analysis-title"><el-icon><Document /></el-icon> AI逐步骤评阅</div>
        <div v-if="manualResult.summary" class="ai-summary">{{ manualResult.summary }}</div>
        <div v-for="(step, si) in manualResult.steps" :key="si"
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
      <!-- 选择题/判断题AI解析 -->
      <div v-if="form.type !== 'SHORT_ANSWER' && manualResult.aiDetail" class="ai-analysis-block">
        <div class="ai-analysis-title"><el-icon><Document /></el-icon> AI分析</div>
        <div v-if="manualResult.aiDetail.correctExplanation" class="ai-correct-explanation">
          <strong>解析：</strong>{{ manualResult.aiDetail.correctExplanation }}
        </div>
        <div v-if="manualResult.aiDetail.knowledgePoint" class="ai-knowledge">
          <strong>知识点：</strong>{{ manualResult.aiDetail.knowledgePoint }}
        </div>
        <div v-if="!manualResult.isCorrect && manualResult.aiDetail.wrongOptions">
          <div v-for="(wo, wi) in manualResult.aiDetail.wrongOptions" :key="wi" class="wrong-option-analysis">
            <el-tag size="small" type="danger">{{ wo.label }}</el-tag>
            <span>{{ wo.reason }}</span>
          </div>
        </div>
      </div>
    </el-card>

    <!-- 图片评分结果（多题） -->
    <el-card v-if="activeTab === 'image' && imageResults.length > 0" shadow="never">
      <template #header>
        <div style="display: flex; align-items: center; gap: 12px">
          <span>评分结果</span>
          <el-tag size="small">共 {{ imageResults.length }} 题</el-tag>
          <el-tag size="small" type="success">平均 {{ avgScore }} 分</el-tag>
        </div>
      </template>
      <div v-for="(item, idx) in imageResults" :key="idx" class="image-result-item">
        <div class="question-header">
          <span class="question-number">第{{ item.questionNumber }}题</span>
          <el-tag size="small" :type="typeTagMap[item.type]">{{ typeMap[item.type] || item.type }}</el-tag>
          <el-tag size="small" :type="item.isCorrect ? 'success' : 'danger'">
            {{ item.isCorrect ? '正确' : '错误' }}
          </el-tag>
          <span class="question-score" :style="{ color: item.score >= 60 ? '#67c23a' : '#f56c6c' }">
            {{ item.score }} 分
          </span>
        </div>
        <div class="question-content">{{ item.question }}</div>
        <div class="answer-info">
          <p><strong>学生答案：</strong>
            <span :style="{ color: item.isCorrect ? '#67c23a' : '#f56c6c' }">{{ item.studentAnswer || '未作答' }}</span>
          </p>
          <p><strong>正确答案：</strong>
            <span style="color: #67c23a">{{ item.correctAnswer }}</span>
          </p>
          <p v-if="item.analysis"><strong>解析：</strong>{{ item.analysis }}</p>
        </div>
        <!-- 简答题逐步骤分析 -->
        <div v-if="item.type === 'SHORT_ANSWER' && item.steps && item.steps.length > 0" class="ai-analysis-block">
          <div class="ai-analysis-title"><el-icon><Document /></el-icon> AI逐步骤评阅</div>
          <div v-for="(step, si) in item.steps" :key="si"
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
        <el-divider v-if="idx < imageResults.length - 1" />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, nextTick } from 'vue'
import { aiApi } from '../api'
import { ElMessage } from 'element-plus'

const activeTab = ref('manual')
const typeMap = { SINGLE_CHOICE: '单选题', MULTI_CHOICE: '多选题', TRUE_FALSE: '判断题', SHORT_ANSWER: '简答题' }
const typeTagMap = { SINGLE_CHOICE: '', MULTI_CHOICE: 'warning', TRUE_FALSE: 'success', SHORT_ANSWER: 'info' }

// Manual mode
const form = ref({ type: 'SINGLE_CHOICE', question: '', standardAnswer: '', userAnswer: '' })
const options = ref([
  { label: 'A', text: '' }, { label: 'B', text: '' }, { label: 'C', text: '' }, { label: 'D', text: '' }
])
const manualResult = ref(null)

// Image mode
const imageForm = ref({ subject: '' })
const imagePreview = ref('')
const imageBase64 = ref('')
const imageResults = ref([])
const errorBoxes = ref([])
const markedImageRef = ref(null)
const canvasRef = ref(null)

const grading = ref(false)
const loadingTip = ref('AI正在评分...')

const isChoiceType = computed(() =>
  form.value.type === 'SINGLE_CHOICE' || form.value.type === 'MULTI_CHOICE'
)

const avgScore = computed(() => {
  if (imageResults.value.length === 0) return 0
  const sum = imageResults.value.reduce((s, r) => s + (r.score || 0), 0)
  return Math.round(sum / imageResults.value.length)
})

const loadingTips = [
  'AI正在评分...',
  '正在识别图片内容...',
  '正在分析学生答案...',
  '正在生成评阅报告...',
  '马上就好...'
]

const startLoadingTips = () => {
  loadingTip.value = loadingTips[0]
  let tipIdx = 0
  return setInterval(() => {
    tipIdx = (tipIdx + 1) % loadingTips.length
    loadingTip.value = loadingTips[tipIdx]
  }, 3000)
}

const onTabChange = () => {
  manualResult.value = null
  imageResults.value = []
  errorBoxes.value = []
}

const onTypeChange = () => { manualResult.value = null }
const addOption = () => {
  options.value.push({ label: String.fromCharCode(65 + options.value.length), text: '' })
}
const removeOption = (idx) => { options.value.splice(idx, 1) }

const handleImageChange = (file) => {
  const reader = new FileReader()
  reader.onload = (e) => {
    imagePreview.value = e.target.result
    imageBase64.value = e.target.result
    errorBoxes.value = []
  }
  reader.readAsDataURL(file.raw)
}

const removeImage = () => {
  imagePreview.value = ''
  imageBase64.value = ''
  errorBoxes.value = []
}

// Match error questions to OCR regions by text overlap
const matchErrorsToRegions = (results, ocrRegions) => {
  if (!ocrRegions || ocrRegions.length === 0) return []
  const boxes = []
  for (const item of results) {
    if (item.isCorrect) continue
    const origText = (item.originalText || item.question || '').replace(/\s+/g, '')
    if (origText.length < 2) continue
    for (const region of ocrRegions) {
      const w = (region.word || '').replace(/\s+/g, '')
      if (w.length < 2) continue
      if (origText.includes(w) || w.includes(origText.substring(0, Math.min(10, origText.length)))) {
        boxes.push({
          left: region.left || 0,
          top: region.top || 0,
          width: region.width || 0,
          height: region.height || 0,
          qn: item.questionNumber,
          text: region.word
        })
      }
    }
  }
  return boxes
}

const drawCanvas = async () => {
  await nextTick()
  const img = markedImageRef.value
  const canvas = canvasRef.value
  if (!img || !canvas || errorBoxes.value.length === 0) return

  const nW = img.naturalWidth
  const nH = img.naturalHeight
  const dW = img.clientWidth
  const dH = img.clientHeight
  const sx = dW / nW
  const sy = dH / nH

  canvas.width = dW
  canvas.height = dH
  canvas.style.width = dW + 'px'
  canvas.style.height = dH + 'px'

  const ctx = canvas.getContext('2d')
  ctx.clearRect(0, 0, dW, dH)

  for (const box of errorBoxes.value) {
    const x = box.left * sx
    const y = box.top * sy
    const w = box.width * sx
    const h = box.height * sy
    box.dx = x
    box.dy = y

    ctx.fillStyle = 'rgba(245, 108, 108, 0.25)'
    ctx.fillRect(x, y, w, h)
    ctx.strokeStyle = '#f56c6c'
    ctx.lineWidth = 2
    ctx.strokeRect(x, y, w, h)
  }
}

const onImageLoad = () => {
  if (errorBoxes.value.length > 0) drawCanvas()
}

const handleManualGrade = async () => {
  if (!form.value.question.trim()) return ElMessage.warning('请输入题目内容')
  if (!form.value.standardAnswer.trim()) return ElMessage.warning('请输入标准答案')
  if (!form.value.userAnswer.trim()) return ElMessage.warning('请输入学生答案')

  grading.value = true
  manualResult.value = null
  const tipTimer = startLoadingTips()

  try {
    const data = { ...form.value }
    if (isChoiceType.value) {
      const validOpts = options.value.filter(o => o.label && o.text)
      data.optionsJson = validOpts.length > 0 ? JSON.stringify(validOpts) : null
    }
    const res = await aiApi.grade(data)
    manualResult.value = res.data
  } catch (e) {
    ElMessage.error('评分失败，请检查API配置')
  } finally {
    clearInterval(tipTimer)
    grading.value = false
  }
}

const handleImageGrade = async () => {
  if (!imageBase64.value) return ElMessage.warning('请上传作业图片')

  grading.value = true
  imageResults.value = []
  errorBoxes.value = []
  const tipTimer = startLoadingTips()

  try {
    const raw = imageBase64.value.includes(',') ? imageBase64.value.split(',')[1] : imageBase64.value
    const res = await aiApi.gradeImage({ imageBase64: raw, subject: imageForm.value.subject || null })
    const data = res.data
    imageResults.value = data.results || []

    if (imageResults.value.length === 0) {
      ElMessage.warning('AI未识别到任何题目，请检查图片内容')
    } else {
      // Match errors to OCR regions for image marking
      const ocrRegions = data.ocrRegions || []
      errorBoxes.value = matchErrorsToRegions(imageResults.value, ocrRegions)
      const errCount = imageResults.value.filter(r => !r.isCorrect).length
      ElMessage.success(`识别并评分了 ${imageResults.value.length} 题，${errCount > 0 ? errCount + ' 题有错误' : '全部正确'}`)
      if (errorBoxes.value.length > 0) {
        await nextTick()
        drawCanvas()
      }
    }
  } catch (e) {
    const msg = e.response?.data?.message || e.message || '评分失败，请检查API配置'
    ElMessage.error(msg)
  } finally {
    clearInterval(tipTimer)
    grading.value = false
  }
}
</script>

<style scoped>
.score-number { font-size: 64px; font-weight: bold; }
.score-unit { font-size: 20px; color: #909399; margin-left: 4px; }
.image-uploader :deep(.el-upload-dragger) { padding: 20px; width: 100%; }
.image-mark-container { position: relative; display: inline-block; max-width: 100%; }
.marked-image { max-width: 100%; display: block; }
.overlay-canvas { position: absolute; top: 0; left: 0; pointer-events: none; }
.error-label { position: absolute; background: #f56c6c; color: #fff; font-size: 12px; padding: 1px 6px; border-radius: 3px; white-space: nowrap; z-index: 10; }
.image-result-item { padding: 16px 0; }
.question-header { display: flex; align-items: center; gap: 12px; margin-bottom: 12px; }
.question-number { font-size: 16px; font-weight: bold; }
.question-score { margin-left: auto; font-size: 18px; font-weight: bold; }
.question-content { font-size: 15px; line-height: 1.8; margin-bottom: 12px; color: #606266; }
.answer-info { padding: 12px 16px; background: #fafafa; border-radius: 4px; line-height: 1.8; }
.ai-analysis-block { margin-top: 12px; padding: 16px; border: 1px solid #e4e7ed; border-radius: 8px; background: #fafcff; }
.ai-analysis-title { font-size: 15px; font-weight: bold; color: #409eff; margin-bottom: 12px; display: flex; align-items: center; gap: 6px; }
.ai-summary { padding: 8px 12px; background: #ecf5ff; border-radius: 4px; color: #409eff; margin-bottom: 12px; line-height: 1.6; }
.step-item { padding: 10px 12px; margin: 8px 0; border-radius: 6px; border-left: 4px solid; }
.step-item.step-correct { border-left-color: #67c23a; background: #f0f9eb; }
.step-item.step-wrong { border-left-color: #f56c6c; background: #fef0f0; }
.step-header { display: flex; align-items: center; gap: 8px; }
.step-content { line-height: 1.6; }
.step-comment { margin-top: 6px; padding: 6px 10px; border-radius: 4px; font-size: 13px; line-height: 1.6; }
.comment-correct { background: rgba(103, 194, 58, 0.1); color: #67c23a; }
.comment-wrong { background: rgba(245, 108, 108, 0.1); color: #f56c6c; }
.ai-correct-explanation { padding: 8px 12px; background: #f0f9eb; border-radius: 4px; margin-bottom: 8px; line-height: 1.6; color: #606266; }
.ai-knowledge { padding: 8px 12px; background: #ecf5ff; border-radius: 4px; margin-bottom: 8px; color: #409eff; }
.wrong-option-analysis { display: flex; align-items: flex-start; gap: 8px; padding: 6px 0; line-height: 1.6; color: #f56c6c; }
</style>
