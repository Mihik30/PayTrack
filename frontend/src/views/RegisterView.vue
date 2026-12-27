<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import InputText from 'primevue/inputtext'
import Password from 'primevue/password'
import Select from 'primevue/select'
import Button from 'primevue/button'
import Message from 'primevue/message'
import http from '../api/http'
import { useAuthStore, type Role } from '../stores/auth'
import AuthLayout from '../components/AuthLayout.vue'

const auth = useAuthStore()
const router = useRouter()

const name = ref('')
const email = ref('')
const password = ref('')
const role = ref<Role>('USER')
const bankId = ref<number | null>(null)
const banks = ref<{ id: number; name: string }[]>([])

const roles = [
  { label: 'User', value: 'USER' },
  { label: 'Merchant', value: 'MERCHANT' },
]

const error = ref('')
const loading = ref(false)
const businessName = ref('')

onMounted(async () => {
  banks.value = (await http.get('/banks')).data
})

async function submit() {
  
  error.value = ''

  if (!bankId.value) { error.value = 'Please choose a bank'; return }
  if (password.value.length < 8) { error.value = 'Password must be at least 8 characters'; return }
  
  loading.value = true
  
  try {

    await auth.register({
      name: name.value, email: email.value, password: password.value,
      role: role.value, bankId: bankId.value,
      ...(role.value === 'MERCHANT' ? { businessName: businessName.value } : {}),
    })
    
    router.push('/login')

  } catch (e: any) {

    const status = e.response?.status
    error.value = status === 409 ? 'Email already used'
      : status === 400 ? 'Check your details (password needs 8+ characters)'
        : 'Something went wrong'

  } finally {

    loading.value = false
  }
}


</script>

<template>
  <AuthLayout>
    <h1 class="text-2xl font-semibold">Create your account</h1>
    <p class="mb-6 text-sm text-gray-500">It takes less than a minute</p>
    <div class="flex flex-col gap-4">
      <Message v-if="error" severity="error">{{ error }}</Message>

      <div class="grid grid-cols-2 gap-1 rounded-lg bg-gray-100 p-1">
        <button v-for="r in roles" :key="r.value" type="button" class="rounded-md py-2 text-sm font-medium"
          :class="role === r.value ? 'bg-white shadow-sm' : 'text-gray-500'" @click="role = r.value as Role">{{ r.label
          }}</button>
      </div>

      <div class="flex flex-col gap-1">
        <label class="text-sm font-medium">Name</label>
        <InputText v-model="name" />
      </div>
      <div v-if="role === 'MERCHANT'" class="flex flex-col gap-1">
        <label class="text-sm font-medium">Business name</label>
        <InputText v-model="businessName" />
      </div>
      <div class="flex flex-col gap-1">
        <label class="text-sm font-medium">Email</label>
        <InputText v-model="email" />
      </div>
      <div class="flex flex-col gap-1">
        <label class="text-sm font-medium">Password</label>
        <Password v-model="password" :feedback="false" toggleMask fluid />
        <p class="text-xs text-gray-500">At least 8 characters</p>
      </div>
      <div class="flex flex-col gap-1">
        <label class="text-sm font-medium">Bank</label>
        <Select v-model="bankId" :options="banks" optionLabel="name" optionValue="id" placeholder="Choose your bank" />
      </div>

      <Button label="Create account" severity="contrast" :loading="loading" @click="submit" />
      <p class="text-sm text-gray-500">
        Already have an account? <RouterLink to="/login" class="text-teal-600 hover:underline">Sign in</RouterLink>
      </p>
    </div>
  </AuthLayout>
</template>