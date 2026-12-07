<template>
  <div v-loading="loading">
    <!-- 审核状态横幅 -->
    <div class="page-card status-card">
      <div class="status-left">
        <el-icon class="status-icon" :class="statusInfo.type"><component :is="statusInfo.icon" /></el-icon>
        <div>
          <div class="status-title">{{ statusInfo.title }}</div>
          <div class="status-desc">{{ statusInfo.desc }}</div>
        </div>
      </div>
      <div class="status-right">
        <span v-if="profile" class="status-pill" :class="statusInfo.type">{{ statusInfo.tag }}</span>
      </div>
    </div>

    <el-alert
      v-if="profile && profile.auditStatus === 2 && profile.auditRemark"
      type="error"
      :closable="false"
      show-icon
      class="reject-alert"
      :title="`驳回原因：${profile.auditRemark}`"
    />

    <!-- 分步入驻：720px 居中 -->
    <div class="page-card wizard-card">
      <el-steps :active="activeStep" align-center finish-status="success" class="wizard-steps">
        <el-step title="基础信息" description="学校、专业、授课信息" />
        <el-step title="科目与材料" description="可教科目、时薪与学籍材料" />
        <el-step title="提交审核" description="预计 1 个工作日内" />
      </el-steps>

      <!-- 第 1 步：基础信息 -->
      <div v-if="activeStep === 0" class="wizard-body">
        <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
          <el-row :gutter="16">
            <el-col :md="12" :sm="24">
              <el-form-item label="真实姓名" prop="realName">
                <el-input v-model="form.realName" placeholder="用于学籍认证" />
              </el-form-item>
            </el-col>
            <el-col :md="12" :sm="24">
              <el-form-item label="性别">
                <el-radio-group v-model="form.gender">
                  <el-radio :value="1">男</el-radio>
                  <el-radio :value="2">女</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="16">
            <el-col :md="12" :sm="24">
              <el-form-item label="就读高校" prop="school">
                <el-input v-model="form.school" placeholder="如：华东师范大学" />
              </el-form-item>
            </el-col>
            <el-col :md="12" :sm="24">
              <el-form-item label="所学专业" prop="major">
                <el-input v-model="form.major" placeholder="如：数学与应用数学" />
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="16">
            <el-col :md="8" :sm="24">
              <el-form-item label="入学年份">
                <el-input-number v-model="form.enrollYear" :min="2000" :max="2030" style="width: 100%" />
              </el-form-item>
            </el-col>
            <el-col :md="8" :sm="24">
              <el-form-item label="当前年级" prop="gradeLevel">
                <el-select v-model="form.gradeLevel" placeholder="请选择" style="width: 100%">
                  <el-option v-for="item in gradeLevels" :key="item.value" :label="item.label" :value="item.value" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :md="8" :sm="24">
              <el-form-item label="学历阶段" prop="educationStage">
                <el-select v-model="form.educationStage" placeholder="请选择" style="width: 100%">
                  <el-option label="本科在读" :value="1" />
                  <el-option label="硕士在读" :value="2" />
                  <el-option label="博士在读" :value="3" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="16">
            <el-col :md="8" :sm="24">
              <el-form-item label="师范类专业">
                <el-switch v-model="form.isNormalMajor" />
              </el-form-item>
            </el-col>
            <el-col :md="8" :sm="24">
              <el-form-item label="期望时薪" prop="hourlyPrice">
                <el-input v-model.number="form.hourlyPrice" placeholder="元 / 小时">
                  <template #append>元/时</template>
                </el-input>
              </el-form-item>
            </el-col>
            <el-col :md="8" :sm="24">
              <el-form-item label="家教年限">
                <el-input-number v-model="form.teachYears" :min="0" :max="30" :step="0.5" style="width: 100%" />
              </el-form-item>
            </el-col>
          </el-row>

          <el-divider content-position="left">学业优势</el-divider>

          <el-row :gutter="16">
            <el-col :md="8" :sm="24">
              <el-form-item label="高考省份">
                <el-input v-model="form.gaokaoProvince" placeholder="如：江苏" />
              </el-form-item>
            </el-col>
            <el-col :md="8" :sm="24">
              <el-form-item label="高考总分">
                <el-input-number v-model="form.gaokaoScore" :min="0" :max="750" style="width: 100%" />
              </el-form-item>
            </el-col>
          </el-row>

          <el-form-item label="优势说明">
            <el-input
              v-model="form.advantageDesc"
              type="textarea"
              :rows="2"
              maxlength="255"
              show-word-limit
              placeholder="如：高考数学 145 分，物理竞赛省二等奖"
            />
          </el-form-item>

          <el-divider content-position="left">授课信息</el-divider>

          <el-row :gutter="16">
            <el-col :md="8" :sm="24">
              <el-form-item label="授课城市">
                <el-input v-model="form.city" placeholder="如：上海" />
              </el-form-item>
            </el-col>
            <el-col :md="8" :sm="24">
              <el-form-item label="区县">
                <el-input v-model="form.district" placeholder="如：闵行区" />
              </el-form-item>
            </el-col>
            <el-col :md="8" :sm="24">
              <el-form-item label="授课方式" prop="teachMode">
                <el-select v-model="form.teachMode" style="width: 100%">
                  <el-option label="线上" :value="1" />
                  <el-option label="线下" :value="2" />
                  <el-option label="线上/线下均可" :value="3" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>

          <el-form-item label="教学风格">
            <el-input v-model="form.teachStyle" placeholder="用逗号分隔，如：耐心细致,善于拆解难题" />
          </el-form-item>

          <el-form-item label="自我介绍">
            <el-input
              v-model="form.intro"
              type="textarea"
              :rows="4"
              maxlength="1000"
              show-word-limit
              placeholder="介绍你的教学方式、擅长的学生类型、可授课时间等"
            />
          </el-form-item>
        </el-form>

        <div class="wizard-actions">
          <el-button type="primary" :loading="saving" @click="onSaveStep1">保存并继续</el-button>
        </div>
      </div>

      <!-- 第 2 步：科目与材料 -->
      <div v-else-if="activeStep === 1" class="wizard-body">
        <h3 class="u-block-title">科目定价</h3>
        <el-alert
          type="info"
          :closable="false"
          show-icon
          title="设置你能教的科目与年级组合，并给出对应时薪；家长下单时按这个价格计算"
          style="margin-bottom: var(--space-4)"
        />
        <el-table :data="subjectRows" border>
          <el-table-column label="科目" min-width="160">
            <template #default="{ row }">
              <el-select v-model="row.subjectId" placeholder="选择科目" style="width: 100%">
                <el-option v-for="item in subjects" :key="item.id" :label="item.name" :value="item.id" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="年级" min-width="160">
            <template #default="{ row }">
              <el-select v-model="row.gradeId" placeholder="选择年级" style="width: 100%">
                <el-option v-for="item in grades" :key="item.id" :label="item.name" :value="item.id" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="时薪（元）" width="180">
            <template #default="{ row }">
              <el-input-number v-model="row.price" :min="1" :max="5000" :step="10" style="width: 100%" />
            </template>
          </el-table-column>
          <el-table-column label="操作" width="90">
            <template #default="{ $index }">
              <el-button link type="danger" @click="subjectRows.splice($index, 1)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div class="subject-actions">
          <el-button :icon="Plus" @click="addSubjectRow">添加一行</el-button>
          <el-button type="primary" :loading="savingSubjects" @click="onSaveSubjects">保存定价</el-button>
        </div>

        <el-divider />

        <h3 class="u-block-title">认证材料</h3>
        <el-alert
          type="warning"
          :closable="false"
          show-icon
          title="至少上传 1 份材料（推荐学生证 + 学信网在线验证报告），平台会人工核对后上架"
          style="margin-bottom: var(--space-4)"
        />
        <div class="cert-head">
          <el-button type="primary" :icon="Plus" @click="openCertDialog">新增材料</el-button>
          <span class="cert-tip u-muted">支持 jpg / png / webp / pdf，单文件不超过 10MB</span>
        </div>

        <el-empty v-if="!certificates.length" description="还没有上传认证材料" :image-size="70" />
        <div v-else class="cert-grid">
          <div v-for="item in certificates" :key="item.id" class="cert-item">
            <el-image
              :src="item.fileUrl"
              :preview-src-list="[item.fileUrl]"
              fit="cover"
              class="cert-image"
            />
            <div class="cert-info">
              <div class="cert-name">{{ item.certName }}</div>
              <div class="cert-meta">
                <span class="cert-type">{{ item.certTypeDesc }}</span>
                <span class="cert-no u-muted">{{ item.certNo || '' }}</span>
              </div>
            </div>
            <el-button link type="danger" @click="onRemoveCert(item)">删除</el-button>
          </div>
        </div>

        <div class="wizard-actions">
          <el-button @click="activeStep = 0">上一步</el-button>
          <el-button type="primary" @click="activeStep = 2">下一步：提交审核</el-button>
        </div>
      </div>

      <!-- 第 3 步：提交 / 等待 -->
      <div v-else class="wizard-body submit-step">
        <template v-if="profile && profile.auditStatus === 0">
          <el-icon class="wait-icon" :size="46"><Clock /></el-icon>
          <h3 class="wait-title">平台正在审核你的入驻资料</h3>
          <p class="wait-desc">第 {{ profile.auditTimes || 1 }} 次提交 · 预计 1 个工作日内完成，请留意站内消息</p>
        </template>
        <template v-else-if="profile && profile.auditStatus === 1">
          <el-icon class="wait-icon success" :size="46"><CircleCheckFilled /></el-icon>
          <h3 class="wait-title">审核已通过</h3>
          <p class="wait-desc">{{ profile.status === 1 ? '资料已上架，家长可以搜索并预约你' : '审核已通过，当前处于下架状态，可在工作台查看' }}</p>
        </template>
        <template v-else>
          <el-icon class="wait-icon" :size="46"><DocumentChecked /></el-icon>
          <h3 class="wait-title">确认无误后提交审核</h3>
          <p class="wait-desc">提交前请确保：基本资料完整、至少 1 条科目定价、至少 1 份认证材料</p>
          <div class="wizard-actions">
            <el-button @click="activeStep = 1">上一步</el-button>
            <el-button
              v-if="canSubmit"
              type="primary"
              :loading="submitting"
              @click="onSubmitAudit"
            >
              提交审核
            </el-button>
          </div>
        </template>
      </div>
    </div>

    <!-- 新增材料弹窗 -->
    <el-dialog v-model="certDialogVisible" title="新增认证材料" width="520px" destroy-on-close>
      <el-form ref="certFormRef" :model="certForm" :rules="certRules" label-width="90px">
        <el-form-item label="材料类型" prop="certType">
          <el-select v-model="certForm.certType" style="width: 100%">
            <el-option label="学生证" :value="1" />
            <el-option label="学信网在线验证报告" :value="2" />
            <el-option label="身份证" :value="3" />
            <el-option label="成绩单" :value="4" />
            <el-option label="教师资格证" :value="5" />
            <el-option label="其他" :value="6" />
          </el-select>
        </el-form-item>
        <el-form-item label="材料名称">
          <el-input v-model="certForm.certName" placeholder="选填，默认使用类型名称" />
        </el-form-item>
        <el-form-item label="编号">
          <el-input v-model="certForm.certNo" placeholder="选填，如学号" />
        </el-form-item>
        <el-form-item label="文件" prop="fileUrl">
          <el-upload
            :show-file-list="false"
            :http-request="handleUpload"
            accept=".jpg,.jpeg,.png,.webp,.pdf"
          >
            <el-button :loading="uploading">选择文件并上传</el-button>
          </el-upload>
          <div v-if="certForm.fileUrl" class="upload-preview">
            <el-image :src="certForm.fileUrl" fit="cover" style="width: 120px; height: 80px" />
            <span class="upload-ok">已上传</span>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="certDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="addingCert" @click="onAddCert">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  getMyProfile,
  saveMyProfile,
  submitAudit,
  getMySubjects,
  saveMySubjects,
  addCertification,
  removeCertification
} from '@/api/teacher'
import { getSubjects, getGrades } from '@/api/dict'
import { uploadFile } from '@/api/upload'

