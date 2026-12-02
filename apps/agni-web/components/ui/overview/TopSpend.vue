<script setup lang="ts">
import type { GetSpendCategoryResponse } from '~/types/api/analytics'

type TopSpendCategory = GetSpendCategoryResponse & {
    spend: number
}

const { isLoading, isSpendingPeriod, items } = defineProps<{
    isLoading: boolean
    isSpendingPeriod: boolean
    items: TopSpendCategory[]
}>()
</script>

<template>
    <AsyncView :loading="isLoading" :empty="items.length === 0">
        <div class="flex flex-col gap-2">
            <h1 class="text-primary text-lg font-bold">
                {{ isSpendingPeriod ? 'Top dépenses de la periode' : 'Top dépenses' }}
            </h1>
            <div class="flex flex-col gap-2 bg-neutral-100 rounded-3xl p-5">
                <div
                    v-for="category in items"
                    :key="category.categoryId"
                    class="flex items-center"
                >
                    <div class="flex-1 flex items-center">
                        <UIcon :style="{ color: category.color }" :name="category.icon" />
                        <span class="ml-1">{{ category.title }}</span>
                    </div>
                    <span class="text-primary">{{ formatCurrency(category.spend) }}</span>
                </div>
            </div>
        </div>

        <template #loading>
            <UiOverviewTopSpendSkeleton />
        </template>

        <template #empty-state>
            <div class="flex flex-col gap-2">
                <h1 class="text-primary text-lg font-bold">
                    {{ isSpendingPeriod ? 'Top dépenses de la periode' : 'Top dépenses' }}
                </h1>
                <div class="flex justify-center p-4">
                    <div>
                        <UIcon name="i-lucide-mop" />
                        <p class="text-gray-500 font-semibold">Pas de dépense ce mois</p>
                    </div>
                </div>
            </div>
        </template>
    </AsyncView>
</template>
