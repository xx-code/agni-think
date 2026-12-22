<script setup lang="ts">
import { ModalEditBudget, SlideOverQuickInvoicesView } from "#components"
import { getLocalTimeZone } from "@internationalized/date"
import { computed, ref } from "vue"
import { ApiLinkBuilder } from '~/utils/ApiLinkBuilder'
import { API_ROUTES } from '~/shared/routes'
import { budgetFilterToBudgetQueryRequest, budgetResponseToBudget, listBudgetsResponseToListBudgets, budgetToBudgetCard } from '~/mappers/budget'
import type { CreatedRequest, ListResponse } from '~/types/api'
import type { BudgetQueryFilterRequest, GetBudgetResponse, UpdateBudgetRequest } from '~/types/api/budget'
import type { BudgetTotalSummaryResponse } from '~/types/api/analytics'
import type { BudgetFilter, BudgetType, EditBudgetType } from "~/types/ui/budget"
import useLazyInifinteScroll from '~/composables/ui/useLazyInfiniteScroll'

const isLoadingSummary = ref(false)

const filter = reactive<BudgetFilter>({
    offset: 0,
    limit: 5,
    queryAll: false,
    periodTypes: [],
    showArchived: false
})

const {
    data: budgets,
    query,
    totalData: totalBudget,
    loading: isLoading,
    hasMore,
    loadData,
    emptyData
} = useLazyInifinteScroll<BudgetQueryFilterRequest, GetBudgetResponse, BudgetType>(
    API_ROUTES.BUDGETS.GET_BUDGETS,
    API_ROUTES.BUDGETS.GET_BUDGET,
    listBudgetsResponseToListBudgets,
    budgetResponseToBudget,
    budgetFilterToBudgetQueryRequest(filter)
)

const { data: summary } = useAsyncData('page-budget-summary', async () => {
    isLoadingSummary.value = true
    const res = await ApiLinkBuilder.route<BudgetTotalSummaryResponse>(API_ROUTES.ANALYTICS.BUDGET_TOTAL_SUMMARY).execute()
    isLoadingSummary.value = false

    return {
        total: res.totalBudget,
        spend: res.totalSpend,
        remain: res.totalBudget - res.totalSpend
    }
}, {
    watch: [budgets]
})

const overlay = useOverlay()
const modalEditBudget = overlay.create(ModalEditBudget)
const slideOverQuickInvoices = overlay.create(SlideOverQuickInvoicesView)
const toast = useToast()

const listTypeDateDisplay = computed(() => ([
    {
        label: 'Jours' as const,
        type: "checkbox" as const,
        onSelect(e: Event) { 
            e.preventDefault()
            onAddPeriodTag('Day', 'Jours')
        } 
    },
    {
        label: 'Semaine' as const,
        type: "checkbox" as const,
        onSelect(e: Event) { 
            e.preventDefault()
            onAddPeriodTag('Week', 'Semaines')
        } 
    },
    {
        label: 'Mois' as const,
        type: "checkbox" as const,
        onSelect(e: Event) {
            e.preventDefault()
            onAddPeriodTag('Month', 'Mois')
        } 
    },
    {
        label: 'Année' as const,
        type: "checkbox" as const,
        onSelect(e: Event) {
            e.preventDefault()
            onAddPeriodTag( 'Year',  'Années')
        } 
    }
]))

function onAddPeriodTag(id: string, label: string) {
    if (!filter.periodTypes?.find(i => i.id === id)) {
        filter.periodTypes?.push({id: id, label: label}) 
    }
}

function onRemovePeriodTag(id: string) {
    filter.periodTypes = filter.periodTypes?.filter(i => i.id !== id)
}

watch(filter, () => {
    emptyData()
    Object.assign(query, budgetFilterToBudgetQueryRequest(filter))
}, { deep: true })

async function refreshBudgetList() {
    emptyData()
    await loadData()
}

async function onSubmitBudget(value: EditBudgetType, oldValue?: BudgetType) {
    try {
        if (oldValue) {
            await ApiLinkBuilder.route(API_ROUTES.BUDGETS.UPDATE_BUDGET).params({id: oldValue.id}).body({
                title: value.title,
                target: value.target,
                schedule: {
                    repeater: value.repeater,
                    dueDate: value.dueDate.toDate(getLocalTimeZone()).toISOString(),
                }
            }).execute()
        } else {
            await ApiLinkBuilder.route<CreatedRequest>(API_ROUTES.BUDGETS.CREATE_BUDGET).body({
                title: value.title,
                target: value.target,
                schedule: {
                    repeater: value.repeater,
                    dueDate: value.dueDate.toDate(getLocalTimeZone()).toISOString(),
                }
            }).execute()
        } 

        await refreshBudgetList()

        toast.add({
            title: 'Succès',
            description: oldValue ? 'Budget mis à jour' : 'Budget créé',
            color: 'success'
        })
    } catch(err) {
        toast.add({
            title: 'Erreur budget',
            description: 'Erreur lors de la soumission: ' + err,
            color: 'error'
        })
    }
}

async function openModalBudget(budgetId?: string) { 
    let budget: BudgetType | undefined
    if (budgetId) {
        budget = await ApiLinkBuilder.route<GetBudgetResponse>(API_ROUTES.BUDGETS.GET_BUDGET).params({id: budgetId}).mapper(budgetResponseToBudget).execute()
    }

    modalEditBudget.open({
        budget: budget,
        onSubmit: onSubmitBudget
    }) 
}

const onDeleteBudget = async (budgetId: string) => {
    try {
        await ApiLinkBuilder.route(API_ROUTES.BUDGETS.DELETE_BUDGET).params({id: budgetId}).execute()
        await refreshBudgetList()
        toast.add({
            title: 'Succès',
            description: 'Budget supprimé',
            color: 'success'
        })
    } catch (err) {
        toast.add({
            title: 'Erreur',
            description: 'Impossible de supprimer le budget',
            color: 'error'
        })
    }
}

