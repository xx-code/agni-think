<script setup lang="ts">
import type { TotalBalanceBufferIndicator } from '~/types/ui/overview';

const props = defineProps<{
    indicatorBalanceBuffer?: TotalBalanceBufferIndicator
    isLoading: boolean
    totalBalance: number
    disponible: number
    creditUsage: number
    freeze: number
    lock: number
}>()

const bufferStyle = computed(() => {
    const levels = [props.indicatorBalanceBuffer?.level, props.indicatorBalanceBuffer?.estimateLevel]
    const level = levels.includes('error') ? 'error' : levels.includes('warning') ? 'warning' : 'success'

    switch (level) {
        case 'warning':
            return {
                text: 'text-warning',
                title: 'text-warning',
                progress: 'bg-warning',
                icon: 'i-lucide-triangle-alert',
                label: 'Buffer proche'
            }
        case 'error':
            return {
                text: 'text-error',
                title: 'text-error',
                progress: 'bg-error',
                icon: 'i-lucide-triangle-alert',
                label: 'Buffer enfreint'
            }
        default:
            return {
                text: 'text-success',
                title: 'text-success',
                progress: 'bg-success',
                icon: 'i-lucide-shield',
                label: 'Buffer respecté'
            }
    }
})

const isBufferAlert = computed(() => {
    const indicator = props.indicatorBalanceBuffer
    return indicator != undefined && (indicator.isUnderBuffer || indicator.estimateLevel !== 'success')
})

const bufferDifference = computed(() => {
    const diff = props.indicatorBalanceBuffer?.diffBalance ?? 0
    return `${diff >= 0 ? '+' : ''}${formatCurrency(diff)}`
})
</script>

<template>
    <AsyncView 
        :loading="isLoading"
        :empty="false">
        <div class="flex flex-col gap-3">
            <div>
                <div class="flex items-center gap-1.5">
                    <h6 class="text-muted text-sm">Solde total</h6>

                    <UPopover v-if="indicatorBalanceBuffer" :content="{ side: 'bottom' }">
                        <UIcon :name="bufferStyle.icon" class="w-4 h-4 cursor-help" :class="bufferStyle.text" />
                        <template #content>
                            <div class="max-w-64 space-y-1.5 bg-default text-default text-xs p-2.5 rounded-lg">
                                <p class="font-bold" :class="bufferStyle.title">{{ isBufferAlert ? 'Buffer à surveiller' : bufferStyle.label }}</p>
                                <p>{{ indicatorBalanceBuffer.description }}</p>
                                <p>
                                    <span class="font-semibold">Solde actuel {{ formatCurrency(totalBalance) }}</span>
                                    <span class="opacity-70"> · Buffer {{ formatCurrency(indicatorBalanceBuffer.buffer) }}</span>
                                </p>
                                <p class="font-semibold">{{ bufferDifference }}</p>
                                <UProgress
                                    :model-value="indicatorBalanceBuffer.coverage"
                                    :ui="{ indicator: indicatorBalanceBuffer.level === 'success' ? 'bg-success' : indicatorBalanceBuffer.level === 'warning' ? 'bg-warning' : 'bg-error' }"
                                    size="xs"
                                />
                                <p class="font-semibold" :class="indicatorBalanceBuffer.estimateLevel === 'success' ? 'text-success' : indicatorBalanceBuffer.estimateLevel === 'warning' ? 'text-warning' : 'text-error'">
                                    Solde estimé {{ formatCurrency(indicatorBalanceBuffer.projectedBuffer) }}
                                </p>
                                <p>
                                    Marge estimée {{ `${indicatorBalanceBuffer.projectedBufferByBalance >= 0 ? '+' : ''}${formatCurrency(indicatorBalanceBuffer.projectedBufferByBalance)}` }}
                                </p>
                                <UProgress
                                    :model-value="indicatorBalanceBuffer.estimateCoverage"
                                    :ui="{ indicator: indicatorBalanceBuffer.estimateLevel === 'success' ? 'bg-success' : indicatorBalanceBuffer.estimateLevel === 'warning' ? 'bg-warning' : 'bg-error' }"
                                    size="xs"
                                />
                            </div>
                        </template>
                    </UPopover>
                </div>
                <h1 class="text-3xl font-semibold text-primary">{{ formatCurrency(totalBalance) }}</h1>
            </div>
            
            <div class="flex flex-wrap gap-2 text-xs text-dimmed">
                <div class="flex items-center">
                    <Icon name="i-lucide-circle-check" class="text-success" />
                    <span class="ml-1">Disponible</span>
                    <span class="ml-1">{{ formatCurrency(disponible) }}</span>
                </div>

                <div class="flex items-center">
                    <Icon name="i-lucide-snowflake" class="text-info/70" />
                    <span class="ml-1">Gelé</span>
                    <span class="ml-1">{{ formatCurrency(freeze) }}</span>
                </div>

                <div class="flex items-center">
                    <Icon name="i-lucide-lock-keyhole" class="text-muted" />
                    <span class="ml-1">Verrouillé</span>
                    <span class="ml-1">{{ formatCurrency(lock) }}</span>
                </div>

                <div class="flex items-center">
                    <Icon name="i-lucide-lock-keyhole" class="text-muted" />
                    <span class="ml-1">Credit utilisation</span>
                    <span class="ml-1">{{ creditUsage }} %</span>
                </div>
            </div>
        </div>

        <template #loading>
            <UiOverviewAccountSummarySkeleton />
        </template>
    </AsyncView>
    
</template>
