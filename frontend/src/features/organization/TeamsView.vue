<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { api } from '../../app/api'
import type { EmployeeOption, TeamOverviewResponse } from '../../app/types'
import PageHeader from '../../shared/components/PageHeader.vue'
import StateBlock from '../../shared/components/StateBlock.vue'

const loading = ref(true)
const error = ref('')
const teams = ref<TeamOverviewResponse[]>([])
const directReports = ref<EmployeeOption[]>([])

onMounted(load)

async function load() {
  loading.value = true
  error.value = ''
  try {
    const [teamData, reportData] = await Promise.all([
      api<TeamOverviewResponse[]>('/api/teams'),
      api<EmployeeOption[]>('/api/teams/direct-reports').catch(() => [])
    ])
    teams.value = teamData
    directReports.value = reportData
  } catch (err) {
    error.value = err instanceof Error ? err.message : 'Organization data could not be loaded'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <PageHeader title="Teams" eyebrow="Organization" />

  <StateBlock :loading="loading" :error="error">
    <div class="grid gap-6 xl:grid-cols-[1fr_360px]">
      <section class="grid gap-4 md:grid-cols-2">
        <article v-for="item in teams" :key="item.team.id" class="card p-5">
          <div class="mb-4 flex items-start justify-between gap-4">
            <div>
              <p class="text-lg font-bold text-ink-900">{{ item.team.name }}</p>
              <p class="mt-1 text-sm text-slate-500">{{ item.team.departmentName }}</p>
            </div>
            <span class="badge bg-brand-50 text-brand-700">{{ item.team.memberCount }} people</span>
          </div>
          <p class="mb-4 text-sm text-slate-600">{{ item.team.description }}</p>
          <div class="mb-4 rounded-md bg-slate-50 p-3 text-sm">
            <span class="font-semibold text-ink-700">Manager:</span>
            <span class="ml-1 text-slate-600">{{ item.team.managerName || 'Unassigned' }}</span>
          </div>
          <StateBlock :empty="item.members.length === 0" empty-title="No members" empty-message="Assigned members appear here.">
            <div class="space-y-2">
              <RouterLink
                v-for="member in item.members"
                :key="member.id"
                :to="`/employees/${member.id}`"
                class="flex items-center justify-between rounded-md border border-slate-100 px-3 py-2 text-sm hover:bg-slate-50"
              >
                <span class="font-medium text-ink-900">{{ member.fullName }}</span>
                <span class="text-slate-500">{{ member.jobTitle }}</span>
              </RouterLink>
            </div>
          </StateBlock>
        </article>
      </section>

      <aside class="card h-max p-5">
        <h2 class="mb-4 font-bold text-ink-900">Direct Reports</h2>
        <StateBlock :empty="directReports.length === 0" empty-title="No direct reports" empty-message="Managers see their reports here.">
          <div class="space-y-3">
            <RouterLink
              v-for="report in directReports"
              :key="report.id"
              :to="`/employees/${report.id}`"
              class="block rounded-md border border-slate-100 p-3 hover:bg-slate-50"
            >
              <p class="text-sm font-semibold text-ink-900">{{ report.fullName }}</p>
              <p class="mt-1 text-xs text-slate-500">{{ report.employeeId }} · {{ report.jobTitle }}</p>
            </RouterLink>
          </div>
        </StateBlock>
      </aside>
    </div>
  </StateBlock>
</template>
