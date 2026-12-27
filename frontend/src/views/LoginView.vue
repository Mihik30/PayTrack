<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import InputText from 'primevue/inputtext'
import Password from 'primevue/password'
import Button from 'primevue/button'
import Message from 'primevue/message'
import { useAuthStore } from '../stores/auth'
import AuthLayout from '../components/AuthLayout.vue'

const auth = useAuthStore()
const router = useRouter()
const email = ref('')
const password = ref('')
const error = ref('')
const loading = ref(false)

async function submit() {

  error.value = ''
  loading.value = true
  
  try {
  
    await auth.login(email.value, password.value)
    router.push('/dashboard')
  
  } catch (e: any) {
  
    error.value = e.response?.status === 401 ? 'Invalid email or password' : 'Something went wrong'
  
  } finally {
  
    loading.value = false
  
  }
}


</script>

<template>

  <AuthLayout>
    <h1 class="text-2xl font-semibold">Welcome back</h1>
    <p class="mb-6 text-sm text-gray-500">Sign in to your wallet</p>
    <div class="flex flex-col gap-4">
      <Message v-if="error" severity="error">{{ error }}</Message>
      <div class="flex flex-col gap-1">
        <label class="text-sm font-medium">Email</label>
        <InputText v-model="email" placeholder="you@example.com" />
      </div>
      <div class="flex flex-col gap-1">
        <label class="text-sm font-medium">Password</label>
        <Password v-model="password" :feedback="false" toggleMask fluid @keyup.enter="submit" />
      </div>
      <Button label="Sign in" severity="contrast" :loading="loading" @click="submit" />
      <p class="text-sm text-gray-500">
        New here? <RouterLink to="/register" class="text-teal-600 hover:underline">Create an account</RouterLink>
      </p>
    </div>
  </AuthLayout>
  
</template>