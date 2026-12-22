<script setup lang="ts">
import type { SpendingPeriodSnapshot } from '~/types/ui/spending-period';

const { snapshot } = defineProps<{
    snapshot: SpendingPeriodSnapshot
}>()

const lines = computed(() => {
    return [
        { title: 'Revenus', amount: snapshot.income, icon: 'i-lucide-trending-up' },
        { title: 'Depenses fixes', amount: snapshot.fixExpenses, icon: 'i-lucide-receipt' },
        { title: 'Depenses variables', amount: snapshot.variableExpenses, icon: 'i-lucide-repeat' },
        { title: 'Budgets', amount: snapshot.budgetExpenses, icon: 'i-lucide-wallet' }
    ]
})

const totalExpenses = computed(() => {
    return snapshot.fixExpenses + snapshot.variableExpenses + snapshot.budgetExpenses
})

const balance = computed(() => {
    return snapshot.income - totalExpenses.value
})
</script>

<template>
    <div class="bg-default rounded-2xl shadow-sm border border-muted p-5 space-y-4">
        <div class="flex items-center gap-2">
            <UIcon name="i-lucide-camera" class="w-4 h-4 text-muted" />
            <h2 class="font-semibold text-default">Snapshot de la periode</h2>
        </div>

        <div class="grid grid-cols-2 gap-3">
            <div class="rounded-xl bg-success/10 p-3">
                <p class="text-xs text-success mb-0.5">Revenus</p>
                <p class="text-sm font-semibold text-success">{{ formatCurrency(snapshot.income) }}</p>
            </div>
            <div class="rounded-xl bg-error/10 p-3">
                <p class="text-xs text-error mb-0.5">Depenses</p>
                <p class="text-sm font-semibold text-error">{{ formatCurrency(totalExpenses) }}</p>
            </div>
            <div class="rounded-xl bg-info/10 p-3">
                <p class="text-xs text-info mb-0.5">Epargne</p>
                <p class="text-sm font-semibold text-info">{{ formatCurrency(snapshot.saving) }}</p>
            </div>
            <div class="rounded-xl bg-default p-3">
                <p class="text-xs text-dimmed mb-0.5">Solde</p>
                <p class="text-sm font-semibold text-default">{{ formatCurrency(balance) }}</p>
            </div>
        </div>

        <div class="space-y-2">
            <div
                v-for="line in lines"
                :key="line.title"
                class="flex items-center justify-between text-sm border-b border-muted last:border-b-0 py-1.5">
                <span class="flex items-center gap-2 text-default">
                    <UIcon :name="line.icon" class="w-3.5 h-3.5 text-dimmed" />
                    {{ line.title }}
                </span>
                <span class="font-medium text-default">{{ formatCurrency(line.amount) }}</span>
            </div>
        </div>
    </div>
</template>
