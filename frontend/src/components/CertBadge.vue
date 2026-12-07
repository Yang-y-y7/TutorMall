<template>
  <span class="cert-badge" :class="{ small }" title="该老师已通过学信网学籍核验">
    <span class="stamp">
      <svg viewBox="0 0 16 16" width="11" height="11" aria-hidden="true">
        <circle cx="8" cy="8" r="7" fill="none" stroke="currentColor" stroke-width="1.4" />
        <path d="M4.6 8.2 L7.1 10.6 L11.4 5.6" fill="none" stroke="currentColor" stroke-width="1.6"
              stroke-linecap="round" stroke-linejoin="round" />
      </svg>
    </span>
    学信认证
  </span>
</template>

<script setup>
defineProps({
  small: { type: Boolean, default: false }
})
</script>

<style scoped>
/* 印章式徽章：青碧方框内白底印章圆 + 「学信认证」，微倾斜像盖上去的印 */
.cert-badge {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  height: 24px;
  padding: 0 8px 0 4px;
  border: 1px solid var(--primary);
  border-radius: var(--radius-stamp);
  background: var(--surface);
  color: var(--primary);
  font-size: var(--fs-xs);
  font-weight: 500;
  letter-spacing: 0.05em;
  white-space: nowrap;
  user-select: none;
  transform: rotate(-2deg);
  transition: transform var(--dur-fast) var(--ease-out-quart),
              box-shadow var(--dur-fast) var(--ease-out-quart);
}

/* hover 回正 + 轻放大：盖章落纸的反馈 */
.cert-badge:hover {
  transform: rotate(0deg) scale(1.06);
  box-shadow: 0 1px 4px rgba(15, 118, 110, 0.25);
}

.stamp {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 16px;
  height: 16px;
  border-radius: 50%;
  background: var(--primary);
  color: var(--surface);
  /* 印章质感：轻微内阴影，像盖下去的印泥 */
  box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.35);
}

.cert-badge.small {
  height: 20px;
  padding: 0 6px 0 3px;
  font-size: 11px;
}

.cert-badge.small .stamp {
  width: 13px;
  height: 13px;
}
</style>
