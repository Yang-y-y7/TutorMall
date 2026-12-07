<template>
  <div class="not-found">
    <el-result icon="warning" title="404" sub-title="页面不存在或没有访问权限">
      <template #extra>
        <el-button type="primary" @click="goHome">返回首页</el-button>
      </template>
    </el-result>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { homePathOf } from '@/router'

const router = useRouter()
const userStore = useUserStore()

function goHome() {
  router.replace(homePathOf(userStore.userType))
}
</script>

<style scoped>
.not-found {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>
