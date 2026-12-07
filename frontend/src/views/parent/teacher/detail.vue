<template>
  <div v-loading="loading">
    <div v-if="home" class="page-card hero">
      <span class="u-tape" aria-hidden="true" />
      <div class="hero-left">
        <div class="avatar u-display">{{ (home.realName || '师').slice(0, 1) }}</div>
        <div class="hero-main">
          <div class="name-row">
            <h1 class="name u-display">{{ home.realName }}</h1>
            <span class="grade-pill">{{ home.gradeLevelDesc }}</span>
            <CertBadge />
          </div>
          <div class="meta">{{ home.school }} · {{ home.major }} · {{ home.educationStageDesc }}</div>
          <div class="meta">
            <span class="rating">
              <el-icon :size="14"><StarFilled /></el-icon>
              <span class="u-num">{{ Number(home.ratingAvg).toFixed(1) }}</span>
              <span class="u-muted">· {{ home.ratingCount }} 条评价</span>
            </span>
            <span class="u-muted">成交 {{ home.orderCount }} 单</span>
            <span class="u-muted">{{ home.city }}{{ home.district }}</span>
            <span class="u-muted">{{ home.teachModeDesc }}</span>
          </div>
        </div>
      </div>
      <div class="hero-right">
        <div class="price u-num">¥{{ Number(home.hourlyPrice).toFixed(0) }}<span class="unit">/小时起</span></div>
        <el-button :type="favorited ? 'warning' : 'default'" :icon="Star" @click="onToggleFavorite">
          {{ favorited ? '已收藏' : '收藏' }}
        </el-button>
      </div>
    </div>

    <div v-if="home" class="detail-layout">
      <!-- 左：信息区（周历条 + 介绍 + 评价） -->
      <section class="main-col">
        <div class="page-card">
          <h3 class="u-block-title">选择上课时间（未来 7 天）</h3>
          <el-empty v-if="!home.schedules.length" description="这位老师暂时没有可约时段" :image-size="70" />
          <div v-else class="week-strip-wrap">
            <WeekStrip v-model="selectedSlot" :days="home.schedules" />
          </div>
          <p v-if="selectedSlot" class="strip-selected u-muted">
            已选：{{ selectedSlot.courseName }} · {{ formatTime(selectedSlot.startTime) }}-{{ formatTime(selectedSlot.endTime) }}
            <span class="u-num" style="color: var(--accent)"> ¥{{ Number(selectedSlot.price).toFixed(2) }}</span>
          </p>
        </div>

        <div class="page-card">
          <h3 class="u-block-title">老师介绍</h3>
          <p class="intro-text">{{ home.intro || '暂无介绍' }}</p>
          <div v-if="home.advantageDesc" class="advantage">
            <el-icon :size="14"><Trophy /></el-icon> {{ home.advantageDesc }}
          </div>
          <div class="info-grid">
            <div class="info-cell"><span class="info-label">高考省份</span><span class="u-num">{{ home.gaokaoProvince || '—' }}</span></div>
            <div class="info-cell"><span class="info-label">高考总分</span><span class="u-num">{{ home.gaokaoScore || '—' }}</span></div>
            <div class="info-cell"><span class="info-label">家教年限</span><span class="u-num">{{ home.teachYears }} 年</span></div>
            <div class="info-cell"><span class="info-label">入学年份</span><span class="u-num">{{ home.enrollYear || '—' }}</span></div>
          </div>
        </div>

        <div class="page-card">
          <h3 class="u-block-title">学员评价</h3>
          <el-empty v-if="!home.reviews.length" description="还没有评价" :image-size="60" />
          <div v-for="item in home.reviews" :key="item.id" class="review">
            <div class="review-head">
              <span class="reviewer">{{ item.reviewerName }}</span>
              <el-rate :model-value="item.rating" disabled size="small" />
              <span class="review-time u-muted">{{ item.createTime }}</span>
            </div>
            <div class="review-content">{{ item.content || '该用户没有填写评价内容' }}</div>
            <div v-if="item.replyContent" class="review-reply">老师回复：{{ item.replyContent }}</div>
          </div>
        </div>
      </section>

      <!-- 右：sticky 下单卡 -->
      <aside class="side-col">
        <div class="page-card booking-card">
          <h3 class="u-block-title">预约信息</h3>
          <div v-if="selectedSlot" class="selected">
            <div class="selected-date u-num">{{ selectedSlot.courseName }}</div>
            <div class="u-muted">{{ formatTime(selectedSlot.startTime) }} - {{ formatTime(selectedSlot.endTime) }}</div>
          </div>
          <el-empty v-else description="请先在左侧选择一个时段" :image-size="50" />

          <el-form :model="booking" label-position="top" class="booking-form">
            <el-form-item label="上课的孩子">
              <el-select v-model="booking.studentId" placeholder="请选择" style="width: 100%">
                <el-option v-for="item in students" :key="item.id" :label="`${item.studentName}（${item.gradeName}）`" :value="item.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="联系手机号">
              <el-input v-model="booking.contactPhone" placeholder="用于老师联系您" />
            </el-form-item>
            <el-form-item label="备注">
              <el-input v-model="booking.remark" type="textarea" :rows="2" placeholder="孩子薄弱点、希望老师注意的事项" />
            </el-form-item>
          </el-form>

          <div class="amount-row">
            <span>应付金额</span>
            <span class="amount u-num">¥{{ payableAmount.toFixed(2) }}</span>
          </div>
          <el-button
            type="primary"
            size="large"
            style="width: 100%"
            :disabled="!selectedSlot"
            :loading="submitting"
            @click="onBook"
          >
            立即预约
          </el-button>
          <p class="hint u-muted">下单后请在 15 分钟内完成支付，超时自动释放时段</p>
        </div>

        <div v-if="home.certificates.length" class="page-card">
          <h3 class="u-block-title">认证材料</h3>
          <div class="cert-list">
            <div v-for="item in home.certificates" :key="item.id" class="cert-item">
              <el-image :src="item.fileUrl" :preview-src-list="certUrls" fit="cover" class="cert-img" />
              <div class="cert-name u-muted">{{ item.certTypeDesc }}</div>
            </div>
          </div>
        </div>
      </aside>
    </div>

    <!-- 支付弹窗 -->
    <el-dialog v-model="payVisible" title="订单支付（模拟）" width="460px" :close-on-click-modal="false">
      <div class="pay-box">
        <div class="pay-amount u-num u-display">¥{{ payInfo.amount }}</div>
        <div class="pay-order u-muted">订单号 {{ payInfo.orderNo }}</div>
        <div class="pay-countdown u-num">{{ countdownText }} 后自动释放时段</div>
      </div>
      <el-radio-group v-model="payType" class="pay-types">
        <el-radio :value="1" border>模拟微信支付</el-radio>
        <el-radio :value="2" border>模拟支付宝</el-radio>
      </el-radio-group>
      <template #footer>
        <el-button @click="payVisible = false">稍后支付</el-button>
        <el-button type="primary" :loading="paying" @click="onPay">确认支付</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Star, StarFilled, Trophy } from '@element-plus/icons-vue'
