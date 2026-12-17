<script setup lang="ts">
const props = withDefaults(
    defineProps<{
        title: string
        amount: number
        colorIndicator?: boolean
        isPercentage?: boolean
    }>(),
    {
        colorIndicator: false, 
        isPercentage: false
    }
) 
</script>

<template>
    <div class="flex items-center flex-col w-full">
        <h1 class="text-sm text-neutral-501 text-center">{{ title }}</h1>
        <p :class="[ 
            colorIndicator ?  `${amount > 0 ? 'text-green-600' : 'text-red-600'}` : 'text-lg text-neutral-900']">
            {{ isPercentage ? `${roundNumber(amount)}%` : formatCurrency(amount) }}</p>
    </div>
</template>