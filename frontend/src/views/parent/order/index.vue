<template>
  <div class="page-card orders-page">
    <h1 class="page-title">我的订单</h1>
    <p class="u-journal-date" style="margin: calc(-1 * var(--space-4)) 0 var(--space-4)">{{ todayLine }}</p>
    <el-tabs v-model="activeTab" @tab-change="onTabChange">
      <el-tab-pane v-for="tab in tabs" :key="tab.name" :name="tab.name">
        <template #label>
          {{ tab.label }}
          <span v-if="tab.name === '50' && toReviewCount > 0" class="review-dot" :title="`${toReviewCount} 单待评价`">
            {{ toReviewCount > 99 ? '99+' : toReviewCount }}
          </span>
        </template>
      </el-tab-pane>
    </el-tabs>

    <div v-loading="loading">
      <EmptyState v-if="!loading && !list.length" variant="order" description="暂无订单" />

      <div v-for="item in list" :key="item.id" class="order-card">
        <div class="order-head">
          <span class="order-no">订单号 {{ item.orderNo }}</span>
          <span class="order-time u-muted">{{ item.createTime }}</span>
          <OrderStatusTag class="status-tag" :status="item.status" :text="item.statusDesc" />
        </div>

        <div class="order-body">
          <div class="order-main">
            <div class="course">{{ item.courseName || (item.subjectName + ' · ' + item.gradeName) }}</div>
            <div class="detail-line">
              <span>学员：{{ item.studentName }}（{{ item.studentGrade }}）</span>
              <span>老师：{{ item.teacherName }}</span>
            </div>
            <div class="detail-line">
              <span>上课时间：{{ item.teachDate }} {{ formatTime(item.startTime) }}-{{ formatTime(item.endTime) }}</span>
            </div>
          </div>
          <div class="order-amount">
            <div class="amount u-num">¥{{ Number(item.payAmount).toFixed(2) }}</div>
            <div class="amount-label u-muted">实付金额</div>
          </div>
        </div>

        <div class="order-foot">
          <el-button link type="primary" @click="openDetail(item)">查看详情</el-button>
          <div class="actions">
            <template v-if="item.status === 10">
              <el-button size="small" @click="onCancel(item)">取消订单</el-button>
              <el-button size="small" type="primary" @click="openPay(item)">去支付</el-button>
            </template>
            <template v-else-if="item.status === 20 || item.status === 25">
              <el-button size="small" @click="onCancel(item)">申请退款</el-button>
            </template>
            <template v-else-if="item.status === 40">
              <el-button size="small" type="primary" @click="onConfirm(item)">确认完成</el-button>
            </template>
            <template v-else-if="item.status === 50">
              <el-button v-if="!item.reviewed" size="small" type="warning" @click="openReview(item)">去评价</el-button>
              <span v-else class="u-muted" style="font-size: var(--fs-xs)">已评价</span>
            </template>
          </div>
        </div>
      </div>

      <div class="pagination-bar">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :total="total"
          :page-sizes="[5, 10, 20]"
          layout="total, sizes, prev, pager, next"
          @size-change="load"
          @current-change="load"
        />
      </div>
    </div>

    <!-- 详情抽屉 -->
    <el-drawer v-model="detailVisible" size="520px" title="订单详情">
      <div v-if="detail">
        <el-descriptions :column="1" border size="small">
          <el-descriptions-item label="订单号">{{ detail.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <OrderStatusTag :status="detail.status" :text="detail.statusDesc" />
          </el-descriptions-item>
          <el-descriptions-item label="课程">{{ detail.courseName }}</el-descriptions-item>
          <el-descriptions-item label="学员">{{ detail.studentName }}（{{ detail.studentGrade }}）</el-descriptions-item>
          <el-descriptions-item label="老师">{{ detail.teacherName }} · {{ detail.teacherSchool }}</el-descriptions-item>
          <el-descriptions-item label="上课时间">
            {{ detail.teachDate }} {{ formatTime(detail.startTime) }}-{{ formatTime(detail.endTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="实付金额">¥{{ Number(detail.payAmount).toFixed(2) }}</el-descriptions-item>
          <el-descriptions-item label="联系手机">{{ detail.contactPhone }}</el-descriptions-item>
          <el-descriptions-item v-if="detail.remark" label="备注">{{ detail.remark }}</el-descriptions-item>
          <el-descriptions-item v-if="detail.cancelReason" label="取消原因">
            {{ detail.cancelReason }}
          </el-descriptions-item>
        </el-descriptions>

        <div v-if="detail.refund" class="refund-box">
          <h4>退款进度</h4>
          <el-descriptions :column="1" size="small" border>
            <el-descriptions-item label="退款单号">{{ detail.refund.refundNo }}</el-descriptions-item>
            <el-descriptions-item label="退款金额">¥{{ Number(detail.refund.refundAmount).toFixed(2) }}</el-descriptions-item>
            <el-descriptions-item v-if="Number(detail.refund.penaltyAmount) > 0" label="违约金">
              ¥{{ Number(detail.refund.penaltyAmount).toFixed(2) }}
            </el-descriptions-item>
            <el-descriptions-item label="状态">{{ detail.refund.statusDesc }}</el-descriptions-item>
            <el-descriptions-item v-if="detail.refund.auditRemark" label="审核意见">
              {{ detail.refund.auditRemark }}
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <h4 class="timeline-title">状态流转</h4>
        <el-timeline>
          <el-timeline-item
            v-for="(log, index) in detail.timeline"
            :key="index"
            :timestamp="log.createTime"
            :type="index === detail.timeline.length - 1 ? 'primary' : ''"
          >
            <div class="log-title">{{ log.eventDesc }} · {{ log.toStatusDesc }}</div>
            <div class="log-sub u-muted">{{ log.operatorTypeDesc }}{{ log.remark ? ' · ' + log.remark : '' }}</div>
          </el-timeline-item>
        </el-timeline>
      </div>
    </el-drawer>

    <!-- 支付弹窗 -->
    <el-dialog v-model="payVisible" title="订单支付（模拟）" width="440px">
      <div class="pay-box">
        <div class="pay-amount u-num u-display">¥{{ payInfo.amount }}</div>
        <div class="pay-order u-muted">订单号 {{ payInfo.orderNo }}</div>
      </div>
      <el-radio-group v-model="payType" class="pay-types">
        <el-radio :value="1" border>模拟微信</el-radio>
        <el-radio :value="2" border>模拟支付宝</el-radio>
      </el-radio-group>
      <template #footer>
        <el-button @click="payVisible = false">取消</el-button>
        <el-button type="primary" :loading="paying" @click="onPay">确认支付</el-button>
      </template>
    </el-dialog>

    <!-- 评价弹窗 -->
    <el-dialog v-model="reviewVisible" title="评价老师" width="480px">
      <el-form label-position="top">
        <el-form-item label="综合评分">
          <el-rate v-model="reviewForm.rating" show-score />
        </el-form-item>
        <el-form-item label="教学态度">
          <el-rate v-model="reviewForm.attitudeScore" />
        </el-form-item>
        <el-form-item label="授课质量">
          <el-rate v-model="reviewForm.qualityScore" />
        </el-form-item>
        <el-form-item label="守时情况">
          <el-rate v-model="reviewForm.punctualityScore" />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input v-model="reviewForm.content" type="textarea" :rows="3" maxlength="500" show-word-limit
                    placeholder="老师的讲解方式、孩子的接受程度、是否推荐给其他家长" />
        </el-form-item>
        <el-form-item>
          <el-checkbox v-model="reviewForm.anonymous">匿名评价</el-checkbox>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewVisible = false">取消</el-button>
        <el-button type="primary" :loading="reviewSubmitting" @click="onSubmitReview">提交评价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  pageMyOrders,
  getMyOrder,
  cancelOrder,
  confirmOrder,
  payOrder,
  payCallback
} from '@/api/order'
import { createReview } from '@/api/interaction'
import OrderStatusTag from '@/components/OrderStatusTag.vue'
import EmptyState from '@/components/EmptyState.vue'

/* 手账日期行 */
const now = new Date()
const WEEK = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
const todayLine = `${now.getMonth() + 1}月${now.getDate()}日 · ${WEEK[now.getDay()]}`

const tabs = [
  { label: '全部', name: 'all' },
  { label: '待支付', name: '10' },
  { label: '已支付', name: '20' },
  { label: '老师已确认', name: '25' },
  { label: '上课中', name: '30' },
  { label: '待确认', name: '40' },
  { label: '已完成', name: '50' },
  { label: '退款中', name: '90' }
]

const activeTab = ref('all')
const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 5 })

/* 待评价角标：「已完成且未评价」单数，驱动评价闭环 */
const toReviewCount = ref(0)

const detailVisible = ref(false)
const detail = ref(null)

const payVisible = ref(false)
const paying = ref(false)
const payType = ref(1)
const payInfo = reactive({ orderId: null, orderNo: '', payNo: '', amount: '0.00' })

const reviewVisible = ref(false)
const reviewSubmitting = ref(false)
const reviewForm = reactive({
  orderId: null,
  rating: 5,
  attitudeScore: 5,
  qualityScore: 5,
  punctualityScore: 5,
  content: '',
  anonymous: false
})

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
    const res = await pageMyOrders(params)
    list.value = res.data.records || []
    total.value = Number(res.data.total || 0)
  } finally {
    loading.value = false
  }
}

