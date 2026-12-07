<template>
  <div class="page-card">
    <div class="toolbar">
      <h3 class="title">课程管理</h3>
      <el-button type="primary" :icon="Plus" @click="openDialog()">新增课程</el-button>
    </div>

    <el-table v-loading="loading" :data="list" border stripe>
      <el-table-column prop="courseName" label="课程名称" min-width="180" />
      <el-table-column label="科目 / 年级" width="150">
        <template #default="{ row }">{{ row.subjectName }} · {{ row.gradeName }}</template>
      </el-table-column>
      <el-table-column prop="courseTypeDesc" label="类型" width="130" />
      <el-table-column label="时长" width="90">
        <template #default="{ row }">{{ row.duration }} 分钟</template>
      </el-table-column>
      <el-table-column label="价格" width="110">
        <template #default="{ row }">¥ {{ Number(row.price).toFixed(0) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
            {{ row.status === 1 ? '已上架' : '已下架' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
          <el-button link :type="row.status === 1 ? 'warning' : 'success'" @click="onToggle(row)">
            {{ row.status === 1 ? '下架' : '上架' }}
          </el-button>
          <el-button link type="danger" @click="onDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑课程' : '新增课程'" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="科目" prop="subjectId">
              <el-select v-model="form.subjectId" style="width: 100%" placeholder="请选择">
                <el-option v-for="item in subjects" :key="item.id" :label="item.name" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="年级" prop="gradeId">
              <el-select v-model="form.gradeId" style="width: 100%" placeholder="请选择">
                <el-option v-for="item in grades" :key="item.id" :label="item.name" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="课程名称" prop="courseName">
          <el-input v-model="form.courseName" placeholder="如：初二数学同步提升" />
        </el-form-item>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="课程类型" prop="courseType">
              <el-select v-model="form.courseType" style="width: 100%">
                <el-option label="试听课" :value="1" />
                <el-option label="正式课 1 对 1" :value="2" />
                <el-option label="小班课" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="单次时长" prop="duration">
              <el-input-number v-model="form.duration" :min="30" :max="180" :step="15" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="价格" prop="price">
              <el-input-number v-model="form.price" :min="1" :max="5000" :step="10" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-radio-group v-model="form.status">
                <el-radio :value="1">上架</el-radio>
                <el-radio :value="0">下架</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="课程介绍">
          <el-input v-model="form.description" type="textarea" :rows="3" maxlength="1000" show-word-limit
                    placeholder="课程内容、适合的学生、教学安排" />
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
import { listMyCourses, createCourse, updateCourse, deleteCourse, toggleCourse } from '@/api/course'
import { getSubjects, getGrades } from '@/api/dict'

const loading = ref(false)
const list = ref([])
const subjects = ref([])
const grades = ref([])

const dialogVisible = ref(false)
const submitting = ref(false)
const formRef = ref()
const form = reactive({
  id: null,
  subjectId: null,
  gradeId: null,
  courseName: '',
  courseType: 2,
  duration: 60,
  price: 120,
  lessonCount: 1,
  validDays: 0,
  description: '',
  status: 1
})

const rules = {
  subjectId: [{ required: true, message: '请选择科目', trigger: 'change' }],
  gradeId: [{ required: true, message: '请选择年级', trigger: 'change' }],
  courseName: [{ required: true, message: '请填写课程名称', trigger: 'blur' }],
  courseType: [{ required: true, message: '请选择课程类型', trigger: 'change' }],
  duration: [{ required: true, message: '请填写时长', trigger: 'blur' }],
  price: [{ required: true, message: '请填写价格', trigger: 'blur' }]
}

async function load() {
  loading.value = true
  try {
    const res = await listMyCourses()
    list.value = res.data || []
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  form.id = row?.id ?? null
  form.subjectId = row?.subjectId ?? null
  form.gradeId = row?.gradeId ?? null
  form.courseName = row?.courseName ?? ''
  form.courseType = row?.courseType ?? 2
  form.duration = row?.duration ?? 60
  form.price = row ? Number(row.price) : 120
  form.lessonCount = row?.lessonCount ?? 1
  form.validDays = row?.validDays ?? 0
  form.description = row?.description ?? ''
  form.status = row?.status ?? 1
  dialogVisible.value = true
}

async function onSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    const payload = { ...form }
    delete payload.id
    if (form.id) {
      await updateCourse(form.id, payload)
      ElMessage.success('保存成功')
    } else {
      await createCourse(payload)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}

async function onToggle(row) {
  await toggleCourse(row.id, row.status !== 1)
  ElMessage.success(row.status === 1 ? '已下架' : '已上架')
  load()
}

async function onDelete(row) {
  const confirmed = await ElMessageBox.confirm(
    `确定删除「${row.courseName}」吗？该课程下未预约的时段会一并停用。`,
    '提示',
    { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' }
  ).catch(() => false)
  if (!confirmed) return
  await deleteCourse(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(async () => {
  const [subjectRes, gradeRes] = await Promise.all([getSubjects(), getGrades()])
  subjects.value = subjectRes.data || []
  grades.value = gradeRes.data || []
  load()
})
</script>

<style scoped>
.title {
  margin: 0;
  font-size: 15px;
  color: var(--ink);
}
</style>
