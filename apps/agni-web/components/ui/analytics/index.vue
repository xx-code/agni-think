<script setup lang="ts">
import { UiAnalyticsListForecastSlider } from '#components'
import { CalendarDate, DateFormatter, getLocalTimeZone } from '@internationalized/date'
import { computed, reactive, ref, shallowRef, watch, type Ref } from 'vue'
import { forcastSpendingResponseToForcastSpending } from '~/mappers/analytics'
import { API_ROUTES } from '~/shared/routes'
import type { ForcastSpendingRequest, ForcastSpendingResponse } from '~/types/api/analytics'
import type { ForcastSpending } from '~/types/ui/analytics'

type AdjustableForecastItem = {
    description: string
    amount: number
    maxAmount: number
}

export type AdjustedPrecentage = {
    fixSpend: number
    fixColor: string
    variableSpend: number
    variableColor: string
    contributionSpend: number
    contributionColor: string
    freezeSpend: number
    freezeColor: string
    budgetSpend: number
    budgetColor: string
}

const {
    data: period,
    pending: isLoadingPeriod,
    error: periodError
} = useInProgressSpendingPeriod()
const {
    data: userProfile,
    pending: isLoadingProfile,
    error: profileError
} = useUserProfile(computed(() => period.value?.spendingPeriodTemplateId))

const isLoading = ref(false)
const startDate = shallowRef<CalendarDate>()
const endDate = shallowRef<CalendarDate>()
const savingAdditionalIncome = reactive<{ savingAccountId: string, amount: number }[]>([])
const budgetIds = ref<string[]>()
const errorMessage = ref<string>()
const forecast = ref<ForcastSpending>()
const computeWithContributions = ref(false)

const adjustments = reactive({
    incomes: [] as AdjustableForecastItem[],
    fixExpenses: [] as AdjustableForecastItem[],
    variableExpenses: [] as AdjustableForecastItem[],
    freezeExpenses: [] as AdjustableForecastItem[],
    contributions: [] as AdjustableForecastItem[],
    budgetExpenses: [] as AdjustableForecastItem[]
})

// undefined = use the system value
const balanceOverride = ref<number>()
const savingRateOverride = ref<number>()
const incomeOverride = ref<number>()

// Last balance returned by the backend without an override
const systemBalance = ref(0)

function localValue(override: Ref<number | undefined>, system: () => number) {
    return computed({
        get: () => override.value ?? system(),
        set: (value: number | null | undefined) => {
            // An empty field removes the override
            if (typeof value !== 'number' || !Number.isFinite(value)) {
                override.value = undefined
            } else if (value !== (override.value ?? system())) {
                override.value = value
            }
        }
    })
}

const balance = localValue(balanceOverride, () => systemBalance.value)
const savingRate = localValue(savingRateOverride, () => userProfile.value?.savingPercentage ?? 0)
const income = localValue(incomeOverride, () => sumAmounts(adjustments.incomes))

const hasOverrides = computed(() =>
    [balanceOverride, savingRateOverride, incomeOverride].some(o => o.value !== undefined))

function resetOverrides() {
    balanceOverride.value = undefined
    savingRateOverride.value = undefined
    incomeOverride.value = undefined
}

const df = new DateFormatter('fr-CA', { dateStyle: 'medium' })

const currency = {
    style: 'currency',
    currency: 'CAD',
    currencyDisplay: 'narrowSymbol'
} as const

watch(period, activePeriod => {
    if (!activePeriod) return

    startDate.value = dateToCalendarDate(activePeriod.startDate)
    endDate.value = dateToCalendarDate(activePeriod.endDate)
}, { immediate: true })

const canRunForecast = computed(() => (
    !!period.value &&
    !!userProfile.value &&
    !!startDate.value &&
    !!endDate.value &&
    endDate.value.compare(startDate.value) >= 0 &&
    !isLoadingPeriod.value &&
    !isLoadingProfile.value &&
    !isLoading.value
))

const isLoadingSetup = computed(() => (
    isLoadingPeriod.value || (!!period.value && isLoadingProfile.value)
))

const setupError = computed(() => periodError.value?.message ?? profileError.value?.message)

function makeAdjustableItems(items: ForcastSpending['incomes']): AdjustableForecastItem[] {
    return items.map(item => ({
        ...item,
        maxAmount: Math.max(item.amount * 2, 100)
    }))
}

function sumAmounts(items: { amount: number }[] = []): number {
    return items.reduce((total, item) => total + item.amount, 0)
}

