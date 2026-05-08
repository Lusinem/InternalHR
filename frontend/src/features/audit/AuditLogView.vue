<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { api } from '../../app/api'
import type { AuditLogResponse } from '../../app/types'
import PageHeader from '../../shared/components/PageHeader.vue'
import StateBlock from '../../shared/components/StateBlock.vue'

const loading = ref(true)
const error = ref('')
const logs = ref<AuditLogResponse[]>([])

onMounted(load)

async function load() {
  loading.value = true
  error.value = ''
  try {
    logs.value = await api<AuditLogResponse[]>('/api/audit-logs')
  } catch (err) {
    error.value = err instanceof Error ? err.message : 'Audit logs could not be loaded'
  } finally {
    loading.value = false
  }
}

function formatDate(value: string) {
  return new Intl.DateTimeFormat(undefined, {
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  }).format(new Date(value))
}
</script>

<template>
  <PageHeader title="Audit Log" eyebrow="System trail" />

  <StateBlock :loading="loading" :error="error" :empty="logs.length === 0" empty-title="No audit events" empty-message="Create, update and approval actions appear here.">
    <div class="card overflow-hidden">
      <div class="hidden grid-cols-[150px_150px_140px_1fr_150px] border-b border-slate-100 bg-slate-50 px-4 py-3 text-xs font-bold uppercase tracking-normal text-slate-500 lg:grid">
        <span>Time</span>
        <span>Actor</span>
        <span>Action</span>
        <span>Summary</span>
        <span>Entity</span>
      </div>
      <div class="divide-y divide-slate-100">
        <article v-for="log in logs" :key="log.id" class="grid gap-2 px-4 py-4 lg:grid-cols-[150px_150px_140px_1fr_150px] lg:items-center">
          <p class="text-sm text-slate-500">{{ formatDate(log.timestamp) }}</p>
          <p class="text-sm font-semibold text-ink-900">{{ log.actor }}</p>
          <p><span class="badge bg-slate-100 text-slate-700">{{ log.action }}</span></p>
          <p class="text-sm text-slate-700">{{ log.summary }}</p>
          <p class="text-xs text-slate-500">{{ log.entityType }} #{{ log.entityId }}</p>
        </article>
      </div>
    </div>
  </StateBlock>
</template>
