<template>
  <div class="page-card">
    <div class="toolbar">
      <h3 class="title">我的评价</h3>
      <span class="tip">共 {{ total }} 条</span>
    </div>

    <div v-loading="loading">
      <el-empty v-if="!loading && !list.length" description="还没有发表过评价" :image-size="70" />

      <div v-for="item in list" :key="item.id" class="review-card">
        <div class="review-head">
          <span class="teacher">{{ item.teacherName || '老师' }}</span>
          <el-rate :model-value="item.rating" disabled size="small" />
          <span class="time">{{ (item.createTime || '').replace('T', ' ').slice(0, 16) }}</span>
        </div>
        <div class="review-content">{{ item.content || '未填写评价内容' }}</div>
        <div v-if="item.images && item.images.length" class="images">
          <el-image
            v-for="(url, index) in item.images"
            :key="index"
            :src="url"
            :preview-src-list="item.images"
            :initial-index="index"
            fit="cover"
            class="image"
          />
        </div>
        <div class="score-row">
          <span>态度 {{ item.attitudeScore }}</span>
          <span>质量 {{ item.qualityScore }}</span>
          <span>守时 {{ item.punctualityScore }}</span>
        </div>
        <div v-if="item.replyContent" class="reply">老师回复：{{ item.replyContent }}</div>
      </div>

      <div class="pagination-bar">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="load"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { pageMyReviews } from '@/api/interaction'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 5 })

async function load() {
  loading.value = true
  try {
    const res = await pageMyReviews(query)
    list.value = res.data.records || []
    total.value = Number(res.data.total || 0)
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.title {
  margin: 0;
  font-size: 15px;
  color: var(--ink);
}

.tip {
  font-size: 12px;
  color: var(--ink-3);
}

.review-card {
  padding: 16px 0;
  border-bottom: 1px solid var(--el-fill-color);
}

.review-card:last-child {
  border-bottom: none;
}

.review-head {
  display: flex;
  align-items: center;
  gap: 10px;
}

.teacher {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.time {
  margin-left: auto;
  font-size: 12px;
  color: var(--ink-3);
}

.review-content {
  margin-top: 8px;
  font-size: 13px;
  color: var(--ink-2);
  line-height: 1.7;
}

.images {
  margin-top: 8px;
  display: flex;
  gap: 8px;
}

.image {
  width: 76px;
  height: 76px;
  border-radius: 6px;
}

.score-row {
  margin-top: 8px;
  display: flex;
  gap: 14px;
  font-size: 12px;
  color: var(--ink-3);
}

.reply {
  margin-top: 8px;
  padding: 8px 10px;
  background: var(--paper);
  border-radius: 6px;
  font-size: 12px;
  color: var(--ink-3);
}
</style>
