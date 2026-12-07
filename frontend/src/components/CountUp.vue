<template>
  <span class="u-num">{{ text }}</span>
</template>

<script setup>
import { computed } from 'vue'
import { useCountUp } from '@/composables/useCountUp'

const props = defineProps({
  /* 目标数值 */
  value: { type: Number, default: 0 },
  /* 小数位 */
  decimals: { type: Number, default: 0 },
  /* 动画时长 ms */
  duration: { type: Number, default: 700 }
})

const display = useCountUp(computed(() => props.value), {
  duration: props.duration,
  decimals: props.decimals
})

const text = computed(() => Number(display.value).toFixed(props.decimals))
</script>
