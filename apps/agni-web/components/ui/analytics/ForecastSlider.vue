<script setup lang="ts">
const props = withDefaults(
    defineProps<{
        label: string,
        maxEditable?: boolean
    }>(),
    {
        maxEditable: false
    }
) 

const model = defineModel<{
    amount: number
    maxAmount: number
}>()


function clampAmount() {
    if (!model.value) return

    model.value.amount = Math.min(model.value.amount, model.value.maxAmount)
}
</script>

<template>
    <div>
        <label class="text-sm text-neutral-500">{{ label }}</label>

        <div v-if="model" class="flex items-center gap-2">
            <USlider
                v-model="model.amount"
                size="xs"
                :min="0"
                :max="model.maxAmount"
                :step="0.01"
                :aria-label="`forcast-slide-${label}`"
            />

            <UiDollarInput 
                v-model="model.maxAmount"
                :is-editable="maxEditable"
                class="w-35 shrink-0"
                :aria-label="`maxAmount-${label}`"
                @change="clampAmount"
            />
        </div>
    </div>
</template>