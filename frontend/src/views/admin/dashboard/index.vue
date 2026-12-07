<template>
  <div>
    <!-- 指标卡：今日订单 / GMV / 待审核 / 家长账号 -->
    <div class="stat-grid">
      <div v-for="card in cards" :key="card.label" class="stat-card" :class="card.tone">
        <div class="stat-label">{{ card.label }}</div>
        <div class="stat-value u-num u-display">
          <span v-if="card.prefix">{{ card.prefix }}</span><CountUp :value="card.num" :decimals="card.decimals" />
        </div>
        <div class="stat-extra u-muted">{{ card.extra }}</div>
      </div>
    </div>

    <div class="page-card chart-card">
      <div class="chart-head">
        <h3 class="u-block-title" style="margin: 0">订单与成交趋势</h3>
        <el-radio-group v-model="days" size="small" @change="loadCharts">
          <el-radio-button :value="7">近 7 天</el-radio-button>
          <el-radio-button :value="30">近 30 天</el-radio-button>
          <el-radio-button :value="90">近 90 天</el-radio-button>
        </el-radio-group>
      </div>
      <EChart :option="trendOption" :height="260" />
    </div>

    <!-- 三张图一行：科目分布 / 状态分布 / 老师成交排行 -->
    <div class="chart-row">
      <div class="page-card chart-card">
        <h3 class="u-block-title">科目分布</h3>
        <EChart :option="subjectOption" :height="240" />
      </div>
      <div class="page-card chart-card">
        <h3 class="u-block-title">订单状态分布</h3>
        <EChart :option="statusOption" :height="240" />
      </div>
      <div class="page-card chart-card">
        <h3 class="u-block-title">老师成交排行（Top 10）</h3>
        <EChart :option="teacherOption" :height="240" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { getOverview, getCharts } from '@/api/stat'
import EChart from '@/components/EChart.vue'
import CountUp from '@/components/CountUp.vue'

/* 图表统一色板：青碧主色 + 琥珀对比 + 暖灰中性，最多两色原则 */
const C = {
  primary: '#0F766E',
  primarySoft: '#5FA8A1',
  primaryFaint: '#B2DCD8',
  accent: '#D97706',
  ink: '#57534E',
  inkSoft: '#A8A29E',
  line: '#EDE9E0'
}

const overview = ref({})
const charts = ref({
  dates: [],
  orderCounts: [],
  gmv: [],
  newParents: [],
  subjectDistribution: [],
  statusDistribution: [],
  topTeachers: []
})
const days = ref(30)

const cards = computed(() => [
  {
    label: '今日订单',
    num: Number(overview.value.todayOrderCount ?? 0),
    decimals: 0,
    prefix: '',
    extra: `累计订单 ${overview.value.orderCount ?? 0} 单`,
    tone: 'teal'
  },
  {
    label: '成交总额（GMV）',
    num: Number(overview.value.gmv ?? 0),
    decimals: 2,
    prefix: '¥',
    extra: `平台抽成 ¥${Number(overview.value.platformFee ?? 0).toFixed(2)}`,
    tone: 'amber'
  },
  {
    label: '待审核老师',
    num: Number(overview.value.pendingAuditCount ?? 0),
    decimals: 0,
    prefix: '',
    extra: `在架老师 ${overview.value.teacherCount ?? 0} 人`,
    tone: 'teal'
  },
  {
    label: '家长账号',
    num: Number(overview.value.parentCount ?? 0),
    decimals: 0,
    prefix: '',
    extra: `学员档案 ${overview.value.studentCount ?? 0} 份`,
    tone: 'neutral'
  }
])

const trendOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  legend: { data: ['订单数', '成交额', '新增家长'], top: 0, textStyle: { color: C.ink }, itemWidth: 12, itemHeight: 8 },
  grid: { left: 36, right: 44, top: 32, bottom: 24 },
  xAxis: {
    type: 'category',
    data: charts.value.dates.map((d) => d.slice(5)),
    axisLabel: { fontSize: 11, color: C.inkSoft },
    axisLine: { lineStyle: { color: C.line } }
  },
  yAxis: [
    {
      type: 'value',
      name: '单',
      nameTextStyle: { fontSize: 10, color: C.inkSoft },
      axisLabel: { fontSize: 11, color: C.inkSoft },
      splitLine: { lineStyle: { color: C.line } }
    },
    {
      type: 'value',
      name: '元',
      nameTextStyle: { fontSize: 10, color: C.inkSoft },
      axisLabel: { fontSize: 11, color: C.inkSoft },
      splitLine: { show: false }
    }
  ],
  series: [
    {
      name: '订单数',
      type: 'bar',
      data: charts.value.orderCounts,
      barMaxWidth: 14,
      itemStyle: { color: C.primary, borderRadius: [3, 3, 0, 0] }
    },
    {
      name: '新增家长',
      type: 'bar',
      data: charts.value.newParents,
      barMaxWidth: 14,
      itemStyle: { color: C.primaryFaint, borderRadius: [3, 3, 0, 0] }
    },
    {
      name: '成交额',
      type: 'line',
      yAxisIndex: 1,
      data: charts.value.gmv,
      smooth: true,
      symbolSize: 5,
      itemStyle: { color: C.accent },
      lineStyle: { width: 2 },
      areaStyle: { color: 'rgba(217, 119, 6, 0.08)' }
    }
  ]
}))

