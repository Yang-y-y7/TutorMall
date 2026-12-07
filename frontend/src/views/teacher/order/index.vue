<template>
  <div>
    <div class="page-card stat-row">
      <div class="stat">
        <div class="stat-label">可提现余额</div>
        <div class="stat-value">¥ {{ Number(profile?.balance || 0).toFixed(2) }}</div>
      </div>
      <div class="stat">
        <div class="stat-label">累计成交</div>
        <div class="stat-value">{{ profile?.orderCount || 0 }} 单</div>
      </div>
      <div class="stat">
        <div class="stat-label">平均评分</div>
        <div class="stat-value">{{ Number(profile?.ratingAvg || 0).toFixed(1) }}</div>
      </div>
      <div class="stat">
        <div class="stat-label">评价数</div>
        <div class="stat-value">{{ profile?.ratingCount || 0 }} 条</div>
      </div>
    </div>

    <div class="page-card" style="margin-top: 16px">
      <el-tabs v-model="activeTab" @tab-change="onTabChange">
        <el-tab-pane v-for="tab in tabs" :key="tab.name" :label="tab.label" :name="tab.name" />
      </el-tabs>

      <div v-loading="loading">
        <el-empty v-if="!loading && !list.length" description="暂无订单" :image-size="70" />

        <div v-for="item in list" :key="item.id" class="order-card">
          <div class="order-head">
            <span class="order-no">订单号 {{ item.orderNo }}</span>
            <span class="order-time">{{ item.createTime }}</span>
            <el-tag :type="statusType(item.status)" size="small" class="status-tag">{{ item.statusDesc }}</el-tag>
          </div>

          <div class="order-body">
            <div>
              <div class="course">{{ item.courseName }}</div>
              <div class="line">
                <span>学员：{{ item.studentName }}（{{ item.studentGrade }}）</span>
                <span>家长：{{ item.parentNickname }}</span>
              </div>
              <div class="line">
                <span>上课时间：{{ item.teachDate }} {{ formatTime(item.startTime) }}-{{ formatTime(item.endTime) }}</span>
                <span>联系：{{ item.contactPhone }}</span>
              </div>
            </div>
            <div class="amount">
              <div class="num">¥{{ Number(item.payAmount).toFixed(2) }}</div>
              <div class="label">预计收入 ¥{{ Number(item.payAmount * 0.9).toFixed(2) }}</div>
            </div>
          </div>

          <div class="order-foot">
            <div class="actions">
              <template v-if="item.status === 10">
                <el-button size="small" type="danger" plain @click="onReject(item)">拒单</el-button>
              </template>
              <template v-else-if="item.status === 20">
                <el-button size="small" type="danger" plain @click="onReject(item)">拒单</el-button>
                <el-button size="small" type="primary" @click="onConfirm(item)">确认接单</el-button>
              </template>
              <template v-else-if="item.status === 25">
                <el-button size="small" type="primary" @click="onStart(item)">开始上课</el-button>
              </template>
              <template v-else-if="item.status === 30">
                <el-button size="small" type="success" @click="onEnd(item)">结束上课</el-button>
              </template>
              <span v-else-if="item.status === 40" class="hint">已结课，等待家长确认</span>
              <span v-else-if="item.status === 50" class="hint">
                已完成，本单收入 ¥{{ Number(item.teacherIncome).toFixed(2) }}
              </span>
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
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  pageTeacherOrders,
  confirmOrderByTeacher,
  rejectOrderByTeacher,
  startService,
  endService
} from '@/api/order'
import { getMyProfile } from '@/api/teacher'

const tabs = [
  { label: '全部', name: 'all' },
  { label: '待支付', name: '10' },
  { label: '待接单', name: '20' },
  { label: '已接单', name: '25' },
  { label: '上课中', name: '30' },
  { label: '待家长确认', name: '40' },
  { label: '已完成', name: '50' }
]

const activeTab = ref('all')
const loading = ref(false)
const list = ref([])
const total = ref(0)
const profile = ref(null)
const query = reactive({ pageNum: 1, pageSize: 5 })

function statusType(status) {
  if (status === 10) return 'warning'
  if (status === 30) return 'primary'
  if (status === 50) return 'success'
  if (status >= 60) return 'info'
  return ''
}

function formatTime(value) {
  return value ? String(value).slice(0, 5) : ''
}

async function load() {
  loading.value = true
  try {
    const params = { pageNum: query.pageNum, pageSize: query.pageSize }
    if (activeTab.value !== 'all') {
      params.status = Number(activeTab.value)
    }
    const res = await pageTeacherOrders(params)
    list.value = res.data.records || []
    total.value = Number(res.data.total || 0)
  } finally {
    loading.value = false
  }
}

function onTabChange() {
  query.pageNum = 1
  load()
}

async function onConfirm(item) {
  await confirmOrderByTeacher(item.id)
  ElMessage.success('已确认接单')
  load()
}

async function onReject(item) {
  const result = await ElMessageBox.prompt(
    item.status === 10 ? '确定拒绝这笔预约吗？' : '拒单将全额退款给家长，确定吗？',
    '拒单',
    {
      confirmButtonText: '确认拒单',
      cancelButtonText: '取消',
      inputType: 'textarea',
      inputPlaceholder: '请说明原因，会展示给家长',
      inputValidator: (v) => (v && v.trim() ? true : '请填写原因')
    }
  ).catch(() => null)
  if (!result) return
  await rejectOrderByTeacher(item.id, result.value)
  ElMessage.success('已提交')
  load()
}

async function onStart(item) {
  await startService(item.id)
  ElMessage.success('已开始上课')
  load()
}

async function onEnd(item) {
  const confirmed = await ElMessageBox.confirm('确认课程已结束吗？结束后家长有 7 天确认期。', '结束上课', {
    type: 'warning',
    confirmButtonText: '确认结束',
    cancelButtonText: '取消'
  }).catch(() => false)
  if (!confirmed) return
  await endService(item.id)
  ElMessage.success('已结束上课')
  load()
}

onMounted(async () => {
  try {
    const res = await getMyProfile()
    profile.value = res.data
  } catch (e) {
    profile.value = null
  }
  load()
})
</script>

<style scoped>
.stat-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.stat-label {
  font-size: 13px;
  color: var(--ink-3);
}

.stat-value {
  font-size: 22px;
  font-weight: 600;
  color: var(--ink);
  margin-top: 6px;
}

.order-card {
  border: 1px solid var(--line);
  border-radius: 10px;
  padding: 16px;
  margin-bottom: 14px;
}

.order-head {
  display: flex;
  align-items: center;
  gap: 14px;
  padding-bottom: 12px;
  border-bottom: 1px dashed var(--line);
  font-size: 12px;
  color: var(--ink-3);
}

.status-tag {
  margin-left: auto;
}

.order-body {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 0;
}

.course {
  font-size: 16px;
  font-weight: 600;
  color: var(--ink);
  margin-bottom: 8px;
}

.line {
  font-size: 13px;
  color: var(--ink-2);
  margin-top: 4px;
  display: flex;
  gap: 20px;
  flex-wrap: wrap;
}

.amount {
  text-align: right;
}

.amount .num {
  font-size: 20px;
  font-weight: 600;
  color: var(--danger);
}

.amount .label {
  font-size: 12px;
  color: var(--ink-3);
}

.order-foot {
  padding-top: 12px;
  border-top: 1px dashed var(--line);
  display: flex;
  justify-content: flex-end;
}

.hint {
  font-size: 13px;
  color: var(--ink-3);
}
</style>
