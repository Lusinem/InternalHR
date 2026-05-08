<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useConfirm } from 'primevue/useconfirm'
import { useToast } from 'primevue/usetoast'
import { api, asQuery } from '../../app/api'
import type { DepartmentResponse, EmployeeResponse, EmployeeStatus } from '../../app/types'
import { useAuthStore } from '../auth/store'
import PageHeader from '../../shared/components/PageHeader.vue'
import StateBlock from '../../shared/components/StateBlock.vue'

const auth = useAuthStore()
const confirm = useConfirm()
const toast = useToast()
const loading = ref(true)
const error = ref('')
const employees = ref<EmployeeResponse[]>([])
const departments = ref<DepartmentResponse[]>([])
const filters = reactive<{ query: string; departmentId: string; status: '' | EmployeeStatus }>({
  query: '',
  departmentId: '',
  status: 'ACTIVE'
})

onMounted(load)

async function load() {
  loading.value = true
  error.value = ''
  try {
    const [employeeData, departmentData] = await Promise.all([
      api<EmployeeResponse[]>(`/api/employees${asQuery(filters)}`),
      api<DepartmentResponse[]>('/api/departments')
    ])
    employees.value = employeeData
    departments.value = departmentData
  } catch (err) {
    error.value = err instanceof Error ? err.message : 'Employees could not be loaded'
  } finally {
    loading.value = false
  }
}

function confirmDeactivate(employee: EmployeeResponse) {
  confirm.require({
    message: `Deactivate ${employee.fullName}?`,
    header: 'Confirm deactivation',
    icon: 'pi pi-exclamation-triangle',
    acceptClass: 'p-button-danger',
    accept: async () => {
      try {
        await api<EmployeeResponse>(`/api/employees/${employee.id}/deactivate`, { method: 'PATCH' })
        toast.add({ severity: 'success', summary: 'Employee deactivated', life: 2500 })
        await load()
      } catch (err) {
        toast.add({ severity: 'error', summary: err instanceof Error ? err.message : 'Unable to deactivate', life: 3500 })
      }
    }
  })
}

function statusClass(status: EmployeeStatus) {
  return {
    ACTIVE: 'bg-brand-50 text-brand-700',
    ON_LEAVE: 'bg-amber-50 text-amber-700',
    INACTIVE: 'bg-slate-100 text-slate-600'
  }[status]
}
</script>

<template>
  <PageHeader title="Employees" eyebrow="Master data">
    <template #actions>
      <RouterLink v-if="auth.canManageEmployees" class="btn-primary" to="/employees/new">
        <i class="pi pi-plus" aria-hidden="true" />
        <span>Create employee</span>
      </RouterLink>
    </template>
  </PageHeader>

  <section class="card mb-5 grid gap-3 p-4 md:grid-cols-[1fr_220px_180px_auto]">
    <input v-model="filters.query" class="input" placeholder="Search by name, ID, email or title" @keyup.enter="load" />
    <select v-model="filters.departmentId" class="input">
      <option value="">All departments</option>
      <option v-for="department in departments" :key="department.id" :value="department.id">{{ department.name }}</option>
    </select>
    <select v-model="filters.status" class="input">
      <option value="">All statuses</option>
      <option value="ACTIVE">Active</option>
      <option value="ON_LEAVE">On leave</option>
      <option value="INACTIVE">Inactive</option>
    </select>
    <button class="btn-secondary" type="button" @click="load">
      <i class="pi pi-search" aria-hidden="true" />
      <span>Search</span>
    </button>
  </section>

  <StateBlock :loading="loading" :error="error" :empty="employees.length === 0" empty-title="No employees found" empty-message="Adjust the search or create a new employee.">
    <div class="card overflow-hidden">
      <div class="hidden grid-cols-[1.2fr_1fr_1fr_140px_120px] border-b border-slate-100 bg-slate-50 px-4 py-3 text-xs font-bold uppercase tracking-normal text-slate-500 md:grid">
        <span>Employee</span>
        <span>Role</span>
        <span>Team</span>
        <span>Status</span>
        <span></span>
      </div>
      <div class="divide-y divide-slate-100">
        <div v-for="employee in employees" :key="employee.id" class="grid gap-3 px-4 py-4 md:grid-cols-[1.2fr_1fr_1fr_140px_120px] md:items-center">
          <RouterLink :to="`/employees/${employee.id}`" class="min-w-0">
            <p class="truncate font-semibold text-ink-900">{{ employee.fullName }}</p>
            <p class="truncate text-sm text-slate-500">{{ employee.employeeId }} · {{ employee.workEmail }}</p>
          </RouterLink>
          <div>
            <p class="text-sm font-medium text-ink-700">{{ employee.jobTitle }}</p>
            <p class="text-xs text-slate-500">{{ employee.employmentType.replace('_', ' ') }}</p>
          </div>
          <div class="text-sm text-slate-600">
            {{ employee.teamName || 'Unassigned' }}
            <p class="text-xs text-slate-500">{{ employee.departmentName || 'No department' }}</p>
          </div>
          <div>
            <span class="badge" :class="statusClass(employee.status)">{{ employee.status.replace('_', ' ') }}</span>
          </div>
          <div class="flex gap-2 md:justify-end">
            <RouterLink class="btn-secondary px-3" :to="`/employees/${employee.id}/edit`" v-if="auth.canManageEmployees">
              <i class="pi pi-pencil" aria-hidden="true" />
            </RouterLink>
            <button v-if="auth.canManageEmployees && employee.status !== 'INACTIVE'" class="btn-secondary px-3 text-rose-700" type="button" @click="confirmDeactivate(employee)">
              <i class="pi pi-ban" aria-hidden="true" />
            </button>
          </div>
        </div>
      </div>
    </div>
  </StateBlock>
</template>