const route = useRoute()
const loading = ref(false)
const saving = ref(false)
const submitting = ref(false)
const savingSubjects = ref(false)
const addingCert = ref(false)
const uploading = ref(false)

/* 分步：0 基础信息 / 1 科目与材料 / 2 提交审核 */
const activeStep = ref(0)
const profile = ref(null)
const certificates = ref([])
const subjects = ref([])
const grades = ref([])
const subjectRows = ref([])

const gradeLevels = [
  { value: 1, label: '大一' },
  { value: 2, label: '大二' },
  { value: 3, label: '大三' },
  { value: 4, label: '大四' },
  { value: 5, label: '研一' },
  { value: 6, label: '研二' },
  { value: 7, label: '研三' }
]

const formRef = ref()
const form = reactive({
  realName: '',
  gender: 1,
  school: '',
  major: '',
  enrollYear: new Date().getFullYear(),
  gradeLevel: null,
  educationStage: 1,
  isNormalMajor: false,
  gaokaoProvince: '',
  gaokaoScore: null,
  advantageDesc: '',
  teachYears: 0,
  city: '',
  district: '',
  teachMode: 3,
  intro: '',
  teachStyle: '',
  hourlyPrice: null
})

const rules = {
  realName: [{ required: true, message: '请填写真实姓名', trigger: 'blur' }],
  school: [{ required: true, message: '请填写就读高校', trigger: 'blur' }],
  major: [{ required: true, message: '请填写所学专业', trigger: 'blur' }],
  gradeLevel: [{ required: true, message: '请选择当前年级', trigger: 'change' }],
  educationStage: [{ required: true, message: '请选择学历阶段', trigger: 'change' }],
  teachMode: [{ required: true, message: '请选择授课方式', trigger: 'change' }],
  hourlyPrice: [{ required: true, message: '请填写期望时薪', trigger: 'blur' }]
}

