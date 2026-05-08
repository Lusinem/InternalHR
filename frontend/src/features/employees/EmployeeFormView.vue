<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ApiError, api } from '../../app/api'
import type { DepartmentResponse, EmployeeOption, EmployeeRequest, EmployeeResponse, TeamOverviewResponse } from '../../app/types'
import PageHeader from '../../shared/components/PageHeader.vue'
import StateBlock from '../../shared/components/StateBlock.vue'

const route = useRoute()
const router = useRouter()
const loading = ref(true)
const saving = ref(false)
const error = ref('')
const fieldErrors = ref<Record<string, string>>({})
const departments = ref<DepartmentResponse[]>([])
const teams = ref<TeamOverviewResponse[]>([])
const managers = ref<EmployeeOption[]>([])
const editingId = computed(() => route.params.id ? Number(route.params.id) : null)

const form = reactive<EmployeeRequest>({
  employeeId: '',
  firstName: '',
  lastName: '',
  workEmail: '',
  personalEmail: '',
  phone: '',
  address: '',
  birthDate: null,
  nationality: '',
  startDate: new Date().toISOString().slice(0, 10),
  endDate: null,
  departmentId: null,
  teamId: null,
  managerId: null,
  jobTitle: '',
  employmentType: 'FULL_TIME',
  weeklyWorkingHours: 40,
  officeLocation: '',
  status: 'ACTIVE'
})

const filteredTeams = computed(() => teams.value.filter((item) => !form.departmentId || item.team.departmentId === form.departmentId))

onMounted(load)

async function load() {
  loading.value = true
  error.value = ''
  try {
    const [departmentData, teamData, managerData] = await Promise.all([
      api<DepartmentResponse[]>('/api/departments'),
      api<TeamOverviewResponse[]>('/api/teams'),
      api<EmployeeOption[]>('/api/employees/options')
    ])
    departments.value = departmentData
    teams.value = teamData
    managers.value = managerData
    if (editingId.value) {
      const employee = await api<EmployeeResponse>(`/api/employees/${editingId.value}`)
      Object.assign(form, {
        employeeId: employee.employeeId,
        firstName: employee.firstName,
        lastName: employee.lastName,
        workEmail: employee.workEmail,
        personalEmail: employee.personalEmail ?? '',
        phone: employee.phone ?? '',
        address: employee.address ?? '',
        birthDate: employee.birthDate ?? null,
        nationality: employee.nationality ?? '',
        startDate: employee.startDate,
        endDate: employee.endDate ?? null,
        departmentId: employee.departmentId ?? null,
        teamId: employee.teamId ?? null,
        managerId: employee.managerId ?? null,
        jobTitle: employee.jobTitle,
        employmentType: employee.employmentType,
        weeklyWorkingHours: employee.weeklyWorkingHours,
        officeLocation: employee.officeLocation ?? '',
        status: employee.status
      })
    }
  } catch (err) {
    error.value = err instanceof Error ? err.message : 'Employee form could not be loaded'
  } finally {
    loading.value = false
  }
}

async function save() {
  saving.value = true
  error.value = ''
  fieldErrors.value = {}
  const payload = cleanPayload()
  try {
    const saved = editingId.value
      ? await api<EmployeeResponse>(`/api/employees/${editingId.value}`, { method: 'PUT', body: JSON.stringify(payload) })
      : await api<EmployeeResponse>('/api/employees', { method: 'POST', body: JSON.stringify(payload) })
    router.push(`/employees/${saved.id}`)
  } catch (err) {
    if (err instanceof ApiError) {
      error.value = err.message
      fieldErrors.value = err.fieldErrors
    } else {
      error.value = 'Employee could not be saved'
    }
  } finally {
    saving.value = false
  }
}

function cleanPayload(): EmployeeRequest {
  return {
    ...form,
    personalEmail: form.personalEmail || null,
    phone: form.phone || null,
    address: form.address || null,
    birthDate: form.birthDate || null,
    nationality: form.nationality || null,
    endDate: form.endDate || null,
    departmentId: form.departmentId || null,
    teamId: form.teamId || null,
    managerId: form.managerId || null,
    officeLocation: form.officeLocation || null
  }
}
</script>

