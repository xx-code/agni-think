import { describe, it, expect } from 'vitest'
import { extractChatChunk } from '~/utils/chatStream'

describe('extractChatChunk', () => {
    it('extracts raw text streamed by an SSE event', () => {
        expect(extractChatChunk('Votre solde est de 1 200 €')).toEqual({ text: 'Votre solde est de 1 200 €', sessionId: undefined })
    })

    it('ignores the OpenAI [DONE] sentinel', () => {
        expect(extractChatChunk('[DONE]').text).toBe('')
    })

    it('extracts delta content from OpenAI-like chunks', () => {
        expect(extractChatChunk({
            choices: [{ delta: { content: '**Solde**' }, finish_reason: null }],
            session_id: 'session-1'
        })).toEqual({ text: '**Solde**', sessionId: 'session-1' })
    })

    it('extracts the final agent response payload', () => {
        expect(extractChatChunk({
            response: '| Budget | Montant |\n| --- | --- |\n| Courses | 150 € |',
            session_id: 'session-2',
            usage_metadata: { tokens: 42 },
            tool_usage: [{ name: 'get_balance' }]
        })).toEqual({
            text: '| Budget | Montant |\n| --- | --- |\n| Courses | 150 € |',
            sessionId: 'session-2'
        })
    })

    it('extracts nested JSON encoded in a string data field', () => {
        expect(extractChatChunk({
            data: JSON.stringify({ delta: 'Bonjour', sessionId: 'session-3' })
        })).toEqual({ text: 'Bonjour', sessionId: 'session-3' })
    })

    it('ignores metadata-only events', () => {
        expect(extractChatChunk({
            type: 'usage',
            usage_metadata: { input_tokens: 10 },
            session_id: 'session-4'
        })).toEqual({ text: '', sessionId: 'session-4' })
    })
})
