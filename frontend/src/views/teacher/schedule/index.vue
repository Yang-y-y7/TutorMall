<template>
  <div>
    <div class="page-card">
      <div class="toolbar">
        <div class="toolbar-left">
          <el-radio-group v-model="weekOffset" @change="load">
            <el-radio-button :value="0">本周</el-radio-button>
            <el-radio-button :value="1">下周</el-radio-button>
            <el-radio-button :value="2">下下周</el-radio-button>
          </el-radio-group>
          <span class="week-range u-num">{{ weekRangeText }}</span>
          <span class="u-muted">本周共 {{ weekSchedules.length }} 个时段</span>
        </div>
        <div class="toolbar-right">
          <el-button plain :icon="Setting" @click="batchVisible = true">按规则批量排课</el-button>
        </div>
      </div>

      <el-alert
        type="info"
        :closable="false"
        show-icon
        class="drag-tip"
        title="在周历格子上按住鼠标拖选连续时段，松开后自动带入批量排课；已被占用的时段以斜纹标识，不可选"
      />

      <div v-loading="loading" class="week-grid-wrap">
        <div class="week-grid" @pointermove="onGridPointerMove" @pointerup="onDragEnd" @pointerleave="onGridLeave">
          <!-- 时间列 -->
          <div class="time-col">
            <div class="corner" />
            <div v-for="t in timeLabels" :key="t" class="time-cell u-num">{{ t }}</div>
          </div>

          <!-- 7 天列 -->
          <div v-for="(day, di) in weekDays" :key="day.date" class="day-col">
            <div class="day-head" :class="{ past: day.isPast, today: day.isToday }">
              <span class="weekday">{{ day.weekday }}</span>
              <span class="date u-num">{{ day.date.slice(5) }}</span>
            </div>

            <div class="day-body">
              <div
                v-for="(slot, ri) in day.slots"
                :key="ri"
                class="slot-row"
                :class="slotCellClass(di, ri, slot)"
                :data-di="di"
                :data-ri="ri"
                @pointerdown.prevent="onCellDown($event, di, ri)"
              >
                <template v-if="slot.schedule">
                  <div class="occ-info" @click.stop="onSlotClick(slot.schedule)">
                    <span class="occ-time u-num">{{ formatTime(slot.schedule.startTime) }}-{{ formatTime(slot.schedule.endTime) }}</span>
                    <span class="occ-course">{{ slot.schedule.courseName }}</span>
                    <span class="occ-status" :class="'s-' + slot.schedule.status">{{ slot.schedule.statusDesc }}</span>
                  </div>
                </template>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="legend">
        <span class="legend-item"><i class="swatch free" /> 可选</span>
        <span class="legend-item"><i class="swatch picked" /> 已选</span>
        <span class="legend-item"><i class="swatch busy" /> 已占用 / 停用</span>
        <span class="legend-item"><i class="swatch past" /> 已过时间</span>
      </div>
    </div>

    <!-- 批量排课（规则） -->
    <el-dialog v-model="batchVisible" title="批量排课" width="660px" destroy-on-close>
      <el-alert
        type="info"
        :closable="false"
        show-icon
        title="按「日期范围 + 每周哪几天 + 每天哪些时段」批量生成，与已有排课重叠的会自动跳过"
        style="margin-bottom: var(--space-4)"
      />
      <el-form ref="batchFormRef" :model="batchForm" :rules="batchRules" label-width="96px">
        <el-form-item label="课程" prop="courseId">
          <el-select v-model="batchForm.courseId" style="width: 100%" placeholder="请选择课程">
            <el-option
              v-for="item in courses"
              :key="item.id"
              :label="`${item.courseName}（¥${Number(item.price).toFixed(0)}）`"
              :value="item.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="日期范围" prop="range">
          <el-date-picker
            v-model="batchForm.range"
            type="daterange"
            value-format="YYYY-MM-DD"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            :disabled-date="disabledDate"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="每周">
          <el-checkbox-group v-model="batchForm.weekdays">
            <el-checkbox v-for="day in weekdays" :key="day.value" :value="day.value">{{ day.label }}</el-checkbox>
          </el-checkbox-group>
        </el-form-item>

        <el-form-item label="每天时段">
          <div class="time-rows">
            <div v-for="(slot, index) in batchForm.slots" :key="index" class="time-row">
              <el-time-picker
                v-model="slot.startTime"
                format="HH:mm"
                value-format="HH:mm:ss"
                placeholder="开始"
                style="width: 120px"
              />
              <span class="dash">至</span>
              <el-time-picker
                v-model="slot.endTime"
                format="HH:mm"
                value-format="HH:mm:ss"
                placeholder="结束"
                style="width: 120px"
              />
              <el-input-number
                v-model="slot.price"
                :min="1"
                :max="5000"
                :step="10"
                placeholder="价格"
                style="width: 120px"
              />
              <el-button link type="danger" :disabled="batchForm.slots.length === 1" @click="removeSlot(index)">
                删除
              </el-button>
            </div>
            <el-button link type="primary" :icon="Plus" @click="addSlot">再加一个时段</el-button>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="batchVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="onBatchSubmit">生成排课</el-button>
      </template>
    </el-dialog>

    <!-- 已占用时段详情与操作 -->
    <el-dialog v-model="slotVisible" title="时段详情" width="420px">
      <div v-if="slotDetail" class="slot-detail">
        <div class="detail-line"><span class="k">时间</span><span class="u-num">{{ slotDetail.teachDate }} {{ formatTime(slotDetail.startTime) }}-{{ formatTime(slotDetail.endTime) }}</span></div>
        <div class="detail-line"><span class="k">课程</span><span>{{ slotDetail.courseName }}</span></div>
        <div class="detail-line"><span class="k">价格</span><span class="u-num">¥{{ Number(slotDetail.price).toFixed(0) }}</span></div>
        <div class="detail-line"><span class="k">状态</span><span class="sched-status" :class="'s-' + slotDetail.status">{{ slotDetail.statusDesc }}</span></div>
        <div v-if="slotDetail.studentName" class="detail-line"><span class="k">学员</span><span>{{ slotDetail.studentName }}</span></div>
      </div>
      <template #footer>
        <template v-if="slotDetail && (slotDetail.status === 0 || slotDetail.status === 5)">
          <el-button @click="onToggle(slotDetail)">{{ slotDetail.status === 0 ? '停用' : '启用' }}</el-button>
          <el-button type="danger" plain @click="onDelete(slotDetail)">删除</el-button>
        </template>
        <el-button @click="slotVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Setting } from '@element-plus/icons-vue'
