<script setup lang="ts">
import { 
    ModalFund,
    ModalFundAmount,
} from "#components"
import { ref } from "vue"
import { ApiLinkBuilder } from '~/utils/ApiLinkBuilder'
import { API_ROUTES } from '~/shared/routes'
import { listAccountsToListAccount } from '~/mappers/account'
import { goalToFundGoalCards, goalResponseToGoal } from '~/mappers/goal'
import type { CreatedRequest, ListResponse } from '~/types/api'
import type { GetAccountResponse } from '~/types/api/account'
import type { GetFundResponse, QueryFilterFundRequest } from '~/types/api/fund'
import type { GoalQueryFilterRequest, GoalResponse } from '~/types/api/goal'
import type { GetFundTotalSummary } from '~/types/api/analytics'
import type { Fund } from "~/types/ui/fund"
import type { Goal } from "~/types/ui/goal"
import { toFund, toFundCard, toFundForm } from "~/mappers/fund"
import { FUND_TYPE_LIST, FundType, getIconFundType, getLabelFundType } from '~/shared/constants/fund'
import { GoalStatus } from "~/shared/constants/goal"

const loadingSummary = ref(false)
const isLoading = ref(false)
const isLoadingGoal = ref(false)
const filter = reactive<QueryFilterFundRequest>({
    offset: 0,
    limit: 5,
    queryAll: false
})
const selectedType = ref<FundType | undefined>(undefined)

const filterGoal = reactive<GoalQueryFilterRequest>({
    offset: 0,
    limit: 3,
    status: GoalStatus.Active.toString(),
    queryAll: false,
})
const funds = ref<Fund[]>([])
const totalFund = ref(0)

const goalSummaries = ref<Goal[]>([])
const totalGoalSummary = ref(0)

const { data: accounts } = useAsyncData('funds+accounts', async () => {
    const res = await ApiLinkBuilder.route<ListResponse<GetAccountResponse>>(API_ROUTES.ACCOUNTS.GET_ACCOUNTS).query({ limit: 10, offset: 0, queryAll: true}).mapper(listAccountsToListAccount).execute()

    return res.items
})

const { data: summary } = useAsyncData('page-fund-summary', async () => {
    loadingSummary.value = true
    const res = await ApiLinkBuilder
        .route<GetFundTotalSummary>(API_ROUTES.ANALYTICS.FUND_TOTAL_SUMMARY)
        .query({ type: filter.type })
        .execute()
    loadingSummary.value = false

    return {
        totalTarget: res.totalTarget,
        totalBalance: res.totalBalance,
        remain: res.totalTarget - res.totalBalance
    }
}, {
    watch: [funds, filter]
})


const toast = useToast()
const overlay = useOverlay()
const modalFund = overlay.create(ModalFund)
const modalAmountFund = overlay.create(ModalFundAmount)

async function updateFundList(id: string) {
    const fund = await ApiLinkBuilder.route<GetFundResponse>(API_ROUTES.FUNDS.GET_FUND).params({id}).mapper(toFund).execute()
    const index = funds.value.findIndex(i => i.id == id)
    if (index >= 0 ) {
        funds.value[index] = fund
    } else {
        funds.value.unshift(fund)
    }
}

async function updateGoalList() {
    goalSummaries.value = []
    await getAllGoals()
}

async function openModalFund(goalId?: string) {
    let fund: Fund | undefined = undefined
    if (goalId) {
        fund = await ApiLinkBuilder.route<GetFundResponse>(API_ROUTES.FUNDS.GET_FUND).params({id: goalId}).mapper(toFund).execute()
    }

    modalFund.open({
        fundId: fund?.id,
        initData: fund ? toFundForm(fund) : undefined,
        onClose: async (returnId) => {
            if (returnId) {
                updateGoalList()
                await updateFundList(returnId)
            }
        }
    }).result 
}

async function openModalFundAmount (isIncrease: boolean, fundId: string) {
    try {
        let fund = await ApiLinkBuilder.route<GetFundResponse>(API_ROUTES.FUNDS.GET_FUND).params({id: fundId}).mapper(toFund).execute()
        
        modalAmountFund.open({
            isIncrease: isIncrease,
            fund: fund,
            fundAccountId: fund.accountId,
            onClose: (close) => {
                if (close) {
                    updateGoalList()
                    updateFundList(fundId)
                }
            }
        })
    } catch(err: any) {
        toast.add({
            color: err,
            title: 'Erreur',
            description: err.message
        })
    }
}

const deleteAccountDepositId = ref('')
const deletePopOverOpen = ref(false)
const deletePopOverGoalId = ref<string>()

