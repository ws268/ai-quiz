<template>
  <div>
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>班级管理</span>
          <el-button type="primary" @click="showCreate = true">创建班级</el-button>
        </div>
      </template>
      <el-table :data="classes" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="className" label="班级名称" />
        <el-table-column prop="inviteCode" label="邀请码">
          <template #default="{ row }">
            <el-tag @click="copyCode(row.inviteCode)" style="cursor: pointer" type="success">
              {{ row.inviteCode }} <el-icon><CopyDocument /></el-icon>
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="studentCount" label="学生人数" width="100" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="250">
          <template #default="{ row }">
            <el-button size="small" @click="$router.push(`/teacher/classes/${row.id}/students`)">学生列表</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="showCreate" title="创建班级" width="400px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="班级名称">
          <el-input v-model="form.className" placeholder="请输入班级名称" />
        </el-form-item>
        <el-form-item label="班级描述">
          <el-input v-model="form.description" type="textarea" placeholder="可选" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreate = false">取消</el-button>
        <el-button type="primary" @click="handleCreate" :loading="creating">创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { classApi } from '../../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const creating = ref(false)
const showCreate = ref(false)
const classes = ref([])
const form = ref({ className: '', description: '' })

onMounted(() => { loadClasses() })

const loadClasses = async () => {
  loading.value = true
  try { const res = await classApi.getTeacherClasses(); classes.value = res.data } catch (e) {} finally { loading.value = false }
}

const handleCreate = async () => {
  if (!form.value.className) return ElMessage.warning('请输入班级名称')
  creating.value = true
  try {
    await classApi.create(form.value)
    ElMessage.success('班级创建成功')
    showCreate.value = false
    form.value = { className: '', description: '' }
    loadClasses()
  } catch (e) {} finally { creating.value = false }
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm(`确定要删除班级"${row.className}"吗？`, '提示', { type: 'warning' })
  await classApi.delete(row.id)
  ElMessage.success('删除成功')
  loadClasses()
}

const copyCode = (code) => {
  navigator.clipboard.writeText(code).then(() => ElMessage.success('邀请码已复制'))
}
</script>
