<template>
  <div class="home-page">
    <div class="hero">
      <div>
        <h1>你好，{{ userStore.nickname }}</h1>
        <p>在这里为孩子挑选合适的在校大学生家教，按课时预约，先试听再决定。</p>
      </div>
      <el-button type="primary" size="large" @click="$router.push('/parent/teachers')">
        找老师
      </el-button>
    </div>

    <div class="page-card" style="margin-bottom: 16px">
      <div class="card-head">
        <h3 class="card-title">本周热门老师</h3>
        <router-link to="/parent/teachers" class="more">查看全部</router-link>
      </div>
      <el-empty v-if="!hot.length" description="暂无热门老师" :image-size="60" />
      <div v-else class="hot-grid">
        <div
          v-for="item in hot"
          :key="item.id"
          class="hot-card"
          @click="$router.push(`/parent/teachers/${item.id}`)"
        >
          <el-avatar :size="42" :src="item.avatar">{{ (item.realName || '师').slice(0, 1) }}</el-avatar>
          <div class="hot-main">
            <div class="hot-name">
              {{ item.realName }}
              <el-tag size="small" effect="plain">{{ item.gradeLevelDesc }}</el-tag>
            </div>
            <div class="hot-school">{{ item.school }} · {{ item.major }}</div>
          </div>
          <div class="hot-price">¥{{ Number(item.hourlyPrice || 0).toFixed(0) }}<span>/时</span></div>
        </div>
      </div>
    </div>

    <div class="page-card">
      <div class="card-head">
        <h3 class="card-title">我的孩子</h3>
        <router-link to="/parent/students" class="more">管理档案</router-link>
      </div>

      <el-empty v-if="!students.length" description="还没有添加孩子档案" :image-size="70">
        <el-button type="primary" @click="$router.push('/parent/students')">去添加</el-button>
      </el-empty>

      <div v-else class="student-grid">
        <div v-for="item in students" :key="item.id" class="student-card">
          <div class="student-head">
            <span class="avatar">{{ item.studentName.slice(-2) }}</span>
            <div>
              <div class="name">
                {{ item.studentName }}
                <el-tag v-if="item.isDefault" size="small" type="success" effect="plain">默认</el-tag>
              </div>
              <div class="meta">{{ item.gradeName }} · {{ item.school || '未填写学校' }}</div>
            </div>
          </div>
          <div class="weak">
            <span class="label">薄弱科目</span>
            <template v-if="item.weakSubjectNames && item.weakSubjectNames.length">
              <el-tag v-for="name in item.weakSubjectNames" :key="name" size="small" class="tag">
                {{ name }}
              </el-tag>
            </template>
            <span v-else class="empty">未填写</span>
          </div>
          <div class="goal">{{ item.learnGoal || '暂未填写学习目标' }}</div>
        </div>
      </div>
    </div>

    <div class="page-card" style="margin-top: 16px">
      <h3 class="card-title">我的预约</h3>
      <el-empty description="还没有预约记录，去「找老师」挑一位试试" :image-size="80">
        <el-button type="primary" @click="$router.push('/parent/orders')">查看我的订单</el-button>
      </el-empty>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useUserStore } from '@/stores/user'
import { listStudents } from '@/api/student'
import { listHotTeachers } from '@/api/publicTeacher'

const userStore = useUserStore()
const students = ref([])
const hot = ref([])

onMounted(async () => {
  try {
    const res = await listStudents()
    students.value = res.data || []
  } catch (e) {
    students.value = []
  }
  try {
    const res = await listHotTeachers(6)
    hot.value = res.data || []
  } catch (e) {
    hot.value = []
  }
})
</script>

<style scoped>
.hero {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  background: linear-gradient(135deg, #e8f1ff, #f0f9eb);
  border-radius: 12px;
  padding: 28px;
  margin-bottom: 16px;
}

.hero h1 {
  margin: 0 0 8px;
  font-size: 22px;
  color: var(--ink);
}

.hero p {
  margin: 0;
  color: var(--ink-2);
  font-size: 14px;
}

.card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
}

.card-title {
  margin: 0;
  font-size: 15px;
  color: var(--ink);
}

.more {
  font-size: 13px;
  color: var(--primary);
}

.hot-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 12px;
}

.hot-card {
  display: flex;
  align-items: center;
  gap: 12px;
  border: 1px solid var(--line);
  border-radius: 10px;
  padding: 12px 14px;
  cursor: pointer;
  transition: box-shadow 0.2s;
}

.hot-card:hover {
  box-shadow: 0 4px 16px rgba(15, 118, 110, 0.15);
}

.hot-main {
  flex: 1;
  min-width: 0;
}

.hot-name {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 6px;
}

.hot-school {
  font-size: 12px;
  color: var(--ink-3);
  margin-top: 3px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.hot-price {
  font-size: 16px;
  font-weight: 600;
  color: var(--danger);
}

.hot-price span {
  font-size: 11px;
  color: var(--ink-3);
  font-weight: 400;
}

.student-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 14px;
}

.student-card {
  border: 1px solid var(--line);
  border-radius: 10px;
  padding: 16px;
}

.student-head {
  display: flex;
  align-items: center;
  gap: 12px;
}

.avatar {
  width: 42px;
  height: 42px;
  border-radius: 50%;
  background: var(--primary-faint);
  color: var(--primary);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 600;
}

.name {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 6px;
}

.meta {
  font-size: 12px;
  color: var(--ink-3);
  margin-top: 3px;
}

.weak {
  margin-top: 12px;
  display: flex;
  align-items: center;
  gap: 6px;
  flex-wrap: wrap;
}

.label {
  font-size: 12px;
  color: var(--ink-3);
}

.tag {
  margin-right: 2px;
}

.empty {
  font-size: 12px;
  color: var(--ink-3);
}

.goal {
  margin-top: 10px;
  font-size: 12px;
  color: var(--ink-2);
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
</style>
