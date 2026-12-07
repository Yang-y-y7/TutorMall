<template>
  <el-container class="admin-layout">
    <el-aside width="240px" class="aside">
      <div class="logo">
        <span class="logo-mark u-display">塾</span>
        <div class="logo-words">
          <span class="logo-text u-display">TutorMall</span>
          <span class="logo-sub">运营管理平台</span>
        </div>
      </div>
      <el-menu :default-active="route.path" router class="side-menu">
        <el-menu-item v-for="item in menus" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <span class="menu-title">{{ item.title }}</span>
          <span v-if="item.path.endsWith('/messages') && messageStore.unread" class="unread-badge">
            {{ messageStore.unread > 99 ? '99+' : messageStore.unread }}
          </span>
        </el-menu-item>
      </el-menu>
      <div class="aside-foot">TutorMall Admin v1.0</div>
    </el-aside>

    <el-container>
      <el-header class="header">
        <el-breadcrumb separator="/" class="breadcrumb">
          <el-breadcrumb-item>管理后台</el-breadcrumb-item>
          <el-breadcrumb-item>{{ route.meta.title || '工作台' }}</el-breadcrumb-item>
        </el-breadcrumb>
        <el-dropdown @command="onCommand">
          <span class="user-info">
            {{ userStore.nickname }}
            <el-icon><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="logout">退出登录</el-dropdown-item>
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
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useMessageStore } from '@/stores/message'
import { useMessageSocket } from '@/composables/useMessageSocket'
import { menuRoutesOf } from '@/router'

const route = useRoute()
const userStore = useUserStore()
const messageStore = useMessageStore()
useMessageSocket()

const menus = computed(() => menuRoutesOf(3))

function onCommand(command) {
  if (command === 'logout') {
    userStore.logout()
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
  background: var(--accent);
  color: var(--surface);
  font-size: 11px;
  text-align: center;
}

.admin-layout {
  height: 100vh;
}

/* 深墨侧栏：#1C1917 */
.aside {
  background: var(--ink);
  overflow-y: auto;
  display: flex;
  flex-direction: column;
}

.logo {
  height: 64px;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 18px;
  border-bottom: 1px solid rgba(250, 248, 244, 0.08);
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
}

.logo-words {
  display: flex;
  flex-direction: column;
  line-height: 1.2;
}

.logo-text {
  font-size: 14px;
  font-weight: 600;
  color: var(--paper);
}

.logo-sub {
  font-size: 11px;
  color: var(--ink-3);
  letter-spacing: 0.08em;
}

/* 深墨菜单 */
.side-menu {
  border-right: none;
  background: transparent;
  flex: 1;
  padding: var(--space-2) 0;
}

.side-menu :deep(.el-menu-item) {
  height: 46px;
  margin: 2px 12px;
  border-radius: var(--radius-sm);
  color: #B8B2A9;
  position: relative;
}

.side-menu :deep(.el-menu-item .el-icon) {
  color: inherit;
}

.side-menu :deep(.el-menu-item:hover) {
  background: rgba(250, 248, 244, 0.06);
  color: var(--paper);
}

/* 选中项：青碧竖条指示 + 浅底 */
.side-menu :deep(.el-menu-item.is-active) {
  background: rgba(217, 242, 238, 0.08);
  color: var(--primary-soft);
  font-weight: 600;
}

.side-menu :deep(.el-menu-item.is-active)::before {
  content: '';
  position: absolute;
  left: -12px;
  top: 10px;
  bottom: 10px;
  width: 3px;
  border-radius: 2px;
  background: var(--primary-soft);
}

.aside-foot {
  padding: var(--space-4) 18px;
  font-size: 11px;
  color: var(--ink-3);
  border-top: 1px solid rgba(250, 248, 244, 0.08);
  letter-spacing: 0.05em;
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
