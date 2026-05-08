<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useConfirm } from 'primevue/useconfirm'
import { useToast } from 'primevue/usetoast'
import { api, asQuery } from '../../app/api'
import type { AbsenceBalanceResponse, AbsenceResponse, AbsenceStatus, AbsenceType, EmployeeOption } from '../../app/types'
import { useAuthStore } from '../auth/store'
import PageHeader from '../../shared/components/PageHeader.vue'
import StateBlock from '../../shared/components/StateBlock.vue'
import StatCard from '../../shared/components/StatCard.vue'

const auth = useAuthStore()
const confirm = useConfirm()
const toast = useToast()
const loading = ref(true)
const error = ref('')
const absences = ref<AbsenceResponse[]>([])
const balance = ref<AbsenceBalanceResponse | null>(null)
const employees = ref<EmployeeOption[]>([])
const filters = reactive<{ status: '' | AbsenceStatus; employeeId: string }>({ status: '', employeeId: '' })
const form = reactive<{ employeeId: string; type: AbsenceType; startDate: string; endDate: string; reason: string }>({
  employeeId: '',
  type: 'VACATION',
  startDate: new Date().toISOString().slice(0, 10),
  endDate: new Date().toISOString().slice(0, 10),
  reason: ''
})

onMounted(load)

async function load() {
  loading.value = true
  error.value = ''
  try {
    const [absenceData, employeeData, balanceData] = await Promise.all([
      api<AbsenceResponse[]>(`/api/absences${asQuery(filters)}`),
      api<EmployeeOption[]>('/api/employees/options'),
      api<AbsenceBalanceResponse>('/api/absences/balance').catch(() => null)
    ])
    absences.value = absenceData
    employees.value = employeeData
    balance.value = balanceData
  } catch (err) {
    error.value = err instanceof Error ? err.message : 'Absences could not be loaded'
  } finally {
    loading.value = false
  }
}

async function requestAbsence() {
  try {
    await api<AbsenceResponse>('/api/absences', {
      method: 'POST',
      body: JSON.stringify({
        employeeId: form.employeeId ? Number(form.employeeId) : null,
        type: form.type,
        startDate: form.startDate,
        endDate: form.endDate,
        reason: form.reason || null
      })
    })
    toast.add({ severity: 'success', summary: 'Absence requested', life: 2500 })
    form.reason = ''
    await load()
  } catch (err) {
    toast.add({ severity: 'error', summary: err instanceof Error ? err.message : 'Unable to request absence', life: 3500 })
  }
}

async function decide(absence: AbsenceResponse, action: 'approve' | 'reject') {
  try {
    await api<AbsenceResponse>(`/api/absences/${absence.id}/${action}`, {
      method: 'POST',
      body: JSON.stringify({ comment: action === 'approve' ? 'Approved' : 'Rejected' })
    })
    toast.add({ severity: 'success', summary: action === 'approve' ? 'Absence approved' : 'Absence rejected', life: 2500 })
    await load()
  } catch (err) {
    toast.add({ severity: 'error', summary: err instanceof Error ? err.message : 'Decision failed', life: 3500 })
  }
}

function cancel(absence: AbsenceResponse) {
  confirm.require({
    message: `Cancel ${absence.type.replaceAll('_', ' ')} for ${absence.employeeName}?`,
    header: 'Confirm cancellation',
    icon: 'pi pi-exclamation-triangle',
    accept: async () => {
      try {
        await api<AbsenceResponse>(`/api/absences/${absence.id}/cancel`, { method: 'POST' })
        toast.add({ severity: 'success', summary: 'Absence cancelled', life: 2500 })
        await load()
      } catch (err) {
        toast.add({ severity: 'error', summary: err instanceof Error ? err.message : 'Cancellation failed', life: 3500 })
      }
    }
  })
}

function statusClass(status: AbsenceStatus) {
  return {
    REQUESTED: 'bg-amber-50 text-amber-700',
    APPROVED: 'bg-brand-50 text-brand-700',
    REJECTED: 'bg-rose-50 text-rose-700',
    CANCELLED: 'bg-slate-100 text-slate-600'
  }[status]
}
</script>

