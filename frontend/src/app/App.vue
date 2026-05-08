<script setup lang="ts">
import ConfirmDialog from 'primevue/confirmdialog'
import Toast from 'primevue/toast'
import { RouterView, useRoute } from 'vue-router'
import AppShell from './layout/AppShell.vue'
import { useAuthStore } from '../features/auth/store'

const auth = useAuthStore()
const route = useRoute()
</script>

<template>
  <Toast position="top-right" />
  <ConfirmDialog />
  <AppShell v-if="auth.isAuthenticated && route.name !== 'login'">
    <RouterView />
  </AppShell>
  <RouterView v-else />
</template>