/* 待评价角标：拉取全部已完成订单（上限 100），数未评价单数 */
async function loadToReviewCount() {
  try {
    const res = await pageMyOrders({ pageNum: 1, pageSize: 100, status: 50 })
    const records = res.data.records || []
    toReviewCount.value = records.filter((item) => !item.reviewed).length
  } catch (e) {
    toReviewCount.value = 0
  }
}

function onTabChange() {
  query.pageNum = 1
  load()
}

async function openDetail(item) {
  const res = await getMyOrder(item.id)
  detail.value = res.data
  detailVisible.value = true
}

async function onCancel(item) {
  const result = await ElMessageBox.prompt(
    item.status === 10
      ? '确认取消这笔订单吗？时段将立即释放。'
      : '取消已支付订单将进入退款流程：距开课 24 小时以上全额退，不足 24 小时扣除 20% 违约金。',
    item.status === 10 ? '取消订单' : '申请退款',
    {
      confirmButtonText: '确认',
      cancelButtonText: '再想想',
      inputType: 'textarea',
      inputPlaceholder: '请填写原因',
      inputValidator: (v) => (v && v.trim() ? true : '请填写原因')
    }
  ).catch(() => null)
  if (!result) {
    return
  }
  await cancelOrder(item.id, result.value)
  ElMessage.success('已提交')
  load()
  loadToReviewCount()
}

