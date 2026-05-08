<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useToast } from 'primevue/usetoast'
import { api, asQuery } from '../../app/api'
import type { EmployeeOption, MonthlyTimeOverview, TimeEntryResponse } from '../../app/types'
import { useAuthStore } from '../auth/store'
import PageHeader from '../../shared/components/PageHeader.vue'
import StateBlock from '../../shared/components/StateBlock.vue'
import StatCard from '../../shared/components/StatCard.vue'

const auth = useAuthStore()
const toast = useToast()
const today = new Date()
const loading = ref(true)
const error = ref('')
const employees = ref<EmployeeOption[]>([])
const overview = ref<MonthlyTimeOverview | null>(null)
const teamEntries = ref<TimeEntryResponse[]>([])
const filters = reactive({ employeeId: '', year: today.getFullYear(), month: today.getMonth() + 1 })
const form = reactive({
  employeeId: '',
  entryDate: today.toISOString().slice(0, 10),
  startTime: '09:00',
  endTime: '17:30',
  breakMinutes: 45,
  note: ''
})

onMounted(load)

async function load() {
  loading.value = true
  error.value = ''
  try {
    const [employeeData, overviewData, teamData] = await Promise.all([
      api<EmployeeOption[]>('/api/employees/options'),
      api<MonthlyTimeOverview>(`/api/time-entries/monthly${asQuery(filters)}`),
      auth.hasRole(['MANAGER', 'HR_ADMIN', 'SYSTEM_ADMIN'])
        ? api<TimeEntryResponse[]>(`/api/time-entries/team${asQuery({ year: filters.year, month: filters.month })}`)
        : Promise.resolve([])
    ])
    employees.value = employeeData
    overview.value = overviewData
    teamEntries.value = teamData
  } catch (err) {
    error.value = err instanceof Error ? err.message : 'Time entries could not be loaded'
  } finally {
    loading.value = false
  }
}

async function saveEntry() {
  try {
    await api<TimeEntryResponse>('/api/time-entries', {
      method: 'POST',
      body: JSON.stringify({
        employeeId: form.employeeId ? Number(form.employeeId) : null,
        entryDate: form.entryDate,
        startTime: form.startTime,
        endTime: form.endTime,
        breakMinutes: form.breakMinutes,
        note: form.note || null
      })
    })
    toast.add({ severity: 'success', summary: 'Time entry saved', life: 2500 })
    await load()
  } catch (err) {
    toast.add({ severity: 'error', summary: err instanceof Error ? err.message : 'Unable to save time entry', life: 3500 })
  }
}
</script>

<template>
  <PageHeader title="Time Tracking" eyebrow="Monthly overview" />

  <StateBlock :loading="loading" :error="error">
    <div class="space-y-6">
      <section class="grid gap-4 md:grid-cols-3" v-if="overview">
        <StatCard label="Worked hours" :value="overview.totalWorkedHours" icon="pi pi-clock" />
        <StatCard label="Expected hours" :value="overview.expectedHours" icon="pi pi-calendar" tone="blue" />
        <StatCard label="Overtime" :value="overview.overtimeHours" icon="pi pi-chart-line" :tone="overview.overtimeHours >= 0 ? 'teal' : 'rose'" />
      </section>

      <section class="grid gap-6 xl:grid-cols-[360px_1fr]">
        <form class="card h-max p-5" @submit.prevent="saveEntry">
          <h2 class="mb-4 font-bold text-ink-900">Daily Entry</h2>
          <div class="space-y-4">
            <label v-if="auth.hasRole(['HR_ADMIN', 'SYSTEM_ADMIN'])">
              <span class="label">Employee</span>
              <select v-model="form.employeeId" class="input mt-1">
                <option value="">Current user</option>
                <option v-for="employee in employees" :key="employee.id" :value="employee.id">{{ employee.fullName }}</option>
              </select>
            </label>
            <label>
              <span class="label">Date</span>
              <input v-model="form.entryDate" class="input mt-1" type="date" required />
            </label>
            <div class="grid grid-cols-2 gap-3">
              <label>
                <span class="label">Start</span>
                <input v-model="form.startTime" class="input mt-1" type="time" required />
              </label>
              <label>
                <span class="label">End</span>
                <input v-model="form.endTime" class="input mt-1" type="time" required />
              </label>
            </div>
            <label>
              <span class="label">Break minutes</span>
              <input v-model.number="form.breakMinutes" class="input mt-1" min="0" type="number" />
            </label>
            <label>
              <span class="label">Note</span>
              <textarea v-model="form.note" class="input mt-1 min-h-20" />
            </label>
            <button class="btn-primary w-full" type="submit">
              <i class="pi pi-save" aria-hidden="true" />
              <span>Save entry</span>
            </button>
          </div>
        </form>

        <div class="space-y-4">
          <section class="card grid gap-3 p-4 md:grid-cols-[1fr_120px_120px_auto]">
            <select v-model="filters.employeeId" class="input">
              <option value="">Current user</option>
              <option v-for="employee in employees" :key="employee.id" :value="employee.id">{{ employee.fullName }}</option>
            </select>
            <input v-model.number="filters.month" class="input" min="1" max="12" type="number" />
            <input v-model.number="filters.year" class="input" min="2020" type="number" />
            <button class="btn-secondary" type="button" @click="load">
              <i class="pi pi-search" aria-hidden="true" />
              <span>Load</span>
            </button>
          </section>

          <section class="card overflow-hidden" v-if="overview">
            <div class="border-b border-slate-100 bg-slate-50 px-4 py-3">
              <h2 class="font-bold text-ink-900">{{ overview.employeeName }}</h2>
            </div>
            <StateBlock :empty="overview.entries.length === 0" empty-title="No entries" empty-message="Saved time entries appear here.">
              <div class="divide-y divide-slate-100">
                <div v-for="entry in overview.entries" :key="entry.id" class="grid gap-3 p-4 md:grid-cols-[120px_1fr_120px_120px] md:items-center">
                  <p class="font-semibold text-ink-900">{{ entry.entryDate }}</p>
                  <p class="text-sm text-slate-600">{{ entry.startTime }} - {{ entry.endTime }} · {{ entry.breakMinutes }} min break</p>
                  <p class="text-sm text-slate-600">{{ entry.workedHours }} h</p>
                  <p class="text-sm font-semibold" :class="entry.overtimeHours >= 0 ? 'text-brand-700' : 'text-rose-700'">{{ entry.overtimeHours }} h</p>
                </div>
              </div>
            </StateBlock>
          </section>
        </div>
      </section>

      <section v-if="auth.hasRole(['MANAGER', 'HR_ADMIN', 'SYSTEM_ADMIN'])" class="card p-5">
        <h2 class="mb-4 font-bold text-ink-900">Team Entries</h2>
        <StateBlock :empty="teamEntries.length === 0" empty-title="No team entries" empty-message="Team entries for the selected month appear here.">
          <div class="grid gap-3 md:grid-cols-2 xl:grid-cols-3">
            <div v-for="entry in teamEntries" :key="entry.id" class="rounded-md border border-slate-100 p-3">
              <p class="text-sm font-semibold text-ink-900">{{ entry.employeeName }}</p>
              <p class="mt-1 text-xs text-slate-500">{{ entry.entryDate }} · {{ entry.workedHours }} h · {{ entry.overtimeHours }} h overtime</p>
            </div>
          </div>
        </StateBlock>
      </section>
    </div>
  </StateBlock>
</template>
