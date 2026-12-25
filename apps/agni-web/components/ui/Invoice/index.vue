<script setup lang="ts">
import type { DropdownMenuItem, TableColumn, TableRow } from "@nuxt/ui";
import type { InvoiceFilter, InvoiceModuleLinker, InvoiceTableType, InvoiceType, TransactionTableType } from "~/types/ui/transaction";
import { ModalInvoice } from "#components";
import { listAccountsToListAccount } from "~/mappers/account";
import { budgetFilterToBudgetQueryRequest, listBudgetsResponseToListBudgets } from "~/mappers/budget";
import { listCategoriesResponseToListCategories } from "~/mappers/category";
import { listDeductionsResponseToListDeductions } from "~/mappers/deduction";
import { invoiceResponseToInvoice, listInvoicesResponseToListInvoices } from "~/mappers/invoice";
import { listTagsResponseToListTags } from "~/mappers/tag";
import { ApiLinkBuilder } from "~/utils/ApiLinkBuilder";
import { API_ROUTES } from "~/shared/routes";
import { getApiAgent } from "~/utils/env";
import type { GetAccountResponse } from "~/types/api/account";
import type { GetCategoryResponse } from "~/types/api/category";
import type { GetDeductionResponse } from "~/types/api/deduction";
import type { GetBalanceResponse, GetInvoiceResponse, InvoiceModuleLinkerResponse } from "~/types/api/transaction";
import type { GetTagResponse } from "~/types/api/tag";
import type { ListResponse } from "~/types/api";
import useLazyInifinteScroll from "~/composables/ui/useLazyInfiniteScroll";
import { useInfiniteScroll } from "@vueuse/core";
import useConfirmModal from "~/composables/modal/useConfirmModal";
import { InvoiceModuleLinkerType, InvoiceType as Type } from "~/shared/constants/invoice";

const MAX_ITEMS_TO_DISPLAY=250

const { start, stop, isLoading } = useLoading()
const isLoadingBalance = ref(false)
const isLoadingRefs = ref(false)
const el = useTemplateRef('el')
const toast = useToast()

const initQueryFilter = (): InvoiceFilter => {
    return {
        offset: 0,
        limit: 8,
        queryAll: false,
        accountIds: [],
        categoryIds: [],
        tagIds: [],
        budgetIds: [],
        isFreeze: false
    } 
}

const { data: utils } = useAsyncData('utils-transactions', async () => {
    isLoadingRefs.value = true
    const [ accounts, categories, deductions, budgets, tags] = await Promise.all([
        ApiLinkBuilder.route<ListResponse<GetAccountResponse>>(API_ROUTES.ACCOUNTS.GET_ACCOUNTS).query({ offset: 0, limit: 0, queryAll: true }).mapper(listAccountsToListAccount).execute(),
        ApiLinkBuilder.route<ListResponse<GetCategoryResponse>>(API_ROUTES.CATEGORIES.GET_CATEGORIES).query({ offset: 0, limit: 0, queryAll: true }).mapper(listCategoriesResponseToListCategories).execute(),
        ApiLinkBuilder.route<ListResponse<GetDeductionResponse>>(API_ROUTES.DEDUCTIONS.GET_DEDUCTIONS).query({ offset: 0, limit: 0, queryAll: true }).mapper(listDeductionsResponseToListDeductions).execute(),
        ApiLinkBuilder.route(API_ROUTES.BUDGETS.GET_BUDGETS).query(budgetFilterToBudgetQueryRequest({ offset: 0, limit: 0, queryAll: true })).mapper(listBudgetsResponseToListBudgets).execute(),
        ApiLinkBuilder.route<ListResponse<GetTagResponse>>(API_ROUTES.TAGS.GET_TAGS).query({ offset: 0, limit: 0, queryAll: true }).mapper(listTagsResponseToListTags).execute()
    ])
    isLoadingRefs.value = false

    return {
        accounts: accounts.items, 
        categories: categories.items,
        budgets: budgets.items,
        deductions: deductions.items,
        tags: tags.items
    }
})

const { data, query, loading, hasMore, totalData, loadData, reset, emptyData, updateData, removeData  } = useLazyInifinteScroll<InvoiceFilter, GetInvoiceResponse, InvoiceType>(
    API_ROUTES.INVOICES.GET_INVOICES, 
    API_ROUTES.INVOICES.GET_INVOICE, 
    listInvoicesResponseToListInvoices, 
    invoiceResponseToInvoice,
    initQueryFilter())