function openModalDeleteFund(fundId: string) {
    deletePopOverGoalId.value = fundId
    deletePopOverOpen.value = true
}

const onDeleteFund = async (fundId: string) => {
    try {
        await ApiLinkBuilder.route(API_ROUTES.FUNDS.REMOVE_FUND).params({id: fundId}).body({ accountId: deleteAccountDepositId.value }).execute()
        const indexToRemove = funds.value.findIndex(i => i.id === fundId)
        if (indexToRemove >= 0)  {
            funds.value = funds.value.filter(i => i.id !== fundId)
            totalFund.value -= 1
            if (filter.offset === funds.value.length)
                await getAllFunds()
        }

        deletePopOverOpen.value = false
        deletePopOverGoalId.value = undefined
        toast.add({
            title: 'Succès',
            description: 'Fund supprimé',
            color: 'success'
        })
    } catch(err: any) {
        toast.add({
            title: 'Erreur',
            description: 'Impossible de supprimer l\'objectif ' + err.message,
            color: 'error'
        })
    }
} 

async function showMoreFund() {
    if (funds.value.length === totalFund.value)
        return 

    filter.offset = funds.value.length
}

async function showMoreGoalSummary() {
    if (goalSummaries.value.length === totalGoalSummary.value)
        return 

    filterGoal.offset = goalSummaries.value.length
}

const fundTypeFilters = computed(() => [
    { value: undefined, label: 'Tous', icon: 'i-lucide-wallet' },
    ...FUND_TYPE_LIST.map(i => ({ value: i, label: getLabelFundType(i), icon: getIconFundType(i) }))
])

function setFundType(type?: FundType) {
    if (selectedType.value === type)
        return

    funds.value = []
    filter.offset = 0
    selectedType.value = type
    filter.type = type
}

async function getAllFunds() {
    isLoading.value = true
    try {
        const query = {
            ...filter,
            type: filter.type ? filter.type : undefined
        }
        const raw = await ApiLinkBuilder.route<ListResponse<GetFundResponse>>(API_ROUTES.FUNDS.GET_FUNDS).query(query).execute()
        var res = {
            items: raw.items.map(data => toFund(data)),
            total: raw.total
        }
        funds.value.push(...res.items) 
        totalFund.value = res.total
    } catch(err: any) {
        toast.add({
            title: 'Erreur Funds',
            description: err.message,
            color: 'error'
        })
    } finally {
        isLoading.value = false
    }
}

async function getAllGoals() {
    isLoadingGoal.value = true
    try {
        const goalRes = await ApiLinkBuilder.route<ListResponse<GoalResponse>>(API_ROUTES.GOALS.GET_GOALS)
            .query(filterGoal).execute()
        var res = {
            items: goalRes.items.map(i => goalResponseToGoal(i)),
            total: goalRes.total
        }
        goalSummaries.value.push(...res.items) 
        totalGoalSummary.value = res.total
    } catch(err: any) {
        toast.add({
            title: 'Erreur Goals',
            description: err.message,
            color: 'error'
        })
    } finally {
        isLoading.value = false
    }
}

watch(filter, () => {
    getAllFunds()
}, { immediate: true })

watch(filterGoal, () => {
    getAllGoals()
}, { immediate: true })

</script>

