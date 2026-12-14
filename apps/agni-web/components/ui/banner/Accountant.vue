<script setup lang="ts">
const props = withDefaults(defineProps<{
    icon: { name: string, fontColor: string, backgroundColor: string}
    title: string
    amount: number
    isLoading: boolean
    isMoney?: boolean
}>(), { isMoney: true }) 
</script>

<template>
    <AsyncView
        :loading="isLoading"
        :empty="false"
    >
        <div class="p-5 bg-white rounded-xl border-solid border border-neutral-200 hover:shadow-lg transition-all ease delay-100">
            <div class="flex items-center gap-2 mb-4">
                <span class="w-2 h-2 rounded-2xl" :style="{backgroundColor: icon.fontColor}" />
                <span class="font-medium text-[0.875rem] text-neutral-500">{{ title }}</span>
            </div>
            <div class="font-bold text-[1.5rem] tracking-tighter  text-primary">{{ isMoney ? formatCurrency(amount) : amount }}</div>
        </div>

        <template #loading>
            <UiBannerAccountantSkeleton />
        </template>
    </AsyncView>
</template>