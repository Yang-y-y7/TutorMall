<template>
  <div class="empty-state">
    <svg class="empty-ill" viewBox="0 0 120 90" :aria-label="description" role="img">
      <template v-if="variant === 'search'">
        <circle cx="46" cy="40" r="20" fill="none" stroke="#0F766E" stroke-width="2.5" />
        <line x1="61" y1="55" x2="76" y2="70" stroke="#0F766E" stroke-width="3" stroke-linecap="round" />
        <path d="M38 40 Q46 32 54 40" fill="none" stroke="#D9F2EE" stroke-width="2.5" stroke-linecap="round" />
        <circle cx="40" cy="38" r="1.8" fill="#0F766E" />
        <circle cx="52" cy="38" r="1.8" fill="#0F766E" />
      </template>
      <template v-else-if="variant === 'order'">
        <rect x="32" y="18" width="56" height="58" rx="6" fill="none" stroke="#0F766E" stroke-width="2.5" />
        <line x1="42" y1="32" x2="78" y2="32" stroke="#D9F2EE" stroke-width="2.5" stroke-linecap="round" />
        <line x1="42" y1="42" x2="72" y2="42" stroke="#D9F2EE" stroke-width="2.5" stroke-linecap="round" />
        <path d="M46 60 L54 67 L68 52" fill="none" stroke="#D97706" stroke-width="3" stroke-linecap="round" stroke-linejoin="round" />
      </template>
      <template v-else>
        <rect x="30" y="24" width="34" height="44" rx="4" fill="none" stroke="#0F766E" stroke-width="2.5" transform="rotate(-6 47 46)" />
        <rect x="52" y="20" width="34" height="44" rx="4" fill="none" stroke="#D97706" stroke-width="2.5" transform="rotate(5 69 42)" />
        <line x1="60" y1="32" x2="80" y2="32" stroke="#FEF3C7" stroke-width="2.5" stroke-linecap="round" />
        <line x1="60" y1="40" x2="80" y2="40" stroke="#FEF3C7" stroke-width="2.5" stroke-linecap="round" />
      </template>
    </svg>
    <p class="empty-text">{{ description }}</p>
    <slot />
  </div>
</template>

<script setup>
defineProps({
  /* search 找老师 / order 订单 / book 通用 */
  variant: { type: String, default: 'book' },
  description: { type: String, default: '暂无数据' }
})
</script>

<style scoped>
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: var(--space-8) var(--space-4);
}

.empty-ill {
  width: 120px;
  height: 90px;
  margin-bottom: var(--space-3);
}

.empty-text {
  margin: 0;
  font-size: var(--fs-sm);
  color: var(--ink-3);
}
</style>
