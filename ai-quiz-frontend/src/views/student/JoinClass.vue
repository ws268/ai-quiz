<template>
  <div>
    <el-card style="max-width: 500px; margin: 0 auto">
      <template #header><span>加入班级</span></template>
      <el-form :model="form" @keyup.enter="handleJoin">
        <el-form-item label="邀请码">
          <el-input v-model="form.inviteCode" placeholder="请输入教师提供的6位邀请码" size="large" style="text-transform: uppercase" maxlength="6" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleJoin" :loading="loading" size="large" style="width: 100%">加入班级</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { classApi } from '../../api'
import { ElMessage } from 'element-plus'

const router = useRouter()
const loading = ref(false)
const form = ref({ inviteCode: '' })

const handleJoin = async () => {
  if (!form.value.inviteCode.trim()) return ElMessage.warning('请输入邀请码')
  loading.value = true
  try {
    const res = await classApi.join(form.value)
    ElMessage.success(`成功加入班级: ${res.data.className}`)
    router.push('/student/classes')
  } catch (e) {} finally { loading.value = false }
}
</script>
