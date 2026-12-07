<template>
  <div>
    <h1 class="page-title">找老师</h1>
    <p class="u-journal-date" style="margin: calc(-1 * var(--space-4)) 0 var(--space-4)">{{ todayLine }}</p>

    <div class="search-layout">
      <!-- 左侧固定筛选栏：桌面宽屏下「边筛边看」 -->
      <aside class="filter-panel">
        <div class="filter-head">
          <span class="filter-title">筛选条件</span>
          <el-button link size="small" @click="reset">清空</el-button>
        </div>

        <el-form label-position="top" size="default">
          <el-form-item label="关键字">
            <el-input
              v-model="query.keyword"
              placeholder="姓名 / 学校 / 专业"
              clearable
              @input="debouncedSearch"
              @keyup.enter="search"
            />
          </el-form-item>
          <el-form-item label="科目">
            <el-select v-model="query.subjectId" placeholder="全部科目" clearable @change="search">
              <el-option v-for="item in subjects" :key="item.id" :label="item.name" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="年级">
            <el-select v-model="query.gradeId" placeholder="全部年级" clearable @change="search">
              <el-option v-for="item in grades" :key="item.id" :label="item.name" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="城市">
            <el-input v-model="query.city" placeholder="如 上海" clearable @input="debouncedSearch" @keyup.enter="search" />
          </el-form-item>
          <el-form-item label="授课方式">
            <el-select v-model="query.teachMode" placeholder="不限" clearable @change="search">
              <el-option label="线上" :value="1" />
              <el-option label="线下" :value="2" />
            </el-select>
          </el-form-item>
          <p class="filter-hint u-muted">筛选条件变更后自动搜索</p>
        </el-form>
      </aside>

      <!-- 右侧：排序条 + 老师卡两列网格 -->
      <section class="result-area">
        <div class="sort-bar">
          <span class="sort-label">排序</span>
          <el-radio-group v-model="query.sort" size="small" @change="search">
            <el-radio-button value="default">综合推荐</el-radio-button>
            <el-radio-button value="rating">评分最高</el-radio-button>
            <el-radio-button value="orders">成交最多</el-radio-button>
            <el-radio-button value="price_asc">价格从低到高</el-radio-button>
          </el-radio-group>
          <span class="result-count u-muted">共 {{ total }} 位老师</span>
        </div>

        <!-- 加载骨架屏 -->
        <div v-if="loading" class="teacher-grid" aria-busy="true">
          <div v-for="i in 4" :key="i" class="sk-card">
            <div style="display: flex; gap: 12px; align-items: center;">
              <el-skeleton-item variant="circle" style="width: 56px; height: 56px" />
              <div style="flex: 1;">
                <el-skeleton-item variant="h3" style="width: 40%" />
                <el-skeleton-item variant="text" style="width: 70%; margin-top: 8px" />
              </div>
            </div>
            <el-skeleton-item variant="text" style="width: 90%; margin-top: 16px" />
            <el-skeleton-item variant="text" style="width: 60%" />
          </div>
        </div>

        <template v-else>
          <EmptyState v-if="!list.length" variant="search" description="没有找到合适的老师，换个条件试试" />

          <div v-else class="teacher-grid">
            <TeacherCard
              v-for="item in list"
              :key="item.id"
              :teacher="item"
              @click="goDetail"
            />
          </div>
        </template>

        <div class="pagination-bar">
          <el-pagination
            v-model:current-page="query.pageNum"
            v-model:page-size="query.pageSize"
            :total="total"
            :page-sizes="[8, 12, 24]"
            layout="total, sizes, prev, pager, next"
            @size-change="load"
            @current-change="load"
          />
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { searchTeachers } from '@/api/publicTeacher'
import { getSubjects, getGrades } from '@/api/dict'
import { useDebouncedFn } from '@/composables/useDebouncedFn'
import TeacherCard from '@/components/TeacherCard.vue'
import EmptyState from '@/components/EmptyState.vue'

const router = useRouter()
const loading = ref(false)
const list = ref([])
const total = ref(0)
const subjects = ref([])
const grades = ref([])

/* 手账日期行：如「10月18日 · 周日」 */
const now = new Date()
const WEEK = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
const todayLine = `${now.getMonth() + 1}月${now.getDate()}日 · ${WEEK[now.getDay()]}`

const query = reactive({
  keyword: '',
  subjectId: null,
  gradeId: null,
  city: '',
  teachMode: null,
  sort: 'default',
  pageNum: 1,
  pageSize: 8
})

/* 输入停顿自动查询，配合下拉选中即查，不再单独放「搜索」按钮 */
const debouncedSearch = useDebouncedFn(search)

async function load() {
  loading.value = true
  try {
    const params = {}
    Object.entries(query).forEach(([key, value]) => {
      if (value !== null && value !== '') {
        params[key] = value
      }
    })
    const res = await searchTeachers(params)
    list.value = res.data.records || []
    total.value = Number(res.data.total || 0)
  } finally {
    loading.value = false
  }
}

function search() {
  query.pageNum = 1
  load()
}

function reset() {
  query.keyword = ''
  query.subjectId = null
  query.gradeId = null
  query.city = ''
  query.teachMode = null
  query.sort = 'default'
  query.pageNum = 1
  load()
}

function goDetail(id) {
  router.push(`/parent/teachers/${id}`)
}

onMounted(async () => {
  const [subjectRes, gradeRes] = await Promise.all([getSubjects(), getGrades()])
  subjects.value = subjectRes.data || []
  grades.value = gradeRes.data || []
  load()
})
</script>

<style scoped>
/* 左侧固定筛选栏 + 右侧结果区：边筛边看 */
.search-layout {
  display: grid;
  grid-template-columns: 240px 1fr;
  gap: var(--space-6);
  align-items: start;
}

.filter-panel {
  position: sticky;
  top: 88px;
  background: var(--surface);
  border: 1px solid var(--line);
  border-radius: var(--radius-lg);
  padding: var(--space-4);
  box-shadow: var(--shadow-card);
}

.filter-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: var(--space-3);
}

.filter-title {
  font-size: var(--fs-md);
  font-weight: 600;
  color: var(--ink);
}

.filter-panel :deep(.el-form-item) {
  margin-bottom: var(--space-3);
}

.filter-panel :deep(.el-form-item__label) {
  font-size: var(--fs-xs);
  color: var(--ink-2);
  padding-bottom: 2px !important;
}

.filter-hint {
  margin: var(--space-2) 0 0;
  text-align: center;
  line-height: 1.5;
}

.sort-bar {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  margin-bottom: var(--space-4);
}

.sort-label {
  font-size: var(--fs-sm);
  color: var(--ink-2);
}

.result-count {
  margin-left: auto;
}

.teacher-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: var(--space-4);
}

/* 1024–1279px：内容收窄为单列 */
@media (max-width: 1279px) {
  .teacher-grid {
    grid-template-columns: 1fr;
  }
}

/* 骨架屏卡片 */
.sk-card {
  background: var(--surface);
  border: 1px solid var(--line);
  border-radius: var(--radius-lg);
  padding: var(--space-4);
}
</style>
