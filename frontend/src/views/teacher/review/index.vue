<template>
  <div class="page-card">
    <el-tabs v-model="tab" @tab-change="onTabChange">
      <!-- 收到的评价 -->
      <el-tab-pane label="收到的评价" name="review">
        <div v-loading="reviewLoading">
          <el-empty v-if="!reviewLoading && !reviews.length" description="还没有收到评价" :image-size="70" />

          <div v-for="item in reviews" :key="item.id" class="review">
            <div class="review-head">
              <span class="reviewer">{{ item.reviewerName }}</span>
              <el-rate :model-value="item.rating" disabled size="small" />
              <span class="time">{{ item.createTime }}</span>
            </div>
            <div class="review-content">{{ item.content || '该家长没有填写评价内容' }}</div>
            <div class="score-row">
              <span>态度 {{ item.attitudeScore }}</span>
              <span>质量 {{ item.qualityScore }}</span>
              <span>守时 {{ item.punctualityScore }}</span>
            </div>
            <div v-if="item.replyContent" class="reply">我的回复：{{ item.replyContent }}</div>
            <div v-else class="reply-action">
              <el-button size="small" @click="openReply(item)">回复评价</el-button>
            </div>
          </div>

          <div class="pagination-bar">
            <el-pagination
              v-model:current-page="reviewQuery.pageNum"
              :page-size="reviewQuery.pageSize"
              :total="reviewTotal"
              layout="total, prev, pager, next"
              @current-change="loadReviews"
            />
          </div>
        </div>
      </el-tab-pane>

      <!-- 收入明细 -->
      <el-tab-pane label="收入明细" name="income">
        <div class="income-head">
          <div class="income-item">
            <div class="label">累计收入</div>
            <div class="value">¥ {{ Number(profile?.balance || 0).toFixed(2) }}</div>
          </div>
          <div class="income-item">
            <div class="label">已完成课时</div>
            <div class="value">{{ profile?.orderCount || 0 }} 节</div>
          </div>
          <div class="income-item">
            <div class="label">平台抽成</div>
            <div class="value">10%</div>
          </div>
        </div>

        <el-table v-loading="incomeLoading" :data="incomes" border stripe>
          <el-table-column prop="orderNo" label="订单号" width="190" />
          <el-table-column label="课程 / 学员" min-width="180">
            <template #default="{ row }">
              <div class="cell-main">{{ row.courseName }}</div>
              <div class="cell-sub">{{ row.studentName }} · {{ row.teachDate }} {{ formatTime(row.startTime) }}</div>
            </template>
          </el-table-column>
          <el-table-column label="订单金额" width="110">
            <template #default="{ row }">¥{{ Number(row.payAmount).toFixed(2) }}</template>
          </el-table-column>
          <el-table-column label="我的收入" width="110">
            <template #default="{ row }">
              <span class="income">¥{{ Number(row.teacherIncome).toFixed(2) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="finishTime" label="完成时间" width="170" />
        </el-table>

        <div class="pagination-bar">
          <el-pagination
            v-model:current-page="incomeQuery.pageNum"
            :page-size="incomeQuery.pageSize"
            :total="incomeTotal"
            layout="total, prev, pager, next"
            @current-change="loadIncome"
          />
        </div>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="replyVisible" title="回复评价" width="480px">
      <el-input v-model="replyContent" type="textarea" :rows="4" maxlength="500" show-word-limit
                placeholder="感谢家长的反馈，或说明后续改进" />
      <template #footer>
        <el-button @click="replyVisible = false">取消</el-button>
        <el-button type="primary" :loading="replying" @click="onReply">提交回复</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { pageTeacherReviews, replyReview } from '@/api/interaction'
import { pageTeacherOrders } from '@/api/order'
import { getMyProfile } from '@/api/teacher'

const tab = ref('review')

const reviewLoading = ref(false)
const reviews = ref([])
const reviewTotal = ref(0)
const reviewQuery = reactive({ pageNum: 1, pageSize: 5 })

const incomeLoading = ref(false)
const incomes = ref([])
const incomeTotal = ref(0)
const incomeQuery = reactive({ pageNum: 1, pageSize: 5 })
const profile = ref(null)

const replyVisible = ref(false)
const replying = ref(false)
const replyContent = ref('')
const replyTarget = ref(null)

function formatTime(value) {
  return value ? String(value).slice(0, 5) : ''
}

async function loadReviews() {
  reviewLoading.value = true
  try {
    const res = await pageTeacherReviews(reviewQuery)
    reviews.value = res.data.records || []
    reviewTotal.value = Number(res.data.total || 0)
  } finally {
    reviewLoading.value = false
  }
}

async function loadIncome() {
  incomeLoading.value = true
  try {
    const res = await pageTeacherOrders({ status: 50, ...incomeQuery })
    incomes.value = res.data.records || []
    incomeTotal.value = Number(res.data.total || 0)
  } finally {
    incomeLoading.value = false
  }
}

function onTabChange(name) {
  if (name === 'review') {
    loadReviews()
  } else {
    loadIncome()
  }
}

function openReply(item) {
  replyTarget.value = item
  replyContent.value = ''
  replyVisible.value = true
}

async function onReply() {
  if (!replyContent.value.trim()) {
    ElMessage.warning('请填写回复内容')
    return
  }
  replying.value = true
  try {
    await replyReview(replyTarget.value.id, replyContent.value)
    replyVisible.value = false
    ElMessage.success('回复成功')
    loadReviews()
  } finally {
    replying.value = false
  }
}

onMounted(async () => {
  try {
    const res = await getMyProfile()
    profile.value = res.data
  } catch (e) {
    profile.value = null
  }
  loadReviews()
})
</script>

<style scoped>
.review {
  padding: 14px 0;
  border-bottom: 1px solid var(--el-fill-color);
}

.review:last-child {
  border-bottom: none;
}

.review-head {
  display: flex;
  align-items: center;
  gap: 10px;
}

.reviewer {
  font-size: 13px;
  font-weight: 600;
  color: #303133;
}

.time {
  margin-left: auto;
  font-size: 12px;
  color: var(--ink-3);
}

.review-content {
  margin-top: 8px;
  font-size: 13px;
  color: var(--ink-2);
  line-height: 1.7;
}

.score-row {
  margin-top: 6px;
  display: flex;
  gap: 14px;
  font-size: 12px;
  color: var(--ink-3);
}

.reply {
  margin-top: 8px;
  padding: 8px 10px;
  background: var(--paper);
  border-radius: 6px;
  font-size: 12px;
  color: var(--ink-3);
}

.reply-action {
  margin-top: 8px;
}

.income-head {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 14px;
  margin-bottom: 16px;
}

.income-item {
  background: #f7f9fc;
  border-radius: 8px;
  padding: 14px 16px;
}

.income-item .label {
  font-size: 12px;
  color: var(--ink-3);
}

.income-item .value {
  font-size: 20px;
  font-weight: 600;
  color: var(--ink);
  margin-top: 6px;
}

.cell-main {
  font-size: 13px;
  color: #303133;
}

.cell-sub {
  font-size: 12px;
  color: var(--ink-3);
}

.income {
  color: var(--success);
  font-weight: 600;
}
</style>
