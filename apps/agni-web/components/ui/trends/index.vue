<script setup lang="ts">
import { ref, reactive, computed, watch } from 'vue'
import { formatBudgetDataForChart } from '~/utils/formatBudgetDataForChart'
import { getListTime } from '~/utils/getListTime'
import { ApiLinkBuilder } from '~/utils/ApiLinkBuilder'
import { API_ROUTES } from '~/shared/routes'
import { savingAnalyticResponseToSavingAnalytic } from '~/mappers/analytics'
import { budgetFilterToBudgetQueryRequest, listBudgetsResponseToListBudgets } from '~/mappers/budget'
import { listCategoriesResponseToListCategories } from '~/mappers/category'
import { toFund } from '~/mappers/fund'
import { listInvoicesResponseToListInvoices } from '~/mappers/invoice'
import type { ListResponse } from '~/types/api'
import type { GetSavingAnalysticRequest, GetSavingAnalysticResponse, GetSpendCategoryRequest, GetSpendCategoryResponse } from '~/types/api/analytics'
import type { GetCategoryResponse } from '~/types/api/category'
import type { GetFundResponse, QueryFilterFundRequest } from '~/types/api/fund'
import type { GetBalanceResponse, GetInvoiceResponse, QueryBalanceByPeriod } from '~/types/api/transaction'
import type { SavingAnalysticType } from '~/types/ui/analytics'
import type { InvoiceFilter } from '~/types/ui/transaction'
import { ModalForecastSpending } from '#components'
import { withPaletteAlpha } from '~/utils/palette'

const palette = usePalette()
import { listAccountsResponseToListAccountWithDetail, listAccountsToListAccount } from '~/mappers/account'
import type { GetAccountResponse } from '~/types/api/account'

const overlay = useOverlay()
const modalForcastSpending = overlay.create(ModalForecastSpending) 

// ─── Calendar ─────────────────────────────────────────────────────────────────
const calendarSelection = reactive<{
  period: 'Year' | 'Month' | 'Week'
  interval: number
  showNumber: number
  startDate: string
}>({
  period: 'Month',
  interval: 1,
  showNumber: 6,
  startDate: (() => {
    const d = new Date()
    d.setMonth(d.getMonth() - 6)
    d.setDate(1)
    return d.toISOString()
  })()
})

watch(
  () => [calendarSelection.period, calendarSelection.interval, calendarSelection.showNumber],
  () => {
    const d = new Date()
    if (calendarSelection.period === 'Month')
    {
      d.setMonth(d.getMonth() - calendarSelection.showNumber * calendarSelection.interval)
      d.setDate(1)
    }
    else if (calendarSelection.period === 'Week')
      d.setDate(d.getDate() - calendarSelection.showNumber * calendarSelection.interval * 7)
    else if (calendarSelection.period === 'Year')
      d.setFullYear(d.getFullYear() - calendarSelection.showNumber * calendarSelection.interval)

    calendarSelection.startDate = d.toISOString()
  },
)

// ─── Period selector ──────────────────────────────────────────────────────────
const dateDisplayed = ref('Mois')
const periodOptions = [
  { label: 'Bi-hebdo', type: 'checkbox' as const, onSelect(e: Event) { e.preventDefault(); Object.assign(calendarSelection, { period: 'Week', interval: 2, showNumber: 6 }); dateDisplayed.value = 'Bi-hebdo' } },
  { label: 'Mois', type: 'checkbox' as const, onSelect(e: Event) { e.preventDefault(); Object.assign(calendarSelection, { period: 'Month', interval: 1, showNumber: 6 }); dateDisplayed.value = 'Mois' } },
  { label: 'Trimestre', type: 'checkbox' as const, onSelect(e: Event) { e.preventDefault(); Object.assign(calendarSelection, { period: 'Month', interval: 3, showNumber: 4 }); dateDisplayed.value = 'Trimestre' } },
  { label: 'Semestre', type: 'checkbox' as const, onSelect(e: Event) { e.preventDefault(); Object.assign(calendarSelection, { period: 'Month', interval: 6, showNumber: 4 }); dateDisplayed.value = 'Semestre' } },
  { label: 'Année', type: 'checkbox' as const, onSelect(e: Event) { e.preventDefault(); Object.assign(calendarSelection, { period: 'Year', interval: 1, showNumber: 3 }); dateDisplayed.value = 'Année' } },
]

