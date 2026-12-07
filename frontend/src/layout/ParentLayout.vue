<template>
  <div class="parent-layout">
    <header class="navbar">
      <div class="nav-inner">
        <div class="logo">
          <span class="logo-mark u-display">塾</span>
          <div class="logo-words">
            <span class="logo-text u-display">TutorMall 家教预约</span>
            <span class="logo-sub">家长端</span>
          </div>
        </div>
        <nav class="nav-links">
          <router-link
            v-for="item in menus"
            :key="item.path"
            :to="item.path"
            class="nav-link"
            :class="{ active: route.path === item.path }"
          >
            {{ item.title }}
            <span v-if="item.path.endsWith('/messages') && messageStore.unread" class="unread-badge">
              {{ messageStore.unread > 99 ? '99+' : messageStore.unread }}
            </span>
          </router-link>
        </nav>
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
      </div>
    </header>

    <main class="content">
      <router-view v-slot="{ Component }">
        <transition name="page" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>

    <ProfileDialog v-model="profileVisible" />
  </div>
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

const menus = computed(() => menuRoutesOf(1))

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
.parent-layout {
  min-height: 100vh;
  background: var(--paper);
}

/* 顶部导航：纸张质感 + 底部暖线 */
.navbar {
  background: var(--surface);
  border-bottom: 1px solid var(--line);
  position: sticky;
  top: 0;
  z-index: var(--z-navbar);
}

.nav-inner {
  max-width: 1200px;
  margin: 0 auto;
  height: 64px;
  display: flex;
  align-items: center;
  gap: var(--space-8);
  padding: 0 var(--space-6);
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
}

/* 品牌印：青碧衬线字章 */
.logo-mark {
  width: 34px;
  height: 34px;
  border-radius: var(--radius-sm);
  background: var(--primary);
  color: var(--surface);
  font-size: 17px;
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
  font-size: 15px;
  font-weight: 600;
  color: var(--ink);
  letter-spacing: 0.02em;
}

.logo-sub {
  font-size: 11px;
  color: var(--ink-3);
  letter-spacing: 0.1em;
}

.nav-links {
  display: flex;
  gap: var(--space-6);
  flex: 1;
}

.nav-link {
  font-size: var(--fs-md);
  color: var(--ink-2);
  padding: 6px 2px;
  border-bottom: 2px solid transparent;
  position: relative;
  transition: color var(--dur-fast) var(--ease-out-quart),
              border-color var(--dur-fast) var(--ease-out-quart);
}

.nav-link:hover {
  color: var(--primary);
}

.nav-link.active {
  color: var(--primary);
  border-bottom-color: var(--primary);
  font-weight: 500;
}

.unread-badge {
  display: inline-block;
  min-width: 16px;
  height: 16px;
  line-height: 16px;
  padding: 0 4px;
  margin-left: 3px;
  border-radius: 8px;
  background: var(--danger);
  color: var(--surface);
  font-size: 11px;
  text-align: center;
  vertical-align: 1px;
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

.content {
  max-width: 1200px;
  margin: 0 auto;
  padding: var(--space-6) var(--space-6) var(--space-12);
}

/* 低于最小支持宽度时提示用电脑访问 */
@media (max-width: 1023px) {
  .content::before {
    content: '本系统为桌面网页设计，请使用电脑浏览器访问（宽度 ≥ 1024px）';
    display: block;
    padding: var(--space-3) var(--space-4);
    margin-bottom: var(--space-4);
    background: var(--accent-soft);
    color: var(--warning);
    border-radius: var(--radius-md);
    font-size: var(--fs-sm);
  }
}
</style>
