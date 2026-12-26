import { Marked, type Tokens } from 'marked'

function escapeHtml(value: string): string {
    return value
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;')
}

function safeUrl(href: string | null | undefined): string {
    const trimmed = href?.trim() ?? ''
    return /^(https?:|mailto:|\/|#)/i.test(trimmed) ? trimmed : ''
}

const parser = new Marked({
    gfm: true,
    breaks: true,
    renderer: {
        html({ text }: Tokens.HTML | Tokens.Tag) {
            return escapeHtml(text)
        },
        link({ href, title, tokens }: Tokens.Link) {
            const label = this.parser.parseInline(tokens)
            const url = safeUrl(href)
            if (!url) return label
            const titleAttribute = title ? ` title="${escapeHtml(title)}"` : ''
            return `<a href="${escapeHtml(url)}"${titleAttribute} target="_blank" rel="noopener noreferrer">${label}</a>`
        },
        image({ href, text }: Tokens.Image) {
            const url = safeUrl(href)
            if (!url) return escapeHtml(text)
            return `<img src="${escapeHtml(url)}" alt="${escapeHtml(text)}" />`
        }
    }
})

export function renderMarkdown(source: string): string {
    if (!source) return ''
    return parser.parse(source, { async: false }) as string
}
