export type AgentAdvisorRequest = {
    amountToAllocate: number
    futureAmountToAllocate: number
    estimationPeriodStart: string
    estimationPeriodEnd: string
    wishSpends: { amount: number, description: string } []
}


export type AgentSavegoalAdviceResponse = {
    saveGoalId: string,
    title: string,
    amountSuggest: number,
    reason: string
}

export type AgentPlanningAdvisorResponse = {
    comment: string
    suggestGoalPlanning: AgentSavegoalAdviceResponse[] 
}

export type CashflowRequest = {
    period: string
    periodTime: number
    showNumber: number
}

export type ChatPersonnalFinanceAdvisorRequest = {
    session_id: string
    model: string
    question: string
}

export type ChatPersonnalFinanceAdvisorResponse = {
    message: string
}

// AI factory
export type AgentResponse = {
    id: string
    name: string
}

export type ChatAgentRequest = {
    message: string
    session_id: string
}

export type ChatAgentResponse = {
    response: string
    session_id: string
    usage_metadata?: any
    tool_usage?: any
}