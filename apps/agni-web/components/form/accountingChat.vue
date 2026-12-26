<script lang="ts" setup>
import { renderMarkdown } from '~/utils/markdown'

const { messages, isLoading, sendMessage, reset } = useAccountingChat()
const draft = ref('')
const scrollContainer = ref<HTMLElement | null>(null)
const copiedId = ref<string | null>(null)

const suggestions = [
    'Quel est mon solde de trésorerie actuel ?',
    'Fais-moi un résumé des dépenses du mois',
    'Est-ce que je peux me permettre cet achat ?'
]

async function handleSend(text?: string) {
    const question = text ?? draft.value
    if (!question.trim()) return
    draft.value = ''
    await sendMessage(question)
    await nextTick()
    scrollToBottom()
}

function scrollToBottom() {
    if (scrollContainer.value) {
        scrollContainer.value.scrollTop = scrollContainer.value.scrollHeight
    }
}

function onKeydown(e: KeyboardEvent) {
    if (e.key === 'Enter' && !e.shiftKey) {
        e.preventDefault()
        handleSend()
    }
}

async function copyMessage(id: string, content: string) {
    try {
        await navigator.clipboard.writeText(content)
        copiedId.value = id
        setTimeout(() => {
            if (copiedId.value === id) copiedId.value = null
        }, 1500)
    } catch {
        // Clipboard unavailable (insecure context or denied permission)
    }
}

watch(messages, () => nextTick(scrollToBottom), { deep: true })
</script>

<template>
    <div class="flex h-120 w-96 flex-col overflow-hidden rounded-lg">
        <div class="flex items-center gap-2 border-b border-default px-4 py-3">
            <div class="flex h-8 w-8 items-center justify-center rounded-full bg-primary/10 dark:bg-primary">
                <UIcon name="i-lucide-bot" class="h-4 w-4 text-primary dark:text-muted" />
            </div>
            <div class="flex-1">
                <p class="text-sm font-semibold text-default dark:text-highlighted">Agent CFO</p>
                <p class="text-xs text-muted">Assistant financier</p>
            </div>
            <UButton
                v-if="messages.length"
                variant="ghost"
                color="neutral"
                size="xs"
                icon="i-lucide-rotate-ccw"
                aria-label="Nouvelle conversation"
                @click="reset"
            />
        </div>

        <div ref="scrollContainer" class="flex-1 space-y-3 overflow-y-auto px-4 py-3">
            <div v-if="!messages.length" class="flex h-full flex-col items-center justify-center gap-3 text-center">
                <UIcon name="i-lucide-sparkles" class="h-6 w-6 text-dimmed" />
                <p class="text-sm text-muted">Pose une question sur tes finances</p>
                <div class="flex w-full flex-col gap-1.5">
                    <UButton
                        v-for="s in suggestions"
                        :key="s"
                        variant="soft"
                        color="neutral"
                        size="xs"
                        class="justify-start"
                        @click="handleSend(s)"
                    >
                        {{ s }}
                    </UButton>
                </div>
            </div>

            <div
                v-for="msg in messages"
                :key="msg.id"
                class="group flex min-w-0 items-end gap-1"
                :class="msg.role === 'user' ? 'justify-end' : 'justify-start'"
            >
                <div
                    class="min-w-0 max-w-[85%] rounded-lg px-3 py-2 text-sm"
                    :class="msg.role === 'user'
                        ? 'bg-primary text-inverted'
                        : msg.status === 'error'
                            ? 'bg-error/10 text-error dark:bg-error dark:text-error/70'
                            : 'bg-elevated text-default dark:text-highlighted'"
                >
                    <template v-if="msg.status === 'sending' && !msg.content">
                        <span class="flex gap-1">
                            <span class="h-1.5 w-1.5 animate-bounce rounded-full bg-current [animation-delay:-0.3s]" />
                            <span class="h-1.5 w-1.5 animate-bounce rounded-full bg-current [animation-delay:-0.15s]" />
                            <span class="h-1.5 w-1.5 animate-bounce rounded-full bg-current" />
                        </span>
                    </template>
                    <template v-else-if="msg.role === 'assistant'">
                        <!-- The CFO agent answers in Markdown (GFM): headings, lists, tables, code, etc. -->
                        <div class="chat-markdown" v-html="renderMarkdown(msg.content)" />
                    </template>
                    <template v-else>
                        <p class="whitespace-pre-wrap break-words">{{ msg.content }}</p>
                    </template>
                </div>
                <UButton
                    v-if="msg.role === 'assistant' && msg.content && msg.status !== 'error'"
                    :icon="copiedId === msg.id ? 'i-lucide-check' : 'i-lucide-copy'"
                    variant="ghost"
                    color="neutral"
                    size="xs"
                    class="shrink-0 opacity-0 transition-opacity group-hover:opacity-100"
                    :aria-label="copiedId === msg.id ? 'Copié' : 'Copier la réponse'"
                    @click="copyMessage(msg.id, msg.content)"
                />
            </div>
        </div>

        <div class="flex items-end gap-2 border-t border-default p-2">
            <UTextarea
                v-model="draft"
                :rows="1"
                autoresize
                :maxrows="4"
                placeholder="Écris ton message..."
                class="flex-1"
                :disabled="isLoading"
                @keydown="onKeydown"
            />
            <UButton
                icon="i-lucide-send"
                :loading="isLoading"
                :disabled="!draft.trim() || isLoading"
                aria-label="Envoyer"
                @click="handleSend()"
            />
        </div>
    </div>
