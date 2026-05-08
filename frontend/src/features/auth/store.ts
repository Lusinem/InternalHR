import { defineStore } from 'pinia'
import { api } from '../../app/api'
import type { AuthResponse, Role, UserSummary } from '../../app/types'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem('hrm.token') as string | null,
    user: JSON.parse(localStorage.getItem('hrm.user') || 'null') as UserSummary | null,
    loading: false
  }),
  getters: {
    isAuthenticated: (state) => Boolean(state.token && state.user),
    hasRole: (state) => (roles: Role[]) => Boolean(state.user?.roles.some((role) => roles.includes(role))),
    canManageEmployees(): boolean {
      return this.hasRole(['HR_ADMIN', 'SYSTEM_ADMIN'])
    },
    canApproveAbsences(): boolean {
      return this.hasRole(['MANAGER', 'HR_ADMIN', 'SYSTEM_ADMIN'])
    }
  },
  actions: {
    async login(username: string, password: string) {
      this.loading = true
      try {
        const response = await api<AuthResponse>('/api/auth/login', {
          method: 'POST',
          body: JSON.stringify({ username, password })
        })
        this.setSession(response.token, response.user)
      } finally {
        this.loading = false
      }
    },
    async loadMe() {
      if (!this.token) return
      const user = await api<UserSummary>('/api/auth/me')
      this.setSession(this.token, user)
    },
    setSession(token: string, user: UserSummary) {
      this.token = token
      this.user = user
      localStorage.setItem('hrm.token', token)
      localStorage.setItem('hrm.user', JSON.stringify(user))
    },
    logout() {
      this.token = null
      this.user = null
      localStorage.removeItem('hrm.token')
      localStorage.removeItem('hrm.user')
    }
  }
})
