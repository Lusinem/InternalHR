<script setup lang="ts">
defineProps<{
  loading?: boolean
  error?: string
  empty?: boolean
  emptyTitle?: string
  emptyMessage?: string
}>()
</script>

<template>
  <div v-if="loading" class="card grid min-h-40 place-items-center p-8 text-sm text-slate-500">
    <div class="flex items-center gap-3">
      <i class="pi pi-spin pi-spinner text-brand-600" aria-hidden="true" />
      <span>Loading</span>
    </div>
  </div>
  <div v-else-if="error" class="card border-rose-200 bg-rose-50 p-5 text-sm text-rose-800">
    {{ error }}
  </div>
  <div v-else-if="empty" class="card grid min-h-40 place-items-center p-8 text-center">
    <div>
      <p class="font-semibold text-ink-900">{{ emptyTitle ?? 'Nothing here yet' }}</p>
      <p class="mt-1 text-sm text-slate-500">{{ emptyMessage ?? 'New items will appear here.' }}</p>
    </div>
  </div>
  <slot v-else />
</template>
