<script setup lang="ts">
import type { SpendingPeriod } from '~/types/ui/spending-period';

const { period } = defineProps<{
    period: SpendingPeriod
}>()

const emit = defineEmits<{
    open: [id: string]
    update: [id: string]
    complete: [id: string]
}>()


// const expense = computed(() => period.snapshot.fixExpenses + period.snapshot.variableExpenses + period.snapshot.saving + period.snapshot.budgetExpenses)

// const expenseRatio = computed(() => {
//     return roundNumber(computePercentage(period.snapshot.income, (expense.value), false))
// })


function getBarColor(percent: number): string {
    if (percent >= 100) return 'bg-error/20'
    if (percent >= 75) return 'bg-warning/20'
    return 'bg-success/20'
}

function getStatusColor(percent: number): string {
    if (percent >= 100) return 'text-error'
    if (percent >= 75) return 'text-warning'
    return 'text-success'
}
</script>

<template>
    <UiCard class="group relative flex flex-col gap-4">
        <!-- Card header -->
        <div class="flex items-start justify-between gap-2">
            <div class="flex items-center gap-3 min-w-0">
                <div class="flex items-center justify-center w-10 h-10 shrink-0 rounded-xl bg-default">
                    <UIcon name="i-lucide-calendar-range" class="w-5 h-5 text-toned" />
                </div>
                <div class="min-w-0">
                    <h3 class="font-bold text-default leading-tight truncate">
                        {{ formatDate(period.startDate) }}
                    </h3>
                    <p class="text-xs text-dimmed">au {{ formatDate(period.endDate) }}</p>
                </div>
            </div>

            <!-- State badge -->
            <!-- <span
                class="shrink-0 inline-flex items-center px-2 py-0.5 rounded-full text-xs font-semibold"
                :class="getClassSpendingPeriodStateType(period.state)"
            >
                {{ getLabelSpendingPeriodStateType(period.state) }}
            </span> -->
        </div>

        <!-- Expenses ratio -->
        <!-- <div class="space-y-1.5">
            <div class="flex justify-between items-center">
                <span class="text-xs text-muted">Dépenses sur revenus</span>
                <span class="text-xs font-medium text-muted">{{ expenseRatio }}%</span>
            </div>
            <div class="h-2 w-full bg-elevated rounded-full overflow-hidden">
                <div
                    class="h-full rounded-full transition-all duration-500"
                    :class="getBarColor(expenseRatio)"
                    :style="{ width: Math.min(expenseRatio, 100) + '%' }"
                />
            </div>
        </div> -->

        <!-- Key metrics -->
        <!-- <div class="grid grid-cols-3 gap-2 pt-2 border-t border-muted">
            <div class="text-center">
                <p class="text-xs text-dimmed mb-0.5">Revenus</p>
                <p class="text-sm font-semibold text-default">{{ formatCurrency(period.snapshot.income) }}</p>
            </div>
            <div class="text-center border-x border-muted">
                <p class="text-xs text-dimmed mb-0.5">Dépenses</p>
                <p class="text-sm font-bold" :class="getStatusColor(expenseRatio)">
                    {{ formatCurrency(expense) }}
                </p>
            </div>
            <div class="text-center">
                <p class="text-xs text-dimmed mb-0.5">Montant libre</p>
                <p class="text-sm font-semibold text-default">{{ formatCurrency((period.freeAmount)) }}</p>
            </div>
        </div> -->

        <!-- Footer -->
        <!-- <div class="flex items-center justify-between">
            <div class="flex items-center gap-1.5 text-xs text-dimmed">
                <UIcon name="i-lucide-target" class="w-3.5 h-3.5" />
                <span>{{ period.savingRateTarget }}% d'épargne · {{ period.wishlistItems.length }} achats</span>
            </div>
            <div class="flex items-center gap-1 opacity-0 group-hover:opacity-100 transition-opacity">
                <UButton
                    v-if="period.state === SpendingPeriodStateType.Draft"
                    variant="ghost"
                    color="neutral"
                    icon="i-lucide-pencil"
                    size="xs"
                    @click="emit('update', period.id)"
                />
                <UButton
                    variant="ghost"
                    color="success"
                    icon="i-lucide-check"
                    size="xs"
                    @click="emit('complete', period.id)"
                />
                <UButton
                    variant="ghost"
                    color="neutral"
                    icon="i-lucide-eye"
                    size="xs"
                    @click="emit('open', period.id)"
                />
            </div>
        </div> -->
    </UiCard>
</template>
