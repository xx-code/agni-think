import { getPalette, type AppPalette } from '~/utils/palette'

/** Reactive palette from assets/css/main.css that updates when the theme changes. */
export function usePalette(): Ref<AppPalette> {
  const palette = ref<AppPalette>(getPalette())

  onMounted(() => {
    palette.value = getPalette()
    const observer = new MutationObserver(() => {
      palette.value = getPalette()
    })
    observer.observe(document.documentElement, { attributes: true, attributeFilter: ['class', 'data-theme'] })
    onUnmounted(() => observer.disconnect())
  })

  return palette
}
