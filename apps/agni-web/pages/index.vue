<script setup lang="ts">
import { computed } from "vue";
import { getSpendingPeriodAnalyticRange, useInProgressSpendingPeriod } from '~/composables/spendingPeriod';
import type { AccountWithDetailType } from "~/types/ui/account";
import { ModalEditAccount, SlideOverQuickInvoicesView } from "#components";
import { accountWithDetailResponseToAccountWithDetail, listAccountsResponseToListAccountWithDetail, toAccountBalance } from "~/mappers/account";
import { savingAnalyticResponseToSavingAnalytic } from "~/mappers/analytics";
import { goalResponseToGoal, goalToFundGoalCards } from "~/mappers/goal";
import { AccountType, getOrderAccountType } from "~/types/constants/account";
import type { ListResponse } from "~/types/api";
import type { AccountQueryFilter, GetAccountWithDetailResponse } from "~/types/api/account";
import type { GetSavingAnalysticResponse, GetSpendCategoryResponse } from "~/types/api/analytics";
import type { GoalResponse } from "~/types/api/goal";
import type { GetBalanceResponse } from "~/types/api/transaction";
import { ApiLinkBuilder } from "~/utils/ApiLinkBuilder";
import { API_ROUTES } from "~/shared/routes";
import type { TotalBalanceBufferIndicator } from "~/types/ui/overview";
import { getBalanceBufferLevel } from "~/utils/getBalanceBufferLevel";
import { useInfiniteScroll } from "@vueuse/core";
import useLazyInifinteScroll from "~/composables/ui/useLazyInfiniteScroll";
import type { SpendingPeriod } from "~/types/ui/spending-period";
import { data } from "happy-dom/lib/PropertySymbol";

const isKpiLoading = ref(false)
const isLoadingTopSpend = ref(false)
const isLoadingGoal = ref(false)

const { isLoading: isLoadingBalance, start: startLoadingBalance, stop: stopLoadingBalance } = useLoading()
const { data: dataTotalBalance, refresh: refresTotalBalance } = useAsyncData(
    'accounts+total+balaance',
    async () => {
        startLoadingBalance()
        const res = await ApiLinkBuilder
            .route(API_ROUTES.ACCOUNTS.TOTAL_BALANCE)
            .mapper(toAccountBalance)
            .execute()

        stopLoadingBalance()

        return res
    }
)

const { 
    data: checkingAccounts, loading: loadingCheckingAccounts, 
    hasMore: checkingAccountHasMore, query: checkingAccountQuery,
    reset: checkingAccountReset, loadData: loadCheckingAccountData
 } = useLazyInifinteScroll<AccountQueryFilter, GetAccountWithDetailResponse, AccountWithDetailType>(
    API_ROUTES.ACCOUNTS.GET_ACCOUNTS, 
    API_ROUTES.ACCOUNTS.GET_ACCOUNT, 
    listAccountsResponseToListAccountWithDetail,
    accountWithDetailResponseToAccountWithDetail,
    { 
        offset: 0, 
        limit: 2, 
        types: [AccountType.Checking], 
        withDetail: true, 
        sortBy: {
            by: 'updatedAt',
            ascending: false
        }
    } satisfies AccountQueryFilter
)

const { 
    data: creditAccounts, loading: loadingCreditAccounts, 
    hasMore: creditAccountHasMore, query: creditAccountQuery,
    reset: creditAccountReset, loadData: loadCreditAccountData
} = useLazyInifinteScroll<AccountQueryFilter, GetAccountWithDetailResponse, AccountWithDetailType>(
    API_ROUTES.ACCOUNTS.GET_ACCOUNTS, 
    API_ROUTES.ACCOUNTS.GET_ACCOUNT, 
    listAccountsResponseToListAccountWithDetail,
    accountWithDetailResponseToAccountWithDetail,
    { 
        offset: 0, 
        limit: 2, 
        types: [AccountType.CreditCard], 
        withDetail: true,
        sortBy: {
            by: 'updatedAt',
            ascending: false
        }
    } satisfies AccountQueryFilter
)

const { 
    data: savingAccounts, loading: loadingSavingAccounts, 
    hasMore: savingAccountHasMore, query: savingAccountQuery,
    reset: savingAccountReset, loadData: loadSavingAccountData
} = useLazyInifinteScroll<AccountQueryFilter, GetAccountWithDetailResponse, AccountWithDetailType>(
    API_ROUTES.ACCOUNTS.GET_ACCOUNTS, 
    API_ROUTES.ACCOUNTS.GET_ACCOUNT, 
    listAccountsResponseToListAccountWithDetail,
    accountWithDetailResponseToAccountWithDetail,
    { 
        offset: 0, 
        limit: 2, 
        types: [AccountType.Saving], 
        withDetail: true,
        sortBy: {
            by: 'updatedAt',
            ascending: false
        }
    } satisfies AccountQueryFilter
)

