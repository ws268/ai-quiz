<template>
  <div>
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>班级学生列表</span>
          <el-button @click="$router.push('/teacher/classes')">返回班级管理</el-button>
        </div>
      </template>
      <el-table :data="students" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="nickname" label="昵称" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" @click="$router.push(`/teacher/student-profile/${row.id}`)">查看画像</el-button>
            <el-button size="small" type="danger" @click="handleRemove(row)">移除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { classApi } from '../../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const classId = route.params.id
const loading = ref(false)
const students = ref([])

onMounted(() => { loadStudents() })

const loadStudents = async () => {
  loading.value = true
  try { const res = await classApi.getStudents(classId); students.value = res.data } catch (e) {} finally { loading.value = false }
}

const handleRemove = async (row) => {
  await ElMessageBox.confirm(`确定移除学生"${row.nickname}"吗？`, '提示', { type: 'warning' })
  await classApi.removeStudent(classId, row.id)
  ElMessage.success('移除成功')
  loadStudents()
}
</script>
