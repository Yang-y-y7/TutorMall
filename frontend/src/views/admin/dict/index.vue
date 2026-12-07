<template>
  <div class="page-card">
    <el-tabs v-model="activeTab">
      <!-- ==================== 科目 ==================== -->
      <el-tab-pane label="科目字典" name="subject">
        <div class="toolbar">
          <div class="toolbar-left">
            <el-input
              v-model="subjectQuery.keyword"
              placeholder="科目名称 / 编码"
              clearable
              style="width: 220px"
              @input="debouncedSearchSubjects" @keyup.enter="searchSubjects"
            />
            <el-button @click="resetSubjectQuery">清空筛选</el-button>
          </div>
          <el-button type="primary" :icon="Plus" @click="openSubjectDialog()">新增科目</el-button>
        </div>

        <el-table v-loading="subjectLoading" :data="subjectList" border stripe>
          <el-table-column prop="id" label="ID" width="70" />
          <el-table-column prop="subjectName" label="科目名称" min-width="120" />
          <el-table-column prop="subjectCode" label="编码" min-width="120" />
          <el-table-column prop="sort" label="排序" width="80" />
          <el-table-column label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
                {{ row.status === 1 ? '启用' : '停用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="170" />
          <el-table-column label="操作" width="140" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openSubjectDialog(row)">编辑</el-button>
              <el-button link type="danger" @click="removeSubject(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination-bar">
          <el-pagination
            v-model:current-page="subjectQuery.pageNum"
            v-model:page-size="subjectQuery.pageSize"
            :total="subjectTotal"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="loadSubjects"
            @current-change="loadSubjects"
          />
        </div>
      </el-tab-pane>

      <!-- ==================== 年级 ==================== -->
      <el-tab-pane label="年级字典" name="grade">
        <div class="toolbar">
          <div class="toolbar-left">
            <el-input
              v-model="gradeQuery.keyword"
              placeholder="年级名称 / 编码"
              clearable
              style="width: 200px"
              @input="debouncedSearchGrades" @keyup.enter="searchGrades"
            />
            <el-select v-model="gradeQuery.stage" placeholder="全部学段" clearable style="width: 130px" @change="searchGrades">
              <el-option label="小学" :value="1" />
              <el-option label="初中" :value="2" />
              <el-option label="高中" :value="3" />
            </el-select>
            <el-button @click="resetGradeQuery">清空筛选</el-button>
          </div>
          <el-button type="primary" :icon="Plus" @click="openGradeDialog()">新增年级</el-button>
        </div>

        <el-table v-loading="gradeLoading" :data="gradeList" border stripe>
          <el-table-column prop="id" label="ID" width="70" />
          <el-table-column prop="gradeName" label="年级名称" min-width="120" />
          <el-table-column prop="gradeCode" label="编码" min-width="120" />
          <el-table-column prop="stageDesc" label="学段" width="90" />
          <el-table-column prop="sort" label="排序" width="80" />
          <el-table-column label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
                {{ row.status === 1 ? '启用' : '停用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="170" />
          <el-table-column label="操作" width="140" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openGradeDialog(row)">编辑</el-button>
              <el-button link type="danger" @click="removeGrade(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination-bar">
          <el-pagination
            v-model:current-page="gradeQuery.pageNum"
            v-model:page-size="gradeQuery.pageSize"
            :total="gradeTotal"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="loadGrades"
            @current-change="loadGrades"
          />
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 科目弹窗 -->
    <el-dialog
      v-model="subjectDialogVisible"
      :title="subjectForm.id ? '编辑科目' : '新增科目'"
      width="480px"
      destroy-on-close
    >
      <el-form ref="subjectFormRef" :model="subjectForm" :rules="subjectRules" label-width="90px">
        <el-form-item label="科目名称" prop="subjectName">
          <el-input v-model="subjectForm.subjectName" placeholder="如：数学" />
        </el-form-item>
        <el-form-item label="科目编码" prop="subjectCode">
          <el-input v-model="subjectForm.subjectCode" placeholder="小写字母、数字、下划线，如 math" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="subjectForm.sort" :min="0" :max="9999" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="subjectForm.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="subjectDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="subjectSubmitting" @click="submitSubject">保存</el-button>
      </template>
    </el-dialog>

    <!-- 年级弹窗 -->
    <el-dialog
      v-model="gradeDialogVisible"
      :title="gradeForm.id ? '编辑年级' : '新增年级'"
      width="480px"
      destroy-on-close
    >
      <el-form ref="gradeFormRef" :model="gradeForm" :rules="gradeRules" label-width="90px">
        <el-form-item label="年级名称" prop="gradeName">
          <el-input v-model="gradeForm.gradeName" placeholder="如：初一" />
        </el-form-item>
        <el-form-item label="年级编码" prop="gradeCode">
          <el-input v-model="gradeForm.gradeCode" placeholder="如 g7" />
        </el-form-item>
        <el-form-item label="学段" prop="stage">
          <el-select v-model="gradeForm.stage" placeholder="请选择">
            <el-option label="小学" :value="1" />
            <el-option label="初中" :value="2" />
            <el-option label="高中" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="gradeForm.sort" :min="0" :max="9999" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="gradeForm.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="gradeDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="gradeSubmitting" @click="submitGrade">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useDebouncedFn } from '@/composables/useDebouncedFn'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  pageSubjects,
  createSubject,
  updateSubject,
  deleteSubject,
  pageGrades,
  createGrade,
  updateGrade,
  deleteGrade
} from '@/api/dict'

const activeTab = ref('subject')

/* ---------------- 科目 ---------------- */
/* 输入停顿自动查询，配合下拉选中即查 */
const debouncedSearchSubjects = useDebouncedFn(searchSubjects)
const debouncedSearchGrades = useDebouncedFn(searchGrades)

const subjectQuery = reactive({ keyword: '', pageNum: 1, pageSize: 10 })
const subjectList = ref([])
const subjectTotal = ref(0)
const subjectLoading = ref(false)
const subjectDialogVisible = ref(false)
const subjectSubmitting = ref(false)
const subjectFormRef = ref()
const subjectForm = reactive({ id: null, subjectName: '', subjectCode: '', sort: 0, status: 1 })

const subjectRules = {
  subjectName: [{ required: true, message: '请输入科目名称', trigger: 'blur' }],
  subjectCode: [
    { required: true, message: '请输入科目编码', trigger: 'blur' },
    { pattern: /^[a-z0-9_]{2,30}$/, message: '需为 2-30 位小写字母、数字或下划线', trigger: 'blur' }
  ]
}

async function loadSubjects() {
  subjectLoading.value = true
  try {
    const res = await pageSubjects(subjectQuery)
    subjectList.value = res.data.records || []
    subjectTotal.value = Number(res.data.total || 0)
  } finally {
    subjectLoading.value = false
  }
}

function searchSubjects() {
  subjectQuery.pageNum = 1
  loadSubjects()
}

function resetSubjectQuery() {
  subjectQuery.keyword = ''
  subjectQuery.pageNum = 1
  loadSubjects()
}

function openSubjectDialog(row) {
  subjectForm.id = row?.id ?? null
  subjectForm.subjectName = row?.subjectName ?? ''
  subjectForm.subjectCode = row?.subjectCode ?? ''
  subjectForm.sort = row?.sort ?? 0
  subjectForm.status = row?.status ?? 1
  subjectDialogVisible.value = true
}

async function submitSubject() {
  const valid = await subjectFormRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }
  subjectSubmitting.value = true
  try {
    const payload = {
      subjectName: subjectForm.subjectName,
      subjectCode: subjectForm.subjectCode,
      sort: subjectForm.sort,
      status: subjectForm.status
    }
    if (subjectForm.id) {
      await updateSubject(subjectForm.id, payload)
      ElMessage.success('保存成功')
    } else {
      await createSubject(payload)
      ElMessage.success('新增成功')
    }
    subjectDialogVisible.value = false
    loadSubjects()
  } finally {
    subjectSubmitting.value = false
  }
}

async function removeSubject(row) {
  const confirmed = await ElMessageBox.confirm(`确定删除科目「${row.subjectName}」吗？`, '提示', {
    type: 'warning',
    confirmButtonText: '删除',
    cancelButtonText: '取消'
  }).catch(() => false)
  if (!confirmed) {
    return
  }
  await deleteSubject(row.id)
  ElMessage.success('删除成功')
  loadSubjects()
}

/* ---------------- 年级 ---------------- */
const gradeQuery = reactive({ keyword: '', stage: null, pageNum: 1, pageSize: 10 })
const gradeList = ref([])
const gradeTotal = ref(0)
const gradeLoading = ref(false)
const gradeDialogVisible = ref(false)
const gradeSubmitting = ref(false)
const gradeFormRef = ref()
const gradeForm = reactive({ id: null, gradeName: '', gradeCode: '', stage: 1, sort: 0, status: 1 })

const gradeRules = {
  gradeName: [{ required: true, message: '请输入年级名称', trigger: 'blur' }],
  gradeCode: [
    { required: true, message: '请输入年级编码', trigger: 'blur' },
    { pattern: /^[a-z0-9_]{2,30}$/, message: '需为 2-30 位小写字母、数字或下划线', trigger: 'blur' }
  ],
  stage: [{ required: true, message: '请选择学段', trigger: 'change' }]
}

async function loadGrades() {
  gradeLoading.value = true
  try {
    const params = { ...gradeQuery }
    if (!params.stage) {
      delete params.stage
    }
    const res = await pageGrades(params)
    gradeList.value = res.data.records || []
    gradeTotal.value = Number(res.data.total || 0)
  } finally {
    gradeLoading.value = false
  }
}

function searchGrades() {
  gradeQuery.pageNum = 1
  loadGrades()
}

function resetGradeQuery() {
  gradeQuery.keyword = ''
  gradeQuery.stage = null
  gradeQuery.pageNum = 1
  loadGrades()
}

function openGradeDialog(row) {
  gradeForm.id = row?.id ?? null
  gradeForm.gradeName = row?.gradeName ?? ''
  gradeForm.gradeCode = row?.gradeCode ?? ''
  gradeForm.stage = row?.stage ?? 1
  gradeForm.sort = row?.sort ?? 0
  gradeForm.status = row?.status ?? 1
  gradeDialogVisible.value = true
}

async function submitGrade() {
  const valid = await gradeFormRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }
  gradeSubmitting.value = true
  try {
    const payload = {
      gradeName: gradeForm.gradeName,
      gradeCode: gradeForm.gradeCode,
      stage: gradeForm.stage,
      sort: gradeForm.sort,
      status: gradeForm.status
    }
    if (gradeForm.id) {
      await updateGrade(gradeForm.id, payload)
      ElMessage.success('保存成功')
    } else {
      await createGrade(payload)
      ElMessage.success('新增成功')
    }
    gradeDialogVisible.value = false
    loadGrades()
  } finally {
    gradeSubmitting.value = false
  }
}

async function removeGrade(row) {
  const confirmed = await ElMessageBox.confirm(`确定删除年级「${row.gradeName}」吗？`, '提示', {
    type: 'warning',
    confirmButtonText: '删除',
    cancelButtonText: '取消'
  }).catch(() => false)
  if (!confirmed) {
    return
  }
  await deleteGrade(row.id)
  ElMessage.success('删除成功')
  loadGrades()
}

onMounted(() => {
  loadSubjects()
  loadGrades()
})
</script>

<style scoped>
.toolbar-left {
  display: flex;
  gap: 10px;
  align-items: center;
  flex-wrap: wrap;
}
</style>
