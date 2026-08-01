<template>
  <div>
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>我的班级</span>
          <el-button type="primary" @click="$router.push('/student/join-class')">
            <el-icon><Plus /></el-icon> 加入班级
          </el-button>
        </div>
      </template>
      <el-row :gutter="20">
        <el-col :span="8" v-for="c in classes" :key="c.id" style="margin-bottom: 20px">
          <el-card shadow="hover">
            <h3>{{ c.className }}</h3>
            <p style="color: #909399">{{ c.description || '暂无描述' }}</p>
            <div style="color: #909399; font-size: 13px">教师: {{ c.teacherName }}</div>
            <div style="color: #909399; font-size: 13px">学生数: {{ c.studentCount }}</div>
            <div style="margin-top: 12px; text-align: right">
              <el-popconfirm title="确定要退出该班级吗？" @confirm="handleLeave(c.id)">
                <template #reference>
                  <el-button type="danger" size="small" plain>退出班级</el-button>
                </template>
              </el-popconfirm>
            </div>
          </el-card>
        </el-col>
      </el-row>
      <el-empty v-if="!classes.length" description="尚未加入任何班级">
        <el-button type="primary" @click="$router.push('/student/join-class')">加入班级</el-button>
      </el-empty>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { classApi } from '../../api'

const classes = ref([])

const loadClasses = async () => {
  try { const res = await classApi.getMyClasses(); classes.value = res.data } catch (e) {}
}

const handleLeave = async (classId) => {
  try {
    await classApi.leaveClass(classId)
    ElMessage.success('已退出班级')
    await loadClasses()
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '退出失败')
  }
}

onMounted(() => {
  loadClasses()
})
</script>
