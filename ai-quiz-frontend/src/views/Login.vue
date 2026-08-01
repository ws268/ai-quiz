<template>
  <div class="login-container">
    <el-card class="login-card" shadow="always">
      <h2 style="text-align: center; margin-bottom: 10px; color: #303133">AI智能答题系统</h2>
      <div class="role-tabs">
        <div
          v-for="r in roles"
          :key="r.value"
          :class="['role-card', { active: selectedRole === r.value }]"
          @click="selectedRole = r.value"
        >
          <el-icon :size="28"><component :is="r.icon" /></el-icon>
          <span>{{ r.label }}</span>
        </div>
      </div>
      <el-form :model="form" @keyup.enter="handleLogin">
        <el-form-item>
          <el-input v-model="form.username" placeholder="用户名" prefix-icon="User" size="large" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" placeholder="密码" type="password" show-password prefix-icon="Lock" size="large" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleLogin" :loading="loading" size="large" style="width: 100%">
            {{ selectedRole === 'ADMIN' ? '管理员登录' : selectedRole === 'TEACHER' ? '教师登录' : '学生登录' }}
          </el-button>
        </el-form-item>
        <div style="text-align: center">
          还没有账号？<router-link to="/register" style="color: #409eff">去注册</router-link>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const selectedRole = ref('STUDENT')
const form = ref({ username: '', password: '' })

const roles = [
  { value: 'ADMIN', label: '管理员', icon: 'Avatar' },
  { value: 'TEACHER', label: '教师', icon: 'UserFilled' },
  { value: 'STUDENT', label: '学生', icon: 'User' }
]

const handleLogin = async () => {
  if (!form.value.username || !form.value.password) {
    return ElMessage.warning('请填写用户名和密码')
  }
  loading.value = true
  try {
    const data = await userStore.login(form.value.username, form.value.password)
    localStorage.setItem('userRole', data.role)
    if (data.role === 'ADMIN') {
      ElMessage.success('管理员登录成功')
    } else if (data.role === 'TEACHER') {
      ElMessage.success('教师登录成功')
    } else {
      ElMessage.success('登录成功')
    }
    router.push('/dashboard')
  } catch (e) {
    // error handled by interceptor
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}
.login-card {
  width: 440px;
  padding: 20px;
}
.role-tabs {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
  justify-content: center;
}
.role-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  padding: 12px 18px;
  border-radius: 8px;
  cursor: pointer;
  border: 2px solid #e4e7ed;
  transition: all 0.3s;
  color: #909399;
  font-size: 13px;
}
.role-card:hover {
  border-color: #409eff;
  color: #409eff;
}
.role-card.active {
  border-color: #409eff;
  background: #ecf5ff;
  color: #409eff;
}
</style>
