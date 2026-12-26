import type { AgentResponse, ChatAgentResponse } from "../api/agent"

export type AgentSavegoalAdviceType = {
    saveGoalId: string,
    title: string,
    amountSuggest: number,
    reason: string
}

export type PlanningAgentAdvisorType = {
    comment: string
    suggestGoalPlanning: AgentSavegoalAdviceType[] 
}

export type ChatPersonnalFinanceAdvisor = ChatPersonnalFinanceAdvisorResponse

export type Agent = AgentResponse

export type ChatAgent = Omit<ChatAgentResponse, 'session_id' | 'usage_metadata' | 'tool_usage' > & {
    sessionId: string,
    usageMetadata?: any,
    toolUsage?: any
}