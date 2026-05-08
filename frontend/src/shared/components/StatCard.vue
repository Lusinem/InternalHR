<script setup lang="ts">
defineProps<{
  label: string
  value: string | number
  icon: string
  tone?: 'teal' | 'blue' | 'amber' | 'rose' | 'slate'
}>()

const tones = {
  teal: 'bg-brand-50 text-brand-700',
  blue: 'bg-sky-50 text-sky-700',
  amber: 'bg-amber-50 text-amber-700',
  rose: 'bg-rose-50 text-rose-700',
  slate: 'bg-slate-100 text-slate-700'
}
</script>

<template>
  <div class="card p-5">
    <div class="flex items-center justify-between gap-4">
      <div>
        <p class="text-sm font-medium text-slate-500">{{ label }}</p>
        <p class="mt-2 text-3xl font-bold text-ink-900">{{ value }}</p>
      </div>
      <div class="grid h-12 w-12 place-items-center rounded-lg" :class="tones[tone ?? 'teal']">
        <i :class="icon" aria-hidden="true" />
      </div>
    </div>
  </div>
</template>
