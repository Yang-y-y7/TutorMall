<template>
  <div class="week-strip" role="listbox" aria-label="可约时段（未来一周）">
    <div v-for="day in days" :key="day.date" class="day-col" :class="{ empty: !day.slots.length }">
      <div class="day-head">
        <span class="weekday">{{ day.weekdayDesc }}</span>
        <span class="date u-num">{{ day.date.slice(5) }}</span>
      </div>

      <div v-if="day.slots.length" class="slot-cells">
        <button
          v-for="slot in day.slots"
          :key="slot.id"
          type="button"
          class="slot-cell"
          :class="{ active: modelValue && modelValue.id === slot.id }"
          role="option"
          :aria-selected="modelValue && modelValue.id === slot.id"
          @click="$emit('update:modelValue', slot); $emit('select', slot)"
        >
          <span class="time u-num">{{ fmt(slot.startTime) }}</span>
          <span class="sep">—</span>
          <span class="time u-num">{{ fmt(slot.endTime) }}</span>
          <span class="price u-num">¥{{ Number(slot.price).toFixed(0) }}</span>
        </button>
      </div>
      <div v-else class="rest-cell">休</div>
    </div>
  </div>
</template>

<script setup>
defineProps({
  /* [{ date, weekdayDesc, slots: [{ id, startTime, endTime, courseName, price }] }] */
  days: { type: Array, default: () => [] },
  /* 当前选中时段（v-model） */
  modelValue: { type: Object, default: null }
})

defineEmits(['update:modelValue', 'select'])

function fmt(value) {
  return value ? String(value).slice(0, 5) : ''
}
</script>

<style scoped>
/* 周历条：7 列横排，可约青碧 / 无课灰 / 选中琥珀描边（差异化记忆点） */
.week-strip {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: var(--space-2);
  min-width: 700px;
}

.day-col {
  background: var(--el-fill-color-lighter);
  border-radius: var(--radius-md);
  padding: var(--space-2);
}

.day-head {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  padding-bottom: var(--space-2);
  border-bottom: 1px dashed var(--line);
  margin-bottom: var(--space-2);
}

.weekday {
  font-family: var(--font-display);
  font-size: var(--fs-md);
  font-weight: 600;
  color: var(--ink);
}

.date {
  font-size: 11px;
  color: var(--ink-3);
}

.slot-cells {
  display: flex;
  flex-direction: column;
  gap: var(--space-2);
}

.slot-cell {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  padding: var(--space-2) var(--space-1);
  border: 1.5px solid transparent;
  border-radius: var(--radius-sm);
  background: var(--surface);
  cursor: pointer;
  color: var(--ink);
  transition: border-color var(--dur-fast) var(--ease-out-quart),
              background-color var(--dur-fast) var(--ease-out-quart),
              box-shadow var(--dur-fast) var(--ease-out-quart);
}

.slot-cell .time {
  font-size: var(--fs-xs);
  font-weight: 600;
  line-height: 1.2;
}

.slot-cell .sep {
  font-size: 10px;
  color: var(--ink-3);
  line-height: 0.8;
}

.slot-cell .price {
  font-size: 11px;
  color: var(--accent);
}

/* 可约格：hover 浮青碧浅底 */
.slot-cell:hover {
  background: var(--primary-faint);
  border-color: var(--primary-soft);
}

.slot-cell:focus-visible {
  outline: 2px solid var(--primary);
  outline-offset: 1px;
}

/* 选中格：琥珀描边 + 琥珀浅底 */
.slot-cell.active {
  border-color: var(--accent);
  background: var(--accent-soft);
  box-shadow: 0 2px 8px -2px rgba(217, 119, 6, 0.35);
}

/* 无课日：整列灰显 */
.day-col.empty {
  opacity: 0.75;
}

.rest-cell {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--ink-3);
  font-size: var(--fs-sm);
  background: repeating-linear-gradient(
    -45deg,
    transparent,
    transparent 6px,
    var(--el-fill-color) 6px,
    var(--el-fill-color) 8px
  );
  border-radius: var(--radius-sm);
}

@media (max-width: 1279px) {
  .week-strip {
    overflow-x: auto;
  }
}
</style>
