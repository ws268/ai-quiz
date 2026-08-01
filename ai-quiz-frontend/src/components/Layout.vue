<template>
  <el-container style="height: 100vh">
    <el-aside :width="isCollapse ? '64px' : '220px'" style="background: #304156; transition: width 0.3s">
      <div style="height: 60px; display: flex; align-items: center; justify-content: center; color: #fff; font-size: 16px; font-weight: bold; white-space: nowrap; overflow: hidden">
        <span v-show="!isCollapse">AI智能答题系统</span>
      </div>
      <el-menu
        :default-active="route.path"
        :collapse="isCollapse"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409eff"
        :collapse-transition="false"
        @select="handleMenuSelect"
      >
        <el-menu-item index="/dashboard">
          <el-icon><DataBoard /></el-icon>
          <template #title>首页</template>
        </el-menu-item>

        <!-- Admin menu -->
        <template v-if="userStore.isAdmin">
          <el-menu-item index="/ai-generate">
            <el-icon><MagicStick /></el-icon>
            <template #title>AI出题</template>
          </el-menu-item>
          <el-menu-item index="/questions">
            <el-icon><Document /></el-icon>
            <template #title>题库管理</template>
          </el-menu-item>
          <el-menu-item index="/admin/users">
            <el-icon><User /></el-icon>
            <template #title>用户管理</template>
          </el-menu-item>
        </template>

        <!-- Teacher menu -->
        <template v-if="userStore.isTeacher">
          <el-menu-item index="/ai-generate">
            <el-icon><MagicStick /></el-icon>
            <template #title>AI出题</template>
          </el-menu-item>
          <el-menu-item index="/ai-search">
            <el-icon><Search /></el-icon>
            <template #title>AI搜题</template>
          </el-menu-item>
          <el-menu-item index="/ai-grade">
            <el-icon><Edit /></el-icon>
            <template #title>AI评分</template>
          </el-menu-item>
          <el-menu-item index="/questions-browse">
            <el-icon><Document /></el-icon>
            <template #title>题库浏览</template>
          </el-menu-item>
          <el-menu-item index="/exams">
            <el-icon><Notebook /></el-icon>
            <template #title>试卷管理</template>
          </el-menu-item>
          <el-menu-item index="/teacher/classes">
            <el-icon><School /></el-icon>
            <template #title>班级管理</template>
          </el-menu-item>
          <el-menu-item index="/teacher/homework">
            <el-icon><Tickets /></el-icon>
            <template #title>作业管理</template>
          </el-menu-item>
          <el-menu-item index="/teacher/exam-wrong-stats">
            <el-icon><PieChart /></el-icon>
            <template #title>考试统计</template>
          </el-menu-item>
        </template>

        <!-- Student menu -->
        <template v-if="userStore.isStudent">
          <el-menu-item index="/ai-search">
            <el-icon><Search /></el-icon>
            <template #title>AI搜题</template>
          </el-menu-item>
          <el-menu-item index="/exams">
            <el-icon><Notebook /></el-icon>
            <template #title>试卷管理</template>
          </el-menu-item>
          <el-menu-item index="/records">
            <el-icon><List /></el-icon>
            <template #title>答题记录</template>
          </el-menu-item>
          <el-menu-item index="/student/classes">
            <el-icon><School /></el-icon>
            <template #title>我的班级</template>
          </el-menu-item>
          <el-menu-item index="/student/join-class">
            <el-icon><Plus /></el-icon>
            <template #title>加入班级</template>
          </el-menu-item>
          <el-menu-item index="/student/my-profile">
            <el-icon><TrendCharts /></el-icon>
            <template #title>我的画像</template>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header style="display: flex; align-items: center; justify-content: space-between; border-bottom: 1px solid #eee; background: #fff">
        <el-icon style="cursor: pointer; font-size: 20px" @click="isCollapse = !isCollapse">
          <Fold v-if="!isCollapse" /><Expand v-else />
        </el-icon>
        <el-dropdown @command="handleCommand">
          <span style="display: flex; align-items: center; cursor: pointer">
            <el-avatar size="small" style="margin-right: 8px">{{ userStore.userInfo?.nickname?.charAt(0) || 'U' }}</el-avatar>
            <el-tag v-if="userStore.isAdmin" size="small" type="danger" style="margin-right: 4px">管理员</el-tag>
            <el-tag v-else-if="userStore.isTeacher" size="small" type="warning" style="margin-right: 4px">教师</el-tag>
            <el-tag v-else size="small" type="success" style="margin-right: 4px">学生</el-tag>
            {{ userStore.userInfo?.nickname || '用户' }}
            <el-icon class="el-icon--right"><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="password">修改密码</el-dropdown-item>
              <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-header>
      <el-main style="background: #f0f2f5; padding: 20px">
        <router-view />
      </el-main>
    </el-container>
  </el-container>

  <el-dialog v-model="passwordVisible" title="修改密码" width="400px">
    <el-form :model="passwordForm" label-width="80px">
      <el-form-item label="旧密码">
        <el-input v-model="passwordForm.oldPassword" type="password" show-password />
      </el-form-item>
      <el-form-item label="新密码">
        <el-input v-model="passwordForm.newPassword" type="password" show-password />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="passwordVisible = false">取消</el-button>
      <el-button type="primary" @click="changePassword">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { userApi } from '../api'
import { ElMessage } from 'element-plus'
import { DataBoard, MagicStick, Document, User, Search, Edit, Notebook, School, Tickets, PieChart, List, Plus, TrendCharts, Fold, Expand, ArrowDown } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const isCollapse = ref(false)
const passwordVisible = ref(false)
const passwordForm = ref({ oldPassword: '', newPassword: '' })

onMounted(() => {
  if (!userStore.userInfo) {
    userStore.fetchUserInfo()
  }
  if (!localStorage.getItem('userRole')) {
    localStorage.setItem('userRole', userStore.userInfo?.role || 'STUDENT')
  }
})

const handleMenuSelect = (index) => {
  if (index && index !== route.path) {
    router.push(index)
  }
}

const handleCommand = (cmd) => {
  if (cmd === 'logout') {
    userStore.logout()
    router.push('/login')
  } else if (cmd === 'password') {
    passwordForm.value = { oldPassword: '', newPassword: '' }
    passwordVisible.value = true
  }
}

const changePassword = async () => {
  if (!passwordForm.value.oldPassword || !passwordForm.value.newPassword) {
    return ElMessage.warning('请填写完整')
  }
  await userApi.changePassword(passwordForm.value)
  ElMessage.success('修改成功')
  passwordVisible.value = false
}
</script>
