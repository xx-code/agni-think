<script setup lang="ts">
import { reactive } from "vue";
import type { FormError, FormSubmitEvent } from '@nuxt/ui';
import { CalendarDate, DateFormatter, getLocalTimeZone } from '@internationalized/date';
import type { EditIncomeSourceType, IncomeSourceType } from '~/types/ui/incomeSource';
import type { GetInternalTypeResponse } from '~/types/api/internal';
import type { CreatedRequest, ListResponse } from '~/types/api';
import type { GetAccountResponse } from '~/types/api/account';
import { listAccountsToListAccount } from '~/mappers/account';
import { ApiLinkBuilder } from '~/utils/ApiLinkBuilder';
import { API_ROUTES } from '~/shared/routes';
import type { GetCategoryResponse, QueryFilterCategoryRequest } from "~/types/api/category";
import { listCategoriesResponseToListCategories } from "~/mappers/category";

const { incomeSource } = defineProps<{
    incomeSource?: IncomeSourceType
}>();

const emit = defineEmits<{
    (e: 'close', close: boolean): void
}>();

const toast = useToast()
const isSubmitting = ref(false)

const { data: utils } = useAsyncData('principle-types', async () => {
    const res = await Promise.all([
        ApiLinkBuilder.route<GetInternalTypeResponse[]>(API_ROUTES.INTERNALS.INCOME_SOURCE_FREQUENCY_TYPE).execute(),
        ApiLinkBuilder.route<GetInternalTypeResponse[]>(API_ROUTES.INTERNALS.INCOME_SOURCE_TYPE).execute(),
        ApiLinkBuilder.route<ListResponse<GetAccountResponse>>(API_ROUTES.ACCOUNTS.GET_ACCOUNTS)
            .query({ offset: 0, limit: 0, queryAll: true })
            .mapper(listAccountsToListAccount)
            .execute(),
        ApiLinkBuilder.route<ListResponse<GetCategoryResponse>>(API_ROUTES.CATEGORIES.GET_CATEGORIES)
            .query({ offset: 0, limit: 0, queryAll: true, isArchived: false, isSystem: false } as QueryFilterCategoryRequest)
            .mapper(listCategoriesResponseToListCategories)
            .execute()
    ])

    return {
        incomeSourceFrequencyTypes: res[0],
        incomeSourceTypes: res[1],
        accounts: res[2],
        categories: res[3].items
    }
})

function validate(state: Partial<EditIncomeSourceType>): FormError[] {
    const errors = []

    if (!state.title) errors.push({ name: 'title', message: 'Required' })
    if (!state.type) errors.push({ name: 'type', message: 'Required' })
    if (!state.payFrequencyType) errors.push({ name: 'payFrequencyType', message: 'Required' })
    
    if (!state.reliabilityLevel) errors.push({ name: 'reliabilityLevel', message: 'Required' })
    if (state.reliabilityLevel !== undefined) {
        if (state.reliabilityLevel < 1 || state.reliabilityLevel > 100)
            errors.push({ name: 'reliabilityLevel', message: 'reliability level must be between 1 to 100' })
    }

    if (!startDate.value) errors.push({ name: 'startDate', message: 'Required' })

    if (state.annualGrossAmount !== undefined) 
        if (state.annualGrossAmount < 0)
            errors.push({ name: 'annualGrossAmount', message: 'Annual gross amount' })

    if (!state.taxRate) errors.push({ name: 'taxRate', message: 'Required' })
    if (state.taxRate !== undefined) {
        if (state.taxRate < 0)
            errors.push({ name: 'taxRate', message: 'Tax rate must be positive' })
    }

    if (!state.otherRate) errors.push({ name: 'otherRate', message: 'Required' })
    if (state.otherRate !== undefined) {
        if (state.otherRate < 0)
            errors.push({ name: 'otherRate', message: 'Other rate must be positive' })
    }

    if (state.linkedAccountId && state.invoiceIncomeCategoryId == undefined) {
        errors.push({ name: 'invoiceIncomeCategoryId', message: 'You have to select an invoice categoryId for income source when select link'})
    }

  return errors
}

let rawStartDate = incomeSource ? incomeSource.startDate : new Date()
const startDate = shallowRef(new CalendarDate(rawStartDate.getFullYear(), rawStartDate.getMonth() + 1, rawStartDate.getDate()))

let rawEndDate = incomeSource ? incomeSource.endDate : undefined
const endDate = rawEndDate !== undefined ? shallowRef(new CalendarDate(rawEndDate.getFullYear(), rawEndDate.getMonth() + 1, rawEndDate.getDate())) : shallowRef()

const df = new DateFormatter('en-Us', {
    dateStyle: 'medium'
});


const form = reactive<Partial<EditIncomeSourceType>>({
    title: incomeSource?.title,
    otherRate: incomeSource?.otherRate,
    invoiceIncomeCategoryId: incomeSource?.invoiceIncomeCategoryId,
    payFrequencyType: incomeSource?.payFrequencyType,
    reliabilityLevel: incomeSource?.reliabilityLevel,
    taxRate: incomeSource?.taxRate,
    type: incomeSource?.type,
    annualGrossAmount: incomeSource?.annualGrossAmount,
    linkedAccountId: incomeSource?.linkedAccountId
});

