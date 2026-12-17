<script setup lang="ts">
const props = withDefaults(
    defineProps<{
        label?: string
        isPercentage?: boolean
        isEditable?: boolean
    }>(),
    { 
        isEditable: true,
        isPercentage: false
    }
) 

const model = defineModel<number>()

const amountText = computed({
    get: () =>
        Math.max(model.value ?? 0, 0)
        .toLocaleString('en-US', { maximumFractionDigits: 0 }),
    set: (value: string) => {
        if (!model.value) return

        const digits = String(value).replace(/\D/g, '')
        model.value = Number(digits)
    }
})

</script>

<template>
    <div>
        <label 
            v-if="label"
            class="text-neutral-500 text-sm"
        >{{ label }}</label>
        <UInput
            v-model="amountText"
            :disabled="!isEditable"
            class="w-full mt-1"
            variant="none"
            type="text"
            inputmode="numeric"
            :ui="{ base: 'rounded-lg bg-neutral-100 text-right tabular-nums' }"
        >
            <template #leading>
                <span class="text-neutral-500">{{ isPercentage ? '%' : '$' }}</span>
            </template>
        </UInput>
    </div>
    
</template>