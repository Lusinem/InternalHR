import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../features/auth/store'
import type { Role } from './types'

declare module 'vue-router' {
  interface RouteMeta {
    requiresAuth?: boolean
    roles?: Role[]
  }
}

export const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', name: 'login', component: () => import('../features/auth/LoginView.vue') },
    { path: '/', redirect: '/dashboard' },
    { path: '/dashboard', name: 'dashboard', component: () => import('../features/dashboard/DashboardView.vue'), meta: { requiresAuth: true } },
    { path: '/employees', name: 'employees', component: () => import('../features/employees/EmployeeListView.vue'), meta: { requiresAuth: true } },
    { path: '/employees/new', name: 'employee-create', component: () => import('../features/employees/EmployeeFormView.vue'), meta: { requiresAuth: true, roles: ['HR_ADMIN', 'SYSTEM_ADMIN'] } },
    { path: '/employees/:id', name: 'employee-detail', component: () => import('../features/employees/EmployeeDetailView.vue'), meta: { requiresAuth: true } },
    { path: '/employees/:id/edit', name: 'employee-edit', component: () => import('../features/employees/EmployeeFormView.vue'), meta: { requiresAuth: true, roles: ['HR_ADMIN', 'SYSTEM_ADMIN'] } },
    { path: '/organization', name: 'organization', component: () => import('../features/organization/TeamsView.vue'), meta: { requiresAuth: true } },
    { path: '/absences', name: 'absences', component: () => import('../features/absences/AbsencesView.vue'), meta: { requiresAuth: true } },
    { path: '/time', name: 'time', component: () => import('../features/time-tracking/TimeTrackingView.vue'), meta: { requiresAuth: true } },
    { path: '/documents', name: 'documents', component: () => import('../features/documents/DocumentsView.vue'), meta: { requiresAuth: true } },
    { path: '/audit', name: 'audit', component: () => import('../features/audit/AuditLogView.vue'), meta: { requiresAuth: true, roles: ['HR_ADMIN', 'SYSTEM_ADMIN'] } },
    { path: '/:pathMatch(.*)*', redirect: '/dashboard' }
  ]
})

router.beforeEach(async (to) => {
  const auth = useAuthStore()
  if (to.meta.requiresAuth && !auth.token) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }
  if (to.meta.requiresAuth && auth.token && !auth.user) {
    try {
      await auth.loadMe()
    } catch {
      auth.logout()
      return { name: 'login', query: { redirect: to.fullPath } }
    }
  }
  if (to.name === 'login' && auth.isAuthenticated) {
    return { name: 'dashboard' }
  }
  if (to.meta.roles && !auth.hasRole(to.meta.roles)) {
    return { name: 'dashboard' }
  }
  return true
})
