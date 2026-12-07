<template>
  <el-dialog v-model="visible" title="个人资料" width="440px" :close-on-click-modal="false" @open="load">
    <div v-loading="loading">
      <div class="profile-head">
        <div class="avatar u-display">{{ initial }}</div>
        <div>
          <p class="head-name">{{ profile.nickname || profile.username || '未登录' }}</p>
          <p class="head-sub u-muted">{{ profile.userTypeDesc }} · 账号 {{ profile.username }}</p>
        </div>
      </div>

      <el-form :model="form" label-position="top" class="profile-form">
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" maxlength="30" placeholder="评价、订单里展示的名字" />
        </el-form-item>

        <el-form-item label="手机号">
          <el-input v-model="form.phone" placeholder="绑定后可用手机号登录、接收通知" clearable>
            <template #append>
              <span class="bind-state" :class="{ bound: profile.phoneBound }">
                {{ profile.phoneBound ? '已绑定' : '未绑定' }}
              </span>
            </template>
          </el-input>
          <p class="field-hint u-muted">
            <template v-if="profile.phoneBound">修改后立即生效；清空并保存可解绑</template>
            <template v-else>选填。绑定后可用手机号作为账号登录</template>
          </p>
        </el-form-item>
      </el-form>
    </div>

    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="onSave">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getMyProfile, updateMyProfile } from '@/api/user'
import { useUserStore } from '@/stores/user'

const visible = defineModel({ type: Boolean, default: false })
const emit = defineEmits(['updated'])

const userStore = useUserStore()
const loading = ref(false)
const saving = ref(false)
const profile = ref({})
const form = reactive({ nickname: '', phone: '' })

const initial = computed(() => (profile.value.nickname || profile.value.username || '我').slice(0, 1))

async function load() {
  loading.value = true
  try {
    const res = await getMyProfile()
    profile.value = res.data || {}
    form.nickname = profile.value.nickname || ''
    form.phone = profile.value.phone || ''
  } finally {
    loading.value = false
  }
}

async function onSave() {
  if (form.phone && !/^1[3-9]\d{9}$/.test(form.phone)) {
    ElMessage.warning('手机号格式不正确')
    return
  }
  saving.value = true
  try {
    const res = await updateMyProfile({
      nickname: form.nickname || undefined,
      /* 空串表示解绑，undefined（不改动）不适用：这里始终按表单值提交 */
      phone: form.phone || ''
    })
    profile.value = res.data || {}
    /* 同步顶栏昵称，避免保存后还显示旧值 */
    if (userStore.userInfo) {
      userStore.userInfo.nickname = res.data?.nickname || userStore.userInfo.nickname
    }
    ElMessage.success('已保存')
    emit('updated', res.data)
    visible.value = false
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.profile-head {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  padding-bottom: var(--space-4);
  margin-bottom: var(--space-4);
  border-bottom: 1px dashed var(--line);
}

.avatar {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  background: var(--primary-soft);
  color: var(--primary-ink);
  font-size: 19px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.head-name {
  margin: 0;
  font-size: var(--fs-lg);
  font-weight: 600;
  color: var(--ink);
}

.head-sub {
  margin: 3px 0 0;
}

.profile-form :deep(.el-form-item) {
  margin-bottom: var(--space-4);
}

.profile-form :deep(.el-form-item__label) {
  font-size: var(--fs-xs);
  color: var(--ink-2);
  padding-bottom: 2px !important;
}

/* 输入框尾部绑定状态 */
.bind-state {
  font-size: var(--fs-xs);
  color: var(--ink-3);
  padding: 0 var(--space-2);
}

.bind-state.bound {
  color: var(--success);
}

.field-hint {
  margin: var(--space-1) 0 0;
  line-height: 1.5;
}
</style>
