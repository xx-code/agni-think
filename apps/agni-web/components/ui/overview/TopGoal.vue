<script setup lang="ts">
import type { FundCardGoal } from '~/types/ui/fund'

const { isLoading, goals } = defineProps<{
    isLoading: boolean
    goals: FundCardGoal[]
}>()

function goalStatusBadge(goal: FundCardGoal) {
    if (goal.status === 'EXPIRED')
        return { label: 'Expiré', class: 'bg-error/10 text-error', progressColor: 'bg-error' }

    const daysLeft = getDaysRemaining(goal.dueDate)
    if (goal.percentage < 85 && daysLeft < 7)
        return { label: `dans ${daysLeft} j`, class: 'bg-warning/10 text-warning', progressColor: 'bg-warning' }

    return { label: `${daysLeft} j`, class: 'bg-elevated text-toned', progressColor: 'bg-primary' }
}
</script>

<template>
    <AsyncView :loading="isLoading" :empty="goals.length === 0">
        <div class="flex flex-col gap-3">
            <h1 class="text-primary text-lg font-bold">Top but</h1>
            <div class="flex flex-col gap-4 bg-elevated p-5 rounded-3xl">
                <div v-for="goal in goals" :key="goal.id" class="flex flex-col gap-1.5">
                    <div class="flex items-center justify-between">
                        <h3 class="font-semibold">{{ goal.title }}</h3>
                        <span
                            class="px-2 py-0.5 rounded-full text-[11px] font-medium"
                            :class="goalStatusBadge(goal).class"
                        >
                            {{ goalStatusBadge(goal).label }}
                        </span>
                    </div>
                    <div class="flex items-center justify-between text-xs text-muted">
                        <span>{{ formatCurrency(goal.currentBalance) }} / {{ formatCurrency(goal.targetAmount) }}</span>
                        <span class="font-semibold">{{ roundNumber(goal.percentage) }}%</span>
                    </div>
                    <UProgress
                        :model-value="goal.percentage"
                        :ui="{ indicator: goalStatusBadge(goal).progressColor }"
                        size="sm"
                    />
                </div>
            </div>
        </div>

        <template #loading>
            <UiOverviewTopGoalSkeleton />
        </template>

        <template #empty-state>
            <div class="flex flex-col gap-3">
                <h1 class="text-primary text-lg font-bold">Top but</h1>
                <div class="flex justify-center p-4">
                    <div class="text-center">
                        <UIcon name="i-lucide-target" />
                        <p class="text-muted font-semibold text-sm">Aucun objectif pour l'instant</p>
                    </div>
                </div>
            </div>
        </template>
    </AsyncView>
</template>