// ─── Data fetching ────────────────────────────────────────────────────────────
const balanceData = ref<GetBalanceResponse[]>([])
const isLoading = ref(false)
const savingData = ref<SavingAnalysticType | null>(null)
const spendCategoryData = ref<{ categoryId: string; spends: number[] }[]>([])

async function fetchBalance() {
  isLoading.value = true
  try {
    balanceData.value = await ApiLinkBuilder.route<GetBalanceResponse[]>(API_ROUTES.INVOICES.GET_BALANCES_BY_PERIOD).query({
      period: calendarSelection.period.toLowerCase(),
      interval: calendarSelection.interval,
      dateFrom: calendarSelection.startDate,
      isFreeze: false,
    } as QueryBalanceByPeriod).execute()
  } catch (e) { balanceData.value = [] }
  finally { isLoading.value = false }
}

async function fetchSavings() {
  try {
    savingData.value = await ApiLinkBuilder.route<GetSavingAnalysticResponse>(API_ROUTES.ANALYTICS.SAVINGS).query({
      period: calendarSelection.period.toLowerCase(),
      interval: calendarSelection.interval,
      startDate: calendarSelection.startDate,
    } as GetSavingAnalysticRequest).mapper(savingAnalyticResponseToSavingAnalytic).execute()
  } catch (e) { savingData.value = null }
}

async function fetchSpendCategories() {
  try {
    const res = await ApiLinkBuilder.route<ListResponse<GetSpendCategoryResponse>>(API_ROUTES.ANALYTICS.SPEND_CATEGORIES).query({
      period: calendarSelection.period.toLowerCase(),
      interval: calendarSelection.interval,
      startDate: calendarSelection.startDate,
      offset: 0,
      limit: 0,
      queryAll: true
    } as GetSpendCategoryRequest).execute()

    spendCategoryData.value = res.items ?? []

  } catch (e) { spendCategoryData.value = [] }
}

watch(() => calendarSelection.startDate, () => { fetchBalance(); fetchSavings(); fetchSpendCategories() }, { immediate: true })

// ─── Supporting data ──────────────────────────────────────────────────────────
const { data: utils } = useAsyncData('utils+all+dashboard', async () => {
  const query = { limit: 0, offset: 0, queryAll: true}
  const [categories, budgets, accounts, goals] = await Promise.all([
    ApiLinkBuilder.route<ListResponse<GetCategoryResponse>>(API_ROUTES.CATEGORIES.GET_CATEGORIES).query(query).mapper(listCategoriesResponseToListCategories).execute(),
    ApiLinkBuilder.route(API_ROUTES.BUDGETS.GET_BUDGETS).query(budgetFilterToBudgetQueryRequest({...query, loadBalance: false})).mapper(listBudgetsResponseToListBudgets).execute(),
    ApiLinkBuilder.route<ListResponse<GetAccountResponse>>(API_ROUTES.ACCOUNTS.GET_ACCOUNTS).query({limit: 0, offset: 0, queryAll: true}).mapper(listAccountsToListAccount).execute(),
    (async () => {
      const res = await ApiLinkBuilder.route<ListResponse<GetFundResponse>>(API_ROUTES.FUNDS.GET_FUNDS).query(query as QueryFilterFundRequest).execute()
      return {
        items: res.items.map(data => toFund(data)),
        total: res.total
      }
    })()
  ])
  return {
    categories,
    budgets,
    accounts,
    goals
  }
})

const paramsTransaction = reactive<InvoiceFilter>({ offset: 0, limit: 5, status: 'Pending' })
const { data: transactions } = useAsyncData('pagination+dashboard', async () => {
  const res = await ApiLinkBuilder.route<ListResponse<GetInvoiceResponse>>(API_ROUTES.INVOICES.GET_INVOICES).query(paramsTransaction).mapper(listInvoicesResponseToListInvoices).execute()

  return res  
}) 

const getCategory = (id: string) => utils.value?.categories.items.find(i => i.id === id)
function pct(prev: number, curr: number) { return prev === 0 ? 0 : ((curr - prev) / Math.abs(prev)) * 100 }

// ─── Labels ───────────────────────────────────────────────────────────────────
const labels = computed(() => getListTime(calendarSelection.period, { count: calendarSelection.showNumber, spacing: calendarSelection.interval }))

