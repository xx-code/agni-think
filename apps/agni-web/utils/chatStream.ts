/**
 * Normalizes the different payload shapes returned by AI agent streams
 * (SSE JSON events, OpenAI-like deltas, raw text chunks, final responses)
 * into plain text that can be rendered as Markdown.
 */

const TEXT_KEYS = [
    'choices',
    'delta',
    'content',
    'text',
    'output_text',
    'outputText',
    'response',
    'answer',
    'token',
    'chunk',
    'result',
    'message',
    'output',
    'data'
] as const

const IGNORED_KEYS = new Set([
    'session_id',
    'sessionId',
    'usage_metadata',
    'usageMetadata',
    'tool_usage',
    'toolUsage',
    'tool_calls',
    'toolCalls',
    'usage',
    'metadata',
    'id',
    'role',
    'type',
    'event',
    'model',
    'created',
    'status',
    'finish_reason',
    'finishReason',
    'index'
])

function isRecord(value: unknown): value is Record<string, unknown> {
    return typeof value === 'object' && value !== null && !Array.isArray(value)
}

function parseJsonString(value: unknown): unknown {
    if (typeof value !== 'string') return value

    const trimmed = value.trim()
    if (!((trimmed.startsWith('{') && trimmed.endsWith('}')) || (trimmed.startsWith('[') && trimmed.endsWith(']')))) {
        return value
    }

    try {
        return JSON.parse(trimmed)
    } catch {
        return value
    }
}

function extractText(value: unknown, depth = 0): string {
    if (depth > 8) return ''

    const payload = parseJsonString(value)
    if (typeof payload === 'string') {
        return payload === '[DONE]' ? '' : payload
    }
    if (Array.isArray(payload)) {
        return payload.map(item => extractText(item, depth + 1)).join('')
    }
    if (!isRecord(payload)) return ''

    for (const key of TEXT_KEYS) {
        const entry = payload[key]
        if (entry !== undefined && entry !== null) {
            const text = extractText(entry, depth + 1)
            if (text) return text
        }
    }

    let text = ''
    for (const [key, entry] of Object.entries(payload)) {
        if (IGNORED_KEYS.has(key)) continue
        text += extractText(entry, depth + 1)
    }
    return text
}

function extractSessionId(value: unknown, depth = 0): string | undefined {
    if (depth > 4) return undefined

    const payload = parseJsonString(value)
    if (Array.isArray(payload)) {
        for (const item of payload) {
            const found = extractSessionId(item, depth + 1)
            if (found) return found
        }
        return undefined
    }
    if (!isRecord(payload)) return undefined

    for (const key of ['session_id', 'sessionId']) {
        const candidate = payload[key]
        if (typeof candidate === 'string' && candidate) return candidate
    }

    for (const key of ['data', 'result', 'response', 'message']) {
        const found = extractSessionId(payload[key], depth + 1)
        if (found) return found
    }

    return undefined
}

export function extractChatChunk(chunk: unknown): { text: string; sessionId?: string } {
    return {
        text: extractText(chunk),
        sessionId: extractSessionId(chunk)
    }
}
