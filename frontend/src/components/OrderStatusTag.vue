<template>
  <span class="order-status-tag" :class="`tone-${tone}`">{{ desc }}</span>
</template>

<script setup>
import { computed } from 'vue'
import { orderStatusDesc, orderStatusTone } from '@/constants/order-status'

const props = defineProps({
  status: { type: Number, required: true },
  text: { type: String, default: '' }
})

const tone = computed(() => orderStatusTone(props.status))
const desc = computed(() => props.text || orderStatusDesc(props.status))
</script>

<style scoped>
.order-status-tag {
  display: inline-flex;
  align-items: center;
  height: 24px;
  padding: 0 10px;
  border-radius: var(--radius-sm);
  font-size: var(--fs-xs);
  font-weight: 500;
  letter-spacing: 0.05em;
  white-space: nowrap;
}

/* 待接单 / 待支付 / 待确认：琥珀底 + 琥珀字 */
.tone-pending {
  background: var(--accent-soft);
  color: var(--warning);
}

/* 已确认 / 上课中：青碧底 + 青碧字 */
.tone-active {
  background: var(--primary-soft);
  color: var(--primary);
}

/* 已完成：绿字（无底，收敛） */
.tone-done {
  background: transparent;
  color: var(--success);
  padding: 0 4px;
}

/* 已取消 / 已关闭 / 已退款：暖灰底 + 次要文字 */
.tone-neutral {
  background: var(--el-fill-color-light);
  color: var(--ink-2);
}

/* 退款中：暖灰底 + 红字 */
.tone-danger {
  background: var(--el-fill-color-light);
  color: var(--danger);
}
</style>