import { getTeacherHome } from '@/api/publicTeacher'
import { listStudents } from '@/api/student'
import { getOrderToken, createOrder, payOrder, payCallback } from '@/api/order'
import { toggleFavorite } from '@/api/interaction'
import WeekStrip from '@/components/WeekStrip.vue'
import CertBadge from '@/components/CertBadge.vue'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const home = ref(null)
const students = ref([])
const favorited = ref(false)
const selectedSlot = ref(null)
const submitting = ref(false)

const booking = reactive({ studentId: null, contactPhone: '', remark: '' })
const payableAmount = computed(() => Number(selectedSlot.value?.price || 0))

const payVisible = ref(false)
const paying = ref(false)
const payType = ref(1)
const payInfo = reactive({ orderId: null, orderNo: '', payNo: '', amount: '0.00', expireAt: null })
const countdown = ref(0)
let timer = null

const certUrls = computed(() => (home.value?.certificates || []).map((c) => c.fileUrl))

const countdownText = computed(() => {
  const m = Math.floor(countdown.value / 60)
  const s = countdown.value % 60
  return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`
})

function formatTime(value) {
  return value ? String(value).slice(0, 5) : ''
}

async function load() {
  loading.value = true
  try {
    const res = await getTeacherHome(route.params.id)
    home.value = res.data
    favorited.value = !!res.data.favorited
  } finally {
    loading.value = false
  }
}

async function onToggleFavorite() {
  const res = await toggleFavorite(home.value.id)
  favorited.value = res.data
  ElMessage.success(favorited.value ? '已收藏' : '已取消收藏')
}

async function onBook() {
  if (!selectedSlot.value) {
    return
  }
  if (!booking.studentId) {
    ElMessage.warning('请选择上课的孩子')
    return
  }
  if (!/^1[3-9]\d{9}$/.test(booking.contactPhone)) {
    ElMessage.warning('请填写正确的手机号')
    return
  }

  submitting.value = true
  try {
    const tokenRes = await getOrderToken()
    const res = await createOrder({
      token: tokenRes.data,
      studentId: booking.studentId,
      courseId: selectedSlot.value.courseId,
      scheduleId: selectedSlot.value.id,
      contactPhone: booking.contactPhone,
      remark: booking.remark
    })
    const orderId = res.data

    const payRes = await payOrder(orderId, payType.value)
    payInfo.orderId = orderId
    payInfo.orderNo = payRes.data.orderNo
    payInfo.payNo = payRes.data.payNo
    payInfo.amount = Number(payRes.data.amount).toFixed(2)
    payInfo.expireAt = new Date(payRes.data.expireTime.replace(/-/g, '/')).getTime()
    startCountdown()
    payVisible.value = true
  } finally {
    submitting.value = false
  }
}

function startCountdown() {
  clearInterval(timer)
  const tick = () => {
    const left = Math.max(0, Math.floor((payInfo.expireAt - Date.now()) / 1000))
    countdown.value = left
    if (left <= 0) {
      clearInterval(timer)
      payVisible.value = false
      ElMessage.warning('支付超时，时段已释放')
    }
  }
  tick()
  timer = setInterval(tick, 1000)
}

async function onPay() {
  paying.value = true
  try {
    await payCallback(payInfo.payNo)
    clearInterval(timer)
    payVisible.value = false
    ElMessage.success('支付成功，等待老师确认')
    router.push('/parent/orders')
  } finally {
    paying.value = false
  }
}

onMounted(async () => {
  await load()
  try {
    const res = await listStudents()
    students.value = res.data || []
    const defaultStudent = students.value.find((s) => s.isDefault) || students.value[0]
    if (defaultStudent) {
      booking.studentId = defaultStudent.id
    }
  } catch (e) {
    students.value = []
  }
})

onUnmounted(() => clearInterval(timer))
</script>

<style scoped>
.hero {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--space-6);
}

.hero-left {
  display: flex;
  gap: var(--space-4);
  align-items: center;
}

.avatar {
  width: 72px;
  height: 72px;
  flex-shrink: 0;
  border-radius: 50%;
  background: var(--primary-soft);
  color: var(--primary-ink);
  font-size: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.name-row {
  display: flex;
  align-items: center;
  gap: var(--space-2);
}

.name {
  margin: 0;
  font-size: var(--fs-2xl);
  color: var(--ink);
}

.grade-pill {
  height: 24px;
  padding: 0 var(--space-2);
  display: inline-flex;
  align-items: center;
  border-radius: var(--radius-sm);
  background: var(--el-fill-color-light);
  color: var(--ink-2);
  font-size: var(--fs-xs);
}

.meta {
  font-size: var(--fs-sm);
  color: var(--ink-3);
  margin-top: var(--space-2);
  display: flex;
  gap: var(--space-4);
  flex-wrap: wrap;
}

.rating {
  color: var(--accent);
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 3px;
}

.hero-right {
  text-align: right;
}

.price {
  font-size: var(--fs-3xl);
  color: var(--accent);
  margin-bottom: var(--space-2);
}

.price .unit {
  font-size: var(--fs-xs);
  color: var(--ink-3);
  font-weight: 400;
}

/* 三栏同屏：左信息 + 中周历条，右 sticky 下单卡 */
.detail-layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 360px;
  gap: var(--space-6);
  margin-top: var(--space-6);
  align-items: start;
}

.main-col {
  display: flex;
  flex-direction: column;
  gap: var(--space-6);
  min-width: 0;
}

.side-col {
  display: flex;
  flex-direction: column;
  gap: var(--space-6);
}

/* 周历条横向滚动容器（1280px 以下也保持可用） */
.week-strip-wrap {
  overflow-x: auto;
  padding-bottom: var(--space-2);
}

.strip-selected {
  margin-top: var(--space-3);
  font-size: var(--fs-sm);
}

.intro-text {
  font-size: var(--fs-md);
  color: var(--ink-2);
  line-height: 1.9;
  margin: 0;
}

.advantage {
  margin-top: var(--space-3);
  padding: var(--space-3) var(--space-4);
  background: var(--accent-soft);
  border-radius: var(--radius-sm);
  font-size: var(--fs-sm);
  color: var(--warning);
  display: flex;
  align-items: center;
  gap: var(--space-2);
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: var(--space-3);
  margin-top: var(--space-4);
}

.info-cell {
  display: flex;
  flex-direction: column;
  gap: 2px;
  padding: var(--space-3);
  background: var(--el-fill-color-lighter);
  border-radius: var(--radius-sm);
}

.info-label {
  font-size: var(--fs-xs);
  color: var(--ink-3);
}

.info-cell .u-num {
  color: var(--ink);
  font-size: var(--fs-md);
}

.review {
  padding: var(--space-3) 0;
  border-bottom: 1px solid var(--line);
}

.review:last-child {
  border-bottom: none;
}

.review-head {
  display: flex;
  align-items: center;
  gap: var(--space-3);
}

.reviewer {
  font-size: var(--fs-sm);
  font-weight: 600;
  color: var(--ink);
}

.review-time {
  margin-left: auto;
}

.review-content {
  margin-top: var(--space-2);
  font-size: var(--fs-sm);
  color: var(--ink-2);
  line-height: 1.7;
}

.review-reply {
  margin-top: var(--space-2);
  padding: var(--space-2) var(--space-3);
  background: var(--primary-faint);
  border-radius: var(--radius-sm);
  font-size: var(--fs-xs);
  color: var(--ink-2);
}

/* sticky 下单卡 */
.booking-card {
  position: sticky;
  top: 88px;
}

.selected {
  background: var(--primary-faint);
  border-radius: var(--radius-sm);
  padding: var(--space-3);
  text-align: center;
}

.selected-date {
  font-size: var(--fs-lg);
  color: var(--primary);
  font-weight: 600;
}

.booking-form {
  margin-top: var(--space-3);
}

.amount-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: var(--space-4) 0;
  border-top: 1px dashed var(--line);
  margin-top: var(--space-2);
  font-size: var(--fs-md);
  color: var(--ink-2);
}

.amount {
  font-size: var(--fs-2xl);
  color: var(--accent);
}

.hint {
  text-align: center;
  margin: var(--space-3) 0 0;
}

.cert-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: var(--space-3);
}

.cert-img {
  width: 100%;
  height: 80px;
  border-radius: var(--radius-sm);
  border: 1px solid var(--line);
}

.cert-name {
  margin-top: 4px;
  text-align: center;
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

.pay-countdown {
  margin-top: var(--space-2);
  color: var(--warning);
  font-size: var(--fs-sm);
}

.pay-types {
  display: flex;
  gap: var(--space-3);
  justify-content: center;
  width: 100%;
}

/* 1024–1279px：收窄为单列 */
@media (max-width: 1279px) {
  .detail-layout {
    grid-template-columns: 1fr;
  }

  .info-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