const { data:invoiceBalance, refresh } = useAsyncData(`transactions-${JSON.stringify(query)}`, async () => {
    isLoadingBalance.value = true
    const balance = await ApiLinkBuilder.route<GetBalanceResponse>(API_ROUTES.INVOICES.GET_BALANCES).query(query).execute()
    isLoadingBalance.value = false

    return balance
}, { watch: [query] });

const expandedState = ref<Record<string, boolean>>({})

const overlay = useOverlay()
const modalInvoice = overlay.create(ModalInvoice);
const { open: openConfirmDialog } = useConfirmModal(overlay)

const progressPercent = computed(() => {
    if (totalData.value === 0) return 0
    return Math.min(100, Math.round((data.value.length / totalData.value) * 100))
})

async function openInvoice(transactionId?: string) {
    let invoice: any | undefined;
    if (transactionId)
        invoice = await ApiLinkBuilder.route<GetInvoiceResponse>(API_ROUTES.INVOICES.GET_INVOICE).params({id: transactionId}).mapper(invoiceResponseToInvoice).execute();

    modalInvoice.open({
        invoice: invoice,
        onClose: (doRefresh) => {
            if (doRefresh) {
                refresh()
                if (transactionId) {
                    const index = data.value.findIndex(i => i.id === transactionId)
                    if (index >= 0) updateData(index, transactionId)
                } else {
                    reset()
                    loadData()
                } 
            }
            
        }
    })
};

async function syncBank() {
    try {
        start()
        await ApiLinkBuilder
            .route(API_ROUTES.BANK_REGISTERS.SYNC_BANK_TRANSACTIONS)
            .execute()
        
        // Use AI here
        
        reset()
        Object.assign(query, { status: "Pending", offset: 0})
    } catch(err) {
        stop()
        console.log(err)
        alert(err)
    } finally {
        stop()
    }
}

const textTransaction = ref("") 
const openScanTransaction = ref(false)
async function scanNewTransaction() {
    if (textTransaction.value.trim() !== "") {
        try {
            start()
            await $fetch<string>(`${getApiAgent()}/treat-unformat-transaction`, { method: 'POST', body: { text: textTransaction.value } })
            query.status = "Pending"
            query.offset = 0
        } catch(err) {
            stop()
            console.log(err)
            alert(err)
        } finally {
            openScanTransaction.value = false
            stop()
        }
    } 
}


const onDelete = async (id: string) => {
    openConfirmDialog(
        {
            title: "Voulez vous supprimer la facture?",
            description: ""
        },
        async () => {
            const index = data.value.findIndex(i => i.id === id)
            if (index >= 0) {
                await ApiLinkBuilder.route(API_ROUTES.INVOICES.DELETE_INVOICE).params({id}).execute()
                removeData(index)
                refresh()
            }
        }
    )
}

const onCancelTransfer = async (id: string) => {
    openConfirmDialog(
        {
            title: 'Voulez vous annuler le transfer?',
            description: ''
        },
        async () => {
            const index = data.value.findIndex(i => i.id === id)
            if (index >= 0) {
                await ApiLinkBuilder.route(API_ROUTES.INVOICES.CANCEL_TRANSFER).params({id}).execute()
                const valueToRemove = data.value.at(index)

                removeData(index)

                let indexesToRemove = (valueToRemove?.moduleLinkers || [])
                    .filter((i: InvoiceModuleLinker) => i.module === InvoiceModuleLinkerType.Transfer)
                    .map((i: any) => {
                        // Khud sourceId aw sourecId (ila kayn typo f-l-backend) aw id
                        const targetId = i.sourceId || i.sourecId || i.id
                        return data.value.findIndex(d => d.id === targetId)
                    })
                    .filter((i:any) => i >= 0)

                for (const innerIndex of indexesToRemove)
                    removeData(innerIndex)
               
                refresh()
            } 
        }
    )
}

