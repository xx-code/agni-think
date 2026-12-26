import { API_ROUTES } from '~/shared/routes'
import type { ChatAgentRequest } from '~/types/api/agent'
import { extractChatChunk } from '~/utils/chatStream'
import { consumeEventStream } from '~/utils/sse'

export type ChatRole = 'user' | 'assistant'

export type ChatMessage = {
    id: string
    role: ChatRole
    content: string
    status?: 'sending' | 'error'
}

export function useAccountingChat() {
    const sessionId = useState<string>('accounting-chat-session-id', () => crypto.randomUUID())
    const messages = useState<ChatMessage[]>('accounting-chat-messages', () => [])
    const isLoading = useState('accounting-chat-loading', () => false)
    const { data: profile, refresh: refreshProfile } = useUserProfile()

    let abortController: AbortController | null = null

    async function sendMessage(question: string) {
        const trimmed = question.trim()
        if (!trimmed || isLoading.value) return

        if (!profile.value) {
            try {
                await refreshProfile()
            } catch {
                // Let the missing-agent message below explain the issue
            }
        }

        const agentId = profile.value?.aiCfoAgentId
        const pendingId = crypto.randomUUID()

        messages.value.push({ id: crypto.randomUUID(), role: 'user', content: trimmed })
        messages.value.push({ id: pendingId, role: 'assistant', content: '', status: 'sending' })
        isLoading.value = true

        function setAssistant(content: string, status?: 'sending' | 'error') {
            const index = messages.value.findIndex(m => m.id === pendingId)
            if (index >= 0) {
                messages.value.splice(index, 1, { id: pendingId, role: 'assistant', content, status })
            }
        }

        if (!agentId) {
            setAssistant("Aucun agent CFO n'est configuré. Sélectionne-le dans les paramètres.", 'error')
            isLoading.value = false
            return
        }

        abortController = new AbortController()
        let content = ''

        try {
            await consumeEventStream<unknown>(
                ApiLinkBuilder
                    .route(API_ROUTES.AGENTS.STREAM_RUN)
                    .params({ id: agentId })
                    .body({
                        session_id: sessionId.value,
                        message: trimmed
                    } satisfies ChatAgentRequest),
                {
                    onChunk: (chunk) => {
                        const { text, sessionId: streamSessionId } = extractChatChunk(chunk)
                        if (streamSessionId) sessionId.value = streamSessionId
                        if (!text) return

                        content += text
                        setAssistant(content)
                    }
                },
                abortController.signal
            )

            if (!content) {
                setAssistant("L'agent n'a pas retourné de réponse.", 'error')
            }
        } catch (err: any) {
            if (err?.name === 'AbortError') return
            setAssistant("Désolé, une erreur est survenue. Réessaie dans un instant.", 'error')
        } finally {
            abortController = null
            isLoading.value = false
        }
    }

    function reset() {
        abortController?.abort()
        messages.value = []
        sessionId.value = crypto.randomUUID()
    }

    return { messages, isLoading, sendMessage, reset }
}