/* 科目分布：横向条形图（设计文档 4.3） */
const subjectOption = computed(() => {
  const list = [...charts.value.subjectDistribution].slice(0, 8).reverse()
  return {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 8, right: 30, top: 8, bottom: 8, containLabel: true },
    xAxis: {
      type: 'value',
      axisLabel: { fontSize: 11, color: C.inkSoft },
      splitLine: { lineStyle: { color: C.line } }
    },
    yAxis: {
      type: 'category',
      data: list.map((i) => i.name),
      axisLabel: { fontSize: 12, color: C.ink },
      axisLine: { show: false },
      axisTick: { show: false }
    },
    series: [
      {
        type: 'bar',
        data: list.map((i, idx) => ({
          value: Number(i.count || 0),
          itemStyle: { color: idx === list.length - 1 ? C.accent : C.primary, borderRadius: [0, 3, 3, 0] }
        })),
        barMaxWidth: 14,
        label: { show: true, position: 'right', fontSize: 11, color: C.inkSoft }
      }
    ]
  }
})

const statusOption = computed(() => ({
  tooltip: { trigger: 'item', formatter: '{b}：{c} 单（{d}%）' },
  legend: { bottom: 0, textStyle: { fontSize: 11, color: C.ink }, itemWidth: 12, itemHeight: 8 },
  series: [
    {
      type: 'pie',
      radius: ['46%', '70%'],
      center: ['50%', '44%'],
      itemStyle: { borderColor: '#FFFFFF', borderWidth: 2 },
      label: { show: false },
      data: charts.value.statusDistribution.map((i) => ({ name: i.name, value: i.count }))
    }
  ],
  /* 进行中=青碧系，待处理=琥珀，退款=红，终态=灰 */
  color: [C.accent, C.primary, C.primarySoft, C.primaryFaint, '#15803D', C.inkSoft, '#E7E2D9', '#DC2626', '#F1A9A9', '#D6D3CE', '#B2DCD8']
}))

const teacherOption = computed(() => {
  const list = [...charts.value.topTeachers].slice(0, 8).reverse()
  return {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 8, right: 40, top: 8, bottom: 8, containLabel: true },
    xAxis: {
      type: 'value',
      axisLabel: { fontSize: 11, color: C.inkSoft },
      splitLine: { lineStyle: { color: C.line } }
    },
    yAxis: {
      type: 'category',
      data: list.map((i) => i.name),
      axisLabel: { fontSize: 12, color: C.ink },
      axisLine: { show: false },
      axisTick: { show: false }
    },
    series: [
      {
        type: 'bar',
        data: list.map((i, idx) => ({
          value: Number(i.amount || 0),
          itemStyle: { color: idx === list.length - 1 ? C.accent : C.primary, borderRadius: [0, 3, 3, 0] }
        })),
        barMaxWidth: 14,
        label: { show: true, position: 'right', formatter: '¥{c}', fontSize: 11, color: C.inkSoft }
      }
    ]
  }
})

async function loadCharts() {
  try {
    const res = await getCharts(days.value)
    charts.value = res.data
  } catch (e) {
    // 图表加载失败不影响指标卡
  }
}

onMounted(async () => {
  try {
    const res = await getOverview()
    overview.value = res.data || {}
  } catch (e) {
    overview.value = {}
  }
  loadCharts()
})
</script>

<style scoped>
.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: var(--space-3);
  margin-bottom: var(--space-3);
}

.stat-card {
  background: var(--surface);
  border: 1px solid var(--line);
  border-radius: var(--radius-lg);
  padding: var(--space-3) var(--space-4);
  box-shadow: var(--shadow-card);
  position: relative;
  overflow: hidden;
}

/* 卡片左上角色条：teal / amber / neutral */
.stat-card::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 3px;
  background: var(--primary);
}

.stat-card.amber::before {
  background: var(--accent);
}

.stat-card.neutral::before {
  background: var(--ink-3);
}

.stat-label {
  font-size: var(--fs-xs);
  color: var(--ink-2);
}

.stat-value {
  font-size: var(--fs-xl);
  color: var(--ink);
  margin: 2px 0;
}

.stat-card.amber .stat-value {
  color: var(--accent);
}

.stat-extra {
  font-size: 11px;
}

.chart-card {
  padding: var(--space-4) var(--space-4) var(--space-2);
}

.chart-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: var(--space-2);
}

.chart-row {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--space-3);
  margin-top: var(--space-3);
}

@media (max-width: 1279px) {
  .stat-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .chart-row {
    grid-template-columns: 1fr;
  }
}
</style>
