<template>
  <div class="page-card">
    <div class="toolbar">
      <div class="toolbar-left">
        <h3 class="title">消息中心</h3>
        <el-select v-model="type" placeholder="全部类型" clearable style="width: 140px" @change="load">
          <el-option label="订单消息" :value="2" />
          <el-option label="审核消息" :value="3" />
          <el-option label="退款消息" :value="4" />
          <el-option label="评价消息" :value="5" />
          <el-option label="系统通知" :value="1" />
        </el-select>
      </div>
      <el-button :disabled="!unread" @click="onMarkAll">全部标为已读（{{ unread }}）</el-button>
    </div>

    <div v-loading="loading">
      <el-empty v-if="!loading && !list.length" description="暂无消息" :image-size="70" />

      <div
        v-for="item in list"
        :key="item.id"
        class="message-item"
        :class="{ unread: !item.isRead }"
        @click="onRead(item)"
      >
        <div class="dot" v-if="!item.isRead" />
        <div class="message-main">
          <div class="message-head">
            <span class="message-title">{{ item.title }}</span>
            <el-tag size="small" effect="plain">{{ item.typeDesc }}</el-tag>
            <span class="message-time">{{ item.createTime }}</span>
          </div>
          <div class="message-content">{{ item.content }}</div>
        </div>
      </div>

      <div class="pagination-bar">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="load"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { pageMessages, getUnreadCount, markMessageRead, markAllRead } from '@/api/interaction'
import { useMessageStore } from '@/stores/message'

const messageStore = useMessageStore()

const loading = ref(false)
const list = ref([])
const total = ref(0)
const unread = ref(0)
const type = ref(null)
const query = reactive({ pageNum: 1, pageSize: 10 })

async function load() {
  loading.value = true
  try {
    const params = { pageNum: query.pageNum, pageSize: query.pageSize }
    if (type.value) {
      params.type = type.value
    }
    const res = await pageMessages(params)
    list.value = res.data.records || []
    total.value = Number(res.data.total || 0)
    const countRes = await getUnreadCount()
    unread.value = Number(countRes.data || 0)
    messageStore.setUnread(unread.value)
  } finally {
    loading.value = false
  }
}

async function onRead(item) {
  if (item.isRead) {
    return
  }
  await markMessageRead(item.id)
  item.isRead = true
  unread.value = Math.max(0, unread.value - 1)
  messageStore.decrease()
}

async function onMarkAll() {
  await markAllRead()
  ElMessage.success('已全部标记为已读')
  messageStore.setUnread(0)
  load()
}

onMounted(load)
</script>

<style scoped>
.toolbar-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.title {
  margin: 0;
  font-size: 15px;
  color: var(--ink);
}

.message-item {
  display: flex;
  gap: 10px;
  padding: 14px 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: background 0.2s;
  border-bottom: 1px solid var(--paper);
}

.message-item:hover {
  background: #fafcff;
}

.message-item.unread {
  background: #f4f9ff;
}

.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--danger);
  margin-top: 7px;
  flex-shrink: 0;
}

.message-main {
  flex: 1;
  min-width: 0;
}

.message-head {
  display: flex;
  align-items: center;
  gap: 8px;
}

.message-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.message-time {
  margin-left: auto;
  font-size: 12px;
  color: var(--ink-3);
}

.message-content {
  margin-top: 6px;
  font-size: 13px;
  color: var(--ink-2);
  line-height: 1.6;
}
</style>