const { 
    data: businessAccounts, loading: loadingBusinessAccounts, 
    hasMore: businessAccountHasMore, query: businessAccountQuery, 
    reset: businessAccountReset, loadData: loadBusinessAccountData
} = useLazyInifinteScroll<AccountQueryFilter, GetAccountWithDetailResponse, AccountWithDetailType>(
    API_ROUTES.ACCOUNTS.GET_ACCOUNTS, 
    API_ROUTES.ACCOUNTS.GET_ACCOUNT, 
    listAccountsResponseToListAccountWithDetail,
    accountWithDetailResponseToAccountWithDetail,
    { 
        offset: 0, 
        limit: 2, 
        types: [AccountType.Business], 
        withDetail: true,
        sortBy: {
            by: 'updatedAt',
            ascending: false
        }
    } satisfies AccountQueryFilter
)

const { 
    data: investAccounts, loading: loadingInvestAccounts, 
    hasMore: investAccountHasMore, query: investAccountQuery, 
    reset: investAccountReset, loadData: loadInvestAccountData
} = useLazyInifinteScroll<AccountQueryFilter, GetAccountWithDetailResponse, AccountWithDetailType>(
    API_ROUTES.ACCOUNTS.GET_ACCOUNTS, 
    API_ROUTES.ACCOUNTS.GET_ACCOUNT, 
    listAccountsResponseToListAccountWithDetail,
    accountWithDetailResponseToAccountWithDetail,
    { 
        offset: 0, 
        limit: 2, 
        types: [AccountType.Broking],
        withDetail: true,
        sortBy: {
            by: 'createdAt',
            ascending: true
        }
     } satisfies AccountQueryFilter
)

const { data: period } = useInProgressSpendingPeriod()

const analyticRange = computed(() => getSpendingPeriodAnalyticRange(period.value))

const { data: kpi } = useAsyncData('cashflow+savingrates', async () => {
    isKpiLoading.value = true

    const range = analyticRange.value

    const [currentBalance, savingBalance] = await Promise.all([        
        ApiLinkBuilder.route<GetBalanceResponse>(API_ROUTES.INVOICES.GET_BALANCES).query({
            startDate: range.startDate,
            endDate: range.endDate,
            isFreeze: false
        }).execute(),
        ApiLinkBuilder.route<GetSavingAnalysticResponse>(API_ROUTES.ANALYTICS.SAVINGS).query({
            period: range.period,
            interval: range.interval,
            startDate: range.startDate,
        }).mapper(savingAnalyticResponseToSavingAnalytic).execute()
    ])

    isKpiLoading.value = false

    return {
        cashflow: currentBalance.income - currentBalance.spend,
        savingRate: (savingBalance.savingRates[0] ?? 0.0) * 100
    }
}, { watch: [ period ]})

const { data: topSpendByCategories } = useAsyncData('top-spend-categories', async () => {
    isLoadingTopSpend.value = true

    const res = await ApiLinkBuilder.route<ListResponse<GetSpendCategoryResponse>>(API_ROUTES.ANALYTICS.SPEND_CATEGORIES).query({
        period: analyticRange.value.period,
        interval: analyticRange.value.interval,
        startDate: analyticRange.value.startDate,
        offset: 0,
        limit: 0,
        queryAll: true
    }).execute()

    isLoadingTopSpend.value = false

    return res.items
            .map(item => ({ 
                ...item,
                spend: item.spends?.at(-1) ?? 0,
            }))
            .filter(i => i.spend > 0).sort((a, b) => b.spend - a.spend).slice(0, 4)

}, { watch: [ period ]})

const { data: goals } = useAsyncData('goal+overview', async () => {
    isLoadingGoal.value = true

    const res = await ApiLinkBuilder.route<ListResponse<GoalResponse>>(API_ROUTES.GOALS.GET_GOALS).query({offset: 0, limit: 2}).execute();
    const items = res.items.map(i => goalResponseToGoal(i));

    isLoadingGoal.value = false

    return items.map(i => (goalToFundGoalCards(i))) 
})

const overlay = useOverlay();
const modalAccount = overlay.create(ModalEditAccount);
const slideOverQuickInvoices = overlay.create(SlideOverQuickInvoicesView)

const toast = useToast();

async function loadData(type: AccountType) {
    switch(type) {
        case AccountType.Checking:
            checkingAccountReset()
            await loadCheckingAccountData()
            break
        case AccountType.CreditCard:
            creditAccountReset()
            await loadCreditAccountData()
            break
        case AccountType.Broking:
            investAccountReset()
            await loadInvestAccountData()
            break
        case AccountType.Business:
            businessAccountReset()
            await loadBusinessAccountData()
            break
        case AccountType.Saving:
            savingAccountReset()
            await loadSavingAccountData()
            break
        default: break
    }
}

