import { describe, it, expect, vi, afterEach } from 'vitest'
import { consumeEventStream } from '~/utils/sse'

function mockStream(chunks: string[]) {
    const encoder = new TextEncoder()
    const stream = new ReadableStream({
        start(controller) {
            for (const chunk of chunks) controller.enqueue(encoder.encode(chunk))
            controller.close()
        }
    })

    vi.stubGlobal('fetch', vi.fn(async () => new Response(stream, {
        status: 200,
        headers: { 'content-type': 'text/event-stream' }
    })))
}

const builder = {
    buildOptions: () => ({ url: '/api/agents/agent-1/stream-run', method: 'POST', body: { message: 'salut' } })
} as any

describe('consumeEventStream', () => {
    afterEach(() => vi.unstubAllGlobals())

    it('passes JSON events as parsed objects', async () => {
        mockStream(['event: message\ndata: {"delta":"Bonjour"}\n\n'])
        const chunks: unknown[] = []

        await consumeEventStream(builder, { onChunk: chunk => chunks.push(chunk) })

        expect(chunks).toEqual([{ delta: 'Bonjour' }])
    })

    it('passes plain-text events as strings without failing', async () => {
        mockStream(['data: Votre solde est de 1 200 €\n\ndata:  et 50 € d\'épargne\n\n'])
        const chunks: unknown[] = []

        await consumeEventStream(builder, { onChunk: chunk => chunks.push(chunk) })

        expect(chunks).toEqual(['Votre solde est de 1 200 €', " et 50 € d'épargne"])
    })

    it('reports SSE error events', async () => {
        mockStream(['event: error\ndata: {"detail":"Agent indisponible"}\n\n'])
        const onError = vi.fn()

        await expect(consumeEventStream(builder, { onChunk: () => {}, onError })).rejects.toThrow('Agent indisponible')
        expect(onError).toHaveBeenCalledWith('Agent indisponible')
    })
})
