<script setup lang="ts">
import * as z from 'zod';
import type { FormSubmitEvent } from '@nuxt/ui';
import type { AccountWithDetailType } from '~/types/ui/account';
import { CalendarDate, DateFormatter, getLocalTimeZone } from '@internationalized/date';
import type { GetAccountTypeResponse, GetContributionTypeResponse, GetManagementTypeResponse } from '~/types/api/internal';
import { ApiLinkBuilder } from '~/utils/ApiLinkBuilder';
import { API_ROUTES } from '~/shared/routes';
import type { CreateAccountRequest } from '~/types/api/account';
import type { CreatedRequest } from '~/types/api';

const { accountId, initData } = defineProps<{
    accountId?: string
    initData?: AccountWithDetailType
}>();

const emit = defineEmits<{
    (e: 'close', accountId?: string): void
}>(); 

const toast = useToast()
const isLoading = ref(false)

const { data: utils } = useAsyncData('utils+edit-account', async () => {
    const [accountTypes, managementTypes, contributionTypes] = await Promise.all(
        [ 
            ApiLinkBuilder.route<GetAccountTypeResponse[]>(API_ROUTES.INTERNALS.ACCOUNT_TYPE).execute(),
            ApiLinkBuilder.route<GetManagementTypeResponse[]>(API_ROUTES.INTERNALS.MANAGEMENT_ACCOUNT_TYPE).execute(),
            ApiLinkBuilder.route<GetContributionTypeResponse[]>(API_ROUTES.INTERNALS.CONTRIBUTION_TYPE).execute()
        ]
    )

    return {
        accountTypes,
        managementTypes,
        contributionTypes
    } 
})

const schema = z.object({
    accountName: z.string().nonempty('Le nom du compte est vide'),
    Account: z.string().nonempty('Vous devez selection un type de compte'),
    color: z.string().nonempty('Vous devez ajouter une couleur')
})

type Schema = z.output<typeof schema>

const form = reactive({
    accountName: initData?.title ?? '',
    color: initData?.color ?? '',
    Account: initData?.type ?? '',
    managementType: initData?.detail?.detailForBroking?.managementType,
    contributionType: initData?.detail?.detailForBroking?.contributionType,
    creditLimit: initData?.detail?.detailForCreditCard?.creditCardLimit ?? 0,
})

const df = new DateFormatter('en-Us', {
    dateStyle: 'medium'
});
const invoiceRawDate: Date | undefined = initData?.detail?.detailForCreditCard?.nextInvoicePayment ?? new Date()
const invoiceDate = shallowRef(invoiceRawDate ? new CalendarDate(invoiceRawDate.getFullYear(), invoiceRawDate.getMonth() + 1, invoiceRawDate.getDate()) : undefined)


async function onSubmit(event: FormSubmitEvent<Schema>) {
    const data = event.data
    isLoading.value = true
    try {
        const request: CreateAccountRequest = {
            title: data.accountName,
            type: data.Account,
            color: data.color,
            detail: {
                contributionType: form.contributionType,
                managementAccount: form.managementType,
                creditLimit: form.creditLimit,
                invoiceDate: invoiceDate.value?.toDate(getLocalTimeZone()).toISOString()
            }
        }

        let savedAccountId = accountId
        if (accountId) {
            await ApiLinkBuilder
                .route(API_ROUTES.ACCOUNTS.UPDATE_ACCOUNT)
                .params({ id: accountId })
                .body(request)
                .execute()
        } else {
            const response = await ApiLinkBuilder
                .route<CreatedRequest>(API_ROUTES.ACCOUNTS.CREATE_ACCOUNT)
                .body(request)
                .execute()
            savedAccountId = response.newId
        }

        toast.add({
            title: 'Succès',
            description: accountId ? 'Compte mis à jour' : 'Compte créé',
            color: 'success'
        })
        emit('close', savedAccountId)
    } catch (err) {
        toast.add({
            title: 'Erreur',
            description: err instanceof Error ? err.message : 'Une erreur est survenue',
            color: 'error'
        });
    } finally {
        isLoading.value = false
    }
};

</script>

<template>
   <UModal 
        title="Editeur de compte">
    <template #body>
        <UForm :schema="schema" :state="form" class="space-y-4" @submit="onSubmit">
            <UFormField label="Nom de compte" name="accountName">
                <UInput v-model="form.accountName" class="w-full"/>
            </UFormField>

            <UFormField label="Type de compte" name="Account">
                <USelect 
                    v-model="form.Account" 
                    value-key="value" 
                    :items="utils?.accountTypes.map(i => ({ label: i.value, value: i.id}))" class="w-full">
                </USelect>
            </UFormField>

            <UFormField label="Couleur" name="color">
                <div class="flex items-center gap-1">
                    <div class="rounded-md" :style="'width: 25px; height: 25px;'+'background-color:'+form.color+';'"></div>
                    <UPopover>
                        <UButton color="neutral" variant="subtle" icon="i-lucide-palette" >Color Picker</UButton>
                        <template #content>
                            <UColorPicker v-model="form.color" />
                        </template>
                    </UPopover>
                </div>
            </UFormField>

            <div v-if="form.Account === 'CreditCard'">
                <UFormField label="Limite de credit" v-if="form.Account === 'CreditCard'">
                    <UInput v-model="form.creditLimit" class="w-full"/>
                </UFormField>
                <UFormField label="" name="wishDueDate">
                    <UPopover>
                        <UButton color="neutral" variant="subtle" icon="i-lucide-calendar" >
                            {{ invoiceDate ? df.format(invoiceDate.toDate(getLocalTimeZone())) : 'Selectionnez date de facture' }}
                        </UButton>
                        <template #content>
                            <UCalendar v-model="invoiceDate" />
                        </template>
                    </UPopover>
                </UFormField>
            </div> 

            <div v-else-if="form.Account === 'Broking'">
                <UFormField label="Type de compte de contribution">
                    <USelect 
                        v-model="form.contributionType" 
                        value-key="value" 
                        :items="utils?.contributionTypes.map(i => ({ label: i.value, value: i.id}))" class="w-full">
                    </USelect>
                </UFormField>

                <UFormField label="Type de management">
                    <USelect 
                        v-model="form.managementType" 
                        value-key="value" 
                        :items="utils?.managementTypes.map(i => ({ label: i.value, value: i.id}))" class="w-full">
                    </USelect>
                </UFormField> 
            </div>

            <UButton type="submit" :loading="isLoading" :label="accountId ? 'Mettre a jour' : 'Ajouter nouveau'"/>
        </UForm>
    </template>
   </UModal> 
</template>