<script setup lang="ts">
import AsyncView from '~/components/AsyncView.vue'

defineProps<{
    title: string
    isLoading: boolean
    total: number
    percentage: number
    color: string
}>()

const model = defineModel<{
    id?: string
    description: string
    amount: number
    maxAmount: number
}[]>()

const isOpen = ref(true)

const NAME_NEW = 'Additionnel'

function addItem() {
    let totalValues = 0 
    if (model.value)
        totalValues = model.value.length

    model.value = [
        ...(model.value ?? []),
        {id: `${totalValues + 1}`, description: `${NAME_NEW}-${totalValues + 1}`, amount: 0, maxAmount: 100 }
    ]
}

function removeItem(id?: string) {
    if (!id)
        return 

    model.value = model.value?.filter(item => item.id !== id)
}
</script>

<template>
    <section class="space-y-3">
        <UiAnalyticsTotalSection
            v-model="isOpen"
            :title="title"
            :percentage="percentage"
            :color="color"
            :total="total"
        />

        <div v-show="isOpen" class="space-y-3">
            <AsyncView :loading="isLoading" :empty="!model?.length">
                <div class="grid grid-cols-1 gap-x-6 gap-y-3 sm:grid-cols-2">
                    <div
                        v-for="(value, index) in model"
                        :key="`${index}-${value.description}`"
                        class="flex items-end gap-1"
                    >
                        <UiAnalyticsForecastSlider
                            class="min-w-0 flex-1"
                            :label="value.description"
                            :model-value="value"
                            :max-editable="value.id !== undefined"
                        />

                        <UButton
                            v-if="value.description.includes(NAME_NEW)"
                            icon="i-lucide-trash-2"
                            color="neutral"
                            variant="ghost"
                            size="sm"
                            aria-label="Retirer le montant additionnel"
                            @click="removeItem(value.id)"
                        />
                    </div>
                </div>

                <template #loading>
                    <div class="py-4 text-center text-sm text-neutral-500">Chargement…</div>
                </template>

                <template #empty-state>
                    <p class="py-4 text-center text-sm text-neutral-500">
                        Aucun élément pour cette période.
                    </p>
                </template>
            </AsyncView>

            <UButton
                label="Ajouter un montant"
                icon="i-lucide-plus"
                color="neutral"
                variant="ghost"
                size="sm"
                block
                class="border border-dashed border-neutral-300"
                :disabled="isLoading"
                @click="addItem"
            />
        </div>
    </section>
</template>