<script setup lang="ts">
import type { SpendingPeriod } from '~/types/ui/spending-period';

const { period } = defineProps<{
    period: SpendingPeriod
}>()
</script>

<template>
    <div class="bg-default rounded-2xl shadow-sm border border-muted p-5 space-y-4">
        <div class="flex items-center gap-2">
            <UIcon name="i-lucide-calendar-range" class="w-4 h-4 text-muted" />
            <h2 class="font-semibold text-default">Periode</h2>
            <span class="text-sm text-muted ml-auto">
                {{ formatDate(period.startDate) }} - {{ formatDate(period.endDate) }}
            </span>
        </div>

        <div class="grid grid-cols-2 sm:grid-cols-4 gap-3">
            <div class="rounded-xl bg-default p-3">
                <p class="text-xs text-dimmed mb-0.5">Revenus</p>
                <!-- <p class="text-sm font-semibold text-default">{{ formatCurrency(period.totalExpectedIncome) }}</p> -->
            </div>
            <div class="rounded-xl bg-default p-3">
                <p class="text-xs text-dimmed mb-0.5">Depenses</p>
                <!-- <p class="text-sm font-semibold text-default">{{ formatCurrency(period.totalExpectedExpenses) }}</p> -->
            </div>
            <div class="rounded-xl bg-default p-3">
                <p class="text-xs text-dimmed mb-0.5">Montant libre</p>
                <!-- <p class="text-sm font-semibold text-default">{{ formatCurrency(period.freeAmount) }}</p> -->
            </div>
            <div class="rounded-xl bg-default p-3">
                <p class="text-xs text-dimmed mb-0.5">Epargne visee</p>
                <!-- <p class="text-sm font-semibold text-default">{{ period.savingRateTarget }}%</p> -->
            </div>
        </div>

        <div  class="space-y-2">
            <h3 class="text-sm font-medium text-muted">Achats souhaites</h3>
            <!-- <div
                v-for="(item, index) in period.wishlistItems"
                :key="index"
                class="flex items-center justify-between text-sm border-b border-muted last:border-b-0 py-1.5">
                <span class="text-default">{{ item.description }}</span>
                <span class="font-medium text-default">{{ formatCurrency(item.amount) }}</span>
            </div> -->
        </div>
    </div>
</template>
