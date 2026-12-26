import { describe, it, expect } from 'vitest'
import { renderMarkdown } from '~/utils/markdown'

describe('renderMarkdown', () => {
    it('renders GFM markdown produced by an AI model', () => {
        const html = renderMarkdown('# Résumé\n\n- **Épargne** : 300 €\n- `Loyer` : 800 €\n\n| Catégorie | Total |\n| --- | --- |\n| Courses | 150 € |')

        expect(html).toContain('<h1>Résumé</h1>')
        expect(html).toContain('<strong>Épargne</strong>')
        expect(html).toContain('<code>Loyer</code>')
        expect(html).toContain('<table>')
        expect(html).toContain('<td>150 €</td>')
    })

    it('escapes raw HTML and rejects unsafe URLs', () => {
        const html = renderMarkdown('<script>alert(1)</script>\n\n[cliquez](javascript:alert(1))')

        expect(html).not.toContain('<script>')
        expect(html).toContain('&lt;script&gt;')
        expect(html).not.toContain('href="javascript:')
        expect(html).toContain('cliquez')
    })

    it('allows safe external links', () => {
        expect(renderMarkdown('[site](https://example.com)')).toContain('href="https://example.com"')
    })
})
