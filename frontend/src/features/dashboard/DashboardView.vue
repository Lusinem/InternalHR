<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { api } from '../../app/api'
import type { DashboardSummary, NotificationResponse } from '../../app/types'
import PageHeader from '../../shared/components/PageHeader.vue'
import StatCard from '../../shared/components/StatCard.vue'
import StateBlock from '../../shared/components/StateBlock.vue'

const loading = ref(true)
const error = ref('')
const summary = ref<DashboardSummary | null>(null)
const notifications = ref<NotificationResponse[]>([])

onMounted(load)

async function load() {
  loading.value = true
  error.value = ''
  try {
    const [dashboard, notes] = await Promise.all([
      api<DashboardSummary>('/api/dashboard'),
      api<NotificationResponse[]>('/api/dashboard/notifications')
    ])
    summary.value = dashboard
    notifications.value = notes
  } catch (err) {
    error.value = err instanceof Error ? err.message : 'Dashboard could not be loaded'
  } finally {
    loading.value = false
  }
}

function formatDate(value?: string | null) {
  if (!value) return 'No date'
  return new Intl.DateTimeFormat(undefined, { month: 'short', day: 'numeric', year: 'numeric' }).format(new Date(value))
}
</script>

<template>
  <PageHeader title="Dashboard" eyebrow="Today" />

  <StateBlock :loading="loading" :error="error">
    <div v-if="summary" class="space-y-6">
      <section class="grid gap-4 md:grid-cols-2 xl:grid-cols-4">
        <StatCard label="Headcount" :value="summary.headcount" icon="pi pi-users" />
        <StatCard label="Active employees" :value="summary.activeEmployees" icon="pi pi-user-plus" tone="blue" />
        <StatCard label="Pending approvals" :value="summary.pendingApprovals" icon="pi pi-inbox" tone="amber" />
        <StatCard label="Expiring documents" :value="summary.expiringDocuments" icon="pi pi-file-excel" tone="rose" />
      </section>

      <section class="grid gap-6 xl:grid-cols-[1.1fr_0.9fr]">
        <div class="card p-5">
          <div class="mb-4 flex items-center justify-between gap-3">
            <h2 class="font-bold text-ink-900">Employees by Department</h2>
            <span class="badge bg-slate-100 text-slate-600">{{ summary.activeEmployees }} active</span>
          </div>
          <StateBlock
            :empty="summary.employeesByDepartment.length === 0"
            empty-title="No active departments"
            empty-message="Department headcount appears once employees are assigned."
          >
            <div class="space-y-4">
              <div v-for="item in summary.employeesByDepartment" :key="item.department">
                <div class="mb-1 flex items-center justify-between text-sm">
                  <span class="font-medium text-ink-700">{{ item.department }}</span>
                  <span class="text-slate-500">{{ item.count }}</span>
                </div>
                <div class="h-2 rounded-full bg-slate-100">
                  <div class="h-2 rounded-full bg-brand-600" :style="{ width: `${Math.max(8, (item.count / Math.max(1, summary.activeEmployees)) * 100)}%` }" />
                </div>
              </div>
            </div>
          </StateBlock>
        </div>

        <div class="card p-5">
          <h2 class="mb-4 font-bold text-ink-900">Notifications</h2>
          <StateBlock :empty="notifications.length === 0" empty-title="No notifications" empty-message="Stored alerts will appear here.">
            <div class="divide-y divide-slate-100">
              <RouterLink
                v-for="note in notifications"
                :key="note.id"
                :to="note.link || '/dashboard'"
                class="block py-3 hover:bg-slate-50"
              >
                <p class="text-sm font-semibold text-ink-900">{{ note.title }}</p>
                <p class="mt-1 text-sm text-slate-500">{{ note.message }}</p>
              </RouterLink>
            </div>
          </StateBlock>
        </div>
      </section>

      <section class="grid gap-6 xl:grid-cols-3">
        <div class="card p-5">
          <h2 class="mb-4 font-bold text-ink-900">Upcoming Contract End Dates</h2>
          <StateBlock :empty="summary.upcomingContractEndings.length === 0" empty-title="No upcoming endings" empty-message="Fixed-term contracts within 90 days appear here.">
            <div class="space-y-3">
              <div v-for="item in summary.upcomingContractEndings" :key="item.employeeId" class="rounded-md border border-slate-100 p-3">
                <p class="text-sm font-semibold text-ink-900">{{ item.employeeName }}</p>
                <p class="mt-1 text-xs text-slate-500">{{ item.departmentName || 'Unassigned' }} · {{ formatDate(item.endDate) }}</p>
              </div>
            </div>
          </StateBlock>
        </div>

        <div class="card p-5">
          <h2 class="mb-4 font-bold text-ink-900">Document Watch</h2>
          <StateBlock :empty="summary.expiringDocumentItems.length === 0" empty-title="No document alerts" empty-message="Expired and soon-expiring documents appear here.">
            <div class="space-y-3">
              <div v-for="document in summary.expiringDocumentItems" :key="document.id" class="rounded-md border border-slate-100 p-3">
                <p class="text-sm font-semibold text-ink-900">{{ document.title }}</p>
                <p class="mt-1 text-xs text-slate-500">{{ document.employeeName }} · {{ formatDate(document.expiryDate) }}</p>
              </div>
            </div>
          </StateBlock>
        </div>

        <div class="card p-5">
          <h2 class="mb-4 font-bold text-ink-900">Missing Employee Data</h2>
          <StateBlock :empty="summary.missingEmployeeDataItems.length === 0" empty-title="Profiles complete" empty-message="Missing profile fields appear here.">
            <div class="space-y-3">
              <RouterLink
                v-for="employee in summary.missingEmployeeDataItems"
                :key="employee.id"
                :to="`/employees/${employee.id}`"
                class="block rounded-md border border-slate-100 p-3 hover:border-brand-200 hover:bg-brand-50/40"
              >
                <p class="text-sm font-semibold text-ink-900">{{ employee.fullName }}</p>
                <p class="mt-1 text-xs text-slate-500">{{ employee.employeeId }} · {{ employee.jobTitle }}</p>
              </RouterLink>
            </div>
          </StateBlock>
        </div>
      </section>
    </div>
  </StateBlock>
</template>
