<script setup lang="ts">
import type { AdjustedPrecentage } from './index.vue';

const props = withDefaults(
    defineProps<{
        value: AdjustedPrecentage 
        computeContribution?: boolean
    }>(),
    { computeContribution: false }
) 

const segments = computed(() => {
    const p = props.value

    let segs = [
        { label: 'Dépenses fixes', value: p.fixSpend, color: p.fixColor },
        { label: 'Budgets', value: p.budgetSpend, color: p.budgetColor },
        { label: 'Dépenses variables', value: p.variableSpend, color: p.variableColor },
        { label: 'Contributions', value: p.contributionSpend, color: p.contributionColor },
        { label: 'Montants gelés', value: p.freezeSpend, color: p.freezeColor }
    ].filter(s => s.value > 0)

    if (!props.computeContribution)
        segs = segs.filter(i => i.label != 'Contributions')

    return segs
})

</script>

<template>
    <div class="space-y-2">
        <p class="text-sm text-neutral-800">Répartition des postes de dépenses</p>

        <div class="flex h-4 w-full overflow-hidden rounded-full bg-neutral-200" title="revenu">
            <div
                v-for="segment in segments"
                :key="segment.label"
                :class="segment.color"
                :style="{ width: `${segment.value}%` }"
                :title="`${segment.label} : ${segment.value.toFixed(1)} %`"
            />
        </div>
    </div>
</template>