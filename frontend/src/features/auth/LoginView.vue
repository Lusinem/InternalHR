<script setup lang="ts">
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ApiError } from '../../app/api'
import { useAuthStore } from './store'

const auth = useAuthStore()
const router = useRouter()
const route = useRoute()
const username = ref('hr@demo.local')
const password = ref('password')
const error = ref('')

const demoUsers = [
  ['Employee', 'employee@demo.local'],
  ['Manager', 'manager@demo.local'],
  ['HR Admin', 'hr@demo.local'],
  ['System Admin', 'admin@demo.local']
]

async function submit() {
  error.value = ''
  try {
    await auth.login(username.value, password.value)
    router.push(String(route.query.redirect ?? '/dashboard'))
  } catch (err) {
    error.value = err instanceof ApiError ? err.message : 'Unable to sign in'
  }
}
</script>

<template>
  <main class="grid min-h-screen place-items-center px-4 py-10">
    <section class="grid w-full max-w-5xl overflow-hidden rounded-lg border border-slate-200 bg-white shadow-soft md:grid-cols-[1fr_1.1fr]">
      <div class="bg-ink-900 p-8 text-white sm:p-10">
        <div class="grid h-12 w-12 place-items-center rounded-lg bg-brand-500 text-xl font-bold">P</div>
        <h1 class="mt-8 text-3xl font-bold">PeopleCore</h1>
        <p class="mt-3 max-w-sm text-sm leading-6 text-slate-200">
          A focused HR workspace for employee records, approvals, time, documents and audit trails.
        </p>
        <div class="mt-8 grid gap-3">
          <button
            v-for="[label, email] in demoUsers"
            :key="email"
            class="flex items-center justify-between rounded-md border border-white/10 bg-white/5 px-3 py-2 text-left text-sm hover:bg-white/10"
            type="button"
            @click="username = email"
          >
            <span>{{ label }}</span>
            <span class="text-slate-300">{{ email }}</span>
          </button>
        </div>
      </div>

      <form class="p-8 sm:p-10" @submit.prevent="submit">
        <p class="label">Sign in</p>
        <h2 class="mt-1 text-2xl font-bold text-ink-900">Welcome back</h2>

        <div v-if="error" class="mt-6 rounded-md border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-700">
          {{ error }}
        </div>

        <label class="mt-6 block">
          <span class="label">Email</span>
          <input v-model="username" class="input mt-1" autocomplete="username" type="email" required />
        </label>

        <label class="mt-4 block">
          <span class="label">Password</span>
          <input v-model="password" class="input mt-1" autocomplete="current-password" type="password" required />
        </label>

        <button class="btn-primary mt-6 w-full" type="submit" :disabled="auth.loading">
          <i v-if="auth.loading" class="pi pi-spin pi-spinner" aria-hidden="true" />
          <span>Sign in</span>
        </button>
      </form>
    </section>
  </main>
</template>
