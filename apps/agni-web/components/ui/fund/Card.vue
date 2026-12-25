<script setup lang="ts">
import type { DropdownMenuItem } from '@nuxt/ui';
import type { FundCard } from '~/types/ui/fund';
import { getClassFundType, getIconFundType, getLabelFundType } from '~/shared/constants/fund';

const { fund } = defineProps<{
    fund: FundCard
}>()

const emit = defineEmits<{
    update: [id: string]
    delete: [id: string]
    increaseAmount: [id: string]
    decreaseAmount: [id: string]
    addGoal: [id: string]
    refresh: [boolean]
}>()

const percEv = computed(() => roundNumber(computePercentage(fund.target, fund.balance))) 

const actionItems = ref<DropdownMenuItem[][]>([
    [
        {
            class: 'items-center',
            label: 'Modifier',
            icon: 'i-lucide-square-pen',
            onSelect: () => emit('update', fund.id)
        },
    ],
    [
        {
            class: 'items-center',
            label: 'Ajouter',
            icon: 'i-lucide-plus',
            color: 'success',
            onSelect: () => emit('increaseAmount', fund.id)
        },
        {
            class: 'items-center',
            label: 'Retirer',
            color: 'warning',
            icon: 'i-lucide-minus',
            onSelect: () => emit('decreaseAmount', fund.id)
        },
    ],
    [
        {
            class: 'items-center',
            label: 'Supprimer',
            icon: 'i-lucide-trash',
            color: 'error',
            onSelect: () => emit('delete', fund.id)
        }
    ]
]) 


</script>

<template>
    <UiFundCardContext :fund-id="fund.id" @refresh="(v) => emit('refresh', v)">
        <UiCard class="cursor-pointer">
            <div class="flex items-start gap-1 mb-4">
                <div class="flex-1 min-w-0">
                    <h3 class="font-bold text-lg truncate" :title="fund.title">{{ fund.title }}</h3>
                    <p class="truncate text-sm text-default tracking-tighter" 
                        :title="fund.description">{{ fund.description }}</p>
                    <span 
                        class="mt-2 inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-[0.70rem] font-medium" 
                        :class="getClassFundType(fund.type)">
                        <UIcon :name="getIconFundType(fund.type)" class="w-3 h-3" />
                        {{ getLabelFundType(fund.type) }}
                    </span>
                </div>
                <span 
                    class="px-2.5 py-1 font-medium text-[0.70rem] text-primary rounded-full" 
                    style="background-color: color-mix(in srgb, var(--ui-primary) 10%, transparent);">{{ percEv }}%</span>
                <UDropdownMenu :items="actionItems" >
                    <UButton 
                        @click.stop
                        icon="i-lucide-ellipsis-vertical"
                        variant="ghost"
                        color="neutral"
                    />
                </UDropdownMenu> 
            </div>

            <UiCardProgress 
                :balance="fund.balance" 
                :target-amount="fund.target" 
                :show-percentage="false"
            />

            <USeparator class="w-full mt-4 mb-2" /> 

            <div class="m-auto flex  items-center">
                <div class="flex-1">
                    <div class="flex text-dimmed text-sm gap-1 items-center p-2" v-if="fund.goalSummary">
                        <UIcon name="i-lucide-flag" />
                        <span>{{ fund.goalSummary.numberGoal }} Jalons</span>
                        <span>·</span>
                        <span>{{ getDaysRemaining(fund.goalSummary.nextDueDate) }} jours</span>
                    </div>
                    <UButton 
                        v-else
                        class="p-2"
                        icon="i-lucide-plus"
                        label="Ajouter un jalon"
                        color="neutral"
                        variant="ghost"
                        @click="emit('addGoal', fund.id)"
                    />
                </div>

                <p class="text-primary text-sm font-semibold">
                    {{ formatCurrency(fund.target - fund.balance) }}
                </p>
            </div>
    
        </UiCard>
    </UiFundCardContext> 
</template>