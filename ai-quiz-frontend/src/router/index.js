import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('../components/Layout.vue'),
    meta: { requiresAuth: true },
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('../views/Dashboard.vue') },
      { path: 'questions', name: 'Questions', component: () => import('../views/Questions.vue'), meta: { requireAdmin: true } },
      { path: 'questions-browse', name: 'QuestionBrowse', component: () => import('../views/QuestionBrowse.vue') },
      { path: 'ai-generate', name: 'AiGenerate', component: () => import('../views/AiGenerate.vue') },
      { path: 'ai-search', name: 'AiSearch', component: () => import('../views/AiSearch.vue') },
      { path: 'ai-grade', name: 'AiGrade', component: () => import('../views/AiGrade.vue') },
      { path: 'exams', name: 'Exams', component: () => import('../views/Exams.vue') },
      { path: 'records', name: 'Records', component: () => import('../views/Records.vue') },
      { path: 'admin/users', name: 'Users', component: () => import('../views/Users.vue'), meta: { requireAdmin: true } },
      // Teacher routes
      { path: 'teacher/classes', name: 'ClassManagement', component: () => import('../views/teacher/ClassManagement.vue') },
      { path: 'teacher/classes/:id/students', name: 'ClassStudents', component: () => import('../views/teacher/ClassStudents.vue') },
      { path: 'teacher/homework', name: 'HomeworkList', component: () => import('../views/teacher/HomeworkList.vue') },
      { path: 'teacher/homework/assign', name: 'HomeworkAssign', component: () => import('../views/teacher/HomeworkAssign.vue') },
      { path: 'teacher/homework/:id/review', name: 'HomeworkReview', component: () => import('../views/teacher/HomeworkReview.vue') },
      { path: 'teacher/homework/:id/wrong-stats', name: 'HomeworkWrongStats', component: () => import('../views/teacher/HomeworkWrongStats.vue') },
      { path: 'teacher/exam-wrong-stats', name: 'ExamWrongStats', component: () => import('../views/teacher/ExamWrongStats.vue') },
      { path: 'teacher/student-profile/:id', name: 'StudentProfileView', component: () => import('../views/teacher/StudentProfileView.vue') },
      // Student routes
      { path: 'student/classes', name: 'MyClasses', component: () => import('../views/student/MyClasses.vue') },
      { path: 'student/join-class', name: 'JoinClass', component: () => import('../views/student/JoinClass.vue') },
      { path: 'student/my-profile', name: 'MyProfile', component: () => import('../views/student/MyProfile.vue') },
      { path: 'student/self-improvement', name: 'SelfImprovement', component: () => import('../views/student/SelfImprovement.vue') }
    ]
  },
  {
    path: '/exam/:id',
    name: 'ExamTaking',
    component: () => import('../views/ExamTaking.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/result/:recordId',
    name: 'ExamResult',
    component: () => import('../views/ExamResult.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/homework/:id',
    name: 'HomeworkTaking',
    component: () => import('../views/student/HomeworkTaking.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/homework-result/:recordId',
    name: 'HomeworkResult',
    component: () => import('../views/student/HomeworkResult.vue'),
    meta: { requiresAuth: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const role = localStorage.getItem('userRole') || ''

  if (to.meta.requiresAuth !== false && !token) {
    return next('/login')
  }
  // Admin-only pages
  if (to.meta.requireAdmin && role !== 'ADMIN') {
    return next('/dashboard')
  }
  next()
})

export default router