// ─── KPIs ─────────────────────────────────────────────────────────────────────
const incomeKpi = computed(() => {
  const arr = balanceData.value.map(b => b.income)
  const current = arr.at(-1) ?? 0; const prev = arr.at(-2) ?? 0
  return { current, change: pct(prev, current), positive: current >= prev }
})
const spendKpi = computed(() => {
  const arr = balanceData.value.map(b => b.spend)
  const current = arr.at(-1) ?? 0; const prev = arr.at(-2) ?? 0
  return { current, change: pct(prev, current), positive: current <= prev }
})
const cashflowKpi = computed(() => {
  const arr = balanceData.value.map(b => b.balance)
  const current = arr.at(-1) ?? 0; const prev = arr.at(-2) ?? 0
  return { current, change: pct(prev, current), positive: current >= 0 }
})
const savingKpi = computed(() => {
  const rate = (savingData.value?.savingRates?.at(-1) ?? 0) * 100
  const amount = savingData.value?.savings?.at(-1) ?? 0
  return { rate, amount, positive: rate >= 10 }
})

// ─── Charts ───────────────────────────────────────────────────────────────────
const chartOpts = { responsive: true, maintainAspectRatio: false, plugins: { legend: { display: false } } }
const donutOpts = { responsive: true, maintainAspectRatio: false, cutout: '70%', plugins: { legend: { display: false } } }

const cashflowChartData = computed(() => ({
  labels: labels.value,
  datasets: [
    { label: 'Revenus', data: balanceData.value.map(b => b.income), backgroundColor: palette.value.success, borderRadius: 6, borderWidth: 0 },
    { label: 'Dépenses', data: balanceData.value.map(b => b.spend), backgroundColor: palette.value.error, borderRadius: 6, borderWidth: 0 },
  ],
}))

const balanceLineData = computed(() => ({
  labels: labels.value,
  datasets: [{
    label: 'Solde net',
    data: balanceData.value.map(b => b.balance),
    borderColor: palette.value.primary,
    backgroundColor: withPaletteAlpha(palette.value.primary, 0.08),
    fill: true, tension: 0.4, borderWidth: 2, pointRadius: 3,
  }],
}))

const categoryTotals = computed(() =>
  spendCategoryData.value
    .map(item => ({ categoryId: item.categoryId, total: item.spends.at(-1) ?? 0 }))
    .filter(i => i.total > 0).sort((a, b) => b.total - a.total).slice(0, 6),
)

const spendDonutData = computed(() => {
  const top = categoryTotals.value
  const cats = top.map(i => getCategory(i.categoryId))
  return {
    labels: cats.map(c => c?.title ?? '?'),
    datasets: [{ data: top.map(i => i.total), backgroundColor: cats.map(c => c?.color ?? palette.value.primary), borderWidth: 2, borderColor: palette.value.bg, hoverOffset: 8 }],
  }
})

const topCategories = computed(() =>
  spendCategoryData.value
    .map(item => ({ categoryId: item.categoryId, spend: item.spends.at(-1) ?? 0 }))
    .filter(i => i.spend > 0).sort((a, b) => b.spend - a.spend).slice(0, 5),
)

const savingsChartData = computed(() => ({
  labels: labels.value,
  datasets: [
    { label: 'Épargne', data: savingData.value?.savings ?? [], backgroundColor: palette.value.primary, borderRadius: 6, borderWidth: 0 },
    { label: 'Investissement', data: savingData.value?.investments ?? [], backgroundColor: withPaletteAlpha(palette.value.primary, 0.5), borderRadius: 6, borderWidth: 0 },
  ],
}))

const budgetChartData = computed(() => formatBudgetDataForChart(utils.value?.budgets.items))

// ─── Modal ────────────────────────────────────────────────────────────────────
type ModalType = 'spend' | 'saving' | 'budget' | 'goals' | null
const modal = ref<ModalType>(null)
const modalTitles: Record<NonNullable<ModalType>, string> = {
  spend: 'Dépenses par catégories',
  saving: 'Épargne & Investissements',
  budget: 'Budgets',
  goals: "Objectifs d'épargne",
}

function openPrevisionSpending() {

    modalForcastSpending.open({
      budgets: utils.value?.budgets.items.map(i => ({ id: i.id, title: i.title})) ?? [], 
      savingAccounts: utils.value?.accounts.items.map(i => ({ id: i.id, title: i.title})) ?? [] 
    })
}
</script>

