import { onUnmounted, ref, watch } from 'vue'

/**
 * 数字滚动：把目标值在 duration 内从当前值缓动到目标值。
 * 尊重 prefers-reduced-motion：偏好减弱时直接赋值。
 *
 * @param {Ref<number>} target 目标值的 ref
 * @param {Object} options { duration = 700, decimals = 0 }
 * @returns {Ref<number>} 当前展示值
 */
export function useCountUp(target, { duration = 700, decimals = 0 } = {}) {
  const display = ref(0)
  let raf = null

  const reduced = typeof window !== 'undefined'
    && window.matchMedia
    && window.matchMedia('(prefers-reduced-motion: reduce)').matches

  function animateTo(next) {
    if (raf) {
      cancelAnimationFrame(raf)
    }
    const from = Number(display.value) || 0
    const to = Number(next) || 0
    if (reduced || duration <= 0) {
      display.value = to
      return
    }
    const start = performance.now()
    const tick = (now) => {
      const p = Math.min(1, (now - start) / duration)
      const eased = 1 - Math.pow(1 - p, 3)
      const value = from + (to - from) * eased
      display.value = Number(value.toFixed(decimals))
      if (p < 1) {
        raf = requestAnimationFrame(tick)
      }
    }
    raf = requestAnimationFrame(tick)
  }

  watch(target, (value) => animateTo(value), { immediate: true })

  onUnmounted(() => {
    if (raf) {
      cancelAnimationFrame(raf)
    }
  })

  return display
}
