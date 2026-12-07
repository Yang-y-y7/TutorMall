import { onUnmounted } from 'vue'

/**
 * 输入停顿后再执行，用于筛选框的「边输边查」。
 * 列表页统一约定：输入框停顿自动查、下拉选中即查，不再保留「查询」按钮。
 *
 * @param {Function} fn 需要防抖执行的方法
 * @param {number} delay 停顿毫秒数
 * @returns {Function} 防抖后的方法
 */
export function useDebouncedFn(fn, delay = 350) {
  let timer = null

  const run = (...args) => {
    clearTimeout(timer)
    timer = setTimeout(() => fn(...args), delay)
  }

  onUnmounted(() => {
    clearTimeout(timer)
  })

  return run
}
