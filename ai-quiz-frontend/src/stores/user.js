import { defineStore } from 'pinia'
import request from '../utils/request'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: null
  }),
  getters: {
    isLoggedIn: (state) => !!state.token,
    isAdmin: (state) => {
      const role = state.userInfo?.role || localStorage.getItem('userRole')
      return role === 'ADMIN'
    },
    isTeacher: (state) => {
      const role = state.userInfo?.role || localStorage.getItem('userRole')
      return role === 'TEACHER'
    },
    isStudent: (state) => {
      const role = state.userInfo?.role || localStorage.getItem('userRole')
      return role === 'STUDENT' || role === 'USER'
    }
  },
  actions: {
    async login(username, password) {
      const res = await request.post('/api/auth/login', { username, password })
      this.token = res.data.token
      this.userInfo = res.data
      localStorage.setItem('token', res.data.token)
      localStorage.setItem('userRole', res.data.role)
      return res.data
    },
    async register(username, password, nickname, role) {
      const res = await request.post('/api/auth/register', { username, password, nickname, role })
      this.token = res.data.token
      this.userInfo = res.data
      localStorage.setItem('token', res.data.token)
      localStorage.setItem('userRole', res.data.role)
      return res.data
    },
    async fetchUserInfo() {
      try {
        const res = await request.get('/api/user/info')
        this.userInfo = res.data
        localStorage.setItem('userRole', res.data.role)
        return res.data
      } catch (e) {
        // If API fails, try to restore from localStorage
        const cachedRole = localStorage.getItem('userRole')
        if (cachedRole && !this.userInfo) {
          this.userInfo = { role: cachedRole }
        }
        throw e
      }
    },
    logout() {
      this.token = ''
      this.userInfo = null
      localStorage.removeItem('token')
      localStorage.removeItem('userRole')
    }
  }
})