<template>
  <PageHeader title="Absences" eyebrow="Requests and approvals" />

  <StateBlock :loading="loading" :error="error">
    <div class="space-y-6">
      <section class="grid gap-4 md:grid-cols-3" v-if="balance">
        <StatCard label="Annual allowance" :value="balance.annualAllowanceDays" icon="pi pi-calendar-plus" />
        <StatCard label="Approved vacation" :value="balance.approvedVacationDays" icon="pi pi-check-circle" tone="blue" />
        <StatCard label="Remaining vacation" :value="balance.remainingVacationDays" icon="pi pi-sparkles" tone="amber" />
      </section>

      <section class="grid gap-6 xl:grid-cols-[360px_1fr]">
        <form class="card h-max p-5" @submit.prevent="requestAbsence">
          <h2 class="mb-4 font-bold text-ink-900">New Request</h2>
          <div class="space-y-4">
            <label v-if="auth.hasRole(['HR_ADMIN', 'SYSTEM_ADMIN'])">
              <span class="label">Employee</span>
              <select v-model="form.employeeId" class="input mt-1">
                <option value="">Current user</option>
                <option v-for="employee in employees" :key="employee.id" :value="employee.id">{{ employee.fullName }}</option>
              </select>
            </label>
            <label>
              <span class="label">Type</span>
              <select v-model="form.type" class="input mt-1">
                <option value="VACATION">Vacation</option>
                <option value="SICK_LEAVE">Sick leave</option>
                <option value="CHILD_SICK_LEAVE">Child sick leave</option>
                <option value="REMOTE_WORK">Remote work</option>
                <option value="UNPAID_LEAVE">Unpaid leave</option>
                <option value="SPECIAL_LEAVE">Special leave</option>
              </select>
            </label>
            <div class="grid grid-cols-2 gap-3">
              <label>
                <span class="label">Start</span>
                <input v-model="form.startDate" class="input mt-1" type="date" required />
              </label>
              <label>
                <span class="label">End</span>
                <input v-model="form.endDate" class="input mt-1" type="date" required />
              </label>
            </div>
            <label>
              <span class="label">Reason</span>
              <textarea v-model="form.reason" class="input mt-1 min-h-24" />
            </label>
            <button class="btn-primary w-full" type="submit">
              <i class="pi pi-send" aria-hidden="true" />
              <span>Submit request</span>
            </button>
          </div>
        </form>

        <div class="space-y-4">
          <section class="card grid gap-3 p-4 md:grid-cols-[1fr_180px_auto]">
            <select v-model="filters.employeeId" class="input">
              <option value="">All visible employees</option>
              <option v-for="employee in employees" :key="employee.id" :value="employee.id">{{ employee.fullName }}</option>
            </select>
            <select v-model="filters.status" class="input">
              <option value="">All statuses</option>
              <option value="REQUESTED">Requested</option>
              <option value="APPROVED">Approved</option>
              <option value="REJECTED">Rejected</option>
              <option value="CANCELLED">Cancelled</option>
            </select>
            <button class="btn-secondary" type="button" @click="load">
              <i class="pi pi-search" aria-hidden="true" />
              <span>Filter</span>
            </button>
          </section>

          <StateBlock :empty="absences.length === 0" empty-title="No absence requests" empty-message="Requests and approvals appear here.">
            <div class="card divide-y divide-slate-100 overflow-hidden">
              <article v-for="absence in absences" :key="absence.id" class="grid gap-4 p-4 lg:grid-cols-[1fr_180px_160px_auto] lg:items-center">
                <div>
                  <p class="font-semibold text-ink-900">{{ absence.employeeName }}</p>
                  <p class="text-sm text-slate-500">{{ absence.type.replaceAll('_', ' ') }} · {{ absence.days }} day{{ absence.days === 1 ? '' : 's' }}</p>
                </div>
                <div class="text-sm text-slate-600">
                  {{ absence.startDate }}<br />{{ absence.endDate }}
                </div>
                <div>
                  <span class="badge" :class="statusClass(absence.status)">{{ absence.status }}</span>
                </div>
                <div class="flex flex-wrap gap-2 lg:justify-end">
                  <button v-if="auth.canApproveAbsences && absence.status === 'REQUESTED'" class="btn-secondary px-3 text-brand-700" type="button" @click="decide(absence, 'approve')">
                    <i class="pi pi-check" aria-hidden="true" />
                  </button>
                  <button v-if="auth.canApproveAbsences && absence.status === 'REQUESTED'" class="btn-secondary px-3 text-rose-700" type="button" @click="decide(absence, 'reject')">
                    <i class="pi pi-times" aria-hidden="true" />
                  </button>
                  <button v-if="absence.status === 'REQUESTED' || absence.status === 'APPROVED'" class="btn-secondary px-3" type="button" @click="cancel(absence)">
                    <i class="pi pi-ban" aria-hidden="true" />
                  </button>
                </div>
              </article>
            </div>
          </StateBlock>
        </div>
      </section>
    </div>
  </StateBlock>
</template>
