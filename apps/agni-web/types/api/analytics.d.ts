export type GetEstimationLeftAmountResponse = {
    estimateAmount: number
    balanceScheduleIncome: number
    balanceScheduleSpend: number
    balanceFreezeSchedule: number
    balanceFreeze: number
    balanceBudget: number
}

export type GetEstimationLeftAmountRequest = {
    startDate: string
    endDate: string
}

// export type GetIncomeByDescription = {
//     label: string
//     income: number
// }


// Saving
export type GetSavingAnalysticRequest = {
    period: string
    interval: number
    startDate: string 
}
export type GetSavingAnalysticResponse = {
    savings: number[]
    investments: number[]
    savingRates: number[] 
    investmentRates: number[]
}

export type GetFundTotalSummary = {
    totalTarget: number 
    totalBalance: number
}

export type BudgetTotalSummaryResponse = {
    totalBudget: number
    totalSpend: number
}

export type PatrimonySummaryResponse = {
    networth: number,
    passNetworth: number,
    totalAsset: number,
    passTotalAsset: number,
    totalLiability: number,
    passTotalLiability: number,
    monthlyEvolutionPerc: number
}

export type NetWorthPeriodResponse = {
    date: string,
    networth: number
}

export type PatrimonyEvolutionResponse = {
    networthByPeriod: NetWorthPeriodResponse[],
    breakdown: Map<string, NetWorthPeriodResponse[]>
}

export type QueryPatrimonyEvolution = {
    period: string
    interval: number
}

// CATEGORY
export type GetSpendCategoryResponse = {
    categoryId: string
    title: string
    color: string
    icon: string
    spends: number[]
}

export type GetSpendCategoryRequest = {
    period: string
    interval: number
    startDate: string 
    offset: number
    limit: number
    queryAll: boolean
}

// TAG
export type GetSpendTagRequest = {
    period: string
    interval: number
    startDate: string 
    offset: number
    limit: number
    queryAll: boolean
    categoryId?: string
}

export type GetProvisionSummaryResponse = {
    activesProvision: number,
    initialValue: number,
    accountingTotalValue: number,
    costByMonth: number,
    monthlyPayment: number
}

export type GetScheduleInvoiceSummaryResponse = {
    totalPlan: number,
    totalAmount: number
}

export type ForcastSpendingRequest = {
    startDate: string
    endDate: string
    computeWithContributions: boolean
    savingAdditionalIncome: {savingAccountId: string, amount: number}[]
    overrideAccountsBalance?: number
    savingRate? :number
    budgetIds: string[]
}

export type ForcastSpendingResponse = {
    currentBalance: number
    remainAmount: number
    totalExpectedIncome: number
    totalExpectedExpense: number
    expectedIncome: number
    expectedFixExpense: number
    expectedVariableExpense: number
    expectedPlanFreezeExpense: number
    expectedBudgetExpense: number
    expectedSaving: number
    expectedContribution: number
    incomes: {description: string, amount: number}[],
    fixExpenses: {description: string, amount: number}[]
    variableExpenses: {description: string, amount: number}[]
    freezeExpenses: {description: string, amount: number}[]
    contributions: {description: string, amount: number}[]
    budgetExpenses: {description: string, amount: number}[]
}

type GetSpendTagResponse = {
    tagId: string
    spends: number[]
}

// annual outlook
export type GetSpendByCategoryOutlook = {
    categoryId: string
    spend: number
}
export type GetAnnualOutlookResponse = {
    incomeOutlook: number,
    spendOutlook: number,
    budgetOutlook: number,
    savingMargin: number,
    currentIncomeOutlook: number,
    currentSpendOutlook: number,
    currentBudgetOutlook: number,
    currentSaving: number,
    spendByCategoriesOutlook: GetSpendByCategoryOutlook[],
    currentSpendByCategoryOutlook: GetSpendByCategoryOutlook[]
}

// budgeting rule
// Analytics endpoints only read startDate + period + interval, endDate is not supported
export type GetBudgetingRuleRequest = {
    period?: string // Year, Month, Week, Day
    interval?: number
    startDate?: string
}

export type GetBudgetingRuleResponse = {
    ratioSaving: number
    ratioFixCost: number
    ratioVariableCost: number
    savingAmount: number
    fixCost: number
    variableCost: number
    income: number
}

export type QueryScheduleInvoiceSummary = {
    startDate?: string
    endDate?: string,
    types?: string[]
}