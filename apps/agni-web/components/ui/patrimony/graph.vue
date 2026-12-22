<script setup lang="ts">
import { UiCard } from '#components';
import { withPaletteAlpha } from '~/utils/palette'

const palette = usePalette()

const { 
    netWorthDates, 
    netWorthEvolutions,
    assetLabels,
    assetAmounts,
    liabilityAmounts,
    liabilityLabels
} = defineProps<{
    netWorthDates: Date[]
    netWorthEvolutions: number[]
    assetLabels: string[]
    assetAmounts: number[]
    liabilityLabels: string[]
    liabilityAmounts: number[]
}>()

const evolutionOptionChart = computed(() => ({
    responsive: true,
    maintainAspectRatio: false,
    interaction: { intersect: false, mode: 'index' },
    plugins: {
        colors: { forceOverride: true},
        legend: { display: false },
        tooltip: {
            enabled: true,
            displayColors: false,
            callbacks: {
            label: (ctx:any) => formatCurrency(ctx.parsed.y),
            title: () => ''
            }
        }
    },
    scales: {
        y: { display: false, grace: '15%' },       // pas d'axe — c'est une sparkline
    },
    elements: {
      line: { borderJoinStyle: 'round' }
    } 
}))


const evolutionDataChart = computed(() => {
    const ctx = document.createElement('canvas').getContext('2d')!
    const gradient = ctx.createLinearGradient(0, 0, 0, 200)
    gradient.addColorStop(0, withPaletteAlpha(palette.value.primary, 0.15))
    gradient.addColorStop(1, withPaletteAlpha(palette.value.primary, 0))
    return {
        labels: netWorthDates.map(i => formatDate(i)),
        datasets: [{
            data: netWorthEvolutions,
            borderColor: palette.value.primary,
            borderWidth: 2,
            backgroundColor: gradient,
            fill: true,
            tension: 0.4,
            pointRadius: 0,
            pointHoverRadius: 5,
            pointHoverBackgroundColor: palette.value.primary,
            pointHitRadius: 10,
        }]
    }
})

const repartitionOptionChart = computed(() => ({
    responsive: true,
    maintainAspectRatio: false,
    cutout: '72%',              // donut plus fin et moderne (défaut ~50%)
    plugins: {
        legend: { display: false },   // on fait notre propre légende en HTML (voir plus bas)
        tooltip: {
            callbacks: {
                label: (ctx: any) => `${ctx.label}: ${formatCurrency(ctx.parsed)}`
            }
        }
    },
    elements: {
        arc: {
            borderWidth: 3,
            borderColor: palette.value.bg,   // séparation nette entre segments
            hoverOffset: 8            // effet "pop" léger au survol
        }
    }
}))

const assetColors = computed(() => generateShades(assetLabels.length, palette.value.primary))
const liabilityColors = computed(() => generateShades(liabilityLabels.length, palette.value.error))

const repartitionAssetDataChart = computed(() => ({
    labels: assetLabels,
    datasets: [{ data: assetAmounts, backgroundColor: assetColors.value, borderColor: palette.value.bg, borderWidth: 3 }]
}))

const repartitionLiabilityDataChart = computed(() => ({
    labels: liabilityLabels,
    datasets: [{
        data: liabilityAmounts,
        backgroundColor: liabilityColors.value, borderColor: palette.value.bg, borderWidth: 3
    }]
}))

</script>

<template>
    <div class="flex flex-col gap-5">
        <UiCard>
            <h2 class="text-sm text-muted mb-1">Évolution du patrimoine</h2>
            <div class="h-40 mt-5">
                <LineChart :data="evolutionDataChart" :options="evolutionOptionChart" />
            </div>
        </UiCard>

        <div class="grid md:grid-cols-2 grid-cols-1 gap-5 flex-wrap w-full">
            <UiCard>
                <div class="mb-4 ">
                    <h2 class="font-semibold text-xl">Actifs</h2>
                    <h6>
                        {{ 
                            formatCurrency(assetAmounts.reduce((prev, curr) => prev += curr, 0)) 
                        }}
                    </h6>
                </div> 
                <div class="h-40 max-w-40 mx-auto">
                    <DoughnutChart 
                        :data="repartitionAssetDataChart" 
                        :options="repartitionOptionChart"
                    />
                </div>
                <div class="flex flex-col gap-1.5 mt-4">
                    <div v-for="(label, i) in assetLabels" :key="label" class="flex items-center gap-2 text-sm text-toned">
                        <span class="w-2 h-2 rounded-full shrink-0" :style="{ background: assetColors[i] }" />
                        {{ label }} · {{ formatCurrency(assetAmounts[i]!) }}
                    </div>
                </div>
            </UiCard> 

            <UiCard>
                <div class="mb-4 ">
                    <h2 class="font-semibold text-xl">Passifs</h2>
                    <h6>
                        {{ 
                            formatCurrency(liabilityAmounts.reduce((prev, curr) => prev += curr, 0)) 
                        }}
                    </h6>
                </div>
                
                <div class="h-40 max-w-40 mx-auto">
                    <DoughnutChart 
                        :data="repartitionLiabilityDataChart" 
                        :options="repartitionOptionChart"
                    />
                </div>
                
                <div class="flex flex-col gap-1.5 mt-4">
                    <div v-for="(label, i) in liabilityLabels" :key="label" class="flex items-center gap-2 text-sm text-toned">
                        <span class="w-2 h-2 rounded-full shrink-0" :style="{ background: liabilityColors[i] }" />
                        {{ label }} · {{ formatCurrency(liabilityAmounts[i]!) }}
                    </div>
                </div>
            </UiCard> 
        </div> 
    </div>
</template>