export function withAlpha(color: string, alpha = '22') {
    const value = color.trim()
    if (/^#[0-9a-f]{6}$/i.test(value)) {
        return `${value}${alpha}`
    }
    const percent = Math.round((parseInt(alpha, 16) / 255) * 100)
    return `color-mix(in srgb, ${value} ${percent}%, transparent)`
}