async function onConfirm(item) {
  const confirmed = await ElMessageBox.confirm('确认课程已完成吗？确认后款项将结算给老师。', '确认完成', {
    type: 'warning',
    confirmButtonText: '确认完成',
    cancelButtonText: '取消'
  }).catch(() => false)
  if (!confirmed) {
    return
  }
  await confirmOrder(item.id)
  ElMessage.success('已确认完成')
  load()
  loadToReviewCount()
}

async function openPay(item) {
  const res = await payOrder(item.id, payType.value)
  payInfo.orderId = item.id
  payInfo.orderNo = res.data.orderNo
  payInfo.payNo = res.data.payNo
  payInfo.amount = Number(res.data.amount).toFixed(2)
  payVisible.value = true
}

async function onPay() {
  paying.value = true
  try {
    await payCallback(payInfo.payNo)
    payVisible.value = false
    ElMessage.success('支付成功')
    load()
  } finally {
    paying.value = false
  }
}

function openReview(item) {
  reviewForm.orderId = item.id
  reviewForm.rating = 5
  reviewForm.attitudeScore = 5
  reviewForm.qualityScore = 5
  reviewForm.punctualityScore = 5
  reviewForm.content = ''
  reviewForm.anonymous = false
  reviewVisible.value = true
}

async function onSubmitReview() {
  reviewSubmitting.value = true
  try {
    await createReview({ ...reviewForm })
    reviewVisible.value = false
    ElMessage.success('评价成功，感谢反馈')
    load()
    loadToReviewCount()
  } finally {
    reviewSubmitting.value = false
  }
}

onMounted(() => {
  load()
  loadToReviewCount()
})
</script>

<style scoped>
.orders-page {
  min-height: 400px;
}

/* 待评价角标：琥珀小圆点，提醒评价闭环 */
.review-dot {
  display: inline-block;
  min-width: 18px;
  height: 18px;
  line-height: 18px;
  padding: 0 5px;
  margin-left: 4px;
  border-radius: 9px;
  background: var(--accent);
  color: var(--surface);
  font-size: 11px;
  text-align: center;
  vertical-align: 2px;
}

.order-card {
  border: 1px solid var(--line);
  border-radius: var(--radius-md);
  padding: var(--space-4);
  margin-bottom: var(--space-3);
  background: var(--surface);
  transition: box-shadow var(--dur-normal) var(--ease-out-quart);
}

.order-card:hover {
  box-shadow: var(--shadow-card);
}

.order-head {
  display: flex;
  align-items: center;
  gap: var(--space-4);
  padding-bottom: var(--space-3);
  border-bottom: 1px dashed var(--line);
  font-size: var(--fs-xs);
}

.order-no {
  color: var(--ink-2);
}

.status-tag {
  margin-left: auto;
}

.order-body {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: var(--space-4) 0;
  gap: var(--space-4);
}

.course {
  font-size: var(--fs-lg);
  font-weight: 600;
  color: var(--ink);
  margin-bottom: var(--space-2);
}

.detail-line {
  font-size: var(--fs-sm);
  color: var(--ink-2);
  margin-top: 4px;
  display: flex;
  gap: var(--space-6);
  flex-wrap: wrap;
}

.order-amount {
  text-align: right;
  flex-shrink: 0;
}

.amount {
  font-size: var(--fs-xl);
  color: var(--accent);
}

.amount-label {
  font-size: var(--fs-xs);
}

.order-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: var(--space-3);
  border-top: 1px dashed var(--line);
}

.refund-box {
  margin-top: var(--space-4);
}

.refund-box h4 {
  margin: 0 0 var(--space-3);
  font-size: var(--fs-md);
  color: var(--ink);
}

.timeline-title {
  margin: var(--space-6) 0 var(--space-3);
  font-size: var(--fs-md);
  color: var(--ink);
}

.log-title {
  font-size: var(--fs-sm);
  color: var(--ink);
}

.log-sub {
  font-size: var(--fs-xs);
  margin-top: 2px;
}

.pay-box {
  text-align: center;
  padding: var(--space-2) 0 var(--space-4);
}

.pay-amount {
  font-size: 34px;
  color: var(--accent);
}

.pay-order {
  margin-top: var(--space-2);
}

.pay-types {
  display: flex;
  gap: var(--space-3);
  justify-content: center;
  width: 100%;
}
</style>
