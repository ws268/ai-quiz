<template>
  <div class="login-container">
    <el-card class="login-card" shadow="always">
      <h2 style="text-align: center; margin-bottom: 10px; color: #303133">注册账号</h2>
      <div class="role-tabs">
        <div
          v-for="r in roles"
          :key="r.value"
          :class="['role-card', { active: form.role === r.value }]"
          @click="form.role = r.value"
        >
          <el-icon :size="24"><component :is="r.icon" /></el-icon>
          <span>{{ r.label }}</span>
        </div>
      </div>
      <el-form :model="form" @keyup.enter="handleRegister">
        <el-form-item>
          <el-input v-model="form.username" placeholder="用户名（3-20个字符）" prefix-icon="User" size="large" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.nickname" placeholder="昵称" prefix-icon="Avatar" size="large" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" placeholder="密码（6-20个字符）" type="password" show-password prefix-icon="Lock" size="large" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.confirmPassword" placeholder="确认密码" type="password" show-password prefix-icon="Lock" size="large" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleRegister" :loading="loading" size="large" style="width: 100%">注册</el-button>
        </el-form-item>
        <div style="text-align: center">
          已有账号？<router-link to="/login" style="color: #409eff">去登录</router-link>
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
const form = ref({ username: '', password: '', nickname: '', confirmPassword: '', role: 'STUDENT' })

const roles = [
  { value: 'TEACHER', label: '教师', icon: 'UserFilled' },
  { value: 'STUDENT', label: '学生', icon: 'User' }
]

const handleRegister = async () => {
  if (!form.value.username || !form.value.password) {
    return ElMessage.warning('请填写完整信息')
  }
  if (form.value.password !== form.value.confirmPassword) {
    return ElMessage.warning('两次密码不一致')
  }
  loading.value = true
  try {
    const data = await userStore.register(form.value.username, form.value.password, form.value.nickname, form.value.role)
    localStorage.setItem('userRole', data.role)
    ElMessage.success('注册成功')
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
  padding: 12px 24px;
  border-radius: 8px;
  cursor: pointer;
  border: 2px solid #e4e7ed;
  transition: all 0.3s;
  color: #909399;
  font-size: 13px;
}
.role-card:hover {
  border-color: #67c23a;
  color: #67c23a;
}
.role-card.active {
  border-color: #67c23a;
  background: #f0f9eb;
  color: #67c23a;
}
</style>
