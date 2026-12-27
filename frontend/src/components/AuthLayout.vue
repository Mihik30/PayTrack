<template>
    <div class="grid min-h-screen lg:grid-cols-2">
        <div class="hidden flex-col justify-between bg-linear-to-br from-teal-600 to-teal-800 p-10 text-white lg:flex">
            <div class="flex items-center gap-2 text-lg font-semibold">
                <i class="pi pi-wallet"></i> Digital Wallet
            </div>
            <div>
                <h2 class="text-3xl font-semibold leading-tight">Send, pay and track your money in one place.</h2>
                <ul class="mt-6 space-y-3 text-teal-50">
                    <li><i class="pi pi-check mr-2"></i>Pay friends and merchants in seconds</li>
                    <li><i class="pi pi-check mr-2"></i>Never charged twice for the same request</li>
                    <li><i class="pi pi-check mr-2"></i>See where your money goes with charts</li>
                </ul>
            </div>
            <p class="text-sm text-teal-100">Mock money only. No real payments.</p>
        </div>
        <div class="flex items-center justify-center p-6">
            <div class="w-full max-w-sm">
                <slot />
            </div>
        </div>
    </div>
</template>