<template>
  <div>
    <!-- 首屏：问候 + 今日课程时间轴 + 收入卡 -->
    <div class="page-card hero-card">
      <div class="hero-head">
        <div>
          <h1 class="welcome u-display">你好，{{ userStore.nickname }}</h1>
          <p class="sub">{{ subtitle }}</p>
          <p class="u-journal-date" style="margin-top: var(--space-2)">{{ todayLine }}</p>
        </div>
        <div class="hero-actions">
          <el-button v-if="!profile || profile.draft" type="primary" @click="$router.push('/teacher/profile')">
            {{ profile ? '继续完善入驻' : '开始入驻' }}
          </el-button>
          <el-button v-else plain @click="$router.push('/teacher/profile')">入驻资料</el-button>
          <el-button type="primary" @click="$router.push('/teacher/schedules')">去排课</el-button>
        </div>
      </div>

      <!-- 今日课程时间轴：未完成琥珀点、已结束划线 -->
      <div class="today-block">
        <div class="today-head">
          <span class="today-title u-display">今日课程</span>
          <span class="u-muted">{{ todayText }} · 共 {{ todaySchedules.length }} 节</span>
        </div>
        <el-empty v-if="!todaySchedules.length" description="今天没有排课，可以在「排课」里给自己安排时间" :image-size="60" />
        <div v-else class="today-timeline">
          <div v-for="item in todaySchedules" :key="item.id" class="today-item" :class="{ done: item.status === 4 }">
            <span class="dot" :class="{ pending: item.status !== 4 }" />
            <span class="time u-num">{{ formatTime(item.startTime) }} - {{ formatTime(item.endTime) }}</span>
            <span class="course">{{ item.courseName }}</span>
            <span class="status">{{ item.statusDesc }}</span>
            <span v-if="item.studentName" class="u-muted">学员：{{ item.studentName }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 收入卡 + 入驻步骤 + 科目定价 -->
    <div class="lower-grid">
      <div class="page-card income-card">
        <h3 class="u-block-title">收入</h3>
        <div class="income-main">
          <span class="income-label">可提余额</span>
          <span class="income-value u-num u-display">¥{{ balanceDisplay.toFixed(2) }}</span>
        </div>
        <div class="income-sub">
          <div class="income-sub-item">
            <span class="u-muted">本月收入</span>
            <span class="u-num">¥{{ monthIncomeDisplay.toFixed(2) }}</span>
          </div>
          <div class="income-sub-item">
            <span class="u-muted">累计收入</span>
            <span class="u-num">¥{{ balanceDisplay.toFixed(2) }}</span>
          </div>
          <div class="income-sub-item">
            <span class="u-muted">已完成课时</span>
            <span class="u-num">{{ orderCountDisplay }} 单</span>
          </div>
        </div>
        <el-button link type="primary" @click="$router.push('/teacher/reviews')">查看收入明细与评价 →</el-button>
      </div>

      <div class="page-card">
        <h3 class="u-block-title">入驻进度</h3>
        <div class="step-list">
          <div v-for="(step, index) in entrySteps" :key="step.title" class="step-item"
               :class="{ done: index < stepActive, current: index === stepActive }">
            <span class="step-dot">
              <el-icon v-if="index < stepActive" :size="13"><CircleCheckFilled /></el-icon>
              <template v-else>{{ index + 1 }}</template>
            </span>
            <div class="step-body">
              <p class="step-title">{{ step.title }}</p>
              <p class="step-desc">{{ step.desc }}</p>
            </div>
            <span v-if="index < entrySteps.length - 1" class="step-line" aria-hidden="true" />
          </div>
        </div>
      </div>

      <div class="page-card">
        <div class="card-head-row">
          <h3 class="u-block-title" style="margin: 0">我的课程</h3>
          <el-button link type="primary" @click="$router.push('/teacher/courses')">管理</el-button>
        </div>
        <el-empty v-if="!courses.length" description="还没有课程，先去课程管理新建一门" :image-size="60">
          <el-button size="small" @click="$router.push('/teacher/courses')">去新建</el-button>
        </el-empty>
        <div v-else class="course-list">
          <div v-for="item in visibleCourses" :key="item.id" class="course-row">
            <div class="course-main">
              <span class="course-name">{{ item.courseName }}</span>
              <span class="course-meta u-muted">{{ item.subjectName }} · {{ item.gradeName }} · {{ item.duration }} 分钟</span>
            </div>
            <div class="course-right">
              <span class="course-price u-num">¥{{ Number(item.price).toFixed(0) }}</span>
              <span class="course-state" :class="item.status === 1 ? 'on' : 'off'">
                {{ item.status === 1 ? '已上架' : '已下架' }}
              </span>
            </div>
          </div>
          <p v-if="courses.length > visibleCourses.length" class="card-hint u-muted">
            共 {{ courses.length }} 门课程，仅显示前 {{ visibleCourses.length }} 门，完整列表见「课程管理」
          </p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { CircleCheckFilled } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getMyProfile } from '@/api/teacher'
