<template>
  <div>
    <el-card shadow="never" style="margin-bottom: 20px">
      <template #header>AI搜题</template>
      <el-form label-width="0">
        <el-form-item>
          <el-input
            v-model="inputText"
            type="textarea"
            :rows="6"
            placeholder="请输入或粘贴你的练习题文字内容（可选，与图片至少填一项）"
          />
        </el-form-item>
        <el-form-item>
          <div style="width: 100%">
            <div style="margin-bottom: 8px; color: #606266; font-size: 14px">上传题目图片（可选）</div>
            <el-upload
              class="image-uploader"
              drag
              :auto-upload="false"
              :show-file-list="false"
              accept="image/*"
              :on-change="handleImageChange"
            >
              <div v-if="imagePreview" style="position: relative; display: inline-block">
                <img :src="imagePreview" style="max-width: 100%; max-height: 200px; object-fit: contain" />
                <el-icon
                  style="position: absolute; top: -8px; right: -8px; cursor: pointer; background: #f56c6c; color: #fff; border-radius: 50%; padding: 4px"
                  @click.stop="removeImage"
                ><Close /></el-icon>
              </div>
              <div v-else>
                <el-icon style="font-size: 40px; color: #c0c4cc"><Upload /></el-icon>
                <div style="color: #909399; margin-top: 8px">拖拽或点击上传图片</div>
              </div>
            </el-upload>
          </div>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch" :loading="searching" size="large">
            <el-icon><Search /></el-icon> AI搜题解析
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 图片错误标注 -->
    <el-card v-if="imagePreview && errorBoxes.length > 0" shadow="never" style="margin-bottom: 20px">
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

    <!-- 解析结果 -->
    <el-card v-if="results.length > 0" shadow="never">
      <template #header>
        <span>解析结果 (共 {{ results.length }} 题)</span>
      </template>
      <el-card v-for="(item, idx) in results" :key="idx" shadow="hover" style="margin-bottom: 16px">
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
    </el-card>
  </div>
</template>

<script setup>
import { ref, nextTick } from 'vue'
import { aiApi } from '../api'
import { ElMessage } from 'element-plus'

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

const inputText = ref('')
const searching = ref(false)
const results = ref([])
const imagePreview = ref('')
const imageBase64 = ref('')
const errorBoxes = ref([])
const markedImageRef = ref(null)
const canvasRef = ref(null)

const handleImageChange = (file) => {
  const reader = new FileReader()
  reader.onload = (e) => {
    imagePreview.value = e.target.result
    imageBase64.value = e.target.result
  }
  reader.readAsDataURL(file.raw)
}

const removeImage = () => {
  imagePreview.value = ''
  imageBase64.value = ''
  errorBoxes.value = []
}

const parseAiResult = (raw) => {
  if (typeof raw === 'string') {
    let s = raw.trim()
    if (s.startsWith('```')) s = s.replace(/```json?/g, '').replace(/```/g, '').trim()
    const i = s.indexOf('['), j = s.lastIndexOf(']')
    if (i >= 0 && j > i) s = s.substring(i, j + 1)
    return JSON.parse(s)
  }
  return Array.isArray(raw) ? raw : []
}

// Match AI error results to OCR regions by text overlap
const matchErrorsToRegions = (parsedResults, ocrRegions) => {
  if (!ocrRegions || ocrRegions.length === 0) return []

  const boxes = []
  // Build combined text with cumulative index for each region
  const regionTexts = ocrRegions.map(r => (r.word || '').replace(/\s+/g, ''))

  for (const item of parsedResults) {
    if (!item.hasError || !item.originalText) continue
    // Clean the original text for matching
    const origClean = item.originalText.replace(/\s+/g, '')
    // Try to find OCR regions whose text appears in the originalText
    for (const region of ocrRegions) {
      const w = (region.word || '').replace(/\s+/g, '')
      if (w.length < 2) continue
      if (origClean.includes(w) || w.includes(origClean.substring(0, Math.min(10, origClean.length)))) {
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

const handleSearch = async () => {
  if (!inputText.value.trim() && !imageBase64.value) {
    return ElMessage.warning('请输入题目文字或上传图片')
  }
  searching.value = true
  results.value = []
  errorBoxes.value = []
  try {
    const params = new URLSearchParams()
    if (inputText.value.trim()) params.append('text', inputText.value)
    if (imageBase64.value) {
      const raw = imageBase64.value.includes(',') ? imageBase64.value.split(',')[1] : imageBase64.value
      params.append('imageBase64', raw)
    }
    const res = await aiApi.search(params)
    const data = res.data
    results.value = parseAiResult(data.results)

    // Match error questions to OCR regions
    const ocrRegions = data.ocrRegions || []
    errorBoxes.value = matchErrorsToRegions(results.value, ocrRegions)

    if (results.value.length === 0) {
      ElMessage.warning('AI未识别到任何题目，请检查输入内容')
    } else {
      const errCount = results.value.filter(r => r.hasError).length
      ElMessage.success(`识别到 ${results.value.length} 题，${errCount > 0 ? errCount + ' 题有错误' : '全部正确'}`)
      if (errorBoxes.value.length > 0) {
        await nextTick()
        drawCanvas()
      }
    }
  } catch (e) {
    const msg = e.response?.data?.message || e.message || '解析失败，请重试'
    ElMessage.error(msg)
  } finally {
    searching.value = false
  }
}
</script>

<style scoped>
.image-uploader :deep(.el-upload-dragger) {
  padding: 20px;
  width: 100%;
}
.image-mark-container {
  position: relative;
  display: inline-block;
  max-width: 100%;
}
.marked-image {
  max-width: 100%;
  display: block;
}
.overlay-canvas {
  position: absolute;
  top: 0;
  left: 0;
  pointer-events: none;
}
.error-label {
  position: absolute;
  background: #f56c6c;
  color: #fff;
  font-size: 12px;
  padding: 1px 6px;
  border-radius: 3px;
  white-space: nowrap;
  z-index: 10;
}
</style>
