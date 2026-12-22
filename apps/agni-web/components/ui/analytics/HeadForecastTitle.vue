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
        <h1 class="text-sm text-muted text-center">{{ title }}</h1>
        <p :class="[ 
            colorIndicator ?  `${amount > 0 ? 'text-success' : 'text-error'}` : 'text-lg text-default']">
            {{ isPercentage ? `${roundNumber(amount)}%` : formatCurrency(amount) }}</p>
    </div>
</template>