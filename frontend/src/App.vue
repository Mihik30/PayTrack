<script setup lang="ts">
import AppLayout from './components/AppLayout.vue'
import { useAuthStore } from './stores/auth'

const auth = useAuthStore()
</script>

<template>
  <AppLayout v-if="auth.isLoggedIn">
    <RouterView />
  </AppLayout>
  <RouterView v-else />
</template>