const onArchiveBudget = async (budgetId: string, archive: boolean) => {
    try {
        const request: UpdateBudgetRequest = { archive }
        await ApiLinkBuilder
            .route(API_ROUTES.BUDGETS.UPDATE_BUDGET)
            .params({ id: budgetId })
            .body(request)
            .execute()
        await refreshBudgetList()
        toast.add({
            title: 'Succès',
            description: archive ? 'Budget archivé' : 'Budget restauré',
            color: 'success'
        })
    } catch (err) {
        toast.add({
            title: 'Erreur',
            description: err instanceof Error ? err.message : 'Impossible de modifier l’archive du budget',
            color: 'error'
        })
    }
}

const openInvoiceView = async (budgetId: string) => {
    try {
        slideOverQuickInvoices.open({
            budgetIds: [budgetId]
        })
    } catch (err) {
        console.log(err)
    } 
}

async function showMoreBudget() {
    if (!hasMore.value)
        return 

    query.offset = budgets.value.length
}

</script>

<template>
    <UiPage>
        <UiPageHeader 
            title="Mes Budgets"
            :button="
                {
                    icon: 'i-lucide-plus',
                    label: 'Ajouter un budget'
                }
            "
            subtitle="Gerer tous les budgets"
            @click-button="openModalBudget()"
        />

        <div class="grid md:grid-cols-3 gap-5 mb-10 grid-cols-1">
            <UiBannerAccountant 
                title="Budget Total"
                :icon="{ name: 'i-lucide-target', backgroundColor: 'color-mix(in srgb, var(--ui-primary) 10%, transparent)', fontColor: 'var(--ui-primary)'}"
                :amount="summary?.total ?? 0"
                :is-loading="isLoadingSummary"
            />

            <UiBannerAccountant 
                title="Dépensé"
                :icon="{ name: 'i-lucide-piggy-bank', backgroundColor: 'color-mix(in srgb, var(--ui-error) 10%, transparent)', fontColor: 'var(--ui-error)'}"
                :amount="summary?.spend ?? 0"
                :is-loading="isLoadingSummary"
            />

            <UiBannerAccountant 
                title="Restant"
                :icon="{ name: 'i-lucide-trending-up', backgroundColor: 'color-mix(in srgb, var(--ui-success) 10%, transparent)', fontColor: 'var(--ui-success)'}"
                :amount="summary?.remain ?? 0"
                :is-loading="isLoadingSummary"
            />
        </div>

        <!-- Action Bar -->
        <div class="flex justify-between items-center flex-wrap">
            <div class="flex">
                <div class="flex items-center gap-1">
                    <div class="">
                        <UButton 
                            icon="i-lucide-calendar-1" 
                            size="xl" 
                            class="p-3"
                            variant="outline" 
                            color="neutral"
                        />
                    </div>

                    <UDropdownMenu :items="listTypeDateDisplay" @click.stop>
                        <UButton 
                            icon="i-lucide-calendar-1" 
                            trailing-icon="i-lucide-chevron-down"
                            size="xl" 
                            variant="outline" 
                            label="Periode"
                            color="neutral"
                        />
                    </UDropdownMenu>
                    
                    <USeparator class="mx-2" orientation="vertical" />

                    <UCheckbox v-model="filter.showArchived" label="Afficher archive" />
                </div> 

                <div class="flex items-center flex-wrap gap-2">
                    <UiTagButton 
                        v-for="period in filter.periodTypes"
                        :key="period.id"
                        removable
                        :label="period.label"
                        @remove="onRemovePeriodTag(period.id)"
                    />
                </div>
            </div>

            <!-- <div>
                <UButton 
                    icon="i-lucide-plus" 
                    label="Nouveau Budget" 
                    size="xl" 
                    class="add-button"
                    @click="openModalBudget()"
                />
            </div>  -->
        </div>

        <!-- Budget Grid -->
        <div class="grid grid-cols-1 gap-4 sm:grid-cols-[repeat(auto-fill,minmax(280px,1fr))] md:grid-cols-[repeat(auto-fill,minmax(340px,1fr))] md:gap-6">
            <TransitionGroup name="budget-list">
                <UiBudgetCard 
                    v-for="budget in budgets"
                    :key="budget.id"
                    :budget="budgetToBudgetCard(budget)"
                    :is-archived="filter.showArchived"
                    @click="() => openInvoiceView(budget.id)"
                    @update="(id) => openModalBudget(id)"
                    @delete="(id) => onDeleteBudget(id)"
                    @archive="(id, archive) => onArchiveBudget(id, archive)"
                />
            </TransitionGroup>

            <template v-if="isLoading">
                <UiBudgetCardSkeleton
                    v-for="skeleton in (budgets.length ? 1 : 3)"
                    :key="`budget-skeleton-${skeleton}`"
                />
            </template>

            <div 
                v-if="!isLoading && hasMore"
                class="p-5 rounded-xl bg-default border border-dashed border-accented h-full flex justify-center cursor-pointer hover:shadow-xs"
                @click="showMoreBudget()" >
                <div class="flex items-center my-8">
                    <span>Afficher plus</span> 
                    <UIcon name="i-lucide-arrow-right" />
                </div>                
            </div>

            <UiEmptyState 
                v-if="!isLoading && budgets?.length === 0 && totalBudget == 0"
                icon="i-lucide-target"
                title="Aucun fond"
                description="Commencez par créer votre premier fond"
                @new="openModalBudget()"
            />
        </div>
    </UiPage>
</template>
