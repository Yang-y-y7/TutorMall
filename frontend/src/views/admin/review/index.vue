<template>
  <div class="page-card">
    <div class="toolbar">
      <div class="toolbar-left">
        <el-input
          v-model="query.keyword"
          placeholder="评价内容关键字"
          clearable
          style="width: 220px"
          @input="debouncedSearch" @keyup.enter="search"
        />
        <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 130px" @change="search">
          <el-option label="显示中" :value="1" />
          <el-option label="已隐藏" :value="2" />
        </el-select>
                <el-button @click="reset">清空筛选</el-button>
      </div>
      <span class="tip">隐藏后该评价不再计入老师评分</span>
    </div>

    <el-table v-loading="loading" :data="list" border stripe>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="老师" width="110">
        <template #default="{ row }">{{ row.teacherName || '—' }}</template>
      </el-table-column>
      <el-table-column label="评价人" width="120">
        <template #default="{ row }">{{ row.reviewerName }}</template>
      </el-table-column>
      <el-table-column label="评分" width="160">
        <template #default="{ row }">
          <el-rate :model-value="row.rating" disabled size="small" />
        </template>
      </el-table-column>
      <el-table-column prop="content" label="评价内容" min-width="220" show-overflow-tooltip />
      <el-table-column label="老师回复" min-width="160" show-overflow-tooltip>
        <template #default="{ row }">{{ row.replyContent || '—' }}</template>
      </el-table-column>
      <el-table-column prop="createTime" label="评价时间" width="170" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag size="small" :type="row.status === 1 ? 'success' : 'info'">
            {{ row.status === 1 ? '显示中' : '已隐藏' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="110" fixed="right">
        <template #default="{ row }">
          <el-button link :type="row.status === 1 ? 'danger' : 'success'" @click="onToggle(row)">
            {{ row.status === 1 ? '隐藏' : '恢复' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-bar">
      <el-pagination
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="load"
        @current-change="load"
      />
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useDebouncedFn } from '@/composables/useDebouncedFn'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageAdminReviews, toggleReview } from '@/api/admin'

const loading = ref(false)
const list = ref([])
const total = ref(0)
/* 输入停顿自动查询，配合下拉选中即查，页面不再需要「查询」按钮 */
const debouncedSearch = useDebouncedFn(search)

const query = reactive({ keyword: '', status: null, pageNum: 1, pageSize: 10 })

async function load() {
  loading.value = true
  try {
    const params = { pageNum: query.pageNum, pageSize: query.pageSize }
    if (query.keyword) params.keyword = query.keyword
    if (query.status !== null && query.status !== '') params.status = query.status
    const res = await pageAdminReviews(params)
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
  query.status = null
  query.pageNum = 1
  load()
}

async function onToggle(row) {
  const hide = row.status === 1
  const confirmed = await ElMessageBox.confirm(
    hide ? '隐藏后该评价不再展示，且不计入老师评分，确认吗？' : '恢复后该评价会重新展示并计入评分，确认吗？',
    hide ? '隐藏评价' : '恢复评价',
    { type: 'warning', confirmButtonText: hide ? '隐藏' : '恢复', cancelButtonText: '取消' }
  ).catch(() => false)
  if (!confirmed) return

  await toggleReview(row.id, !hide)
  ElMessage.success(hide ? '已隐藏' : '已恢复')
  load()
}

onMounted(load)
</script>

<style scoped>
.toolbar-left {
  display: flex;
  gap: 10px;
  align-items: center;
  flex-wrap: wrap;
}

.tip {
  font-size: 12px;
  color: var(--ink-3);
}
</style>
