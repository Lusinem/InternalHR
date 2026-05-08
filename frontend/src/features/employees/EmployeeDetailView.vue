<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { api } from '../../app/api'
import type { EmployeeOption, EmployeeResponse } from '../../app/types'
import { useAuthStore } from '../auth/store'
import PageHeader from '../../shared/components/PageHeader.vue'
import StateBlock from '../../shared/components/StateBlock.vue'

const route = useRoute()
const auth = useAuthStore()
const loading = ref(true)
const error = ref('')
const employee = ref<EmployeeResponse | null>(null)
const reports = ref<EmployeeOption[]>([])

onMounted(load)

async function load() {
  loading.value = true
  error.value = ''
  try {
    const id = Number(route.params.id)
    employee.value = await api<EmployeeResponse>(`/api/employees/${id}`)
    try {
      reports.value = await api<EmployeeOption[]>(`/api/teams/direct-reports?managerId=${id}`)
    } catch {
      reports.value = []
    }
  } catch (err) {
    error.value = err instanceof Error ? err.message : 'Employee could not be loaded'
  } finally {
    loading.value = false
  }
}

function formatDate(value?: string | null) {
  if (!value) return 'Not set'
  return new Intl.DateTimeFormat(undefined, { month: 'short', day: 'numeric', year: 'numeric' }).format(new Date(value))
}
</script>

<template>
  <PageHeader :title="employee?.fullName || 'Employee'" eyebrow="Profile">
    <template #actions>
      <RouterLink class="btn-secondary" to="/employees">
        <i class="pi pi-arrow-left" aria-hidden="true" />
        <span>Back</span>
      </RouterLink>
      <RouterLink v-if="auth.canManageEmployees && employee" class="btn-primary" :to="`/employees/${employee.id}/edit`">
        <i class="pi pi-pencil" aria-hidden="true" />
        <span>Edit</span>
      </RouterLink>
    </template>
  </PageHeader>

  <StateBlock :loading="loading" :error="error">
    <div v-if="employee" class="grid gap-6 xl:grid-cols-[1fr_360px]">
      <section class="space-y-6">
        <div class="card p-5">
          <div class="mb-4 flex flex-wrap items-center gap-3">
            <span class="badge bg-brand-50 text-brand-700">{{ employee.status.replace('_', ' ') }}</span>
            <span v-if="employee.missingProfileData" class="badge bg-amber-50 text-amber-700">Missing data</span>
          </div>
          <div class="grid gap-4 md:grid-cols-2">
            <div>
              <p class="label">Employee ID</p>
              <p class="mt-1 font-semibold text-ink-900">{{ employee.employeeId }}</p>
            </div>
            <div>
              <p class="label">Job title</p>
              <p class="mt-1 font-semibold text-ink-900">{{ employee.jobTitle }}</p>
            </div>
            <div>
              <p class="label">Department</p>
              <p class="mt-1 text-ink-700">{{ employee.departmentName || 'Unassigned' }}</p>
            </div>
            <div>
              <p class="label">Team</p>
              <p class="mt-1 text-ink-700">{{ employee.teamName || 'Unassigned' }}</p>
            </div>
            <div>
              <p class="label">Manager</p>
              <p class="mt-1 text-ink-700">{{ employee.managerName || 'None' }}</p>
            </div>
            <div>
              <p class="label">Working hours</p>
              <p class="mt-1 text-ink-700">{{ employee.weeklyWorkingHours }} hours per week</p>
            </div>
          </div>
        </div>

        <div class="card p-5">
          <h2 class="mb-4 font-bold text-ink-900">Personal and Contact Data</h2>
          <div class="grid gap-4 md:grid-cols-2">
            <div>
              <p class="label">Work email</p>
              <p class="mt-1 text-ink-700">{{ employee.workEmail }}</p>
            </div>
            <div>
              <p class="label">Personal email</p>
              <p class="mt-1 text-ink-700">{{ employee.personalEmail || 'Not set' }}</p>
            </div>
            <div>
              <p class="label">Phone</p>
              <p class="mt-1 text-ink-700">{{ employee.phone || 'Not set' }}</p>
            </div>
            <div>
              <p class="label">Nationality</p>
              <p class="mt-1 text-ink-700">{{ employee.nationality || 'Not set' }}</p>
            </div>
            <div class="md:col-span-2">
              <p class="label">Address</p>
              <p class="mt-1 text-ink-700">{{ employee.address || 'Not set' }}</p>
            </div>
          </div>
        </div>
      </section>

      <aside class="space-y-6">
        <div class="card p-5">
          <h2 class="mb-4 font-bold text-ink-900">Employment Dates</h2>
          <div class="space-y-4">
            <div>
              <p class="label">Start date</p>
              <p class="mt-1 text-ink-700">{{ formatDate(employee.startDate) }}</p>
            </div>
            <div>
              <p class="label">End date</p>
              <p class="mt-1 text-ink-700">{{ formatDate(employee.endDate) }}</p>
            </div>
            <div>
              <p class="label">Birth date</p>
              <p class="mt-1 text-ink-700">{{ formatDate(employee.birthDate) }}</p>
            </div>
          </div>
        </div>

        <div class="card p-5">
          <h2 class="mb-4 font-bold text-ink-900">Direct Reports</h2>
          <StateBlock :empty="reports.length === 0" empty-title="No direct reports" empty-message="Assigned reports appear here.">
            <div class="space-y-3">
              <RouterLink v-for="report in reports" :key="report.id" :to="`/employees/${report.id}`" class="block rounded-md border border-slate-100 p-3 hover:bg-slate-50">
                <p class="text-sm font-semibold text-ink-900">{{ report.fullName }}</p>
                <p class="text-xs text-slate-500">{{ report.employeeId }} · {{ report.jobTitle }}</p>
              </RouterLink>
            </div>
          </StateBlock>
        </div>
      </aside>
    </div>
  </StateBlock>
</template>
