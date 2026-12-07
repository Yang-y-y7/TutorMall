<template>
  <div class="page-card">
    <div class="toolbar">
      <div class="toolbar-left">
        <el-input v-model="query.keyword" placeholder="操作人 / 操作名" clearable style="width: 200px" @input="debouncedSearch" @keyup.enter="search" />
        <el-input v-model="query.module" placeholder="模块，如 老师审核" clearable style="width: 180px" @input="debouncedSearch" @keyup.enter="search" />
        <el-select v-model="query.status" placeholder="全部结果" clearable style="width: 120px" @change="search">
          <el-option label="成功" :value="1" />
          <el-option label="失败" :value="0" />
        </el-select>
                <el-button @click="reset">清空筛选</el-button>
      </div>
      <span class="tip">只记录标注了日志的写操作，读接口不入库</span>
    </div>

    <el-table v-loading="loading" :data="list" border stripe>
      <el-table-column prop="createTime" label="时间" width="170" />
      <el-table-column prop="userName" label="操作人" width="110" />
      <el-table-column prop="module" label="模块" width="110" />
      <el-table-column prop="operation" label="操作" min-width="150" />
      <el-table-column label="请求" min-width="200">
        <template #default="{ row }">
          <span class="method">{{ row.requestMethod }}</span>
          <span class="uri">{{ row.requestUri }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="ip" label="IP" width="130" />
      <el-table-column label="耗时" width="90">
        <template #default="{ row }">{{ row.costTime }} ms</template>
      </el-table-column>
      <el-table-column label="结果" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">{{ row.statusDesc }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="90" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDetail(row)">详情</el-button>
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

    <el-drawer v-model="detailVisible" size="560px" title="日志详情">
      <div v-if="detail">
        <el-descriptions :column="1" border size="small">
          <el-descriptions-item label="操作人">{{ detail.userName || '—' }}</el-descriptions-item>
          <el-descriptions-item label="模块 / 操作">{{ detail.module }} / {{ detail.operation }}</el-descriptions-item>
          <el-descriptions-item label="请求">{{ detail.requestMethod }} {{ detail.requestUri }}</el-descriptions-item>
          <el-descriptions-item label="方法">{{ detail.requestUri }}</el-descriptions-item>
          <el-descriptions-item label="IP">{{ detail.ip }}</el-descriptions-item>
          <el-descriptions-item label="耗时">{{ detail.costTime }} ms</el-descriptions-item>
          <el-descriptions-item label="时间">{{ detail.createTime }}</el-descriptions-item>
        </el-descriptions>

        <h4 class="block-title">请求参数</h4>
        <pre class="code-block">{{ pretty(detail.requestParam) }}</pre>

        <template v-if="detail.errorMsg">
          <h4 class="block-title">错误信息</h4>
          <pre class="code-block error">{{ detail.errorMsg }}</pre>
        </template>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useDebouncedFn } from '@/composables/useDebouncedFn'
import { pageLogs } from '@/api/system'

const loading = ref(false)
const list = ref([])
const total = ref(0)
/* 输入停顿自动查询，配合下拉选中即查，页面不再需要「查询」按钮 */
const debouncedSearch = useDebouncedFn(search)

const query = reactive({ keyword: '', module: '', status: null, pageNum: 1, pageSize: 10 })

const detailVisible = ref(false)
const detail = ref(null)

function pretty(text) {
  if (!text) return '—'
  try {
    return JSON.stringify(JSON.parse(text), null, 2)
  } catch (e) {
    return text
  }
}

async function load() {
  loading.value = true
  try {
    const params = { pageNum: query.pageNum, pageSize: query.pageSize }
    if (query.keyword) params.keyword = query.keyword
    if (query.module) params.module = query.module
    if (query.status !== null && query.status !== '') params.status = query.status
    const res = await pageLogs(params)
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
  query.module = ''
  query.status = null
  query.pageNum = 1
  load()
}

function openDetail(row) {
  detail.value = row
  detailVisible.value = true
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

.method {
  display: inline-block;
  min-width: 46px;
  font-size: 12px;
  color: var(--primary);
  font-weight: 600;
}

.uri {
  font-size: 12px;
  color: var(--ink-2);
}

.block-title {
  margin: 18px 0 10px;
  font-size: 14px;
  color: #303133;
}

.code-block {
  background: #f6f8fa;
  border-radius: 6px;
  padding: 12px;
  font-size: 12px;
  color: #476582;
  max-height: 320px;
  overflow: auto;
  white-space: pre-wrap;
  word-break: break-all;
  margin: 0;
}

.code-block.error {
  color: var(--danger);
  background: #fef0f0;
}
</style>