async function valid(id: string) {
    start()
    try {
        const index = data.value.findIndex(i => i.id === id)
        if (index >= 0) {
            const invoice = data.value.at(index)
            await ApiLinkBuilder.route(API_ROUTES.INVOICES.COMPLETE_INVOICE).params({id}).execute()
            if (invoice?.type === Type.Other && invoice?.isFreeze === false )
                removeData(index)
            else 
                updateData(index, id)
        } 
    } catch(err: any) {
        if (err.status == 404) {
            const index = data.value.findIndex(i => i.id === id)
            if (index >= 0) {
                await ApiLinkBuilder.route(API_ROUTES.INVOICES.DELETE_INVOICE).params({id}).execute()
                removeData(index)
                refresh()
            }
        } else {
            toast.add({
                title: 'Erreur fond',
                description: err?.message,
                color: 'error'
            });
        } 
    } finally {
        stop()
    }
}

useInfiniteScroll(
    el,
    () => {
        if (!loading.value && hasMore.value && data.value.length < MAX_ITEMS_TO_DISPLAY ) {
            query.offset = data.value.length
        }
    }, {
        distance: 5,
        canLoadMore() {
            return hasMore.value
        },
    }
)


</script>

<template>
    <UiPage>
        <UiPageHeader 
            title="Mes Factures"
            :button="
                {
                    icon: 'i-lucide-plus',
                    label: 'Ajouter une facture'
                }
            "
            subtitle="Gérez vos factures et consulter les"
            @click-button="openInvoice()"
        />

        <UModal :open="isLoading" dismissible>
            <template #content>
                <LoadingIndicator />
            </template>
        </UModal>

        <div class="grid grid-cols-2 lg:grid-cols-3 gap-4">
            <UiBannerAccountant 
                title="Solde actuel"
                :amount="invoiceBalance?.balance ?? 0"
                :icon="{ name: 'i-lucide-scale', backgroundColor: 'color-mix(in srgb, var(--ui-info) 10%, transparent)', fontColor: 'var(--ui-info)' }"
                :is-loading="isLoadingBalance"
            />

            <UiBannerAccountant 
                title="Revenus"
                :amount="invoiceBalance?.income ?? 0"
                :icon="{ name: 'i-lucide-trending-up', backgroundColor: 'color-mix(in srgb, var(--ui-success) 10%, transparent)', fontColor: 'var(--ui-success)' }"
                :is-loading="isLoadingBalance"
            />

            <UiBannerAccountant 
                title="Dépenses"
                :amount="invoiceBalance?.spend ?? 0"
                :icon="{ name: 'i-lucide-trending-down', backgroundColor: 'color-mix(in srgb, var(--ui-error) 10%, transparent)', fontColor: 'var(--ui-error)' }"
                :is-loading="isLoadingBalance"
            />
        </div>

        <UiInvoiceHeader 
            :accounts="utils?.accounts.map(i => ({value: i.id, label: i.title})) ?? []"
            :categories="utils?.categories.map(i => ({value: i.id, label: i.title})) ?? []"
            v-model="query"
            @transfer=""
            @freeze=""
            @filter="(filter) => { 
                emptyData()
                Object.assign(query, filter, { offset: 0 })
            }"
            @scan-invoice="openScanTransaction = true"
            @sync-bank="syncBank()"
        />

        <!-- Filtres actifs -->
        <div class="flex flex-wrap gap-3 items-center">
            <USwitch 
                v-bind:model-value="query.isFreeze"
                label="Transactions gelées" 
                v-on:update:model-value="(v) => {
                    reset()
                    query.isFreeze = v
                }"
            />
        </div>

        <div class="flex flex-col gap-4" >
            <UiInvoiceCard 
                v-for="invoice in data"
                :key="invoice.id"
                :data="invoice"
                :deductions="utils?.deductions ?? []"
                @cancel-transfert="id => {
                    onCancelTransfer(id)
                }"
                @delete="id => {
                    onDelete(id)
                }"
                @update="id => {
                    openInvoice(id)
                }"
                @valide="id => {
                   valid(id) 
                }"
            />

            <div ref="el">
                <UiListEndIndicator 
                    :current-size="data.length"
                    :total-data="totalData"
                    :has-more="hasMore"
                    :max-to-display="MAX_ITEMS_TO_DISPLAY"
                    :loading="loading"
                    @show-more="() => { query.offset = data.length }"
                />
            </div> 
        </div>

        <div  v-if="loading" class="flex justify-center items-center py-12">
            <div class="flex flex-col items-center gap-3">
                <UIcon name="i-lucide-loader-2" class="w-8 h-8 animate-spin text-primary" />
                <p class="text-toned dark:text-muted">Chargement...</p>
            </div>
        </div>
    </UiPage>
</template>