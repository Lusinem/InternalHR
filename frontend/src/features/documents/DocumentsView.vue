<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useConfirm } from 'primevue/useconfirm'
import { useToast } from 'primevue/usetoast'
import { api, asQuery } from '../../app/api'
import type { DocumentCategory, DocumentResponse, EmployeeOption, MissingDocumentResponse } from '../../app/types'
import { useAuthStore } from '../auth/store'
import PageHeader from '../../shared/components/PageHeader.vue'
import StateBlock from '../../shared/components/StateBlock.vue'

const auth = useAuthStore()
const confirm = useConfirm()
const toast = useToast()
const loading = ref(true)
const error = ref('')
const employees = ref<EmployeeOption[]>([])
const documents = ref<DocumentResponse[]>([])
const expiring = ref<DocumentResponse[]>([])
const missing = ref<MissingDocumentResponse[]>([])
const filters = reactive<{ employeeId: string; category: '' | DocumentCategory }>({ employeeId: '', category: '' })
const form = reactive({
  employeeId: '',
  category: 'CONTRACT' as DocumentCategory,
  title: '',
  reference: '',
  issueDate: '',
  expiryDate: '',
  notes: ''
})

onMounted(load)

async function load() {
  loading.value = true
  error.value = ''
  try {
    const [employeeData, documentData, expiringData, missingData] = await Promise.all([
      api<EmployeeOption[]>('/api/employees/options'),
      api<DocumentResponse[]>(`/api/documents${asQuery(filters)}`),
      api<DocumentResponse[]>('/api/documents/expiring'),
      api<MissingDocumentResponse[]>('/api/documents/missing')
    ])
    employees.value = employeeData
    documents.value = documentData
    expiring.value = expiringData
    missing.value = missingData
  } catch (err) {
    error.value = err instanceof Error ? err.message : 'Documents could not be loaded'
  } finally {
    loading.value = false
  }
}

async function createDocument() {
  try {
    await api<DocumentResponse>('/api/documents', {
      method: 'POST',
      body: JSON.stringify({
        employeeId: Number(form.employeeId),
        category: form.category,
        title: form.title,
        reference: form.reference || null,
        issueDate: form.issueDate || null,
        expiryDate: form.expiryDate || null,
        notes: form.notes || null
      })
    })
    toast.add({ severity: 'success', summary: 'Document saved', life: 2500 })
    Object.assign(form, { title: '', reference: '', issueDate: '', expiryDate: '', notes: '' })
    await load()
  } catch (err) {
    toast.add({ severity: 'error', summary: err instanceof Error ? err.message : 'Unable to save document', life: 3500 })
  }
}

function remove(document: DocumentResponse) {
  confirm.require({
    message: `Delete ${document.title}?`,
    header: 'Confirm deletion',
    icon: 'pi pi-exclamation-triangle',
    acceptClass: 'p-button-danger',
    accept: async () => {
      try {
        await api<void>(`/api/documents/${document.id}`, { method: 'DELETE' })
        toast.add({ severity: 'success', summary: 'Document deleted', life: 2500 })
        await load()
      } catch (err) {
        toast.add({ severity: 'error', summary: err instanceof Error ? err.message : 'Unable to delete document', life: 3500 })
      }
    }
  })
}
</script>

