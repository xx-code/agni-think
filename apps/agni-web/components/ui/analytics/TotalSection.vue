<script setup lang="ts">
const props = withDefaults(
    defineProps<{
        title: string
        percentage: number
        total: number
        color?: string
    }>(),
    {
        color: 'bg-accented',
    }
) 

const isOpen = defineModel<boolean>()

</script>

<template>
    <div class="flex items-center mb-4">
        <div class="flex-1 flex items-center">
            <div :class="`${color} rounded-2xl w-2 h-2`" />
            <h2 class="ml-2 text-default">{{ title }}</h2>
        </div>
        <div class="flex items-center gap-4">
            <p class="text-dimmed text-sm">{{ roundNumber(percentage) }}%</p>
            <p class="text-default">{{ formatCurrency(total) }}</p>
            <UButton 
                variant="ghost"
                :icon="isOpen ? 'i-lucide-chevron-up': 'i-lucide-chevron-down'"
                @click="() => { isOpen = !isOpen }"
            />
        </div>
    </div>
</template>