const adjustedSpending = computed<ForcastSpending | undefined>(() => {
    if (!forecast.value) return undefined

    const fixed = sumAmounts(adjustments.fixExpenses)
    const variable = sumAmounts(adjustments.variableExpenses)
    const freeze = sumAmounts(adjustments.freezeExpenses)
    const budget = sumAmounts(adjustments.budgetExpenses)
    const contribution = sumAmounts(adjustments.contributions)

    const totalExpense = fixed + variable + freeze + budget
        + (computeWithContributions.value ? contribution : 0)
    const saving = income.value * (savingRate.value / 100)
    const toItems = (items: AdjustableForecastItem[]) =>
        items.map(({ description, amount }) => ({ description, amount }))

    return {
        ...forecast.value,
        currentBalance: balance.value,
        incomes: toItems(adjustments.incomes),
        fixExpenses: toItems(adjustments.fixExpenses),
        variableExpenses: toItems(adjustments.variableExpenses),
        freezeExpenses: toItems(adjustments.freezeExpenses),
        budgetExpenses: toItems(adjustments.budgetExpenses),
        contributions: toItems(adjustments.contributions),
        expectedIncome: roundNumber(income.value),
        totalExpectedIncome: roundNumber(income.value) + roundNumber(balance.value),
        expectedFixExpense: roundNumber(fixed),
        expectedVariableExpense: roundNumber(variable),
        expectedPlanFreezeExpense: roundNumber(freeze),
        expectedBudgetExpense: roundNumber(budget),
        expectedContribution: roundNumber(contribution),
        totalExpectedExpense: roundNumber(totalExpense),
        expectedSaving: roundNumber(saving),
        remainAmount: roundNumber(balance.value + income.value - totalExpense - saving)
    }
})

const adjustedPercentage = computed<AdjustedPrecentage>(() => {
    const spending = adjustedSpending.value
    const percentage = (amount = 0) =>
        spending?.totalExpectedIncome ? computePercentage(spending.totalExpectedIncome, amount) : 0

    return {
        fixSpend: percentage(spending?.expectedFixExpense),
        fixColor: 'bg-[#3385ff]',
        variableSpend: percentage(spending?.expectedVariableExpense),
        variableColor: 'bg-[#62d476]',
        contributionSpend: computeWithContributions.value
            ? percentage(spending?.expectedContribution)
            : 0,
        contributionColor: 'bg-[#ffdb14]',
        freezeSpend: percentage(spending?.expectedPlanFreezeExpense),
        freezeColor: 'bg-[#a78bfa]',
        budgetSpend: percentage(spending?.expectedBudgetExpense),
        budgetColor: 'bg-[#2693e6]'
    }
})

async function runForecast() {
    const profile = userProfile.value
    const forecastStartDate = startDate.value
    const forecastEndDate = endDate.value

    if (!period.value || !profile || !forecastStartDate || !forecastEndDate) return

    const sentBalance = balanceOverride.value
    errorMessage.value = undefined
    isLoading.value = true
    try {
        const result = await ApiLinkBuilder
            .route<ForcastSpendingResponse>(API_ROUTES.ANALYTICS.FORCAST_SPENDING)
            .body({
                startDate: forecastStartDate.toDate(getLocalTimeZone()).toISOString(),
                endDate: forecastEndDate.toDate(getLocalTimeZone()).toISOString(),
                computeWithContributions: computeWithContributions.value,
                savingAdditionalIncome: savingAdditionalIncome.map(item => ({ ...item })),
                overrideAccountsBalance: sentBalance,
                savingRate: savingRate.value,
                budgetIds: budgetIds.value ?? profile.budgetIds
            } satisfies ForcastSpendingRequest)
            .mapper(forcastSpendingResponseToForcastSpending)
            .execute()

        forecast.value = result
        if (sentBalance === undefined) systemBalance.value = result.currentBalance
        incomeOverride.value = undefined

        adjustments.incomes = makeAdjustableItems(result.incomes)
        adjustments.fixExpenses = makeAdjustableItems(result.fixExpenses)
        adjustments.variableExpenses = makeAdjustableItems(result.variableExpenses)
        adjustments.freezeExpenses = makeAdjustableItems(result.freezeExpenses)
        adjustments.contributions = makeAdjustableItems(result.contributions)
        adjustments.budgetExpenses = makeAdjustableItems(result.budgetExpenses)
    } catch (err) {
        errorMessage.value = 'La simulation a échoué. Réessayez. Erreur: ' + (err instanceof Error ? err.message : '')
    } finally {
        isLoading.value = false
    }
}

const hasAutoRunForecast = ref(false)
watch(canRunForecast, canRun => {
    if (!canRun || hasAutoRunForecast.value) return

    hasAutoRunForecast.value = true
    void runForecast()
}, { immediate: true })
</script>

