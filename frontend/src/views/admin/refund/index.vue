<template>
  <div class="page-card">
    <div class="toolbar">
      <div class="toolbar-left">
        <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 160px" @change="search">
          <el-option label="待审核" :value="0" />
          <el-option label="退款中" :value="1" />
          <el-option label="退款成功" :value="2" />
          <el-option label="已驳回" :value="3" />
        </el-select>
              </div>
      <div class="toolbar-right">
        <span class="tip">通过后模拟原路退回，并释放对应时段</span>
        <el-button :icon="Download" :loading="exporting" @click="onExport">导出 Excel</el-button>
      </div>
    </div>

    <el-table v-loading="loading" :data="list" border stripe>
      <el-table-column prop="refundNo" label="退款单号" width="190" />
      <el-table-column prop="orderNo" label="订单号" width="190" />
      <el-table-column prop="orderSummary" label="上课信息" min-width="180" />
      <el-table-column prop="parentNickname" label="家长" width="110" />
      <el-table-column prop="teacherName" label="老师" width="100" />
      <el-table-column label="退款金额" width="120">
        <template #default="{ row }">
          <span class="amount">¥{{ Number(row.refundAmount).toFixed(2) }}</span>
          <div v-if="Number(row.penaltyAmount) > 0" class="penalty">
            违约金 ¥{{ Number(row.penaltyAmount).toFixed(2) }}
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="refundTypeDesc" label="类型" width="110" />
      <el-table-column prop="reason" label="原因" min-width="150" show-overflow-tooltip />
      <el-table-column label="状态" width="110">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)" size="small">{{ row.statusDesc }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="申请时间" width="170" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <template v-if="row.status === 0">
            <el-button link type="success" @click="onAudit(row, true)">同意</el-button>
            <el-button link type="danger" @click="onAudit(row, false)">驳回</el-button>
          </template>
          <span v-else class="muted">{{ row.auditRemark || '—' }}</span>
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
import { Download } from '@element-plus/icons-vue'
import { pageRefunds, auditRefund, exportRefunds } from '@/api/order'
import { downloadBlob } from '@/utils/download'

const loading = ref(false)
const list = ref([])
const total = ref(0)
/* 输入停顿自动查询，配合下拉选中即查，页面不再需要「查询」按钮 */
const debouncedSearch = useDebouncedFn(search)

const query = reactive({ status: 0, pageNum: 1, pageSize: 10 })
const exporting = ref(false)

async function onExport() {
  exporting.value = true
  try {
    const params = {}
    if (query.status !== null && query.status !== '') params.status = query.status
    const res = await exportRefunds(params)
    downloadBlob(res, '退款单.xlsx')
    ElMessage.success('导出成功')
  } finally {
    exporting.value = false
  }
}

function statusType(status) {
  if (status === 0) return 'warning'
  if (status === 2) return 'success'
  if (status === 3) return 'danger'
  return 'primary'
}

async function load() {
  loading.value = true
  try {
    const params = { pageNum: query.pageNum, pageSize: query.pageSize }
    if (query.status !== null && query.status !== '') {
      params.status = query.status
    }
    const res = await pageRefunds(params)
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

async function onAudit(row, approved) {
  let remark = ''
  if (approved) {
    const confirmed = await ElMessageBox.confirm(
      `确认同意退款 ¥${Number(row.refundAmount).toFixed(2)} 吗？确认后时段将重新开放预约。`,
      '同意退款',
      { type: 'warning', confirmButtonText: '同意退款', cancelButtonText: '取消' }
    ).catch(() => false)
    if (!confirmed) return
  } else {
    const result = await ElMessageBox.prompt('驳回后订单会回到退款前状态，请填写原因', '驳回退款', {
      confirmButtonText: '确认驳回',
      cancelButtonText: '取消',
      inputType: 'textarea',
      inputValidator: (v) => (v && v.trim() ? true : '请填写驳回原因')
    }).catch(() => null)
    if (!result) return
    remark = result.value
  }

  await auditRefund(row.id, { approved, remark })
  ElMessage.success(approved ? '已同意退款' : '已驳回')
  load()
}

onMounted(load)
</script>

<style scoped>
.toolbar-left {
  display: flex;
  gap: 10px;
  align-items: center;
}

.toolbar-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.tip {
  font-size: 12px;
  color: var(--ink-3);
}

.amount {
  color: var(--danger);
  font-weight: 600;
}

.penalty {
  font-size: 12px;
  color: var(--ink-3);
  margin-top: 2px;
}

.muted {
  font-size: 12px;
  color: var(--ink-3);
}
</style>