<template>
    <UiPage>
        <UiPageHeader 
            title="Mes Fond"
            :button="
                {
                    icon: 'i-lucide-plus',
                    label: 'Ajouter un fond'
                }
            "
            subtitle="Planifier mon horizon financier"
            @click-button="openModalFund()"
        />

        <div class="grid md:grid-cols-3 gap-5 grid-cols-1">
            <UiBannerAccountant 
                title="Objectif Total"
                :icon="{ name: 'i-lucide-target', backgroundColor: 'color-mix(in srgb, var(--ui-primary) 10%, transparent)', fontColor: 'var(--ui-primary)'}"
                :amount="summary?.totalTarget ?? 0"
                :is-loading="loadingSummary"
            />

            <UiBannerAccountant 
                title="Économisé"
                :icon="{ name: 'i-lucide-piggy-bank', backgroundColor: 'color-mix(in srgb, var(--ui-success) 10%, transparent)', fontColor: 'var(--ui-success)'}"
                :amount="summary?.totalBalance ?? 0"
                :is-loading="loadingSummary"
            />

            <UiBannerAccountant 
                title="Restant"
                :icon="{ name: 'i-lucide-trending-up', backgroundColor: 'color-mix(in srgb, var(--ui-info) 10%, transparent)', fontColor: 'var(--ui-info)'}"
                :amount="summary?.remain ?? 0"
                :is-loading="loadingSummary"
            />
        </div>

        <div class="w-full max-w-full flex gap-4 scrollbar-none overflow-x-auto overflow-y-hidden pb-4 mb-8 flex-nowrap shrink-0">
            <UiFundCardSummaryGoal 
                v-for="goal in  goalSummaries.map(i => goalToFundGoalCards(i))" 
                :key="goal.id"
                class="w-72 shrink-0" 
                :goal="goal"
            />
            <!--  -->
            <div 
                v-if="goalSummaries.length < totalGoalSummary"
                class="min-w-48 p-5 rounded-xl bg-default border border-dashed border-accented h-full flex justify-center cursor-pointer hover:shadow-xs"
                @click="showMoreGoalSummary()" >
                <div class="flex items-center my-8">
                    <span>Afficher plus</span> 
                    <UIcon name="i-lucide-arrow-right" />
                </div>                
            </div>
        </div>

        <!-- Type Filter -->
        <div class="flex flex-wrap items-center gap-1.5 mb-4">
            <UButton
                v-for="item in fundTypeFilters"
                :key="item.value ?? 'ALL_FUND_TYPE'"
                :label="item.label"
                :icon="item.icon"
                :variant="selectedType == item.value ? 'soft' : 'ghost'"
                :color="selectedType == item.value ? 'primary' : 'neutral'"
                size="xs"
                @click="setFundType(item.value)"
            />
        </div>

        <!-- Cards View -->
        <div class="grid grid-cols-1 gap-4 sm:grid-cols-[repeat(auto-fill,minmax(280px,1fr))] md:grid-cols-[repeat(auto-fill,minmax(340px,1fr))] md:gap-6">
            <template v-if="isLoading">
                <UiFundCardSkeleton
                    v-for="skeleton in (funds.length ? 1 : 3)"
                    :key="`fund-skeleton-${skeleton}`"
                />
            </template>

            <UiFundCard 
                v-for="fund in funds" 
                :key="fund.id"
                :fund="toFundCard(fund)"
                @add-goal=""
                @refresh="refreshed =>  {
                    if (refreshed) {
                        updateGoalList()
                        updateFundList(fund.id)
                    }
                }"
                @update="openModalFund(fund.id)"
                @delete="() => openModalDeleteFund(fund.id)"
                @increase-amount="openModalFundAmount(true, fund.id)"
                @decrease-amount="openModalFundAmount(false, fund.id)"
            />

            <div 
                v-if="!isLoading && funds.length < totalFund"
                class="p-5 rounded-xl bg-default border border-dashed border-accented h-full flex justify-center cursor-pointer hover:shadow-xs"
                @click="showMoreFund()" >
                <div class="flex items-center my-8">
                    <span>Afficher plus</span> 
                    <UIcon name="i-lucide-arrow-right" />
                </div>                
            </div>
            <UiEmptyState 
                v-if="!isLoading && funds.length === 0 && totalFund == 0"
                icon="i-lucide-target"
                title="Aucun fond"
                :description="selectedType ? `Aucun fond de type ${getLabelFundType(selectedType)}` : 'Commencez par créer votre premier fond'"
                @new="openModalFund()"
            />
        </div>

        <!-- Delete Modal -->
        <UModal v-model:open="deletePopOverOpen" class="delete-modal">
            <template #content>
                <div class="modal-content">
                    <div class="modal-header">
                        <UIcon name="i-lucide-trash-2" class="modal-icon" />
                        <h3 class="modal-title">Supprimer l'objectif</h3>
                    </div>
                    <p class="modal-description">
                        Sélectionnez le compte où déposer les fonds de cet objectif
                    </p>
                    <USelect 
                        v-model="deleteAccountDepositId" 
                        value-key="value" 
                        label-key="label" 
                        placeholder="Sélectionner un compte"
                        :items="accounts?.map(i => ({ label: i.title, value: i.id }))" 
                        size="xl"
                    />
                    <div class="modal-actions">
                        <UButton 
                            label="Annuler" 
                            variant="outline"
                            color="neutral"
                            block
                            @click="() => { deletePopOverOpen = false }"
                        />
                        <UButton 
                            label="Supprimer" 
                            color="error"
                            block
                            @click="() => {
                                deletePopOverGoalId ? onDeleteFund(deletePopOverGoalId) : null
                            }"
                        />
                    </div>
                </div>
            </template>
        </UModal>
    </UiPage>
</template>