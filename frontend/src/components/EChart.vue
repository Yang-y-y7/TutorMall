<template>
  <div ref="chartRef" :style="{ width: '100%', height: height + 'px' }"></div>
</template>

<script setup>
import { nextTick, onMounted, onUnmounted, ref, watch } from 'vue'
import * as echarts from 'echarts'

const props = defineProps({
  option: { type: Object, required: true },
  height: { type: Number, default: 300 }
})

const chartRef = ref()
let chart = null
let observer = null

function render() {
  if (!chartRef.value) {
    return
  }
  if (!chart) {
    chart = echarts.init(chartRef.value)
  }
  chart.setOption(props.option, true)
}

onMounted(async () => {
  await nextTick()
  render()
  if (window.ResizeObserver && chartRef.value) {
    observer = new ResizeObserver(() => chart && chart.resize())
    observer.observe(chartRef.value)
  }
})

watch(() => props.option, render, { deep: true })

onUnmounted(() => {
  if (observer) {
    observer.disconnect()
  }
  if (chart) {
    chart.dispose()
    chart = null
  }
})
</script>