const openAccountModal = async (type?: AccountType, accountId?: string) => {
    let account: AccountWithDetailType |undefined;
    try {
        if (accountId) {
            account = await ApiLinkBuilder.route<GetAccountWithDetailResponse>(API_ROUTES.ACCOUNTS.GET_ACCOUNT).params({id: accountId}).query({withDetail: true}).mapper(accountWithDetailResponseToAccountWithDetail).execute();
        }
    } catch (err) {
        toast.add({
            title: 'Erreur',
            description: err instanceof Error ? err.message : 'Impossible de charger le compte',
            color: 'error'
        })
        return
    }
        
    modalAccount.open({
        accountId,
        initData: account,
        onClose: async savedAccountId => {
            if (!savedAccountId)
                return

            try {
                await refresTotalBalance()
                const savedAccount = await ApiLinkBuilder
                    .route<GetAccountWithDetailResponse>(API_ROUTES.ACCOUNTS.GET_ACCOUNT)
                    .params({ id: savedAccountId })
                    .query({ withDetail: true })
                    .mapper(accountWithDetailResponseToAccountWithDetail)
                    .execute()

                const accountTypes = new Set([type, account?.type, savedAccount.type].filter(
                    (accountType): accountType is AccountType => accountType !== undefined
                ))
                await Promise.all([...accountTypes].map(loadData))
            } catch (err) {
                toast.add({
                    title: 'Erreur',
                    description: err instanceof Error ? err.message : 'Impossible de rafraîchir les comptes',
                    color: 'error'
                })
            }
        }
    }); 
}


const onDeleteAccount = async (accountId: string, type: AccountType) => {
    const doDelete = confirm('Voulez vous supprimer cette page');
    if (!doDelete)
        return

    try {
        await ApiLinkBuilder.route(API_ROUTES.ACCOUNTS.DELETE_ACCOUNT).params({id: accountId}).execute();
        await Promise.all([refresTotalBalance(), loadData(type)])
        toast.add({
            title: 'Succès',
            description: 'Compte supprimé',
            color: 'success'
        })
    } catch (err) {
        toast.add({
            title: 'Erreur',
            description: err instanceof Error ? err.message : 'Impossible de supprimer le compte',
            color: 'error'
        })
    }
}



const openTransactionViews = async (accountId: string, type: AccountType) => {
    try {
        const instance = slideOverQuickInvoices.open({
            accountId: accountId,
            onClose: async (refresh) => {
                if (refresh) {
                    await Promise.all([refresTotalBalance(), loadData(type)])
                } 
            } 
        })
        await instance.result
    } catch (err:any) {
        toast.add({
            title: 'Error open transaction view',
            description: err.message ?? 'Error while transactions view try to open',
            color: 'error'
        });
    } 
}

const balanceBufferIndicator = computed<TotalBalanceBufferIndicator>(() => {
    const buffer = dataTotalBalance.value?.buffer.baseBufferAmount ?? 0
    const totalBalance = dataTotalBalance.value?.totalBalance ?? 0
    const diffBalance = dataTotalBalance.value?.buffer.currentBalanceBuffer ?? totalBalance - buffer
    const projectedBuffer = dataTotalBalance.value?.buffer.projectedBuffer ?? 0
    const projectedBufferByBalance = dataTotalBalance.value?.buffer.projectedBufferByBalance ?? projectedBuffer - buffer
    const isUnderBuffer = diffBalance < 0
    const missingBalance = Math.abs(diffBalance)
    const coverage = buffer > 0
        ? Math.max(0, Math.min(100, roundNumber((totalBalance / buffer) * 100)))
        : (totalBalance > 0 ? 100 : 0)
    const estimateCoverage = buffer > 0
        ? Math.max(0, Math.min(100, roundNumber((projectedBuffer / buffer) * 100)))
        : (projectedBuffer > 0 ? 100 : 0)

    return {
        buffer,
        diffBalance,
        projectedBuffer,
        projectedBufferByBalance,
        estimateCoverage,
        isUnderBuffer,
        estimateLevel: getBalanceBufferLevel(buffer, projectedBuffer),
        coverage,
        level: getBalanceBufferLevel(buffer, totalBalance),
        description: isUnderBuffer
            ? `Il manque ${formatCurrency(missingBalance)} pour atteindre le buffer`
            : `Buffer atteint avec ${formatCurrency(diffBalance)} de marge`
    }
})

</script>