const statusInfo = computed(() => {
  if (!profile.value) {
    return {
      type: 'info',
      icon: 'InfoFilled',
      tag: '未入驻',
      title: '还没有创建入驻资料',
      desc: '按步骤完成基础信息、科目定价与学籍材料后即可提交审核'
    }
  }
  if (profile.value.draft) {
    return {
      type: 'warning',
      icon: 'EditPen',
      tag: '草稿',
      title: '资料已保存，尚未提交审核',
      desc: '确认信息完整后，到第 3 步提交审核'
    }
  }
  if (profile.value.auditStatus === 0) {
    return {
      type: 'warning',
      icon: 'Clock',
      tag: '待审核',
      title: '平台正在审核你的入驻资料',
      desc: `第 ${profile.value.auditTimes || 1} 次提交，预计 1 个工作日内处理完成`
    }
  }
  if (profile.value.auditStatus === 1) {
    return {
      type: 'success',
      icon: 'CircleCheckFilled',
      tag: '已通过',
      title: '审核已通过',
      desc: profile.value.status === 1 ? '资料已上架，家长可以搜索并预约你' : '资料已通过审核，当前处于下架状态'
    }
  }
  return {
    type: 'danger',
    icon: 'CircleCloseFilled',
    tag: '已驳回',
    title: '本次审核未通过',
    desc: '按驳回原因修改资料后，可以重新提交审核'
  }
})