async function onSubmit(event: FormSubmitEvent<EditIncomeSourceType>) {
    const data = event.data
    isSubmitting.value = true
    try {
        if (incomeSource) {
            await ApiLinkBuilder.route(API_ROUTES.INCOME_SOURCES.UPDATE_INCOME_SOURCE).params({id: incomeSource.id}).body({
                title: data.title,
                annualGrossAmount: data.annualGrossAmount,
                endDate: endDate.value?.toDate(getLocalTimeZone()).toISOString(),
                linkedAccountId: data.linkedAccountId,
                invoiceIncomeCategoryId: data?.invoiceIncomeCategoryId,
                otherRate: data.otherRate,
                payFrequencyType: data.payFrequencyType,
                reliabilityLevel: data.reliabilityLevel,
                startDate: startDate.value.toDate(getLocalTimeZone()).toISOString(),
                taxRate: data.taxRate,
                type: data.type
            }).execute()
        } else {
            await ApiLinkBuilder.route<CreatedRequest>(API_ROUTES.INCOME_SOURCES.CREATE_INCOME_SOURCE).body({
                title: data.title,
                annualGrossAmount: data.annualGrossAmount,
                endDate: endDate.value?.toDate(getLocalTimeZone()).toISOString(),
                linkedAccountId: data.linkedAccountId,
                invoiceIncomeCategoryId: data?.invoiceIncomeCategoryId,
                otherRate: data.otherRate,
                payFrequencyType: data.payFrequencyType,
                reliabilityLevel: data.reliabilityLevel,
                startDate: startDate.value.toDate(getLocalTimeZone()).toISOString(),
                taxRate: data.taxRate,
                type: data.type
            }).execute()
        }
    } catch(err: any) {
        toast.add({
            title: "Error income source",
            description: err?.message, 
            color: 'error'
        });
    } finally {
        isSubmitting.value = false
    }

    emit('close', true)
}
</script>

<template>
    <UModal title="Edit Source de revenu">
        <template #body>
            <UForm :validate="validate" :state="form" @submit="onSubmit" class=" space-y-4">
                <UFormField label="Titre" name="title">
                    <UInput v-model="form.title" />
                </UFormField>

                <UFormField label="Taxe" name="taxRate">
                    <UInput 
                        type="number"
                        v-model="form.taxRate"  />
                </UFormField>

                <UFormField label="Autre deduction" name="otherRate">
                    <UInput 
                        type="number"
                        v-model="form.otherRate"  />
                </UFormField>

                <UFormField label="Niveau Fiabilite (1-100)" name="reliabilityLevel">
                    <UInput 
                        type="number"
                        v-model="form.reliabilityLevel"  />
                </UFormField>

                <UFormField label="Brut annuel" name="annualGrossAmount">
                    <UInput
                        type="number" 
                        v-model="form.annualGrossAmount" />
                </UFormField>

                <UFormField label="Date de debut" name="startDate">
                    <UPopover>
                        <UButton color="neutral" variant="subtle" icon="i-lucide-calendar" >
                            {{ startDate ? df.format(startDate.toDate(getLocalTimeZone()))  : 'Selectionnez une de debut' }}
                        </UButton>
                        <template #content>
                            <UCalendar v-model="startDate" />
                        </template>
                    </UPopover>
                </UFormField>

                <UFormField label="Date d'echeance" name="dueDate">
                    <UPopover>
                        <UButton color="neutral" variant="subtle" icon="i-lucide-calendar" >
                            {{ endDate ? df.format(endDate.toDate(getLocalTimeZone()))  : 'Selectionnez date de fin' }}
                        </UButton>
                        <template #content>
                            <UCalendar v-model="endDate" />
                        </template>
                    </UPopover>
                </UFormField>

                <UFormField label="Frequence de payment" name="payFrequencyType">
                    <USelect
                        v-if="utils"
                        class="w-full"
                        :items="utils.incomeSourceFrequencyTypes"
                        label-key="value"
                        value-key="id"
                        v-model="form.payFrequencyType" />
                </UFormField>

                <UFormField label="Type de revenu" name="type">
                    <USelect
                        v-if="utils"
                        class="w-full"
                        :items="utils.incomeSourceTypes"
                        label-key="value"
                        value-key="id"
                        v-model="form.type" />
                </UFormField>

                <UFormField label="Compte" name="linkedAccountId" >
                    <USelect
                        v-if="utils"
                        class="w-full"
                        :items="utils.accounts.items.map(i => ({ id: i.id, value: i.title}))"
                        label-key="value"
                        value-key="id"
                        v-model="form.linkedAccountId" />
                </UFormField>

                <UFormField v-if="form.linkedAccountId" label="Category de Facture" name="invoiceIncomeCategoryId">
                    <USelectMenu 
                        v-if="utils"
                        v-model="form.invoiceIncomeCategoryId" 
                        value-key="value"
                        :items="utils.categories.map(i => ({ 
                            value: i.id, 
                            label: i.title,
                            icon: i.icon,
                            color: i.color
                        }))"
                        placeholder="Sélectionner une catégorie"
                    >
                    <template #item="{ item }">
                        <div class="flex items-center gap-2">
                            <div 
                                class="flex items-center justify-center rounded-full"
                                :style="{
                                    background: `${item.color}22`,
                                    width: '24px',
                                    height: '24px',
                                }"
                            >
                                <UIcon 
                                    :name="item.icon" 
                                    class="text-sm"
                                    :style="{ color: item.color }" 
                                />
                            </div>
                            <span>{{ item.label }}</span>
                        </div>
                    </template>
                </USelectMenu>
                </UFormField>
               
                <UFormField>
                    <UButton :label="incomeSource ? 'Mettre à jour' : 'Créer'" type="submit" :loading="isSubmitting" :disabled="isSubmitting"/>
                </UFormField>
            </UForm>
        </template>
    </UModal> 
</template>