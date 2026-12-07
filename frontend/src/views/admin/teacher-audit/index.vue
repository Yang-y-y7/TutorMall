<template>
  <div class="page-card">
    <div class="toolbar">
      <div class="toolbar-left">
        <el-select v-model="query.auditStatus" style="width: 140px" @change="search">
          <el-option label="待审核" :value="0" />
          <el-option label="已通过" :value="1" />
          <el-option label="已驳回" :value="2" />
          <el-option label="全部" :value="-1" />
        </el-select>
        <el-input
          v-model="query.keyword"
          placeholder="姓名 / 学校"
          clearable
          style="width: 220px"
          @input="debouncedSearch" @keyup.enter="search"
        />
                <el-button @click="reset">清空筛选</el-button>
      </div>
      <span class="tip u-muted">只有已提交审核的资料才会出现在这里，草稿不展示</span>
    </div>

    <el-table v-loading="loading" :data="list" border>
      <el-table-column label="老师" min-width="150">
        <template #default="{ row }">
          <div class="teacher-cell">
            <span class="name">{{ row.realName || row.nickname }}</span>
            <span class="phone u-muted">{{ row.phone }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="学籍材料" width="150">
        <template #default="{ row }">
          <div v-if="row.certThumbs && row.certThumbs.length" class="thumb-row">
            <el-image
              v-for="(url, index) in row.certThumbs"
              :key="index"
              :src="url"
              :preview-src-list="row.certThumbs"
              :initial-index="index"
              fit="cover"
              class="thumb"
              preview-teleported
            />
            <span v-if="row.certCount > row.certThumbs.length" class="u-muted">共 {{ row.certCount }} 份</span>
          </div>
          <span v-else class="u-muted">未上传</span>
        </template>
      </el-table-column>
      <el-table-column label="学校 / 专业" min-width="190">
        <template #default="{ row }">
          <div class="school">{{ row.school }}</div>
          <div class="major u-muted">{{ row.major }} · {{ row.gradeLevelDesc }}</div>
        </template>
      </el-table-column>
      <el-table-column label="时薪" width="100" align="right">
        <template #default="{ row }"><span class="u-num">¥{{ Number(row.hourlyPrice || 0).toFixed(0) }}</span></template>
      </el-table-column>
      <el-table-column label="材料 / 科目" width="110" align="center">
        <template #default="{ row }">
          <span class="u-num" style="font-size: var(--fs-sm)">{{ row.certCount }} / {{ row.subjectCount }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="submitTime" label="提交时间" width="165" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <span class="audit-tag" :class="'st-' + row.auditStatus">{{ row.auditStatusDesc }}</span>
        </template>
      </el-table-column>
      <!-- 行内审核：通过 / 驳回，驳回必须填原因 -->
      <el-table-column label="操作" width="230" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDetail(row)">详情</el-button>
          <template v-if="row.auditStatus === 0">
            <el-button link type="success" @click="onApprove(row)">通过并上架</el-button>
            <el-button link type="danger" @click="openReject(row)">驳回</el-button>
          </template>
          <el-button
            v-else-if="row.auditStatus === 1"
            link
            :type="row.status === 1 ? 'warning' : 'success'"
            @click="onToggle(row)"
          >
            {{ row.status === 1 ? '下架' : '上架' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-bar">
      <el-pagination
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="load"
        @current-change="load"
      />
    </div>

    <EmptyState v-if="!loading && !list.length" variant="book" description="没有符合筛选的审核记录" />

    <!-- 驳回弹层：必须填原因 -->
    <el-dialog v-model="rejectVisible" title="驳回入驻申请" width="480px" :close-on-click-modal="false">
      <p class="reject-name">驳回「{{ rejectTarget?.realName || rejectTarget?.nickname }}」的入驻申请</p>
      <el-input
        v-model="rejectReason"
        type="textarea"
        :rows="4"
        maxlength="200"
        show-word-limit
        placeholder="例如：学生证照片模糊，请重新上传清晰照片"
      />
      <p class="u-muted" style="font-size: var(--fs-xs); margin: var(--space-2) 0 0">驳回原因会展示给该老师，便于修改后重新提交</p>
      <template #footer>
        <el-button @click="rejectVisible = false">取消</el-button>
        <el-button type="danger" :disabled="!rejectReason.trim()" :loading="rejecting" @click="onConfirmReject">
          确认驳回
        </el-button>
      </template>
    </el-dialog>

    <!-- 详情抽屉 -->
    <el-drawer v-model="drawerVisible" size="640px" :title="detailTitle">
      <div v-if="detail" v-loading="detailLoading">
        <div class="detail-head">
          <div>
            <div class="detail-name u-display">{{ detail.realName }}</div>
            <div class="detail-sub u-muted">{{ detail.school }} · {{ detail.major }} · {{ detail.gradeLevelDesc }}</div>
          </div>
          <span class="audit-tag" :class="'st-' + detail.auditStatus">{{ detail.auditStatusDesc }}</span>
        </div>

        <el-alert
          v-if="detail.auditRemark"
          :type="detail.auditStatus === 2 ? 'error' : 'info'"
          :closable="false"
          show-icon
          :title="`审核意见：${detail.auditRemark}`"
          style="margin-bottom: var(--space-4)"
        />

        <h4 class="block-title">认证材料</h4>
        <el-empty v-if="!detail.certificates || !detail.certificates.length" description="未上传材料" :image-size="60" />
        <div v-else class="cert-grid">
          <div v-for="item in detail.certificates" :key="item.id" class="cert-item">
            <el-image
              :src="item.fileUrl"
              :preview-src-list="detail.certificates.map((c) => c.fileUrl)"
              :initial-index="detail.certificates.indexOf(item)"
              fit="cover"
              class="cert-image"
            />
            <div class="cert-name">{{ item.certName }}</div>
            <div class="cert-no u-muted">{{ item.certNo || '—' }}</div>
          </div>
        </div>

        <h4 class="block-title">基本信息</h4>
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="联系电话">{{ detail.phone || '—' }}</el-descriptions-item>
          <el-descriptions-item label="性别">{{ detail.genderDesc }}</el-descriptions-item>
          <el-descriptions-item label="学历阶段">{{ detail.educationStageDesc }}</el-descriptions-item>
          <el-descriptions-item label="师范类专业">{{ detail.isNormalMajor ? '是' : '否' }}</el-descriptions-item>
          <el-descriptions-item label="高考省份">{{ detail.gaokaoProvince || '—' }}</el-descriptions-item>
          <el-descriptions-item label="高考总分">{{ detail.gaokaoScore || '—' }}</el-descriptions-item>
          <el-descriptions-item label="授课城市">{{ detail.city || '—' }}{{ detail.district || '' }}</el-descriptions-item>
          <el-descriptions-item label="授课方式">{{ detail.teachModeDesc }}</el-descriptions-item>
          <el-descriptions-item label="家教年限">{{ detail.teachYears }} 年</el-descriptions-item>
          <el-descriptions-item label="期望时薪">¥{{ Number(detail.hourlyPrice || 0).toFixed(0) }}</el-descriptions-item>
          <el-descriptions-item label="优势说明" :span="2">{{ detail.advantageDesc || '—' }}</el-descriptions-item>
          <el-descriptions-item label="自我介绍" :span="2">{{ detail.intro || '—' }}</el-descriptions-item>
        </el-descriptions>

        <h4 class="block-title">可教科目与定价</h4>
        <el-table :data="detail.subjects || []" border size="small">
          <el-table-column prop="subjectName" label="科目" width="100" />
          <el-table-column prop="gradeName" label="年级" width="100" />
          <el-table-column label="时薪">
            <template #default="{ row }"><span class="u-num">¥{{ Number(row.price).toFixed(0) }} / 小时</span></template>
          </el-table-column>
        </el-table>

        <div class="drawer-footer">
          <el-button v-if="detail.auditStatus === 0" type="success" @click="onApprove(detail)">通过并上架</el-button>
          <el-button v-if="detail.auditStatus === 0" type="danger" plain @click="openReject(detail)">驳回</el-button>
          <el-button
            v-if="detail.auditStatus === 1"
            :type="detail.status === 1 ? 'warning' : 'primary'"
            @click="onToggle(detail)"
          >
            {{ detail.status === 1 ? '下架该老师' : '重新上架' }}
          </el-button>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useDebouncedFn } from '@/composables/useDebouncedFn'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  pageTeacherAudits,
  getTeacherDetail,
  auditTeacher,
  toggleTeacherStatus
} from '@/api/teacher'
import EmptyState from '@/components/EmptyState.vue'

const loading = ref(false)
const list = ref([])
const total = ref(0)
/* 输入停顿自动查询，配合下拉选中即查，页面不再需要「查询」按钮 */
const debouncedSearch = useDebouncedFn(search)

const query = reactive({ auditStatus: 0, keyword: '', pageNum: 1, pageSize: 10 })

const drawerVisible = ref(false)
const detailLoading = ref(false)
const detail = ref(null)

/* 驳回弹层 */
const rejectVisible = ref(false)
const rejectTarget = ref(null)
const rejectReason = ref('')
const rejecting = ref(false)

const detailTitle = computed(() =>
  detail.value ? `入驻审核 · ${detail.value.realName || ''}` : '入驻审核'
)

async function load() {
  loading.value = true
  try {
    const params = { pageNum: query.pageNum, pageSize: query.pageSize }
    if (query.auditStatus !== -1) {
      params.auditStatus = query.auditStatus
    }
    if (query.keyword) {
      params.keyword = query.keyword
    }
    const res = await pageTeacherAudits(params)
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
  query.auditStatus = 0
  query.keyword = ''
  query.pageNum = 1
  load()
}

async function openDetail(row) {
  drawerVisible.value = true
  detailLoading.value = true
  try {
    const res = await getTeacherDetail(row.id)
    detail.value = res.data
  } finally {
    detailLoading.value = false
  }
}

async function onApprove(row) {
  const confirmed = await ElMessageBox.confirm(
    `确认通过「${row.realName || row.nickname}」的入驻申请并上架吗？`,
    '审核通过',
    { type: 'warning', confirmButtonText: '通过并上架', cancelButtonText: '取消' }
  ).catch(() => false)
  if (!confirmed) {
    return
  }
  await auditTeacher(row.id, { approved: true, remark: '' })
  ElMessage.success('已通过并上架')
  drawerVisible.value = false
  load()
}

function openReject(row) {
  rejectTarget.value = row
  rejectReason.value = ''
  rejectVisible.value = true
}

async function onConfirmReject() {
  if (!rejectReason.value.trim()) {
    ElMessage.warning('请填写驳回原因')
    return
  }
  rejecting.value = true
  try {
    await auditTeacher(rejectTarget.value.id, { approved: false, remark: rejectReason.value.trim() })
    ElMessage.success('已驳回')
    rejectVisible.value = false
    drawerVisible.value = false
    load()
  } finally {
    rejecting.value = false
  }
}

async function onToggle(row) {
  const online = row.status !== 1
  await toggleTeacherStatus(row.id, online)
  ElMessage.success(online ? '已上架' : '已下架')
  drawerVisible.value = false
  load()
}

onMounted(load)
</script>

<style scoped>
.toolbar-left {
  display: flex;
  gap: var(--space-3);
  align-items: center;
  flex-wrap: wrap;
}

.tip {
  font-size: var(--fs-xs);
}

.teacher-cell {
  display: flex;
  flex-direction: column;
}

.name {
  font-weight: 600;
  color: var(--ink);
}

.phone {
  font-size: var(--fs-xs);
}

/* 行内学籍材料缩略图 */
.thumb-row {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  font-size: var(--fs-xs);
}

.thumb {
  width: 52px;
  height: 38px;
  border-radius: var(--radius-sm);
  border: 1px solid var(--line);
  flex-shrink: 0;
}

.school {
  font-size: var(--fs-sm);
  color: var(--ink);
}

.major {
  font-size: var(--fs-xs);
}

/* 审核状态标签 */
.audit-tag {
  display: inline-flex;
  align-items: center;
  height: 24px;
  padding: 0 var(--space-2);
  border-radius: var(--radius-sm);
  font-size: var(--fs-xs);
  font-weight: 500;
  letter-spacing: 0.05em;
}

.audit-tag.st-0 {
  background: var(--accent-soft);
  color: var(--warning);
}

.audit-tag.st-1 {
  background: transparent;
  color: var(--success);
  border: 1px solid var(--success);
}

.audit-tag.st-2 {
  background: var(--el-color-danger-light-9);
  color: var(--danger);
}

.reject-name {
  margin: 0 0 var(--space-3);
  font-size: var(--fs-md);
  color: var(--ink);
}

.detail-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: var(--space-4);
}

.detail-name {
  font-size: var(--fs-xl);
  font-weight: 600;
  color: var(--ink);
}

.detail-sub {
  font-size: var(--fs-sm);
  margin-top: 4px;
}

.block-title {
  margin: var(--space-6) 0 var(--space-3);
  font-size: var(--fs-md);
  color: var(--ink);
  padding-left: var(--space-2);
  border-left: 3px solid var(--primary);
}

.cert-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: var(--space-3);
}

.cert-item {
  border: 1px solid var(--line);
  border-radius: var(--radius-md);
  padding: var(--space-2);
  text-align: center;
}

.cert-image {
  width: 100%;
  height: 100px;
  border-radius: var(--radius-sm);
}

.cert-name {
  font-size: var(--fs-sm);
  color: var(--ink);
  margin-top: var(--space-2);
}

.cert-no {
  font-size: var(--fs-xs);
}

.drawer-footer {
  margin-top: var(--space-6);
  padding-top: var(--space-4);
  border-top: 1px solid var(--line);
  display: flex;
  gap: var(--space-3);
}
</style>