const canSubmit = computed(
  () => profile.value && (profile.value.draft || profile.value.auditStatus === 2)
)

async function loadAll() {
  loading.value = true
  try {
    const res = await getMyProfile()
    profile.value = res.data || null
    certificates.value = res.data?.certificates || []
    fillForm(profile.value)

    /* 审核中 / 已通过：直接落在「提交审核」步，显示等待态 */
    if (profile.value && !profile.value.draft && profile.value.auditStatus !== 2) {
      activeStep.value = 2
    }

    const subjectRes = await getMySubjects()
    subjectRows.value = (subjectRes.data || []).map((item) => ({
      subjectId: item.subjectId,
      gradeId: item.gradeId,
      price: Number(item.price)
    }))
  } finally {
    loading.value = false
  }
}

function fillForm(data) {
  if (!data) {
    return
  }
  form.realName = data.realName || ''
  form.gender = data.gender || 1
  form.school = data.school || ''
  form.major = data.major || ''
  form.enrollYear = data.enrollYear || new Date().getFullYear()
  form.gradeLevel = data.gradeLevel || null
  form.educationStage = data.educationStage || 1
  form.isNormalMajor = !!data.isNormalMajor
  form.gaokaoProvince = data.gaokaoProvince || ''
  form.gaokaoScore = data.gaokaoScore ?? null
  form.advantageDesc = data.advantageDesc || ''
  form.teachYears = data.teachYears !== null && data.teachYears !== undefined ? Number(data.teachYears) : 0
  form.city = data.city || ''
  form.district = data.district || ''
  form.teachMode = data.teachMode || 3
  form.intro = data.intro || ''
  form.teachStyle = data.teachStyle || ''
  form.hourlyPrice = data.hourlyPrice !== null && data.hourlyPrice !== undefined ? Number(data.hourlyPrice) : null
}