</template>

<style>
.chat-markdown {
    overflow-wrap: anywhere;
}
.chat-markdown > :first-child {
    margin-top: 0;
}
.chat-markdown > :last-child {
    margin-bottom: 0;
}
.chat-markdown p {
    margin: 0 0 0.5rem;
    line-height: 1.5;
}
.chat-markdown h1,
.chat-markdown h2,
.chat-markdown h3,
.chat-markdown h4 {
    margin: 0.75rem 0 0.4rem;
    font-weight: 600;
    line-height: 1.3;
}
.chat-markdown h1 { font-size: 1.125rem; }
.chat-markdown h2 { font-size: 1rem; }
.chat-markdown h3,
.chat-markdown h4 { font-size: 0.875rem; }
.chat-markdown ul,
.chat-markdown ol {
    margin: 0 0 0.5rem;
    padding-left: 1.25rem;
}
.chat-markdown ul { list-style: disc; }
.chat-markdown ol { list-style: decimal; }
.chat-markdown li { margin: 0.15rem 0; }
.chat-markdown strong { font-weight: 600; }
.chat-markdown a {
    color: var(--ui-primary);
    text-decoration: underline;
}
.chat-markdown code {
    padding: 0.1rem 0.3rem;
    border-radius: 0.25rem;
    background: var(--ui-bg-accented, rgb(0 0 0 / 8%));
    font-family: ui-monospace, SFMono-Regular, Menlo, monospace;
    font-size: 0.8em;
}
.chat-markdown pre {
    margin: 0.5rem 0;
    padding: 0.6rem 0.75rem;
    overflow-x: auto;
    border-radius: 0.5rem;
    background: var(--ui-bg-accented, rgb(0 0 0 / 8%));
}
.chat-markdown pre code {
    padding: 0;
    background: transparent;
}
.chat-markdown blockquote {
    margin: 0.5rem 0;
    padding-left: 0.75rem;
    border-left: 2px solid var(--ui-border-accented, currentColor);
    opacity: 0.85;
}
.chat-markdown table {
    display: block;
    width: 100%;
    margin: 0.5rem 0;
    overflow-x: auto;
    border-collapse: collapse;
    font-size: 0.8rem;
}
.chat-markdown th,
.chat-markdown td {
    border: 1px solid var(--ui-border, currentColor);
    padding: 0.25rem 0.5rem;
    text-align: left;
}
.chat-markdown th { font-weight: 600; }
.chat-markdown hr {
    margin: 0.75rem 0;
    border: 0;
    border-top: 1px solid var(--ui-border, currentColor);
}
.chat-markdown img {
    max-width: 100%;
    border-radius: 0.5rem;
}
</style>