<template>
  <!-- Root: warm off-white, no dark -->
  <div class="text-default">

    <div class="mx-auto px-4 sm:px-6 lg:px-8 py-8 pb-16">

      <!-- ── Header ── -->
      <div class="flex flex-col sm:flex-row sm:items-center justify-between gap-4 mb-8">
        <div>
          <p class="text-xs uppercase tracking-widest text-dimmed font-medium mb-1">Vue d'ensemble</p>
          <h1 class="text-2xl font-bold tracking-tight text-default">Tableau de Bord</h1>
        </div>
        <div class="flex items-center gap-2">
            <UButton
                label="Prévision de dépenses"
                icon="i-lucide-sparkles"
                color="neutral"
                variant="outline"
                @click="openPrevisionSpending"
            />
            <UDropdownMenu :items="periodOptions">
                <button class="flex items-center gap-2 px-4 py-2 rounded-xl border border-default bg-default text-sm font-medium text-default shadow-sm hover:border-accented hover:bg-elevated transition-colors cursor-pointer">
                    <UIcon name="i-lucide-calendar-days" class="text-dimmed" />
                    {{ dateDisplayed }}
                    <UIcon name="i-lucide-chevron-down" class="text-dimmed text-xs" />
                </button>
            </UDropdownMenu>
        </div>
      </div>

      <!-- ── Loading ── -->
      <div v-if="isLoading" class="flex flex-col items-center justify-center gap-3 py-24 text-dimmed">
        <div class="w-8 h-8 rounded-full border-2 border-default border-t-indigo-500 animate-spin" />
        <span class="text-sm">Chargement…</span>
      </div>

      <template v-else>

        <!-- ── KPI Cards ── -->
        <div class="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-4 mb-5">

          <!-- Income — green tint -->
          <div class="flex items-center gap-4 p-5 rounded-2xl bg-success/10 border border-success/30 hover:shadow-md hover:shadow-success/20 transition-all duration-200">
            <div class="w-11 h-11 rounded-xl flex items-center justify-center bg-success text-inverted shrink-0 shadow-sm">
              <UIcon name="i-lucide-arrow-down-to-line" class="text-lg" />
            </div>
            <div class="min-w-0 flex flex-col gap-0.5">
              <span class="text-[10px] uppercase tracking-widest text-success font-semibold">Revenus</span>
              <span class="text-xl font-bold tracking-tight text-default truncate">{{ formatCurrency(incomeKpi.current) }}</span>
              <span :class="['inline-flex items-center gap-1 text-[10px] font-semibold px-2 py-0.5 rounded-full w-fit', incomeKpi.positive ? 'bg-success/10 text-success' : 'bg-error/10 text-error']">
                <UIcon :name="incomeKpi.positive ? 'i-lucide-trending-up' : 'i-lucide-trending-down'" />
                {{ incomeKpi.change > 0 ? '+' : '' }}{{ incomeKpi.change.toFixed(1) }}%
              </span>
            </div>
          </div>

          <!-- Spend — rose tint -->
          <div class="flex items-center gap-4 p-5 rounded-2xl bg-error/10 border border-error/30 hover:shadow-md hover:shadow-error/20 transition-all duration-200">
            <div class="w-11 h-11 rounded-xl flex items-center justify-center bg-error text-inverted flex-shrink-0 shadow-sm">
              <UIcon name="i-lucide-arrow-up-from-line" class="text-lg" />
            </div>
            <div class="min-w-0 flex flex-col gap-0.5">
              <span class="text-[10px] uppercase tracking-widest text-error font-semibold">Dépenses</span>
              <span class="text-xl font-bold tracking-tight text-default truncate">{{ formatCurrency(spendKpi.current) }}</span>
              <span :class="['inline-flex items-center gap-1 text-[10px] font-semibold px-2 py-0.5 rounded-full w-fit', spendKpi.positive ? 'bg-success/10 text-success' : 'bg-error/10 text-error']">
                <UIcon :name="spendKpi.positive ? 'i-lucide-trending-down' : 'i-lucide-trending-up'" />
                {{ spendKpi.change > 0 ? '+' : '' }}{{ spendKpi.change.toFixed(1) }}%
              </span>
            </div>
          </div>

          <!-- Cashflow — blue tint -->
          <div class="flex items-center gap-4 p-5 rounded-2xl bg-info/10 border border-info/30 hover:shadow-md hover:shadow-info/20 transition-all duration-200">
            <div class="w-11 h-11 rounded-xl flex items-center justify-center bg-info text-inverted flex-shrink-0 shadow-sm">
              <UIcon name="i-lucide-arrow-right-left" class="text-lg" />
            </div>
            <div class="min-w-0 flex flex-col gap-0.5">
              <span class="text-[10px] uppercase tracking-widest text-info font-semibold">Solde net</span>
              <span :class="['text-xl font-bold tracking-tight truncate', cashflowKpi.positive ? 'text-success' : 'text-error']">
                {{ formatCurrency(cashflowKpi.current) }}
              </span>
              <span :class="['inline-flex items-center gap-1 text-[10px] font-semibold px-2 py-0.5 rounded-full w-fit', cashflowKpi.positive ? 'bg-success/10 text-success' : 'bg-error/10 text-error']">
                <UIcon :name="cashflowKpi.positive ? 'i-lucide-trending-up' : 'i-lucide-trending-down'" />
                {{ cashflowKpi.change > 0 ? '+' : '' }}{{ cashflowKpi.change.toFixed(1) }}%
              </span>
            </div>
          </div>

          <!-- Saving rate — violet tint -->
          <div class="flex items-center gap-4 p-5 rounded-2xl bg-primary/10 border border-primary/30 hover:shadow-md hover:shadow-primary/20 transition-all duration-200">
            <div class="w-11 h-11 rounded-xl flex items-center justify-center bg-primary text-inverted flex-shrink-0 shadow-sm">
              <UIcon name="i-lucide-piggy-bank" class="text-lg" />
            </div>
            <div class="min-w-0 flex flex-col gap-0.5">
              <span class="text-[10px] uppercase tracking-widest text-primary font-semibold">Taux d'épargne</span>
              <span :class="['text-xl font-bold tracking-tight', savingKpi.positive ? 'text-success' : 'text-error']">
                {{ savingKpi.rate.toFixed(1) }}%
              </span>
              <span :class="['inline-flex items-center gap-1 text-[10px] font-semibold px-2 py-0.5 rounded-full w-fit', savingKpi.positive ? 'bg-success/10 text-success' : 'bg-error/10 text-error']">
                <UIcon :name="savingKpi.positive ? 'i-lucide-check-circle-2' : 'i-lucide-alert-circle'" />
                {{ savingKpi.positive ? '≥ 10 % ✓' : '< 10 %' }}
              </span>
            </div>
          </div>
        </div>

        <!-- ── Charts Row 1 ── -->
        <div class="grid grid-cols-1 lg:grid-cols-3 gap-4 mb-4">

          <!-- Money Flow (2 cols) -->
          <div class="lg:col-span-2 rounded-2xl bg-default border border-muted shadow-sm overflow-hidden hover:shadow-md transition-shadow duration-200">
            <div class="flex items-center justify-between px-5 py-4 border-b border-muted">
              <h2 class="text-sm font-semibold text-default">Money Flow</h2>
              <div class="flex items-center gap-4 text-[11px] text-dimmed font-medium">
                <span class="flex items-center gap-1.5"><span class="w-2 h-2 rounded-full bg-success" />Revenus</span>
                <span class="flex items-center gap-1.5"><span class="w-2 h-2 rounded-full bg-error" />Dépenses</span>
              </div>
            </div>
            <div class="p-5 h-56">
              <BarChart :data="cashflowChartData" :options="chartOpts" />
            </div>
          </div>

          <!-- Net balance line -->
          <div class="rounded-2xl bg-default border border-muted shadow-sm overflow-hidden hover:shadow-md transition-shadow duration-200">
            <div class="flex items-center justify-between px-5 py-4 border-b border-muted">
              <h2 class="text-sm font-semibold text-default">Solde net</h2>
              <span class="flex items-center gap-1.5 text-[11px] text-dimmed font-medium">
                <span class="w-2 h-2 rounded-full bg-info" />Solde
              </span>
            </div>
            <div class="p-5 h-56">
              <LineChart :data="balanceLineData" :options="chartOpts" />
            </div>
          </div>
        </div>

        <!-- ── Charts Row 2 ── -->
        <div class="grid grid-cols-1 lg:grid-cols-3 gap-4 mb-5">

          <!-- Savings (2 cols) -->
          <div
            class="lg:col-span-2 rounded-2xl bg-default border border-muted shadow-sm overflow-hidden cursor-pointer hover:shadow-md transition-shadow duration-200"
            @click="modal = 'saving'">
            <div class="flex items-center justify-between px-5 py-4 border-b border-muted">
              <h2 class="text-sm font-semibold text-default">Épargne & Investissements</h2>
              <div class="flex items-center gap-4 text-[11px] text-dimmed font-medium">
                <span class="flex items-center gap-1.5"><span class="w-2 h-2 rounded-full bg-primary" />Épargne</span>
                <span class="flex items-center gap-1.5"><span class="w-2 h-2 rounded-full bg-primary" />Invest.</span>
              </div>
            </div>
            <div class="p-5 h-48">
              <BarChart :data="savingsChartData" :options="chartOpts" />
            </div>
          </div>

          <!-- Spend donut -->
          <div
            class="rounded-2xl bg-default border border-muted shadow-sm overflow-hidden cursor-pointer hover:shadow-md transition-shadow duration-200"
            @click="modal = 'spend'">
            <div class="flex items-center justify-between px-5 py-4 border-b border-muted">
              <h2 class="text-sm font-semibold text-default">Catégories</h2>
              <UIcon name="i-lucide-external-link" class="text-dimmed text-sm" />
            </div>
            <div class="p-5">
              <div class="h-36">
                <DoughnutChart :data="spendDonutData" :options="donutOpts" />
              </div>
              <ul class="mt-3 flex flex-col gap-2">
                <li
                  v-for="item in categoryTotals.slice(0, 5)"
                  :key="item.categoryId"
                  class="flex items-center gap-2">
                  <span class="w-2 h-2 rounded-full flex-shrink-0" :style="{ background: getCategory(item.categoryId)?.color ?? palette.value.primary }" />
                  <span class="flex-1 text-[11px] text-muted truncate">{{ getCategory(item.categoryId)?.title ?? '—' }}</span>
                  <span class="text-[11px] font-semibold text-default">{{ formatCurrency(item.total) }}</span>
                </li>
              </ul>
            </div>
          </div>
        </div>

        <!-- ── Bottom Row ── -->
        <div class="grid grid-cols-1 lg:grid-cols-3 gap-4">

          <!-- Top-5 categories -->
          <div class="rounded-2xl bg-default border border-muted shadow-sm overflow-hidden">
            <div class="px-5 py-4 border-b border-muted">
              <h2 class="text-sm font-semibold text-default">Top dépenses — période actuelle</h2>
            </div>
            <div class="p-5">
              <div v-if="topCategories.length === 0" class="flex flex-col items-center gap-2 py-8 text-dimmed text-sm">
                <UIcon name="i-lucide-inbox" class="text-3xl" />
                <span>Aucune dépense</span>
              </div>
              <ul v-else class="flex flex-col gap-3.5">
                <li v-for="(item, i) in topCategories" :key="item.categoryId" class="flex items-center gap-2.5">
                  <span class="text-[10px] text-dimmed w-3 text-right flex-shrink-0 font-medium">{{ i + 1 }}</span>
                  <UIcon
                    :name="getCategory(item.categoryId)?.icon ?? 'i-lucide-circle'"
                    class="flex-shrink-0 text-base"
                    :style="{ color: getCategory(item.categoryId)?.color ?? palette.value.primary }" />
                  <span class="w-20 flex-shrink-0 text-[11px] text-muted truncate font-medium">
                    {{ getCategory(item.categoryId)?.title ?? '—' }}
                  </span>
                  <div class="flex-1 h-1.5 rounded-full bg-elevated overflow-hidden">
                    <div
                      class="h-full rounded-full transition-all duration-500"
                      :style="{
                        width: topCategories[0]?.spend ? `${(item.spend / topCategories[0].spend) * 100}%` : '0%',
                        background: getCategory(item.categoryId)?.color ?? palette.value.primary,
                      }" />
                  </div>
                  <span class="text-[11px] font-semibold flex-shrink-0 text-default">{{ formatCurrency(item.spend) }}</span>
                </li>
              </ul>
            </div>
          </div>

          <!-- Goals -->
          <div
            class="rounded-2xl bg-default border border-muted shadow-sm overflow-hidden cursor-pointer hover:shadow-md transition-shadow duration-200"
            @click="modal = 'goals'">
            <div class="flex items-center justify-between px-5 py-4 border-b border-muted">
              <h2 class="text-sm font-semibold text-default">Etat des fonds</h2>
              <UIcon name="i-lucide-external-link" class="text-dimmed text-sm" />
            </div>
            <div class="p-5">
              <div v-if="utils?.goals.items?.length" class="flex flex-col items-center gap-2 py-8 text-dimmed text-sm">
                <UIcon name="i-lucide-target" class="text-3xl" />
                <span>Aucun objectif</span>
              </div>
              <ul v-else class="flex flex-col gap-4">
                <li v-for="goal in utils?.goals.items" :key="goal.id" class="flex flex-col gap-1.5">
                  <div class="flex items-baseline justify-between">
                    <span class="text-sm font-medium text-default truncate">{{ goal.title }}</span>
                    <span class="text-[11px] font-bold text-primary flex-shrink-0 ml-2">
                      {{ ((goal.balance / goal.target) * 100).toFixed(0) }}%
                    </span>
                  </div>
                  <div class="h-2 rounded-full bg-elevated overflow-hidden">
                    <div
                      class="h-full rounded-full bg-gradient-to-r from-primary to-primary transition-all duration-500"
                      :style="{ width: `${Math.min((goal.balance / goal.target) * 100, 100)}%` }" />
                  </div>
                  <div class="flex gap-1 text-[10px] text-dimmed font-medium">
                    <span class="text-primary">{{ formatCurrency(goal.balance) }}</span>
                    <span>/ {{ formatCurrency(goal.target) }}</span>
                  </div>
                </li>
              </ul>
            </div>
          </div>

          <!-- Pending transactions -->
          <div class="rounded-2xl bg-default border border-muted shadow-sm overflow-hidden">
            <div class="px-5 py-4 border-b border-muted">
              <h2 class="text-sm font-semibold text-default">Transactions en attente</h2>
            </div>
            <div class="p-5">
              <div v-if="!transactions?.items?.length" class="flex flex-col items-center gap-2 py-8 text-dimmed text-sm">
                <UIcon name="i-lucide-clock" class="text-3xl" />
                <span>Aucune transaction</span>
              </div>
              <ul v-else class="flex flex-col gap-3">
                <li v-for="tx in transactions.items" :key="tx.id" class="flex items-center gap-3">
                  <div :class="['w-9 h-9 rounded-xl flex items-center justify-center text-sm flex-shrink-0 font-medium', tx.mouvement === 'INCOME' ? 'bg-success/10 text-success' : 'bg-error/10 text-error']">
                    <UIcon :name="tx.mouvement === 'INCOME' ? 'i-lucide-arrow-down-left' : 'i-lucide-arrow-up-right'" />
                  </div>
                  <div class="flex-1 min-w-0">
                    <p class="text-sm font-medium text-default truncate">
                      {{ (tx.transactions?.length > 0 && tx.transactions[0]?.description) ?? '—' }}
                    </p>
                    <p class="text-[10px] text-dimmed">{{ new Date(tx.date).toLocaleDateString('fr-FR') }}</p>
                  </div>
                  <span :class="['text-sm font-bold flex-shrink-0', tx.mouvement === 'INCOME' ? 'text-success' : 'text-error']">
                    {{ tx.mouvement === 'INCOME' ? '+' : '-' }}{{ formatCurrency(tx.total) }}
                  </span>
                </li>
              </ul>
            </div>
          </div>
        </div>

      </template>
    </div>

    <!-- ── Modal ── -->
    <UModal v-model="modal" :ui="{ wrapper: 'max-w-2xl' }">
      <div v-if="modal" class="bg-default rounded-2xl border border-muted shadow-xl p-6">

        <div class="flex items-center justify-between mb-6">
          <h2 class="text-base font-bold text-default">{{ modalTitles[modal] }}</h2>
          <button
            class="w-8 h-8 rounded-xl border border-default text-dimmed flex items-center justify-center hover:bg-default transition-colors cursor-pointer"
            @click="modal = null">
            <UIcon name="i-lucide-x" class="text-sm" />
          </button>
        </div>

        <!-- Spend -->
        <div v-if="modal === 'spend'" class="flex flex-col gap-5">
          <div class="h-52">
            <DoughnutChart :data="spendDonutData" :options="{ ...donutOpts, plugins: { legend: { display: true, position: 'right', labels: { color: palette.value.textMuted, boxWidth: 10, font: { size: 11 } } } } }" />
          </div>
          <ul class="flex flex-col gap-2.5">
            <li v-for="(item, i) in topCategories" :key="item.categoryId" class="flex items-center gap-3">
              <span class="text-[10px] text-dimmed w-3 text-right flex-shrink-0">{{ i + 1 }}</span>
              <span class="w-2 h-2 rounded-full flex-shrink-0" :style="{ background: getCategory(item.categoryId)?.color ?? palette.value.primary }" />
              <span class="flex-1 text-xs text-muted truncate">{{ getCategory(item.categoryId)?.title ?? '—' }}</span>
              <div class="w-28 h-1.5 rounded-full bg-elevated overflow-hidden">
                <div class="h-full rounded-full transition-all duration-500"
                  :style="{ width: topCategories[0]?.spend ? `${(item.spend / topCategories[0].spend) * 100}%` : '0%', background: getCategory(item.categoryId)?.color ?? palette.value.primary }" />
              </div>
              <span class="text-sm font-semibold flex-shrink-0 text-default">{{ formatCurrency(item.spend) }}</span>
            </li>
          </ul>
        </div>

        <!-- Saving -->
        <div v-if="modal === 'saving'" class="flex flex-col gap-5">
          <div class="h-52">
            <BarChart :data="savingsChartData" :options="{ ...chartOpts, plugins: { legend: { display: true, labels: { color: palette.value.textMuted, boxWidth: 10, font: { size: 11 } } } } }" />
          </div>
          <div class="flex flex-wrap gap-2">
            <div v-for="(rate, i) in (savingData?.savingRates ?? [])" :key="i"
              :class="['flex flex-col items-center px-3 py-2 rounded-xl border text-xs font-semibold', rate >= 0.1 ? 'bg-success/10 border-success/30 text-success' : 'bg-error/10 border-error/30 text-error']">
              <span class="text-[10px] font-normal text-dimmed mb-0.5">{{ labels[i] }}</span>
              <span>{{ (rate * 100).toFixed(1) }}%</span>
            </div>
          </div>
        </div>

        <!-- Budget -->
        <div v-if="modal === 'budget'" class="flex flex-col gap-5">
          <div class="h-52">
            <DoughnutChart :data="budgetChartData" :options="{ ...donutOpts, plugins: { legend: { display: true, position: 'right', labels: { color: palette.value.textMuted, boxWidth: 10, font: { size: 11 } } } } }" />
          </div>
          <ul class="flex flex-col gap-3">
            <li v-for="b in (utils?.budgets.items ?? [])" :key="b.id" class="flex flex-col gap-1.5">
              <div class="flex justify-between text-sm">
                <span class="font-medium text-default">{{ b.title }}</span>
                <span class="text-xs text-dimmed">{{ formatCurrency(b.currentBalance) }} / {{ formatCurrency(b.target) }}</span>
              </div>
              <div class="h-2 rounded-full bg-elevated overflow-hidden">
                <div class="h-full rounded-full bg-gradient-to-r from-info to-info transition-all duration-500"
                  :style="{ width: `${Math.min((b.currentBalance / b.target) * 100, 100)}%` }" />
              </div>
            </li>
          </ul>
        </div>

        <!-- Goals -->
        <div v-if="modal === 'goals'">
          <ul class="flex flex-col gap-4">
            <li v-for="goal in (utils?.goals.items ?? [])" :key="goal.id"
              class="p-4 rounded-xl bg-default border border-muted flex flex-col gap-2">
              <div class="flex justify-between items-baseline">
                <span class="font-semibold text-default">{{ goal.title }}</span>
                <span class="text-sm font-bold text-primary">{{ ((goal.balance / goal.target) * 100).toFixed(1) }}%</span>
              </div>
              <div class="h-2 rounded-full bg-accented overflow-hidden">
                <div class="h-full rounded-full bg-linear-to-r from-primary to-primary transition-all duration-500"
                  :style="{ width: `${Math.min((goal.balance / goal.target) * 100, 100)}%` }" />
              </div>
              <div class="flex gap-1.5 text-xs">
                <span class="font-semibold text-primary">{{ formatCurrency(goal.balance) }}</span>
                <span class="text-dimmed">/ {{ formatCurrency(goal.target) }}</span>
              </div>
            </li>
          </ul>
        </div>

      </div>
    </UModal>

  </div>
</template>