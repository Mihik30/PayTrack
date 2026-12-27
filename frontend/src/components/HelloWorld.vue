<script setup lang="ts">
import { ref, onMounted } from 'vue'
import axios from 'axios'

const banks = ref<{ id: number; name: string }[]>([])

onMounted(async () => {
  const res = await axios.get('/api/banks')
  banks.value = res.data
})

</script>

<template>
  <ul>
    <li v-for="bank in banks" :key="bank.id">{{ bank.name }}</li>
  </ul>

</template>