import {
  getMonthSchedules,
  batchCreateSchedules,
  deleteSchedule,
  toggleSchedule,
  listMyCourses
} from '@/api/course'

const WEEKDAY_NAMES = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
const weekdays = WEEKDAY_NAMES.map((label, index) => ({ label, value: index + 1 }))

/* 格子：30 分钟一格，08:00–22:00 共 27 格；时间列每两格（整点）标一次 */
const DAY_START_MIN = 8 * 60
const CELL_MIN = 30
const ROWS = 27 /* 08:00 → 21:30，覆盖到 22:00 */

const timeLabels = computed(() => {
  const labels = []
  for (let r = 0; r < ROWS; r += 2) {
    labels.push(fmtHM(DAY_START_MIN + r * CELL_MIN))
  }
  return labels
})

function toMin(value) {
  const [h, m] = String(value || '00:00').slice(0, 5).split(':').map(Number)
  return h * 60 + m
}

function fmtHM(min) {
  return `${String(Math.floor(min / 60)).padStart(2, '0')}:${String(min % 60).padStart(2, '0')}`
}

const loading = ref(false)
const list = ref([])
const courses = ref([])
const weekOffset = ref(0)

/* 周起始（周一） */
const weekDates = computed(() => {
  const now = new Date()
  const dow = (now.getDay() + 6) % 7
  const monday = new Date(now)
  monday.setDate(now.getDate() - dow + weekOffset.value * 7)
  monday.setHours(0, 0, 0, 0)
  const days = []
  for (let i = 0; i < 7; i++) {
    const d = new Date(monday)
    d.setDate(monday.getDate() + i)
    days.push(`${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`)
  }
  return days
})

