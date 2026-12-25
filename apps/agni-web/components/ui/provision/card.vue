<script setup lang="ts">
import { DepreciateType, ProvisionType } from '~/shared/constants/provision';
import type { ProvisionCard } from '~/types/ui/provision';


const { data } = defineProps<{
    data: ProvisionCard
}>()

const emit = defineEmits<{
    update: [id: string]
    delete: [id: string]
}>()

function getBarColor(percent: number): string {
    if (percent >= 100) return 'bg-accented'
    if (percent >= 75) return 'bg-error/20'
    if (percent >= 40) return 'bg-warning/20'
    return 'bg-success/20'
}

function getStatusColor(percent: number): string {
    if (percent >= 100) return 'text-dimmed'
    if (percent >= 75) return 'text-error'
    if (percent >= 40) return 'text-warning'
    return 'text-success'
}
// class="group relative flex flex-col gap-4 p-5 bg-default border border-muted rounded-2xl shadow-sm hover:shadow-md transition-all duration-200 hover:-translate-y-0.5"
</script>
<template>
    <UiCard class="group relative flex flex-col gap-4">
        <!-- Card header -->
        <div class="flex items-start justify-between gap-2">
            <div class="flex items-center gap-3 min-w-0">
                <div class="flex items-center justify-center w-10 h-10 shrink-0 rounded-xl bg-default">
                    <UIcon name="i-lucide-box" class="w-5 h-5 text-toned" />
                </div>
                <div class="min-w-0">
                    <h3 class="font-bold text-default leading-tight truncate">{{ data.title }}</h3>
                    <p class="text-xs text-dimmed">Acquis {{ formatDate(data.acquisitionDate) }}</p>
                </div>
            </div>

            <!-- Status badge -->
            <span
                class="shrink-0 inline-flex items-center px-2 py-0.5 rounded-full text-xs font-semibold"
                :class="{
                    'bg-elevated text-muted':  data.amortizationPercent >= 100,
                    'bg-error/10 text-error': data.amortizationPercent >= 75 && data.amortizationPercent < 100,
                    'bg-warning/10 text-warning': data.amortizationPercent >= 40 && data.amortizationPercent < 75,
                    'bg-success/10 text-success': data.amortizationPercent < 40,
                }"
            >
                <span v-if="data.amortizationPercent >= 100">Amorti</span>
                <span v-else>{{ data.amortizationPercent }}%</span>
            </span>
        </div>

        <!-- Amortization progress bar -->
        <div class="space-y-1.5">
            <div class="flex justify-between items-center">
                <span class="text-xs text-muted">Amortissement</span>
                <span class="text-xs font-medium text-muted">
                    <template v-if="data.remainingMonths > 0">
                        {{ data.remainingMonths }} mois restants
                    </template>
                    <template v-else>
                        Durée de vie atteinte
                    </template>
                </span>
            </div>
            <div class="h-2 w-full bg-elevated rounded-full overflow-hidden">
                <div
                    class="h-full rounded-full transition-all duration-500"
                    :class="getBarColor(data.amortizationPercent)"
                    :style="{ width: data.amortizationPercent + '%' }"
                />
            </div>
        </div>

        <!-- Key metrics -->
        <div class="grid grid-cols-3 gap-2 pt-2 border-t border-muted">
            <div class="text-center">
                <p class="text-xs text-dimmed mb-0.5">Valeur initiale</p>
                <p class="text-sm font-semibold text-default">{{ formatCurrency(data.costHT) }}</p>
                <p class="text-[11px] font-mono text-default" v-if="data.costHT != data.costTTC">{{ formatCurrency(data.costTTC) }} - TTC </p>
            </div>
            <div class="text-center border-x border-muted">
                <p class="text-xs text-dimmed mb-0.5">Valeur actuelle</p>
                <p class="text-sm font-bold" :class="getStatusColor(data.amortizationPercent)">
                    {{ formatCurrency(data.residualValue) }}
                </p>
            </div>
            <div v-if="data.type == ProvisionType.DepreciateLoan" class="text-center">
                <p class="text-xs text-dimmed mb-0.5">Mensualité</p>
                <p class="text-sm font-semibold text-default">{{ formatCurrency(data.monthlyPayment) }}</p>
            </div>
            <div v-else class="text-center">
                <p class="text-xs text-dimmed mb-0.5">Coût de détention mensuel</p>
                <p class="text-sm font-semibold text-default">{{ formatCurrency(data.costByMonth) }}</p>
            </div>
        </div>

        <!-- Footer -->
        <div class="flex items-center justify-between">
            <div class="flex items-center gap-1.5 text-xs text-dimmed">
                <UIcon name="i-lucide-clock" class="w-3.5 h-3.5" />
                <span>{{ data.expectedLifespanMonth }} mois </span>
            </div>
            <div class="flex items-center gap-1 opacity-0 group-hover:opacity-100 transition-opacity">
                <UButton
                    variant="ghost"
                    color="neutral"
                    icon="i-lucide-pencil"
                    size="xs"
                    @click="emit('update', data.id)"
                />
                <UButton
                    variant="ghost"
                    color="error"
                    icon="i-lucide-trash-2"
                    size="xs"
                    @click="emit('delete', data.id)"
                />
            </div>
        </div>
    </UiCard>
</template>