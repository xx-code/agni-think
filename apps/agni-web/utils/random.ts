import { getPalette, withPaletteAlpha } from '~/utils/palette'

export function generateUUID(): string {
  return crypto.randomUUID().toString()
}

export function generateShades(count: number, baseColor = getPalette().primary): string[] {
  return Array.from({ length: count }, (_, i) => {
    // répartit l'opacité entre 1 et 0.35 pour distinguer les segments
    const alpha = 1 - (i * (0.65 / Math.max(count - 1, 1)))
    return withPaletteAlpha(baseColor, alpha)
  })
}