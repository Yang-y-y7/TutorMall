<template>
  <div class="page-card">
    <div class="toolbar">
      <h3 class="title">我的收藏</h3>
      <span class="tip">共 {{ total }} 位老师</span>
    </div>

    <div v-loading="loading">
      <el-empty v-if="!loading && !list.length" description="还没有收藏老师" :image-size="80" />

      <div class="teacher-grid">
        <div v-for="item in list" :key="item.id" class="teacher-card">
          <div class="card-head">
            <el-avatar :size="44" :src="item.avatar">{{ (item.realName || '师').slice(0, 1) }}</el-avatar>
            <div class="main">
              <div class="name">{{ item.realName }} <el-tag size="small" effect="plain">{{ item.gradeLevelDesc }}</el-tag></div>
              <div class="school">{{ item.school }} · {{ item.major }}</div>
            </div>
            <div class="price">¥{{ Number(item.hourlyPrice).toFixed(0) }}<span>/时</span></div>
          </div>
          <div class="foot">
            <span class="rating"><el-icon><StarFilled /></el-icon> {{ Number(item.ratingAvg).toFixed(1) }}</span>
            <div>
              <el-button link type="primary" @click="$router.push(`/parent/teachers/${item.id}`)">查看主页</el-button>
              <el-button link type="danger" @click="onRemove(item)">取消收藏</el-button>
            </div>
          </div>
        </div>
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
import { ElMessage } from 'element-plus'
import { StarFilled } from '@element-plus/icons-vue'
import { pageFavorites, toggleFavorite } from '@/api/interaction'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 8 })

async function load() {
  loading.value = true
  try {
    const res = await pageFavorites(query)
    list.value = res.data.records || []
    total.value = Number(res.data.total || 0)
  } finally {
    loading.value = false
  }
}

async function onRemove(item) {
  await toggleFavorite(item.id)
  ElMessage.success('已取消收藏')
  load()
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

.teacher-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 14px;
}

.teacher-card {
  border: 1px solid var(--line);
  border-radius: 10px;
  padding: 16px;
}

.card-head {
  display: flex;
  align-items: center;
  gap: 12px;
}

.main {
  flex: 1;
  min-width: 0;
}

.name {
  font-size: 15px;
  font-weight: 600;
  color: var(--ink);
  display: flex;
  align-items: center;
  gap: 6px;
}

.school {
  font-size: 12px;
  color: var(--ink-3);
  margin-top: 4px;
}

.price {
  font-size: 17px;
  font-weight: 600;
  color: var(--danger);
}

.price span {
  font-size: 12px;
  color: var(--ink-3);
  font-weight: 400;
}

.foot {
  margin-top: 14px;
  padding-top: 12px;
  border-top: 1px solid var(--el-fill-color);
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.rating {
  display: flex;
  align-items: center;
  gap: 4px;
  color: var(--accent);
  font-weight: 600;
  font-size: 13px;
}
</style>