const todayStr = (() => {
  const now = new Date()
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`
})()

const weekRangeText = computed(() => `${weekDates.value[0]} ~ ${weekDates.value[6]}`)

const weekSchedules = computed(() => {
  const set = new Set(weekDates.value)
  return list.value.filter((item) => set.has(item.teachDate))
})

/* 每天每格：schedule 或 null */
const weekDays = computed(() => {
  const map = new Map()
  weekSchedules.value.forEach((item) => {
    if (!map.has(item.teachDate)) {
      map.set(item.teachDate, [])
    }
    map.get(item.teachDate).push(item)
  })

  return weekDates.value.map((date, di) => {
    const dayItems = (map.get(date) || []).slice().sort((a, b) => String(a.startTime).localeCompare(String(b.startTime)))
    const slots = []
    for (let r = 0; r < ROWS; r++) {
      const cellStart = DAY_START_MIN + r * CELL_MIN
      const cellEnd = cellStart + CELL_MIN
      /* 主格：开始时间落在本格内 */
      const owner = dayItems.find((item) => {
        const startMin = toMin(item.startTime)
        return startMin >= cellStart && startMin < cellEnd
      })
      /* 占位格：开始于更早的格、但覆盖到本格（应对 19:30–20:30 这类非整点时段） */
      const covered = !owner && dayItems.some((item) => {
        const startMin = toMin(item.startTime)
        const endMin = toMin(item.endTime)
        return startMin < cellStart && endMin > cellStart
      })
      slots.push({ schedule: owner || null, ghost: covered, row: r })
    }
    return {
      date,
      weekday: WEEKDAY_NAMES[di],
      isPast: date < todayStr,
      isToday: date === todayStr,
      slots
    }
  })
})

/* 拖拽选区 */
const dragging = ref(false)
const picked = ref(new Set())

function cellKey(di, ri) {
  return `${di}:${ri}`
}

function slotCellClass(di, ri, slot) {
  const day = weekDays.value[di]
  const key = cellKey(di, ri)
  const classes = []
  if (ri % 2 === 1) {
    classes.push('hour-end')
  }

  if (slot.schedule || slot.ghost) {
    classes.push(slot.ghost ? 'busy ghost' : 'busy')
  } else if (day.isPast) {
    classes.push('past')
  } else if (picked.value.has(key)) {
    classes.push('picked')
  } else {
    classes.push('free')
  }
  return classes
}

/** 该格是否可被拖选：无已有排课、非跨格占位、非过去时间 */
function isSelectable(di, ri) {
  const day = weekDays.value[di]
  if (!day) {
    return false
  }
  const slot = day.slots[ri]
  return !!slot && !slot.schedule && !slot.ghost && !day.isPast
}

function paintCell(di, ri) {
  if (!isSelectable(di, ri)) {
    return
  }
  const key = cellKey(di, ri)
  if (picked.value.has(key)) {
    return
  }
  const next = new Set(picked.value)
  next.add(key)
  picked.value = next
}

/* 按下：从该格开始选区，并把指针捕获到网格上，保证拖出网格也能收到事件 */
function onCellDown(event, di, ri) {
  if (event.button !== 0 || !isSelectable(di, ri)) {
    return
  }
  dragging.value = true
  picked.value = new Set([cellKey(di, ri)])
  const grid = event.currentTarget.closest('.week-grid')
  if (grid && grid.setPointerCapture) {
    try {
      grid.setPointerCapture(event.pointerId)
    } catch (e) {
      /* 个别环境不支持指针捕获，退回 document 坐标判定 */
    }
  }
}

/* 拖动：用坐标反查格子（指针在按下后会被隐式捕获，靠 event.target 判定会失效） */
function onGridPointerMove(event) {
  if (!dragging.value) {
    return
  }
  const el = document.elementFromPoint(event.clientX, event.clientY)
  const row = el && el.closest ? el.closest('.slot-row') : null
  if (!row) {
    return
  }
  paintCell(Number(row.dataset.di), Number(row.dataset.ri))
}

function onDragEnd() {
  if (!dragging.value) {
    return
  }
  dragging.value = false
  if (!picked.value.size) {
    return
  }
  openDragBatch()
}

/* 指针移出网格不打断选区，交给 window 的 pointerup 兜底收尾 */
function onGridLeave() {}

/* 选区 → 批量排课表单：按天合并连续格 */
function openDragBatch() {
  const byDay = new Map()
  picked.value.forEach((key) => {
    const [di, ri] = key.split(':').map(Number)
    if (!byDay.has(di)) {
      byDay.set(di, [])
    }
    byDay.get(di).push(ri)
  })

  const derivedSlots = []
  const chosenDays = []
  byDay.forEach((rows, di) => {
    rows.sort((a, b) => a - b)
    chosenDays.push(di + 1)
    let start = rows[0]
    let prev = rows[0]
    for (let i = 1; i <= rows.length; i++) {
      if (i === rows.length || rows[i] !== prev + 1) {
        derivedSlots.push({
          startTime: `${fmtHM(DAY_START_MIN + start * CELL_MIN)}:00`,
          endTime: `${fmtHM(DAY_START_MIN + (prev + 1) * CELL_MIN)}:00`,
          price: defaultPrice.value
        })
        if (i < rows.length) {
          start = rows[i]
          prev = rows[i]
        }
      } else {
        prev = rows[i]
      }
    }
  })

  picked.value = new Set()

  if (!derivedSlots.length) {
    return
  }

  batchForm.courseId = courses.value.length ? courses.value[0].id : null
  batchForm.range = [weekDates.value[0], weekDates.value[6]]
  batchForm.weekdays = chosenDays.sort((a, b) => a - b)
  batchForm.slots = derivedSlots
  batchVisible.value = true
}

const defaultPrice = computed(() => {
  const course = courses.value.find((c) => c.id === batchForm.courseId) || courses.value[0]
  return course ? Number(course.price) || 120 : 120
})

/* 已占用格：点击看详情/启停/删除 */
const slotVisible = ref(false)
const slotDetail = ref(null)

function onSlotClick(schedule) {
  slotDetail.value = schedule
  slotVisible.value = true
}

async function onToggle(item) {
  await toggleSchedule(item.id, item.status !== 0)
  ElMessage.success(item.status === 0 ? '已停用' : '已启用')
  slotVisible.value = false
  load()
}

async function onDelete(item) {
  const confirmed = await ElMessageBox.confirm('确定删除这个时段吗？', '提示', {
    type: 'warning',
    confirmButtonText: '删除',
    cancelButtonText: '取消'
  }).catch(() => false)
  if (!confirmed) {
    return
  }
  await deleteSchedule(item.id)
  ElMessage.success('删除成功')
  slotVisible.value = false
  load()
}

/* ---------------- 规则批量排课 ---------------- */
const batchVisible = ref(false)
const submitting = ref(false)
const batchFormRef = ref()
const batchForm = reactive({
  courseId: null,
  range: [],
  weekdays: [6, 7],
  slots: [{ startTime: '19:00:00', endTime: '20:00:00', price: 120 }]
})

const batchRules = {
  courseId: [{ required: true, message: '请选择课程', trigger: 'change' }],
  range: [{ required: true, message: '请选择日期范围', trigger: 'change' }]
}

function disabledDate(date) {
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  return date.getTime() < today.getTime()
}

function formatTime(value) {
  return value ? String(value).slice(0, 5) : ''
}

function addSlot() {
  batchForm.slots.push({ startTime: '19:00:00', endTime: '20:00:00', price: defaultPrice.value })
}

function removeSlot(index) {
  batchForm.slots.splice(index, 1)
}

async function onBatchSubmit() {
  const valid = await batchFormRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }
  if (!batchForm.slots.length) {
    ElMessage.warning('请至少填写一个时段')
    return
  }
  submitting.value = true
  try {
    const res = await batchCreateSchedules({
      courseId: batchForm.courseId,
      startDate: batchForm.range[0],
      endDate: batchForm.range[1],
      weekdays: batchForm.weekdays,
      slots: batchForm.slots
    })
    batchVisible.value = false
    ElMessage.success(`生成 ${res.data.created} 个时段，跳过 ${res.data.skipped} 个`)
    load()
  } finally {
    submitting.value = false
  }
}

/* 周可能跨两个月：两个月份都拉取后合并 */
async function load() {
  loading.value = true
  try {
    const months = [...new Set(weekDates.value.map((d) => d.slice(0, 7)))]
    const results = await Promise.all(months.map((m) => getMonthSchedules(m)))
    const merged = []
    results.forEach((res) => merged.push(...(res.data || [])))
    /* 去重（同 id） */
    const seen = new Set()
    list.value = merged.filter((item) => (seen.has(item.id) ? false : (seen.add(item.id), true)))
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  /* 拖到网格外再松手也要结束选区并弹窗 */
  window.addEventListener('pointerup', onDragEnd)
  const res = await listMyCourses()
  courses.value = res.data || []
  load()
})

onUnmounted(() => {
  window.removeEventListener('pointerup', onDragEnd)
})
</script>

<style scoped>
.toolbar-left {
  display: flex;
  align-items: center;
  gap: var(--space-4);
  flex-wrap: wrap;
}

.week-range {
  font-size: var(--fs-sm);
  color: var(--ink-2);
}

.drag-tip {
  margin-bottom: var(--space-4);
}

/* ---------- 周视图网格 ---------- */
.week-grid-wrap {
  overflow-x: auto;
}

.week-grid {
  display: grid;
  grid-template-columns: 56px repeat(7, minmax(120px, 1fr));
  min-width: 900px;
  user-select: none;
}

.corner {
  height: 44px;
  border-bottom: 1px solid var(--line);
}

.time-col {
  position: sticky;
  left: 0;
  background: var(--surface);
  z-index: 2;
}

.time-cell {
  height: 40px; /* 与两格（一小时）对应 */
  font-size: 11px;
  color: var(--ink-3);
  display: flex;
  align-items: flex-start;
  justify-content: center;
  padding-top: 2px;
  border-bottom: 1px dashed var(--el-fill-color);
}

.day-head {
  height: 44px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 1px;
  border-left: 1px solid var(--line);
  border-bottom: 1px solid var(--line);
  background: var(--el-fill-color-lighter);
}

.day-head .weekday {
  font-size: var(--fs-xs);
  font-weight: 600;
  color: var(--ink);
}

.day-head .date {
  font-size: 11px;
  color: var(--ink-3);
}

.day-head.today {
  background: var(--primary-soft);
}

.day-head.today .weekday,
.day-head.today .date {
  color: var(--primary);
}

.day-head.past {
  opacity: 0.6;
}

.day-body {
  border-left: 1px solid var(--line);
}

.slot-row {
  height: 20px; /* 30 分钟一格，两格构成一个整点块 */
  padding: 0 3px;
  display: flex;
  align-items: center;
}

/* 只在整点处画分隔线，半小时处留白，视觉上读成一小时一块 */
.slot-row.hour-end {
  border-bottom: 1px solid var(--el-fill-color);
}

/* 可选：青碧 hover 浅底 */
.slot-row.free {
  background: transparent;
  cursor: crosshair;
}

.slot-row.free:hover {
  background: var(--primary-faint);
}

/* 已选：琥珀浅底 */
.slot-row.picked {
  background: var(--accent-soft);
  box-shadow: inset 0 0 0 1px var(--accent);
}

/* 已占用 / 停用：斜纹 */
.slot-row.ghost {
  cursor: default;
  opacity: 0.85;
}

.slot-row.busy {
  background: repeating-linear-gradient(
    -45deg,
    var(--el-fill-color-light),
    var(--el-fill-color-light) 5px,
    var(--surface) 5px,
    var(--surface) 9px
  );
  cursor: pointer;
}

.slot-row.past {
  background: var(--el-fill-color);
  opacity: 0.55;
  cursor: not-allowed;
}

.occ-info {
  width: 100%;
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 11px;
  overflow: hidden;
  white-space: nowrap;
  pointer-events: auto;
}

.occ-time {
  color: var(--ink-2);
  flex-shrink: 0;
}

.occ-course {
  color: var(--ink);
  overflow: hidden;
  text-overflow: ellipsis;
}

.occ-status {
  flex-shrink: 0;
  font-size: 10px;
  padding: 0 4px;
  border-radius: 4px;
}

.occ-status.s-0 {
  background: var(--primary-soft);
  color: var(--primary);
}

.occ-status.s-1,
.occ-status.s-2 {
  background: var(--accent-soft);
  color: var(--warning);
}

.occ-status.s-3 {
  background: transparent;
  color: var(--success);
}

.occ-status.s-4,
.occ-status.s-5 {
  background: var(--el-fill-color);
  color: var(--ink-3);
}

/* 图例 */
.legend {
  display: flex;
  gap: var(--space-6);
  margin-top: var(--space-4);
  font-size: var(--fs-xs);
  color: var(--ink-2);
}

.legend-item {
  display: flex;
  align-items: center;
  gap: var(--space-2);
}

.swatch {
  width: 14px;
  height: 14px;
  border-radius: 3px;
  border: 1px solid var(--line);
  display: inline-block;
}

.swatch.free {
  background: var(--surface);
}

.swatch.picked {
  background: var(--accent-soft);
  border-color: var(--accent);
}

.swatch.busy {
  background: repeating-linear-gradient(-45deg, var(--el-fill-color-light), var(--el-fill-color-light) 3px, var(--surface) 3px, var(--surface) 6px);
}

.swatch.past {
  background: var(--el-fill-color);
}

.slot-detail .detail-line {
  display: flex;
  justify-content: space-between;
  padding: var(--space-2) 0;
  border-bottom: 1px dashed var(--line);
  font-size: var(--fs-sm);
}

.slot-detail .detail-line:last-child {
  border-bottom: none;
}

.slot-detail .k {
  color: var(--ink-3);
}

.sched-status {
  font-size: var(--fs-xs);
  padding: 1px 8px;
  border-radius: var(--radius-sm);
  background: var(--el-fill-color-light);
  color: var(--ink-2);
}

.sched-status.s-0 {
  background: var(--primary-soft);
  color: var(--primary);
}

.sched-status.s-1,
.sched-status.s-2 {
  background: var(--accent-soft);
  color: var(--warning);
}

.sched-status.s-3 {
  background: transparent;
  color: var(--success);
}

.time-rows {
  width: 100%;
}

.time-row {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  margin-bottom: var(--space-2);
}

.dash {
  color: var(--ink-3);
  font-size: var(--fs-xs);
}
</style>