<template>
    <UiPage>
        <div v-if="isLoadingSetup" class="flex items-center gap-2 text-sm text-neutral-500">
            <UIcon name="i-lucide-loader-circle" class="size-4 animate-spin" />
            <span>Chargement du profil et de la période en cours…</span>
        </div>

        <UAlert
            v-else-if="setupError"
            color="error"
            variant="soft"
            title="Impossible de charger les données de prévision"
            :description="setupError"
        />

        <UAlert
            v-else-if="!period"
            color="warning"
            variant="soft"
            title="Aucune période de dépenses en cours"
            description="Créez ou activez une période de dépenses avant de lancer une prévision."
        />

        <div v-else-if="startDate && endDate" class="space-y-6">
            <div class="grid grid-cols-1 gap-3 sm:grid-cols-2">
                <UFormField label="Du">
                    <UPopover>
                        <UButton color="neutral" variant="subtle" icon="i-lucide-calendar" class="w-full justify-start">
                            {{ df.format(startDate.toDate(getLocalTimeZone())) }}
                        </UButton>
                        <template #content>
                            <UCalendar v-model="startDate" />
                        </template>
                    </UPopover>
                </UFormField>
                <UFormField label="Au">
                    <UPopover>
                        <UButton color="neutral" variant="subtle" icon="i-lucide-calendar" class="w-full justify-start">
                            {{ df.format(endDate.toDate(getLocalTimeZone())) }}
                        </UButton>
                        <template #content>
                            <UCalendar v-model="endDate" />
                        </template>
                    </UPopover>
                </UFormField>
            </div>

            <div class="flex justify-end">
                <UButton
                    :label="forecast ? 'Recalculer la prévision' : 'Lancer la prévision'"
                    icon="i-lucide-sparkles"
                    :loading="isLoading"
                    :disabled="!canRunForecast"
                    @click="runForecast"
                />
            </div>

            <p v-if="errorMessage" class="text-sm text-red-500">{{ errorMessage }}</p>
            <p v-if="endDate.compare(startDate) < 0" class="text-sm text-red-500">
                La date de fin doit être postérieure ou égale à la date de début.
            </p>

            <div v-if="adjustedSpending" class="space-y-8">
                <UiAnalyticsHeadForecast
                    :total-expense="adjustedSpending.totalExpectedExpense"
                    :remain="adjustedSpending.remainAmount"
                    :saving="adjustedSpending.expectedSaving"
                />

                <section class="space-y-4 rounded-xl border border-neutral-200 p-4 sm:p-5">
                    <div class="grid grid-cols-1 gap-4 sm:grid-cols-3">
                        <UFormField label="Solde">
                            <UInputNumber
                                v-model="balance"
                                :format-options="currency"
                                :increment="false"
                                :decrement="false"
                                class="w-full"
                            />
                        </UFormField>

                        <UFormField label="Taux d’épargne cible (%)">
                            <UInputNumber
                                v-model="savingRate"
                                :min="0"
                                :max="100"
                                :format-options="{ maximumFractionDigits: 2 }"
                                :increment="false"
                                :decrement="false"
                                class="w-full"
                            />
                        </UFormField>

                        <UFormField :label="`Revenu net (${adjustments.incomes.length} ${adjustments.incomes.length > 1 ? 'paies' : 'paie'})`">
                            <UInputNumber
                                v-model="income"
                                :min="0"
                                :format-options="currency"
                                :increment="false"
                                :decrement="false"
                                class="w-full"
                            />
                        </UFormField>
                    </div>

                    <div class="flex flex-wrap items-center justify-between gap-3">
                        <USwitch v-model="computeWithContributions" label="Inclure les contributions" />
                        <UButton
                            v-if="hasOverrides"
                            label="Valeurs du système"
                            icon="i-lucide-rotate-ccw"
                            color="neutral"
                            variant="ghost"
                            size="sm"
                            @click="resetOverrides"
                        />
                    </div>
                </section>

                <UiAnalyticsForcastRepresentationBar 
                    :value="adjustedPercentage"
                    :compute-contribution="computeWithContributions" />

                <div class="divide-y divide-neutral-200">
                    <UiAnalyticsListForecastSlider
                        v-for="section in [
                            { key: 'budgetExpenses', title: 'Budgets', percentage: adjustedPercentage.budgetSpend, color: adjustedPercentage.budgetColor, total: adjustedSpending.expectedBudgetExpense },
                            { key: 'fixExpenses', title: 'Dépenses fixes', percentage: adjustedPercentage.fixSpend, color: adjustedPercentage.fixColor, total: adjustedSpending.expectedFixExpense },
                            { key: 'variableExpenses', title: 'Dépenses variables', percentage: adjustedPercentage.variableSpend, color: adjustedPercentage.variableColor, total: adjustedSpending.expectedVariableExpense },
                            { key: 'contributions', title: 'Contributions', percentage: adjustedPercentage.contributionSpend, color: adjustedPercentage.contributionColor, total: adjustedSpending.expectedContribution },
                            { key: 'freezeExpenses', title: 'Transactions gelées', percentage: adjustedPercentage.freezeSpend, color: adjustedPercentage.freezeColor, total: adjustedSpending.expectedPlanFreezeExpense }
                        ] as const"
                        :key="section.key"
                        v-model="adjustments[section.key]"
                        class="py-5 first:pt-0"
                        :title="section.title"
                        :percentage="section.percentage"
                        :color="section.color"
                        :total="section.total"
                        :is-loading="isLoading"
                    />
                </div>
            </div>
        </div>
    </UiPage>
</template>