/* 第 1 步保存：校验通过后落库并进入下一步 */
async function onSaveStep1() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }
  saving.value = true
  try {
    await saveMyProfile({ ...form })
    ElMessage.success('资料已保存')
    await loadAll()
    activeStep.value = 1
  } finally {
    saving.value = false
  }
}

function addSubjectRow() {
  subjectRows.value.push({ subjectId: null, gradeId: null, price: 100 })
}

async function onSaveSubjects() {
  const rows = subjectRows.value.filter((row) => row.subjectId && row.gradeId && row.price)
  if (!rows.length) {
    ElMessage.warning('请至少填写一行科目与价格')
    return
  }
  savingSubjects.value = true
  try {
    await saveMySubjects(rows)
    ElMessage.success('定价已保存')
    await loadAll()
  } finally {
    savingSubjects.value = false
  }
}

async function onSubmitAudit() {
  const confirmed = await ElMessageBox.confirm(
    '提交后资料将进入平台审核，审核期间不可修改认证材料，确认提交吗？',
    '提交审核',
    { type: 'warning', confirmButtonText: '提交', cancelButtonText: '再检查一下' }
  ).catch(() => false)
  if (!confirmed) {
    return
  }
  submitting.value = true
  try {
    await submitAudit()
    ElMessage.success('已提交审核')
    await loadAll()
    activeStep.value = 2
  } finally {
    submitting.value = false
  }
}

/* ---------------- 认证材料 ---------------- */
const certDialogVisible = ref(false)
const certFormRef = ref()
const certForm = reactive({ certType: 1, certName: '', certNo: '', fileUrl: '' })
const certRules = {
  certType: [{ required: true, message: '请选择材料类型', trigger: 'change' }],
  fileUrl: [{ required: true, message: '请先上传文件', trigger: 'change' }]
}

function openCertDialog() {
  certForm.certType = 1
  certForm.certName = ''
  certForm.certNo = ''
  certForm.fileUrl = ''
  certDialogVisible.value = true
}

async function handleUpload(options) {
  uploading.value = true
  try {
    const res = await uploadFile(options.file, 'cert')
    certForm.fileUrl = res.data.url
    ElMessage.success('上传成功')
  } finally {
    uploading.value = false
  }
}

async function onAddCert() {
  const valid = await certFormRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }
  addingCert.value = true
  try {
    await addCertification({ ...certForm })
    ElMessage.success('材料已添加')
    certDialogVisible.value = false
    await loadAll()
  } finally {
    addingCert.value = false
  }
}

