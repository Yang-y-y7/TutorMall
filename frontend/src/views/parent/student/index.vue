<template>
  <div class="page-card">
    <div class="toolbar">
      <div class="toolbar-left">
        <h3 class="title">我的孩子</h3>
        <span class="tip">一个家长最多可维护 {{ MAX }} 个孩子档案，下单时选择具体学员</span>
      </div>
      <el-button type="primary" :icon="Plus" :disabled="list.length >= MAX" @click="openDialog()">
        新增孩子
      </el-button>
    </div>

    <el-table v-loading="loading" :data="list" border stripe>
      <el-table-column label="姓名" min-width="130">
        <template #default="{ row }">
          <span class="name">{{ row.studentName }}</span>
          <el-tag v-if="row.isDefault" size="small" type="success" effect="plain" style="margin-left: 6px">
            默认
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="性别" width="70">
        <template #default="{ row }">{{ row.genderDesc }}</template>
      </el-table-column>
      <el-table-column label="年龄" width="70">
        <template #default="{ row }">{{ row.age ? row.age + ' 岁' : '-' }}</template>
      </el-table-column>
      <el-table-column prop="gradeName" label="年级" width="90" />
      <el-table-column prop="school" label="就读学校" min-width="130" />
      <el-table-column label="薄弱科目" min-width="150">
        <template #default="{ row }">
          <template v-if="row.weakSubjectNames && row.weakSubjectNames.length">
            <el-tag v-for="name in row.weakSubjectNames" :key="name" size="small" style="margin-right: 4px">
              {{ name }}
            </el-tag>
          </template>
          <span v-else class="placeholder">未填写</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
          <el-button v-if="!row.isDefault" link type="success" @click="onSetDefault(row)">设为默认</el-button>
          <el-button link type="danger" @click="onDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog
      v-model="dialogVisible"
      :title="form.id ? '编辑孩子档案' : '新增孩子档案'"
      width="560px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="姓名" prop="studentName">
              <el-input v-model="form.studentName" placeholder="孩子姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别">
              <el-radio-group v-model="form.gender">
                <el-radio :value="1">男</el-radio>
                <el-radio :value="2">女</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="年级" prop="gradeId">
              <el-select v-model="form.gradeId" placeholder="请选择年级" style="width: 100%">
                <el-option v-for="item in grades" :key="item.id" :label="item.name" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="出生年份">
              <el-input-number v-model="form.birthYear" :min="1995" :max="2025" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="就读学校">
          <el-input v-model="form.school" placeholder="如：实验中学" />
        </el-form-item>

        <el-form-item label="薄弱科目">
          <el-select
            v-model="form.weakSubjectIds"
            multiple
            placeholder="可多选"
            style="width: 100%"
          >
            <el-option v-for="item in subjects" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>

        <el-form-item label="学习目标">
          <el-input
            v-model="form.learnGoal"
            type="textarea"
            :rows="3"
            maxlength="500"
            show-word-limit
            placeholder="例如：希望两个月内把函数与几何补上来"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="onSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  listStudents,
  createStudent,
  updateStudent,
  deleteStudent,
  setDefaultStudent
} from '@/api/student'
import { getSubjects, getGrades } from '@/api/dict'

const MAX = 5

const loading = ref(false)
const list = ref([])
const subjects = ref([])
const grades = ref([])

const dialogVisible = ref(false)
const submitting = ref(false)
const formRef = ref()
const form = reactive({
  id: null,
  studentName: '',
  gender: 1,
  birthYear: null,
  gradeId: null,
  school: '',
  weakSubjectIds: [],
  learnGoal: ''
})

const rules = {
  studentName: [{ required: true, message: '请输入孩子姓名', trigger: 'blur' }],
  gradeId: [{ required: true, message: '请选择年级', trigger: 'change' }]
}

async function load() {
  loading.value = true
  try {
    const res = await listStudents()
    list.value = res.data || []
  } finally {
    loading.value = false
  }
}

async function loadDict() {
  const [subjectRes, gradeRes] = await Promise.all([getSubjects(), getGrades()])
  subjects.value = subjectRes.data || []
  grades.value = gradeRes.data || []
}

function openDialog(row) {
  form.id = row?.id ?? null
  form.studentName = row?.studentName ?? ''
  form.gender = row?.gender || 1
  form.birthYear = row?.birthYear ?? null
  form.gradeId = row?.gradeId ?? null
  form.school = row?.school ?? ''
  form.weakSubjectIds = row?.weakSubjectIds ? [...row.weakSubjectIds] : []
  form.learnGoal = row?.learnGoal ?? ''
  dialogVisible.value = true
}

async function onSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }
  submitting.value = true
  try {
    const payload = {
      studentName: form.studentName,
      gender: form.gender,
      birthYear: form.birthYear,
      gradeId: form.gradeId,
      school: form.school,
      weakSubjectIds: form.weakSubjectIds,
      learnGoal: form.learnGoal
    }
    if (form.id) {
      await updateStudent(form.id, payload)
      ElMessage.success('保存成功')
    } else {
      await createStudent(payload)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}

async function onSetDefault(row) {
  await setDefaultStudent(row.id)
  ElMessage.success('已设为默认学员')
  load()
}

async function onDelete(row) {
  const confirmed = await ElMessageBox.confirm(
    `确定删除「${row.studentName}」的档案吗？`,
    '提示',
    { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' }
  ).catch(() => false)
  if (!confirmed) {
    return
  }
  await deleteStudent(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(() => {
  load()
  loadDict()
})
</script>

<style scoped>
.toolbar-left {
  display: flex;
  align-items: baseline;
  gap: 10px;
}

.title {
  margin: 0;
  font-size: 15px;
  color: var(--ink);
}

.tip {
  font-size: 12px;
  color: var(--ink-3);
}

.name {
  font-weight: 600;
  color: #303133;
}

.placeholder {
  color: var(--ink-3);
  font-size: 12px;
}
</style>
