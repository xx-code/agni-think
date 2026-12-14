<script setup lang="ts">
import type { FormError, FormSubmitEvent } from '#ui/types';
import { API_ROUTES } from '~/shared/routes';
import type { CreatedRequest } from '~/types/api';
import type { DeductionType, EditDeduction } from '~/types/ui/deduction';

const { deductionType } = defineProps<{
    deductionType?: DeductionType
}>();

const emit = defineEmits<{
    (e: 'close', refresh: boolean): void
}>();

const toast = useToast()
const isSubmitting = ref(false)

const form = reactive<Partial<EditDeduction>>({
    title: deductionType?.title || undefined,
    description: deductionType?.description || undefined,
    base: deductionType?.base || undefined,
    mode: deductionType?.mode || undefined
})

function validation(state: Partial<EditDeduction>): FormError[]  {
    const errors: FormError[] = []
    if (!state.title)
        errors.push({ name: 'title', message: 'Vous devez mettre un titre'})

    if (!state.base)
        errors.push({ name: 'base', message: 'Vous devez selectionn une base'})
    
    if (!state.mode)
        errors.push({ name: 'mode', message: 'Vous devez selectionner un mode'})


    return errors
}

async function onSubmit(event: FormSubmitEvent<EditDeduction>) {
    const data = event.data;
    isSubmitting.value = true
    try {
        if(deductionType) {
            await ApiLinkBuilder.route(API_ROUTES.DEDUCTIONS.UPDATE_DEDUCTION).params({id: deductionType.id}).body({
                description: data.description,
                title: data.title
            }).execute();
        } else {
            await ApiLinkBuilder.route<CreatedRequest>(API_ROUTES.DEDUCTIONS.CREATE_DEDUCTION).body({
                title: data.title,
                description: data.description,
                mode: data.mode,
                base: data.base
            }).execute();
        }
    } catch(err) {
        toast.add({
            title: "Error Deduction type",
            description:`Error while submit deduction type`, 
            color: 'error'
        });
    } finally {
        isSubmitting.value = false
    }

    emit('close', true);
}

</script>

<template>
    <UModal title="Edit DeductionType">
        <template #body>
            <UForm :state="form" :validate="validation" @submit="onSubmit" class=" space-y-4">
                <UFormField label="Nom" name="title">
                    <UInput v-model="form.title" />
                </UFormField>

                <UFormField label="Description" name="description">
                    <UInput v-model="form.description" />
                </UFormField>

                <UFormField label="Base" name="base">
                    <USelectMenu 
                        :disabled="deductionType !== undefined"
                        :items="[{label: 'SubTotal', value: 'Subtotal'}, {label: 'Total', value: 'Total'}]"
                        class="w-full"
                        value-key="value"
                        v-model="form.base"
                    />
                </UFormField>

                <UFormField label="Mode" name="mode">
                    <USelectMenu 
                        :disabled="deductionType !== undefined"
                        :items="[{label: 'Flat', value: 'Flat'}, {label: 'Rate', value: 'Rate'}]"
                        class="w-full"
                        value-key="value"
                        v-model="form.mode"
                    />
                </UFormField>

                
                <UFormField>
                    <UButton :label="deductionType ? 'Mettre à jour' : 'Créer'" type="submit" :loading="isSubmitting" :disabled="isSubmitting"/>
                </UFormField>
            </UForm>
        </template>
    </UModal>
</template>