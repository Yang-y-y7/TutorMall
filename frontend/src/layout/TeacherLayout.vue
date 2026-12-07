<template>
  <el-container class="teacher-layout">
    <el-aside width="216px" class="aside">
      <div class="logo">
        <span class="logo-mark u-display">塾</span>
        <div class="logo-words">
          <span class="logo-text u-display">TutorMall</span>
          <span class="logo-sub">老师工作台</span>
        </div>
      </div>
      <el-menu :default-active="route.path" router class="side-menu">
        <el-menu-item v-for="item in menus" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.title }}</span>
          <span v-if="item.path.endsWith('/messages') && messageStore.unread" class="unread-badge">
            {{ messageStore.unread > 99 ? '99+' : messageStore.unread }}
          </span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <el-breadcrumb separator="/" class="breadcrumb">
          <el-breadcrumb-item>老师端</el-breadcrumb-item>
          <el-breadcrumb-item>{{ route.meta.title || '工作台' }}</el-breadcrumb-item>
        </el-breadcrumb>
        <el-dropdown @command="onCommand">
          <span class="user-info">
            {{ userStore.nickname }}
            <el-icon><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">个人资料</el-dropdown-item>
              <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-header>
      <el-main class="main">
        <router-view v-slot="{ Component }">
          <transition name="page" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>

    <ProfileDialog v-model="profileVisible" />
  </el-container>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useMessageStore } from '@/stores/message'
import { useMessageSocket } from '@/composables/useMessageSocket'
import { menuRoutesOf } from '@/router'
import ProfileDialog from '@/components/ProfileDialog.vue'

const route = useRoute()
const userStore = useUserStore()
const messageStore = useMessageStore()
useMessageSocket()

const menus = computed(() => menuRoutesOf(2))

const profileVisible = ref(false)

function onCommand(command) {
  if (command === 'logout') {
    userStore.logout()
  }
  if (command === 'profile') {
    profileVisible.value = true
  }
}
</script>

<style scoped>
.unread-badge {
  margin-left: 6px;
  min-width: 16px;
  height: 16px;
  line-height: 16px;
  padding: 0 4px;
  border-radius: 8px;
  background: var(--danger);
  color: var(--surface);
  font-size: 11px;
  text-align: center;
}

.teacher-layout {
  height: 100vh;
}

.aside {
  background: var(--surface);
  border-right: 1px solid var(--line);
  overflow-y: auto;
}

.logo {
  height: 64px;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 18px;
  border-bottom: 1px solid var(--line);
}

.logo-mark {
  width: 32px;
  height: 32px;
  border-radius: var(--radius-sm);
  background: var(--primary);
  color: var(--surface);
  font-size: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 6px -2px rgba(15, 118, 110, 0.5);
}

.logo-words {
  display: flex;
  flex-direction: column;
  line-height: 1.2;
}

.logo-text {
  font-size: 14px;
  font-weight: 600;
  color: var(--ink);
}

.logo-sub {
  font-size: 11px;
  color: var(--ink-3);
  letter-spacing: 0.08em;
}

/* 菜单：纸张底 + 青碧选中 */
.side-menu {
  border-right: none;
  background: transparent;
}

.side-menu :deep(.el-menu-item) {
  height: 46px;
  margin: 2px 8px;
  border-radius: var(--radius-sm);
  color: var(--ink-2);
}

.side-menu :deep(.el-menu-item:hover) {
  background: var(--primary-faint);
  color: var(--primary);
}

.side-menu :deep(.el-menu-item.is-active) {
  background: var(--primary-soft);
  color: var(--primary);
  font-weight: 600;
}

.header {
  background: var(--surface);
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid var(--line);
}

.breadcrumb {
  font-size: var(--fs-sm);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 4px;
  cursor: pointer;
  color: var(--ink-2);
  font-size: var(--fs-md);
}

.user-info:hover {
  color: var(--primary);
}

.main {
  background: var(--paper);
  padding: var(--space-6);
  overflow-y: auto;
}
</style>
