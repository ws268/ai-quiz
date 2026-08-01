<template>
  <div>
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>作业管理</span>
          <div>
            <el-select v-model="selectedClass" placeholder="选择班级" @change="loadHomeworks" style="width: 200px; margin-right: 10px">
              <el-option v-for="c in classes" :key="c.id" :label="c.className" :value="c.id" />
            </el-select>
            <el-button type="primary" :disabled="!selectedClass" @click="goAssign">布置作业</el-button>
          </div>
        </div>
      </template>
      <el-table :data="homeworks" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="作业标题" />
        <el-table-column prop="subject" label="科目" width="120" />
        <el-table-column prop="questionCount" label="题目数" width="80" />
        <el-table-column prop="submitCount" label="提交数" width="80" />
        <el-table-column label="截止时间" width="180">
          <template #default="{ row }">{{ row.deadline }}</template>
        </el-table-column>
        <el-table-column label="操作" width="280">
          <template #default="{ row }">
            <el-button size="small" @click="$router.push(`/teacher/homework/${row.id}/review`)">查看提交</el-button>
            <el-button size="small" type="warning" @click="$router.push(`/teacher/homework/${row.id}/wrong-stats`)">错题统计</el-button>
            <el-button size="small" type="primary" @click="goEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { classApi, homeworkApi } from '../../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const loading = ref(false)
const classes = ref([])
const selectedClass = ref(null)
const homeworks = ref([])

onMounted(async () => {
  try { const res = await classApi.getTeacherClasses(); classes.value = res.data } catch (e) {}
})

const loadHomeworks = async () => {
  if (!selectedClass.value) return
  loading.value = true
  try { const res = await homeworkApi.getList({ classId: selectedClass.value }); homeworks.value = res.data.records } catch (e) {} finally { loading.value = false }
}

const goAssign = () => {
  router.push({ path: '/teacher/homework/assign', query: { classId: selectedClass.value } })
}

const goEdit = (row) => {
  router.push({ path: '/teacher/homework/assign', query: { id: row.id, classId: row.classId } })
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm('确定删除该作业吗？', '提示', { type: 'warning' })
  await homeworkApi.delete(row.id)
  ElMessage.success('删除成功')
  loadHomeworks()
}
</script>