<template>
  <PageHeader title="Documents" eyebrow="Metadata records" />

  <StateBlock :loading="loading" :error="error">
    <div class="space-y-6">
      <section class="grid gap-6 xl:grid-cols-[360px_1fr]" v-if="auth.canManageEmployees">
        <form class="card h-max p-5" @submit.prevent="createDocument">
          <h2 class="mb-4 font-bold text-ink-900">Assign Document</h2>
          <div class="space-y-4">
            <label>
              <span class="label">Employee</span>
              <select v-model="form.employeeId" class="input mt-1" required>
                <option value="">Select employee</option>
                <option v-for="employee in employees" :key="employee.id" :value="employee.id">{{ employee.fullName }}</option>
              </select>
            </label>
            <label>
              <span class="label">Category</span>
              <select v-model="form.category" class="input mt-1">
                <option value="CONTRACT">Contract</option>
                <option value="CERTIFICATE">Certificate</option>
                <option value="POLICY">Policy</option>
                <option value="REFERENCE">Reference</option>
                <option value="OTHER">Other</option>
              </select>
            </label>
            <label>
              <span class="label">Title</span>
              <input v-model="form.title" class="input mt-1" required />
            </label>
            <label>
              <span class="label">Reference</span>
              <input v-model="form.reference" class="input mt-1" />
            </label>
            <div class="grid grid-cols-2 gap-3">
              <label>
                <span class="label">Issue date</span>
                <input v-model="form.issueDate" class="input mt-1" type="date" />
              </label>
              <label>
                <span class="label">Expiry date</span>
                <input v-model="form.expiryDate" class="input mt-1" type="date" />
              </label>
            </div>
            <label>
              <span class="label">Notes</span>
              <textarea v-model="form.notes" class="input mt-1 min-h-20" />
            </label>
            <button class="btn-primary w-full" type="submit">
              <i class="pi pi-save" aria-hidden="true" />
              <span>Save document</span>
            </button>
          </div>
        </form>

        <section class="grid gap-4 md:grid-cols-2">
          <div class="card p-5">
            <h2 class="mb-4 font-bold text-ink-900">Expiring or Expired</h2>
            <StateBlock :empty="expiring.length === 0" empty-title="No expiry alerts" empty-message="Documents with upcoming expiry dates appear here.">
              <div class="space-y-3">
                <div v-for="document in expiring" :key="document.id" class="rounded-md border border-slate-100 p-3">
                  <p class="text-sm font-semibold text-ink-900">{{ document.title }}</p>
                  <p class="mt-1 text-xs text-slate-500">{{ document.employeeName }} · {{ document.expiryDate || 'No expiry' }}</p>
                </div>
              </div>
            </StateBlock>
          </div>
          <div class="card p-5">
            <h2 class="mb-4 font-bold text-ink-900">Missing Required</h2>
            <StateBlock :empty="missing.length === 0" empty-title="No missing documents" empty-message="Required document gaps appear here.">
              <div class="space-y-3">
                <RouterLink v-for="item in missing" :key="item.employeeId" :to="`/employees/${item.employeeId}`" class="block rounded-md border border-slate-100 p-3 hover:bg-slate-50">
                  <p class="text-sm font-semibold text-ink-900">{{ item.employeeName }}</p>
                  <p class="mt-1 text-xs text-slate-500">{{ item.employeeNumber }} · {{ item.missingCategory }}</p>
                </RouterLink>
              </div>
            </StateBlock>
          </div>
        </section>
      </section>

      <section class="card grid gap-3 p-4 md:grid-cols-[1fr_180px_auto]">
        <select v-model="filters.employeeId" class="input">
          <option value="">All visible employees</option>
          <option v-for="employee in employees" :key="employee.id" :value="employee.id">{{ employee.fullName }}</option>
        </select>
        <select v-model="filters.category" class="input">
          <option value="">All categories</option>
          <option value="CONTRACT">Contract</option>
          <option value="CERTIFICATE">Certificate</option>
          <option value="POLICY">Policy</option>
          <option value="REFERENCE">Reference</option>
          <option value="OTHER">Other</option>
        </select>
        <button class="btn-secondary" type="button" @click="load">
          <i class="pi pi-search" aria-hidden="true" />
          <span>Filter</span>
        </button>
      </section>

      <StateBlock :empty="documents.length === 0" empty-title="No documents" empty-message="Document records appear here.">
        <div class="card divide-y divide-slate-100 overflow-hidden">
          <article v-for="document in documents" :key="document.id" class="grid gap-3 p-4 lg:grid-cols-[1fr_180px_160px_120px_auto] lg:items-center">
            <div>
              <p class="font-semibold text-ink-900">{{ document.title }}</p>
              <p class="text-sm text-slate-500">{{ document.employeeName }} · {{ document.reference || 'No reference' }}</p>
            </div>
            <span class="text-sm text-slate-600">{{ document.category }}</span>
            <span class="text-sm text-slate-600">{{ document.expiryDate || 'No expiry' }}</span>
            <span class="badge" :class="document.expired ? 'bg-rose-50 text-rose-700' : document.expiringSoon ? 'bg-amber-50 text-amber-700' : 'bg-brand-50 text-brand-700'">
              {{ document.expired ? 'Expired' : document.expiringSoon ? 'Expiring' : 'Current' }}
            </span>
            <div class="flex justify-end">
              <button v-if="auth.canManageEmployees" class="btn-secondary px-3 text-rose-700" type="button" @click="remove(document)">
                <i class="pi pi-trash" aria-hidden="true" />
              </button>
            </div>
          </article>
        </div>
      </StateBlock>
    </div>
  </StateBlock>
</template>
