<script lang="ts" setup>
const props = defineProps<{
    isLoading: boolean
    isSpendingPeriod: boolean
    cashflow: number
    savingRate: number
}>()
</script>

<template>
    <AsyncView
        :loading="isLoading"
        :empty="false">
        <div class="grid grid-cols-2 gap-4">
            <div class="bg-neutral-100 p-4 rounded-3xl">
                <h4 class="text-neutral-400">
                    {{ isSpendingPeriod ? 'Cashflow de la periode' : 'Cashflow ce mois' }}
                </h4>
                <h1 
                    :class="[
                        'text-xl p-2',
                        cashflow > 0 ? 'text-primary' : 'text-danger'
                    ]">
                    <span>{{ cashflow > 0 ? '+' : '' }}</span>
                    {{ formatCurrency(cashflow) }}
                </h1>
            </div>

            <div class="bg-neutral-100 p-4 rounded-3xl">
                <h4 class="text-neutral-400">
                    Taux d'épargne
                </h4>
                    <h1 class="text-primary text-xl p-2">{{ roundNumber(savingRate) }}%</h1>
            </div>
        </div>

        <template #loading>
            <UiOverviewKpiSkeleton />
        </template>
    </AsyncView>
</template>