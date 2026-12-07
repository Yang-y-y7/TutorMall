<template>
  <article class="teacher-card" tabindex="0" @click="$emit('click', teacher.id)"
           @keydown.enter="$emit('click', teacher.id)">
    <span class="u-tape" aria-hidden="true" />
    <div class="card-head">
      <div class="avatar u-display">{{ initial }}</div>
      <div class="head-main">
        <div class="name-row">
          <span class="name">{{ teacher.realName }}</span>
          <CertBadge v-if="showCert" small />
        </div>
        <div class="school">{{ teacher.school }} · {{ teacher.major }} · {{ teacher.gradeLevelDesc }}</div>
      </div>
      <div class="price">
        <span class="num u-num">¥{{ priceText }}</span>
        <span class="unit">/小时</span>
      </div>
    </div>

    <div class="subject-row">
      <span v-for="tag in subjectTags" :key="tag" class="subject-pill">{{ tag }}</span>
      <span v-if="foldedCount > 0" class="subject-pill folded">+{{ foldedCount }}</span>
      <span v-if="teacher.teachModeDesc" class="mode-pill">{{ teacher.teachModeDesc }}</span>
    </div>

    <p class="intro">{{ teacher.intro || '这位老师还没有填写自我介绍' }}</p>

    <div class="card-foot">
      <span class="rating">
        <el-icon :size="13"><StarFilled /></el-icon>
        <span class="u-num">{{ Number(teacher.ratingAvg || 0).toFixed(1) }}</span>
        <span class="muted">· {{ teacher.ratingCount || 0 }} 条评价</span>
      </span>
      <span class="muted">成交 {{ teacher.orderCount || 0 }} 单</span>
    </div>
  </article>
</template>

<script setup>
import { computed } from 'vue'
import { StarFilled } from '@element-plus/icons-vue'
import CertBadge from './CertBadge.vue'

const props = defineProps({
  teacher: { type: Object, required: true },
  /* 展示学信认证徽章：仅平台已审核通过（上架）的老师列表使用 */
  showCert: { type: Boolean, default: true }
})

defineEmits(['click'])

const initial = computed(() => (props.teacher.realName || '师').slice(0, 1))
const priceText = computed(() => Number(props.teacher.hourlyPrice || 0).toFixed(0))

/* 科目标签最多 3 个，超出折叠为 +n；teachStyle 逗号分隔复用 */
const subjectTags = computed(() => {
  const raw = props.teacher.teachStyle || ''
  return raw.split(/[,，]/).map((s) => s.trim()).filter(Boolean).slice(0, 3)
})
const foldedCount = computed(() => {
  const raw = props.teacher.teachStyle || ''
  const all = raw.split(/[,，]/).map((s) => s.trim()).filter(Boolean)
  return Math.max(0, all.length - 3)
})
</script>

<style scoped>
.teacher-card {
  position: relative;
  background: var(--surface);
  border: 1px solid var(--line);
  border-radius: var(--radius-lg);
  padding: var(--space-4);
  box-shadow: var(--shadow-card);
  cursor: pointer;
  transition: box-shadow var(--dur-normal) var(--ease-out-quart),
              transform var(--dur-normal) var(--ease-out-quart),
              border-color var(--dur-fast) var(--ease-out-quart);
}

.teacher-card:hover {
  box-shadow: var(--shadow-hover);
  transform: translateY(-2px);
  border-color: var(--primary-soft);
}

.teacher-card:focus-visible {
  outline: 2px solid var(--primary);
  outline-offset: 2px;
}

.card-head {
  display: flex;
  align-items: center;
  gap: var(--space-3);
}

/* 首字衬线头像：教务手账气质 */
.avatar {
  width: 56px;
  height: 56px;
  flex-shrink: 0;
  border-radius: 50%;
  background: var(--primary-soft);
  color: var(--primary-ink);
  font-size: var(--fs-2xl);
  display: flex;
  align-items: center;
  justify-content: center;
}

.head-main {
  flex: 1;
  min-width: 0;
}

.name-row {
  display: flex;
  align-items: center;
  gap: var(--space-2);
}

.name {
  font-size: var(--fs-lg);
  font-weight: 600;
  color: var(--ink);
}

.school {
  margin-top: var(--space-1);
  font-size: var(--fs-xs);
  color: var(--ink-2);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.price {
  text-align: right;
  flex-shrink: 0;
}

.price .num {
  font-size: var(--fs-xl);
  color: var(--accent);
}

.price .unit {
  font-size: var(--fs-xs);
  color: var(--ink-3);
}

/* 科目标签：浅青碧底胶囊，字距 +0.05em */
.subject-row {
  display: flex;
  gap: var(--space-2);
  flex-wrap: wrap;
  margin-top: var(--space-3);
  min-height: 24px;
}

.subject-pill {
  height: 24px;
  padding: 0 var(--space-2);
  display: inline-flex;
  align-items: center;
  border-radius: var(--radius-sm);
  background: var(--primary-soft);
  color: var(--primary-ink);
  font-size: var(--fs-xs);
  font-weight: 500;
  letter-spacing: 0.05em;
}

.subject-pill.folded {
  background: var(--el-fill-color-light);
  color: var(--ink-2);
}

.mode-pill {
  height: 24px;
  padding: 0 var(--space-2);
  display: inline-flex;
  align-items: center;
  border-radius: var(--radius-sm);
  border: 1px dashed var(--line);
  color: var(--ink-2);
  font-size: var(--fs-xs);
}

.intro {
  margin: var(--space-3) 0 0;
  font-size: var(--fs-sm);
  color: var(--ink-2);
  line-height: 1.7;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  min-height: 44px;
}

.card-foot {
  margin-top: var(--space-3);
  padding-top: var(--space-3);
  border-top: 1px solid var(--line);
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: var(--fs-sm);
}

.rating {
  display: flex;
  align-items: center;
  gap: var(--space-1);
  color: var(--accent);
  font-weight: 600;
}

.muted {
  color: var(--ink-3);
  font-weight: 400;
  font-size: var(--fs-xs);
}
</style>