import { listMyCourses } from '@/api/course'
import { getMonthSchedules } from '@/api/course'
import { pageTeacherOrders } from '@/api/order'
import { useCountUp } from '@/composables/useCountUp'

const userStore = useUserStore()
const profile = ref(null)
const courses = ref([])
const visibleCourses = computed(() => courses.value.slice(0, 4))
const schedules = ref([])
const completedOrders = ref([])

const now = new Date()
const today = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`

const WEEK = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
const todayLine = `${now.getMonth() + 1}月${now.getDate()}日 · ${WEEK[now.getDay()]}`

const todayText = computed(() => today)

/* 今日课程：按月拉取后筛 teachDate === 今天 */
const todaySchedules = computed(() => {
  return schedules.value
    .filter((item) => item.teachDate === today)
    .sort((a, b) => String(a.startTime).localeCompare(String(b.startTime)))
})

/* 本月收入：已完成订单 teacherIncome 按当前月份累加 */
const monthIncome = computed(() => {
  const monthPrefix = today.slice(0, 7)
  return completedOrders.value
    .filter((order) => String(order.teachDate || '').startsWith(monthPrefix))
    .reduce((sum, order) => sum + Number(order.teacherIncome || 0), 0)
})

/* 数字滚动：可提余额 / 本月收入 / 完成单数 */
const balanceTarget = computed(() => Number(profile.value?.balance || 0))
const balanceDisplay = useCountUp(balanceTarget, { duration: 800, decimals: 2 })
const monthIncomeDisplay = useCountUp(monthIncome, { duration: 900, decimals: 2 })
const orderCountTarget = computed(() => Number(profile.value?.orderCount ?? 0))
const orderCountDisplay = useCountUp(orderCountTarget, { duration: 700 })

const subtitle = computed(() => {
  if (!profile.value) {
    return '完成入驻后，家长就能在列表里找到你'
  }
  if (profile.value.draft) {
    return '资料已保存，别忘了提交审核'
  }
  if (profile.value.auditStatus === 0) {
    return '资料审核中，预计 1 个工作日内完成'
  }
  if (profile.value.auditStatus === 1) {
    return profile.value.status === 1 ? '你已上架，可以接单了' : '审核已通过，当前处于下架状态'
  }
  return `上次审核未通过：${profile.value.auditRemark || '请查看资料页'}`
})

const stepActive = computed(() => {
  if (!profile.value) {
    return 0
  }
  if (profile.value.draft) {
    return 3
  }
  if (profile.value.auditStatus === 1) {
    return 4
  }
  return 3
})

/* 手账步骤条数据 */
const entrySteps = [
  { title: '填写资料', desc: '学校、专业、年级' },
  { title: '设置科目', desc: '可教科目与时薪' },
  { title: '上传材料', desc: '学生证 / 学信网' },
  { title: '平台审核', desc: '通过后上架接单，预计 1 个工作日内' }
]

function formatTime(value) {
  return value ? String(value).slice(0, 5) : ''
}

onMounted(async () => {
  try {
    const [profileRes, courseRes, scheduleRes, orderRes] = await Promise.all([
      getMyProfile(),
      listMyCourses(),
      getMonthSchedules(today.slice(0, 7)),
      pageTeacherOrders({ status: 50, pageNum: 1, pageSize: 100 })
    ])
    profile.value = profileRes.data || null
    courses.value = courseRes.data || []
    schedules.value = scheduleRes.data || []
    completedOrders.value = orderRes.data?.records || []
  } catch (e) {
    profile.value = null
  }
})
</script>

<style scoped>
.hero-card {
  background: linear-gradient(160deg, var(--surface) 0%, var(--primary-faint) 100%);
}

.hero-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--space-4);
  flex-wrap: wrap;
}

.welcome {
  margin: 0 0 var(--space-2);
  font-size: var(--fs-2xl);
  color: var(--ink);
}

.sub {
  margin: 0;
  font-size: var(--fs-sm);
  color: var(--ink-2);
}

.hero-actions {
  display: flex;
  gap: var(--space-3);
}

/* 今日课程时间轴 */
.today-block {
  margin-top: var(--space-6);
}

.today-head {
  display: flex;
  align-items: baseline;
  gap: var(--space-3);
  margin-bottom: var(--space-3);
}

.today-title {
  font-size: var(--fs-xl);
  color: var(--ink);
}

.today-timeline {
  display: flex;
  flex-direction: column;
}

.today-item {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  padding: var(--space-3) var(--space-2);
  border-bottom: 1px dashed var(--line);
  font-size: var(--fs-sm);
}

.today-item:last-child {
  border-bottom: none;
}

.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--line);
  flex-shrink: 0;
}

/* 未完成：琥珀点（提醒感） */
.dot.pending {
  background: var(--accent);
  box-shadow: 0 0 0 3px var(--accent-soft);
}

.time {
  width: 110px;
  flex-shrink: 0;
  color: var(--ink);
}

.course {
  color: var(--ink);
  font-weight: 500;
}

.status {
  color: var(--ink-2);
  margin-left: auto;
}

/* 已完成：整行置灰划线 */
.today-item.done .time,
.today-item.done .course,
.today-item.done .status,
.today-item.done .u-muted {
  color: var(--ink-3);
  text-decoration: line-through;
}

.today-item.done .status,
.today-item.done .u-muted {
  text-decoration: none;
  color: var(--ink-3);
}

/* 下半区三卡 */
.lower-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--space-6);
  margin-top: var(--space-6);
}

.lower-grid > * {
  min-width: 0;
}

.income-main {
  display: flex;
  flex-direction: column;
  gap: var(--space-1);
}

.income-label {
  font-size: var(--fs-xs);
  color: var(--ink-3);
}

.income-value {
  font-size: var(--fs-3xl);
  color: var(--accent);
}

.income-sub {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--space-2);
  margin: var(--space-4) 0;
}

.income-sub-item {
  display: flex;
  flex-direction: column;
  gap: 2px;
  font-size: var(--fs-xs);
}

.income-sub-item .u-num {
  color: var(--ink);
  font-size: var(--fs-md);
}

.card-head-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: var(--space-3);
}

.card-hint {
  margin: var(--space-3) 0 0;
  line-height: 1.6;
  padding-top: var(--space-3);
  border-top: 1px dashed var(--line);
}

.steps-col {
  margin-top: var(--space-2);
}

/* 手账步骤条 */
.step-list {
  display: flex;
  flex-direction: column;
  margin-top: var(--space-2);
}

.step-item {
  position: relative;
  display: flex;
  gap: var(--space-3);
  padding-bottom: var(--space-6);
}

.step-item:last-child {
  padding-bottom: 0;
}

/* 步骤间虚线 */
.step-line {
  position: absolute;
  left: 11px;
  top: 28px;
  bottom: 4px;
  width: 0;
  border-left: 1px dashed var(--line);
}

.step-dot {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  border: 1.5px solid var(--ink-3);
  color: var(--ink-3);
  font-size: var(--fs-xs);
  font-weight: 500;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  background: var(--surface);
  position: relative;
  z-index: 1;
}

.step-item.done .step-dot {
  border-color: var(--success);
  color: var(--success);
  background: var(--surface);
}

.step-item.current .step-dot {
  border-color: var(--primary);
  color: var(--primary);
  box-shadow: 0 0 0 3px var(--primary-soft);
}

.step-title {
  margin: 2px 0 0;
  font-size: var(--fs-md);
  font-weight: 500;
  color: var(--ink);
}

.step-item.current .step-title {
  color: var(--primary);
}

.step-item.done .step-title {
  color: var(--ink-2);
}

.step-desc {
  margin: 3px 0 0;
  font-size: var(--fs-xs);
  color: var(--ink-3);
}

.course-list {
  display: flex;
  flex-direction: column;
}

.course-row {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  padding: var(--space-2) 0;
  border-bottom: 1px dashed var(--line);
}

.course-row:last-of-type {
  border-bottom: none;
}

.course-main {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.course-name {
  font-size: var(--fs-sm);
  font-weight: 500;
  color: var(--ink);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.course-meta {
  font-size: 11px;
}

.course-right {
  margin-left: auto;
  display: flex;
  align-items: center;
  gap: var(--space-2);
  flex-shrink: 0;
}

.course-price {
  font-size: var(--fs-sm);
  color: var(--accent);
}

.course-state {
  font-size: 11px;
  padding: 1px 6px;
  border-radius: var(--radius-sm);
  border: 1px solid currentColor;
}

.course-state.on {
  color: var(--success);
}

.course-state.off {
  color: var(--ink-3);
}

@media (max-width: 1279px) {
  .lower-grid {
    grid-template-columns: 1fr;
  }
}
</style>
