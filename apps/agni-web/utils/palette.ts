export interface AppPalette {
  primary: string
  bg: string
  bgMuted: string
  bgElevated: string
  bgAccented: string
  bgInverted: string
  text: string
  textHighlighted: string
  textMuted: string
  textDimmed: string
  border: string
  borderMuted: string
  borderAccented: string
  success: string
  error: string
  warning: string
  info: string
}

const PALETTE_VARS: Record<keyof AppPalette, string> = {
  primary: '--ui-primary',
  bg: '--ui-bg',
  bgMuted: '--ui-bg-muted',
  bgElevated: '--ui-bg-elevated',
  bgAccented: '--ui-bg-accented',
  bgInverted: '--ui-bg-inverted',
  text: '--ui-text',
  textHighlighted: '--ui-text-highlighted',
  textMuted: '--ui-text-muted',
  textDimmed: '--ui-text-dimmed',
  border: '--ui-border',
  borderMuted: '--ui-border-muted',
  borderAccented: '--ui-border-accented',
  success: '--ui-success',
  error: '--ui-error',
  warning: '--ui-warning',
  info: '--ui-info'
}

// Fallbacks mirror the light palette declared in assets/css/main.css
const FALLBACK: AppPalette = {
  primary: '#111111',
  bg: '#FFFFFF',
  bgMuted: '#FFFFFF',
  bgElevated: '#F7F7F6',
  bgAccented: '#ECECEA',
  bgInverted: '#111111',
  text: '#111111',
  textHighlighted: '#111111',
  textMuted: '#6B6B6B',
  textDimmed: '#9A9A96',
  border: '#ECECEA',
  borderMuted: '#ECECEA',
  borderAccented: '#C9C9C5',
  success: '#0A7A36',
  error: '#B42318',
  warning: '#B54708',
  info: '#3B82F6'
}

/**
 * Resolves the Nuxt UI semantic tokens from main.css to concrete colors.
 * Needed for Canvas/Chart.js and inline styles that cannot consume `var(--ui-*)`.
 */
export function getPalette(): AppPalette {
  if (typeof window === 'undefined') return { ...FALLBACK }

  const style = getComputedStyle(document.documentElement)
  const resolve = (value: string): string => {
    let current = value.trim()
    for (let i = 0; i < 6 && current.startsWith('var('); i++) {
      const name = current.slice(4, current.indexOf(')')).split(',')[0]!.trim()
      current = style.getPropertyValue(name).trim()
    }
    return current
  }

  const palette = {} as AppPalette
  for (const key of Object.keys(PALETTE_VARS) as (keyof AppPalette)[]) {
    palette[key] = resolve(style.getPropertyValue(PALETTE_VARS[key])) || FALLBACK[key]
  }
  return palette
}

/** Returns an `rgba(...)` string from a hex or rgb color, for Canvas/Chart.js. */
export function withPaletteAlpha(color: string, alpha: number): string {
  const hex = color.trim().replace('#', '')
  if (/^[0-9a-f]{3}$|^[0-9a-f]{6}$/i.test(hex)) {
    const full = hex.length === 3 ? hex.split('').map(c => c + c).join('') : hex
    const r = parseInt(full.slice(0, 2), 16)
    const g = parseInt(full.slice(2, 4), 16)
    const b = parseInt(full.slice(4, 6), 16)
    return `rgba(${r}, ${g}, ${b}, ${alpha})`
  }
  const rgb = color.match(/rgba?\(\s*(\d+)\s*,\s*(\d+)\s*,\s*(\d+)/i)
  if (rgb) return `rgba(${rgb[1]}, ${rgb[2]}, ${rgb[3]}, ${alpha})`
  return color
}
