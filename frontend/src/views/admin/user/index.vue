<template>
  <div class="page-card">
    <div class="toolbar">
      <div class="toolbar-left">
        <el-input
          v-model="query.keyword"
          placeholder="账号 / 昵称 / 手机号 / 姓名"
          clearable
          style="width: 230px"
          @input="debouncedSearch" @keyup.enter="search"
        />
        <el-select v-model="query.userType" placeholder="全部角色" clearable style="width: 130px" @change="search">
          <el-option label="家长" :value="1" />
          <el-option label="家教老师" :value="2" />
          <el-option label="管理员" :value="3" />
        </el-select>
        <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 120px" @change="search">
          <el-option label="正常" :value="1" />
          <el-option label="已禁用" :value="0" />
        </el-select>
                <el-button @click="reset">清空筛选</el-button>
      </div>
      <span class="tip">禁用后该账号的登录态立即失效</span>
    </div>

    <el-table v-loading="loading" :data="list" border stripe>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="账号 / 昵称" min-width="160">
        <template #default="{ row }">
          <div class="cell-main">{{ row.username }}</div>
          <div class="cell-sub">{{ row.nickname || '—' }}</div>
        </template>
      </el-table-column>
      <el-table-column prop="phone" label="手机号" width="130" />
      <el-table-column label="角色" width="130">
        <template #default="{ row }">
          <el-tag size="small" :type="row.userType === 2 ? 'success' : (row.userType === 3 ? 'danger' : '')">
            {{ row.userTypeDesc }}
          </el-tag>
          <!-- 入驻/上架状态只对老师有意义，挂在角色下方，避免家长与管理员行出现一列「—」 -->
          <div v-if="row.userType === 2" class="teacher-status" :class="teacherTone(row.teacherStatusDesc)">
            {{ row.teacherStatusDesc || '未入驻' }}
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="genderDesc" label="性别" width="70" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag size="small" :type="row.status === 1 ? 'success' : 'info'">{{ row.statusDesc }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="lastLoginTime" label="最后登录" width="170" />
      <el-table-column prop="createTime" label="注册时间" width="170" />
      <el-table-column label="操作" width="110" fixed="right">
        <template #default="{ row }">
          <el-button
            v-if="row.userType !== 3"
            link
            :type="row.status === 1 ? 'danger' : 'success'"
            @click="onToggle(row)"
          >
            {{ row.status === 1 ? '禁用' : '启用' }}
          </el-button>
          <span v-else class="muted">—</span>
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
import { pageUsers, toggleUser } from '@/api/admin'

/* 老师状态色：已上架绿、待审核琥珀、已驳回红、未入驻/未上架灰 */
function teacherTone(text) {
  if (text === '已上架') return 'ok'
  if (text === '待审核') return 'pending'
  if (text === '已驳回') return 'rejected'
  return 'muted'
}

const loading = ref(false)
const list = ref([])
const total = ref(0)
/* 输入停顿自动查询，配合下拉选中即查，页面不再需要「查询」按钮 */
const debouncedSearch = useDebouncedFn(search)

const query = reactive({ keyword: '', userType: null, status: null, pageNum: 1, pageSize: 10 })

async function load() {
  loading.value = true
  try {
    const params = { pageNum: query.pageNum, pageSize: query.pageSize }
    if (query.keyword) params.keyword = query.keyword
    if (query.userType) params.userType = query.userType
    if (query.status !== null && query.status !== '') params.status = query.status
    const res = await pageUsers(params)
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
  query.userType = null
  query.status = null
  query.pageNum = 1
  load()
}

async function onToggle(row) {
  const disable = row.status === 1
  const confirmed = await ElMessageBox.confirm(
    disable
      ? `禁用「${row.username}」后，该账号会立即下线且无法登录，确认吗？`
      : `确定恢复「${row.username}」的账号吗？`,
    disable ? '禁用账号' : '启用账号',
    { type: 'warning', confirmButtonText: disable ? '禁用' : '启用', cancelButtonText: '取消' }
  ).catch(() => false)
  if (!confirmed) return

  await toggleUser(row.id, !disable)
  ElMessage.success(disable ? '已禁用' : '已启用')
  load()
}

onMounted(load)
</script>

<style scoped>
.teacher-status {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  margin-top: 4px;
  font-size: 11px;
  color: var(--ink-3);
}

.teacher-status::before {
  content: '';
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: currentColor;
  flex-shrink: 0;
}

.teacher-status.ok {
  color: var(--success);
}

.teacher-status.pending {
  color: var(--warning);
}

.teacher-status.rejected {
  color: var(--danger);
}

.teacher-status.muted {
  color: var(--ink-3);
}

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

.cell-main {
  font-size: 13px;
  color: #303133;
  font-weight: 500;
}

.cell-sub {
  font-size: 12px;
  color: var(--ink-3);
}

.muted {
  color: var(--ink-3);
  font-size: 12px;
}
</style>
