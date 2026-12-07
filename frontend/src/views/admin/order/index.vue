<template>
  <div class="page-card">
    <div class="toolbar">
      <div class="toolbar-left">
        <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 150px" @change="search">
          <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
        <el-input
          v-model="query.keyword"
          placeholder="订单号 / 学员 / 手机号"
          clearable
          style="width: 240px"
          @input="debouncedSearch" @keyup.enter="search"
        />
                <el-button @click="reset">清空筛选</el-button>
      </div>
      <el-button :icon="Download" :loading="exporting" @click="onExport">导出 Excel</el-button>
    </div>

    <el-table v-loading="loading" :data="list" border stripe>
      <el-table-column prop="orderNo" label="订单号" width="190" />
      <el-table-column label="学员 / 家长" min-width="150">
        <template #default="{ row }">
          <div class="cell-main">{{ row.studentName }}</div>
          <div class="cell-sub">{{ row.parentNickname }}</div>
        </template>
      </el-table-column>
      <el-table-column label="老师" width="120">
        <template #default="{ row }">{{ row.teacherName }}</template>
      </el-table-column>
      <el-table-column label="课程" min-width="160">
        <template #default="{ row }">{{ row.courseName || row.subjectName }}</template>
      </el-table-column>
      <el-table-column label="上课时间" width="170">
        <template #default="{ row }">
          {{ row.teachDate }} {{ formatTime(row.startTime) }}
        </template>
      </el-table-column>
      <el-table-column label="金额" width="110">
        <template #default="{ row }">¥{{ Number(row.payAmount).toFixed(2) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)" size="small">{{ row.statusDesc }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="下单时间" width="170" />
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDetail(row)">详情</el-button>
          <el-button v-if="row.status === 10" link type="danger" @click="onClose(row)">关闭</el-button>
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

    <el-drawer v-model="detailVisible" size="560px" title="订单详情">
      <div v-if="detail">
        <el-descriptions :column="1" border size="small">
          <el-descriptions-item label="订单号">{{ detail.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="statusType(detail.status)" size="small">{{ detail.statusDesc }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="学员">{{ detail.studentName }}（{{ detail.studentGrade }}）</el-descriptions-item>
          <el-descriptions-item label="家长">{{ detail.parentNickname }} · {{ detail.contactPhone }}</el-descriptions-item>
          <el-descriptions-item label="老师">{{ detail.teacherName }} · {{ detail.teacherSchool }}</el-descriptions-item>
          <el-descriptions-item label="课程">{{ detail.courseName }}</el-descriptions-item>
          <el-descriptions-item label="上课时间">
            {{ detail.teachDate }} {{ formatTime(detail.startTime) }}-{{ formatTime(detail.endTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="实付 / 原价">
            ¥{{ Number(detail.payAmount).toFixed(2) }} / ¥{{ Number(detail.totalAmount).toFixed(2) }}
          </el-descriptions-item>
          <el-descriptions-item label="平台抽成 / 老师收入">
            ¥{{ Number(detail.platformFee).toFixed(2) }} / ¥{{ Number(detail.teacherIncome).toFixed(2) }}
          </el-descriptions-item>
        </el-descriptions>

        <h4 class="block-title">状态流转</h4>
        <el-timeline>
          <el-timeline-item
            v-for="(log, index) in detail.timeline"
            :key="index"
            :timestamp="log.createTime"
          >
            <div>{{ log.eventDesc }} · {{ log.toStatusDesc }}</div>
            <div class="log-sub">{{ log.operatorTypeDesc }}{{ log.remark ? ' · ' + log.remark : '' }}</div>
          </el-timeline-item>
        </el-timeline>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useDebouncedFn } from '@/composables/useDebouncedFn'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Download } from '@element-plus/icons-vue'
import { pageAdminOrders, getAdminOrder, closeOrder, exportOrders } from '@/api/order'
import { downloadBlob } from '@/utils/download'

const statusOptions = [
  { label: '待支付', value: 10 },
  { label: '已支付', value: 20 },
  { label: '老师已确认', value: 25 },
  { label: '上课中', value: 30 },
  { label: '待家长确认', value: 40 },
  { label: '已完成', value: 50 },
  { label: '已关闭', value: 70 },
  { label: '退款中', value: 90 },
  { label: '已退款', value: 100 }
]

const loading = ref(false)
const list = ref([])
const total = ref(0)
/* 输入停顿自动查询，配合下拉选中即查，页面不再需要「查询」按钮 */
const debouncedSearch = useDebouncedFn(search)

const query = reactive({ status: null, keyword: '', pageNum: 1, pageSize: 10 })

const detailVisible = ref(false)
const detail = ref(null)
const exporting = ref(false)

async function onExport() {
  exporting.value = true
  try {
    const params = {}
    if (query.status !== null && query.status !== '') params.status = query.status
    if (query.keyword) params.keyword = query.keyword
    const res = await exportOrders(params)
    downloadBlob(res, '订单列表.xlsx')
    ElMessage.success('导出成功')
  } finally {
    exporting.value = false
  }
}

function statusType(status) {
  if (status === 10) return 'warning'
  if (status === 50) return 'success'
  if (status >= 90) return 'danger'
  if (status >= 60) return 'info'
  return 'primary'
}

function formatTime(value) {
  return value ? String(value).slice(0, 5) : ''
}

async function load() {
  loading.value = true
  try {
    const params = { pageNum: query.pageNum, pageSize: query.pageSize }
    if (query.status !== null && query.status !== '') {
      params.status = query.status
    }
    if (query.keyword) {
      params.keyword = query.keyword
    }
    const res = await pageAdminOrders(params)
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
  query.status = null
  query.keyword = ''
  query.pageNum = 1
  load()
}

async function openDetail(row) {
  const res = await getAdminOrder(row.id)
  detail.value = res.data
  detailVisible.value = true
}

async function onClose(row) {
  const result = await ElMessageBox.prompt('关闭后时段将释放，请填写原因', '关闭订单', {
    confirmButtonText: '确认关闭',
    cancelButtonText: '取消',
    inputType: 'textarea',
    inputPlaceholder: '如：家长电话沟通后取消',
    inputValidator: (v) => (v && v.trim() ? true : '请填写原因')
  }).catch(() => null)
  if (!result) return
  await closeOrder(row.id, result.value)
  ElMessage.success('已关闭')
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

.cell-main {
  font-size: 13px;
  color: #303133;
}

.cell-sub {
  font-size: 12px;
  color: var(--ink-3);
}

.block-title {
  margin: 20px 0 12px;
  font-size: 14px;
  color: #303133;
}

.log-sub {
  font-size: 12px;
  color: var(--ink-3);
  margin-top: 2px;
}
</style>
