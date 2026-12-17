<script setup lang="ts">
const props = defineProps<{
    totalExpense: number
    remain: number
    saving: number
}>()
</script>

<template>
    <div class="grid grid-cols-5">
        <UiAnalyticsHeadForecastTitle  
            title="Total des depenses & epargnes"
            :amount="totalExpense"
        />

        <USeparator orientation="vertical" />

        <UiAnalyticsHeadForecastTitle  
            title="Surplus degage"
            :amount="remain"
            :color-indicator="true"
        />

        <USeparator orientation="vertical" />

        <UiAnalyticsHeadForecastTitle  
            title="Taux d'epargne"
            :amount="saving"
        />
    </div>
</template>