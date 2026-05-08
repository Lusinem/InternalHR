<script setup lang="ts">
import { computed } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../../features/auth/store'

const auth = useAuthStore()
const route = useRoute()
const router = useRouter()

const navItems = computed(() => [
  { to: '/dashboard', label: 'Dashboard', icon: 'pi pi-chart-line' },
  { to: '/employees', label: 'Employees', icon: 'pi pi-users' },
  { to: '/organization', label: 'Teams', icon: 'pi pi-sitemap' },
  { to: '/absences', label: 'Absences', icon: 'pi pi-calendar' },
  { to: '/time', label: 'Time', icon: 'pi pi-clock' },
  { to: '/documents', label: 'Documents', icon: 'pi pi-folder' },
  ...(auth.hasRole(['HR_ADMIN', 'SYSTEM_ADMIN']) ? [{ to: '/audit', label: 'Audit', icon: 'pi pi-history' }] : [])
])

function logout() {
  auth.logout()
  router.push('/login')
}
</script>

<template>
  <div class="min-h-screen lg:flex">
    <aside class="border-b border-slate-200 bg-white lg:fixed lg:inset-y-0 lg:left-0 lg:w-72 lg:border-b-0 lg:border-r">
      <div class="flex h-16 items-center gap-3 px-5">
        <div class="grid h-10 w-10 place-items-center rounded-lg bg-brand-600 text-lg font-bold text-white">P</div>
        <div>
          <p class="text-sm font-bold text-ink-900">PeopleCore</p>
          <p class="text-xs text-slate-500">Internal HR</p>
        </div>
      </div>
      <nav class="flex gap-1 overflow-x-auto px-3 pb-3 lg:block lg:space-y-1 lg:overflow-visible">
        <RouterLink
          v-for="item in navItems"
          :key="item.to"
          :to="item.to"
          class="flex min-w-max items-center gap-3 rounded-md px-3 py-2 text-sm font-semibold text-slate-600 transition hover:bg-slate-50 hover:text-ink-900"
          :class="{ 'bg-brand-50 text-brand-700': route.path.startsWith(item.to) }"
        >
          <i :class="item.icon" aria-hidden="true" />
          <span>{{ item.label }}</span>
        </RouterLink>
      </nav>
    </aside>

    <div class="min-w-0 flex-1 lg:pl-72">
      <header class="sticky top-0 z-20 border-b border-slate-200 bg-white/90 backdrop-blur">
        <div class="flex min-h-16 items-center justify-between gap-4 px-4 sm:px-6 lg:px-8">
          <div class="min-w-0">
            <p class="truncate text-sm font-semibold text-ink-900">{{ auth.user?.displayName }}</p>
            <p class="truncate text-xs text-slate-500">{{ auth.user?.roles.join(' · ') }}</p>
          </div>
          <button class="btn-secondary" type="button" @click="logout">
            <i class="pi pi-sign-out" aria-hidden="true" />
            <span>Sign out</span>
          </button>
        </div>
      </header>
      <main class="mx-auto w-full max-w-7xl px-4 py-6 sm:px-6 lg:px-8">
        <slot />
      </main>
    </div>
  </div>
</template>