<template>
    <UiPage>
        <!-- Header avec bouton d'ajout -->
        <UiPageHeader 
            title="Mon portefeuille"
            :button="
                {
                    icon: 'i-lucide-plus',
                    label: 'Ajouter un compte'
                }
            "
            subtitle="Vue d'ensemble sur le portefeuille"
            @click-button="openAccountModal()"
        />

        

        <div class="grid md:grid-cols-2 grid-cols-1 gap-5">
            <div>
                <UiOverviewAccountSummary 
                    :is-loading="isLoadingBalance"
                    :indicator-balance-buffer="balanceBufferIndicator"
                    :total-balance="dataTotalBalance?.totalBalance ?? 0"
                    :disponible="dataTotalBalance?.totalAvailable ?? 0"
                    :freeze="dataTotalBalance?.totalFreeze ?? 0"
                    :lock="dataTotalBalance?.totalLock ?? 0"
                    :credit-usage="dataTotalBalance?.totalCreditUtilization ?? 0"
                />

                <UiOverviewAccounts 
                    class="mt-5"
                    :accounts="checkingAccounts ?? []"
                    :is-loading="loadingCheckingAccounts"
                    :has-more="checkingAccountHasMore"
                    title="Compte courant"
                    @open="id => {
                        openTransactionViews(id, AccountType.Checking)
                    }"
                    @update="id => {
                        openAccountModal(AccountType.Checking, id)
                    }"
                    @delete="id => {
                        onDeleteAccount(id, AccountType.Checking)
                    }"
                    @load-more="() => { checkingAccountQuery.offset = checkingAccounts.length}"
                />

                <UiOverviewAccounts 
                    class="mt-5"
                    :accounts="creditAccounts ?? []"
                    :is-loading="loadingCreditAccounts"
                    :has-more="creditAccountHasMore"
                    title="Carte de credit"
                    @open="id => {
                        openTransactionViews(id, AccountType.CreditCard)
                    }"
                    @update="id => {
                        openAccountModal(AccountType.CreditCard, id)
                    }"
                    @delete="id => {
                        onDeleteAccount(id, AccountType.CreditCard)
                    }"
                    @load-more="() => { 
                        creditAccountQuery.offset = creditAccounts.length
                    }"
                />

                <UiOverviewAccounts 
                    class="mt-5"
                    :accounts="savingAccounts ?? []"
                    :is-loading="loadingSavingAccounts"
                    :has-more="savingAccountHasMore"
                    title="Compte epargne"
                    @open="id => {
                        openTransactionViews(id, AccountType.Saving)
                    }"
                    @update="id => {
                        openAccountModal(AccountType.Saving, id)
                    }"
                    @delete="id => {
                        onDeleteAccount(id, AccountType.Saving)
                    }"
                    @load-more="() => { savingAccountQuery.offset = savingAccounts.length}"
                />

                <UiOverviewAccounts 
                    class="mt-5"
                    :accounts="businessAccounts ?? []"
                    :is-loading="loadingBusinessAccounts"
                    :has-more="businessAccountHasMore"
                    title="Compte Pro"
                    @open="id => {
                        openTransactionViews(id, AccountType.Business)
                    }"
                    @update="id => {
                        openAccountModal(AccountType.Business, id)
                    }"
                    @delete="id => {
                        onDeleteAccount(id, AccountType.Business)
                    }"
                    @load-more="() => { businessAccountQuery.offset = businessAccounts.length}"
                />

                <UiOverviewAccounts 
                    class="mt-5"
                    :accounts="investAccounts ?? []"
                    :is-loading="loadingInvestAccounts"
                    :has-more="investAccountHasMore"
                    title="Compte investimessement"
                    @open="id => {
                        openTransactionViews(id, AccountType.Broking)
                    }"
                    @update="id => {
                        openAccountModal(AccountType.Broking, id)
                    }"
                    @delete="id => {
                        onDeleteAccount(id, AccountType.Broking)
                    }"
                    @load-more="() => { investAccountQuery.offset = investAccounts.length}"
                />
            </div>
            
            
            <div class="flex flex-col gap-4">
                <UiOverviewKpi
                    :is-loading="isKpiLoading"
                    :is-spending-period="analyticRange.isSpendingPeriod"
                    :period="period ?? { startDate: new Date(), endDate: new Date() } as SpendingPeriod"
                    :cashflow="kpi?.cashflow ?? 0"
                    :saving-rate="kpi?.savingRate ?? 0"
                />

                <UiOverviewTopSpend
                    :is-loading="isLoadingTopSpend"
                    :is-spending-period="analyticRange.isSpendingPeriod"
                    :items="topSpendByCategories ?? []"
                />

                <UiOverviewTopGoal
                    :is-loading="isLoadingGoal"
                    :goals="goals ?? []"
                />
            </div>
        </div>
    </UiPage> 
</template>

<style scoped lang="scss">
</style>
