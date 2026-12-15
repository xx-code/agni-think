<script lang="ts" setup>
import type { SpendingPeriod } from '~/types/ui/spending-period';

const props = defineProps<{
    isLoading: boolean
    isSpendingPeriod: boolean
    period: SpendingPeriod
    cashflow: number
    savingRate: number
}>()

const daysRemaining = computed(() => {
    if (!props.period)
        return undefined

    return getDaysRemaining(props.period.endDate)
})

</script>

<template>
    <AsyncView
        :loading="isLoading"
        :empty="false">
        <div class="flex items-center justify-between">
            <h4 class="text-lg text-primary font-bold">Reste de la periode</h4>

            <div v-if="period" class="text-[11px]">
                <span>{{ formatDate(period.startDate) }} - {{ formatDate(period.endDate) }}</span>
                <span
                    v-if="daysRemaining !== undefined"
                    class="px-2 py-0.5 rounded-full  font-medium"
                    :class="daysRemaining > 0 ? ' text-gray-600' : 'text-danger'"
                >

                    {{ daysRemaining > 0 ? `${daysRemaining} j restants` : 'Periode terminee' }}
                </span>
            </div>
        </div>

        <div class="grid grid-cols-2 gap-4 mt-2">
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