<template>
  <PageHeader :title="editingId ? 'Edit Employee' : 'Create Employee'" eyebrow="Master data">
    <template #actions>
      <RouterLink class="btn-secondary" :to="editingId ? `/employees/${editingId}` : '/employees'">
        <i class="pi pi-arrow-left" aria-hidden="true" />
        <span>Back</span>
      </RouterLink>
    </template>
  </PageHeader>

  <StateBlock :loading="loading" :error="error && !Object.keys(fieldErrors).length ? error : ''">
    <form class="space-y-6" @submit.prevent="save">
      <div v-if="error && Object.keys(fieldErrors).length" class="rounded-md border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-700">
        {{ error }}
      </div>

      <section class="card p-5">
        <h2 class="mb-4 font-bold text-ink-900">Identity</h2>
        <div class="grid gap-4 md:grid-cols-2 xl:grid-cols-4">
          <label>
            <span class="label">Employee ID</span>
            <input v-model="form.employeeId" class="input mt-1" required />
            <p v-if="fieldErrors.employeeId" class="mt-1 text-xs text-rose-600">{{ fieldErrors.employeeId }}</p>
          </label>
          <label>
            <span class="label">First name</span>
            <input v-model="form.firstName" class="input mt-1" required />
          </label>
          <label>
            <span class="label">Last name</span>
            <input v-model="form.lastName" class="input mt-1" required />
          </label>
          <label>
            <span class="label">Status</span>
            <select v-model="form.status" class="input mt-1">
              <option value="ACTIVE">Active</option>
              <option value="ON_LEAVE">On leave</option>
              <option value="INACTIVE">Inactive</option>
            </select>
          </label>
        </div>
      </section>

      <section class="card p-5">
        <h2 class="mb-4 font-bold text-ink-900">Contact</h2>
        <div class="grid gap-4 md:grid-cols-2">
          <label>
            <span class="label">Work email</span>
            <input v-model="form.workEmail" class="input mt-1" required type="email" />
            <p v-if="fieldErrors.workEmail" class="mt-1 text-xs text-rose-600">{{ fieldErrors.workEmail }}</p>
          </label>
          <label>
            <span class="label">Personal email</span>
            <input v-model="form.personalEmail" class="input mt-1" type="email" />
          </label>
          <label>
            <span class="label">Phone</span>
            <input v-model="form.phone" class="input mt-1" />
          </label>
          <label>
            <span class="label">Nationality</span>
            <input v-model="form.nationality" class="input mt-1" />
          </label>
          <label class="md:col-span-2">
            <span class="label">Address</span>
            <textarea v-model="form.address" class="input mt-1 min-h-24" />
          </label>
        </div>
      </section>

      <section class="card p-5">
        <h2 class="mb-4 font-bold text-ink-900">Employment</h2>
        <div class="grid gap-4 md:grid-cols-2 xl:grid-cols-4">
          <label>
            <span class="label">Job title</span>
            <input v-model="form.jobTitle" class="input mt-1" required />
          </label>
          <label>
            <span class="label">Employment type</span>
            <select v-model="form.employmentType" class="input mt-1">
              <option value="FULL_TIME">Full time</option>
              <option value="PART_TIME">Part time</option>
              <option value="CONTRACTOR">Contractor</option>
              <option value="INTERN">Intern</option>
              <option value="WORKING_STUDENT">Working student</option>
            </select>
          </label>
          <label>
            <span class="label">Weekly hours</span>
            <input v-model.number="form.weeklyWorkingHours" class="input mt-1" min="1" step="0.5" type="number" required />
          </label>
          <label>
            <span class="label">Office location</span>
            <input v-model="form.officeLocation" class="input mt-1" />
          </label>
          <label>
            <span class="label">Start date</span>
            <input v-model="form.startDate" class="input mt-1" type="date" required />
          </label>
          <label>
            <span class="label">End date</span>
            <input v-model="form.endDate" class="input mt-1" type="date" />
          </label>
          <label>
            <span class="label">Birth date</span>
            <input v-model="form.birthDate" class="input mt-1" type="date" />
          </label>
        </div>
      </section>

      <section class="card p-5">
        <h2 class="mb-4 font-bold text-ink-900">Organization</h2>
        <div class="grid gap-4 md:grid-cols-3">
          <label>
            <span class="label">Department</span>
            <select v-model.number="form.departmentId" class="input mt-1">
              <option :value="null">Unassigned</option>
              <option v-for="department in departments" :key="department.id" :value="department.id">{{ department.name }}</option>
            </select>
          </label>
          <label>
            <span class="label">Team</span>
            <select v-model.number="form.teamId" class="input mt-1">
              <option :value="null">Unassigned</option>
              <option v-for="item in filteredTeams" :key="item.team.id" :value="item.team.id">{{ item.team.name }}</option>
            </select>
          </label>
          <label>
            <span class="label">Manager</span>
            <select v-model.number="form.managerId" class="input mt-1">
              <option :value="null">No manager</option>
              <option v-for="manager in managers" :key="manager.id" :value="manager.id">{{ manager.fullName }}</option>
            </select>
          </label>
        </div>
      </section>

      <div class="flex justify-end gap-2">
        <RouterLink class="btn-secondary" to="/employees">Cancel</RouterLink>
        <button class="btn-primary" type="submit" :disabled="saving">
          <i v-if="saving" class="pi pi-spin pi-spinner" aria-hidden="true" />
          <span>Save employee</span>
        </button>
      </div>
    </form>
  </StateBlock>
</template>