async function onRemoveCert(item) {
  const confirmed = await ElMessageBox.confirm(
    `确定删除「${item.certName}」吗？`,
    '提示',
    { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' }
  ).catch(() => false)
  if (!confirmed) {
    return
  }
  await removeCertification(item.id)
  ElMessage.success('已删除')
  await loadAll()
}

onMounted(async () => {
  const [subjectRes, gradeRes] = await Promise.all([getSubjects(), getGrades()])
  subjects.value = subjectRes.data || []
  grades.value = gradeRes.data || []
  await loadAll()

  /* 从工作台「编辑」跳进来时直接落在科目步骤 */
  const stepParam = Number(route.query.step)
  if ([0, 1, 2].includes(stepParam)) {
    activeStep.value = stepParam
  }
})
</script>

<style scoped>
.status-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--space-4);
}

.status-left {
  display: flex;
  align-items: center;
  gap: var(--space-4);
}

.status-icon {
  font-size: 32px;
}

.status-icon.success {
  color: var(--success);
}

.status-icon.warning {
  color: var(--warning);
}

.status-icon.danger {
  color: var(--danger);
}

.status-icon.info {
  color: var(--ink-3);
}

.status-title {
  font-size: var(--fs-lg);
  font-weight: 600;
  color: var(--ink);
}

.status-desc {
  font-size: var(--fs-sm);
  color: var(--ink-3);
  margin-top: 4px;
}

.status-pill {
  height: 26px;
  padding: 0 var(--space-3);
  display: inline-flex;
  align-items: center;
  border-radius: var(--radius-sm);
  font-size: var(--fs-xs);
  font-weight: 500;
  letter-spacing: 0.05em;
}

.status-pill.success {
  background: transparent;
  color: var(--success);
  border: 1px solid var(--success);
}

.status-pill.warning {
  background: var(--accent-soft);
  color: var(--warning);
}

.status-pill.danger {
  background: var(--el-color-danger-light-9);
  color: var(--danger);
}

.status-pill.info {
  background: var(--el-fill-color-light);
  color: var(--ink-2);
}

.reject-alert {
  margin-top: var(--space-3);
}

/* 720px 居中的分步表单 */
.wizard-card {
  max-width: 900px;
  margin: var(--space-6) auto 0;
}

.wizard-steps {
  margin-bottom: var(--space-8);
}

.wizard-body {
  min-height: 240px;
}

.wizard-actions {
  display: flex;
  justify-content: center;
  gap: var(--space-3);
  margin-top: var(--space-6);
}

.subject-actions {
  margin-top: var(--space-4);
  display: flex;
  gap: var(--space-3);
}

.cert-head {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  margin-bottom: var(--space-4);
}

.cert-tip {
  font-size: var(--fs-xs);
}

.cert-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: var(--space-4);
}

.cert-item {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  border: 1px solid var(--line);
  border-radius: var(--radius-md);
  padding: var(--space-3);
  background: var(--surface);
}

.cert-image {
  width: 72px;
  height: 54px;
  border-radius: var(--radius-sm);
  flex-shrink: 0;
}

.cert-info {
  flex: 1;
  min-width: 0;
}

.cert-name {
  font-size: var(--fs-sm);
  color: var(--ink);
  font-weight: 500;
}

.cert-meta {
  margin-top: 4px;
  display: flex;
  align-items: center;
  gap: var(--space-2);
}

.cert-type {
  font-size: 11px;
  padding: 0 6px;
  border-radius: 4px;
  background: var(--primary-soft);
  color: var(--primary);
}

.cert-no {
  font-size: var(--fs-xs);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.upload-preview {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  margin-top: var(--space-2);
}

.upload-ok {
  font-size: var(--fs-xs);
  color: var(--success);
}

/* 提交 / 等待步 */
.submit-step {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  padding: var(--space-4) 0 var(--space-8);
}

.wait-icon {
  color: var(--warning);
  margin-bottom: var(--space-4);
}

.wait-icon.success {
  color: var(--success);
}

.wait-title {
  margin: 0 0 var(--space-2);
  font-size: var(--fs-xl);
  color: var(--ink);
}

.wait-desc {
  margin: 0;
  font-size: var(--fs-sm);
  color: var(--ink-3);
}
</style>
