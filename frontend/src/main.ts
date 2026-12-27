import { createApp } from 'vue'
import './style.css'
import App from './App.vue'

import PrimeVue from 'primevue/config';
import Aura from '@primeuix/themes/aura';
import 'primeicons/primeicons.css';
import { createPinia } from 'pinia';
import router from './router/index.ts';
import { definePreset } from '@primeuix/themes';


const walletPresets = definePreset(Aura , {
    semantic : {
        primary : {
            50: '{teal.50}', 100: '{teal.100}', 200: '{teal.200}', 300: '{teal.300}',
            400: '{teal.400}', 500: '{teal.500}', 600: '{teal.600}', 700: '{teal.700}',
            800: '{teal.800}', 900: '{teal.900}', 950: '{teal.950}',
        }
    }
})


const app = createApp(App)

app.use(PrimeVue, { theme: { preset: walletPresets, options: { darkModeSelector: '.app-dark' } } })//not adding dark mode rn so did not make app-dark

app.use(createPinia())

app.use(router)

app.mount('#app')
