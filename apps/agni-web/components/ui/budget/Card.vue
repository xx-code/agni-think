<script setup lang="ts">
import type { DropdownMenuItem } from '@nuxt/ui';
import type { BudgetCard } from '~/types/ui/budget';

const props = withDefaults(defineProps<{
    budget: BudgetCard
    isArchived?: boolean
}>(), {
    isArchived: false
})

const emit = defineEmits<{
    update: [id: string]
    delete: [id: string]
    archive: [id: string, archive: boolean]
}>()

const percEv = computed(() => roundNumber(computePercentage(props.budget.target, props.budget.balance, false))) 

const isClosed = computed(() => {
    if (props.budget.dueDate.getTime() < (new Date()).getTime() && (props.budget.repeater === undefined || props.budget.repeater === null))
        return true

    return false
})

const budgetColorMap = computed(() => {
    if (props.budget.balance > props.budget.target)
        return { textColor: 'text-error', progressColor: 'bg-error', bgColor: 'color-mix(in srgb, var(--ui-error) 10%, transparent)', title: 'depasse'}
    else if (percEv.value === 100)
        return { textColor: 'text-warning', progressColor: 'bg-warning', bgColor: 'color-mix(in srgb, var(--ui-warning) 10%, transparent)', title: 'atteint'}

    return { textColor: 'text-success', progressColor: 'bg-success', bgColor: 'color-mix(in srgb, var(--ui-success) 10%, transparent)', title: ''}
})

const actionItems = computed<DropdownMenuItem[][]>(() => [
    [
        {
            class: 'items-center',
            label: 'Modifier',
            icon: 'i-lucide-square-pen',
            onSelect: () => emit('update', props.budget.id)
        },
    ],
    [
        {
            class: 'items-center',
            label: props.isArchived ? 'Désarchiver' : 'Archiver',
            icon: props.isArchived ? 'i-lucide-archive-restore' : 'i-lucide-archive',
            color: 'warning',
            onSelect: () => emit('archive', props.budget.id, !props.isArchived)
        },
        {
            class: 'items-center',
            label: 'Supprimer',
            icon: 'i-lucide-trash',
            color: 'error',
            onSelect: () => emit('delete', props.budget.id)
        }
    ]
])
</script>

<template>
    <UiCard :class="['cursor-pointer',
            percEv > 100 ? 'shadow-error/20' : ''
        ]">
        <div class="flex items-start gap-1 mb-4">
            <h3 class="flex-1 truncate min-w-0 font-bold text-lg" :title="budget.title">{{ budget.title }}</h3>
            <span
                :class="`px-2.5 py-1 font-medium text-[0.70rem] ${budgetColorMap.textColor} rounded-full`" 
                :style="{backgroundColor: budgetColorMap.bgColor}">{{ percEv }}% {{ budgetColorMap.title }}</span>
            <UDropdownMenu :items="actionItems" >
                <UButton 
                    @click.stop
                    icon="i-lucide-ellipsis-vertical"
                    variant="ghost"
                    color="neutral"
                />
            </UDropdownMenu> 
        </div>

        <div>
            <h6 class="text-xs font-semibold text-muted">Restant</h6>
            <UiCardProgress 
                class="mb-2"
                :balance="budget.balance"
                :target-amount="budget.target"
                :balance-color="budgetColorMap.textColor"
                :progress-color="budgetColorMap.progressColor"
                :show-percentage="false"
                :show-balance-remain="true"
            />
            <div class="flex items-center justify-between font-semibold text-sm">
                <div class="flex items-center text-muted">
                    <UIcon name="i-lucide-credit-card" />
                    <span class="ml-1">Depense</span>
                </div>
                <h6>{{ formatCurrency(budget.balance)  }}</h6>
            </div>
        </div>

        <USeparator class="w-full my-4"/>

        <div class="flex items-center justify-between text-sm font-semibold">
            <div class="flex items-center">
                <UIcon :name="budget.repeater ? 'i-lucide-refresh-cw' : 'i-lucide-calendar-range'" />
                <span class="ml-1">{{ budget.repeater ? 'Reprend le ' : 'Termine le ' }}</span>
                <span class="ml-1">{{ formatDate(budget.dueDate) }}<span class="text-dimmed" v-if="isClosed">
                   {{ (budget.dueDate.getTime() < (new Date()).getTime()) ? ' (deja passe)' : ` (dans ${getDaysRemaining(budget.dueDate)} jours)`}}
                </span> </span>
            </div>
            
            <UKbd v-if="isClosed">Cloturer</UKbd>
        </div>

    </UiCard>
</template>