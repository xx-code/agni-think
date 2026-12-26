import type { ListResponse } from "~/types/api";
import type { AgentResponse, ChatAgentResponse, ChatPersonnalFinanceAdvisorResponse } from "~/types/api/agent";
import type { List } from "~/types/ui";
import type { Agent, ChatAgent, ChatPersonnalFinanceAdvisor } from "~/types/ui/agent";

export function chatAgentMessageResponseToChatAgentMessage(data: ChatPersonnalFinanceAdvisorResponse): ChatPersonnalFinanceAdvisor {
    return data 
}

export function toAgent(data: AgentResponse): Agent {
    return data
}

export function toListAgents(data: ListResponse<AgentResponse>): List<Agent> {
    return {
        items: data.items.map(i => toAgent(i)),
        total: data.total
    }
}

export function toChatAgent(data: ChatAgentResponse): ChatAgent {
    return {
        response: data.response,
        sessionId: data.session_id,
        toolUsage: data.tool_usage,
        usageMetadata: data.usage_metadata
    }
}