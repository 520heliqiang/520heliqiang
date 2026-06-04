<template>
  <DashboardPageRoot>
    <div class="notification-page">
      <section class="notification-header">
        <div>
          <h1>消息中心</h1>
          <p>集中查看审核通知、签约提醒与系统消息</p>
        </div>
        <a-space>
          <a-button @click="goBack">{{ backButtonText }}</a-button>
          <a-button type="primary" :disabled="unreadCount === 0" @click="handleReadAll">
            全部已读
          </a-button>
        </a-space>
      </section>

      <section class="notification-card">
        <div class="notification-card__head">
          <div class="notification-title-wrap">
            <h2>全部消息</h2>
            <span class="meta">共 {{ total }} 条</span>
            <span v-if="unreadCount > 0" class="unread-chip">{{ unreadCount }}</span>
          </div>
        </div>

        <a-spin :loading="loading" style="width: 100%">
          <a-empty v-if="!records.length" description="暂无消息" />
          <div v-else class="msg-list">
            <button
              v-for="item in records"
              :key="item.notifyId"
              class="msg-item"
              type="button"
              @click="handleOpen(item)">
              <span class="msg-dot" :class="{ read: item.isRead === '1' }"></span>
              <div class="msg-body">
                <div class="msg-topline">
                  <span class="msg-type">{{ typeLabel(item.notifyType) }}</span>
                  <span class="msg-title-text">{{ formatNotificationTitle(item) }}</span>
                  <span v-if="item.isRead === '0'" class="msg-badge">未读</span>
                </div>
                <div class="msg-desc">{{ item.content || '暂无消息内容' }}</div>
              </div>
              <div class="msg-time">{{ formatTime(item.createTime) }}</div>
            </button>
          </div>
        </a-spin>

        <div v-if="total > query.size" class="pager">
          <a-pagination
            v-model:current="query.page"
            v-model:page-size="query.size"
            :total="total"
            show-total
            show-page-size
            @change="load"
            @page-size-change="reload" />
        </div>
      </section>
    </div>
  </DashboardPageRoot>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Message } from '@arco-design/web-vue'
import DashboardPageRootRaw from '@/components/dashboard-page/root.vue'
import {
  listNotifications,
  markAllNotificationsRead,
  markNotificationRead,
} from '@/api/notification'
import type { NotificationItem } from '@/types'
import dayjs from 'dayjs'

const DashboardPageRoot = DashboardPageRootRaw as any
const router = useRouter()
const route = useRoute()
const loading = ref(false)
const total = ref(0)
const unreadCount = ref(0)
const records = ref<NotificationItem[]>([])
const query = reactive({
  page: 1,
  size: 10,
  notifyType: undefined as string | undefined,
  isRead: undefined as string | undefined,
})
const fromPath = computed(() => {
  const raw = route.query.from
  return normalizeFromPath(typeof raw === 'string' ? raw : '')
})
const backButtonText = computed(() => {
  if (fromPath.value.startsWith('/portal/contracts')) return '返回合同管理'
  if (fromPath.value.startsWith('/portal/settlements')) return '返回结算中心'
  if (fromPath.value.startsWith('/portal/settlement-data')) return '返回结算数据'
  if (fromPath.value.startsWith('/portal/dramas')) return '返回短剧管理'
  if (fromPath.value.startsWith('/portal/submissions')) return '返回剧本投稿'
  if (fromPath.value.startsWith('/portal/profile')) return '返回个人中心'
  return '返回工作台'
})

onMounted(load)

async function load() {
  loading.value = true
  try {
    const res = await listNotifications(query)
    total.value = res.total
    records.value = res.records || []
    unreadCount.value = records.value.filter((item) => item.isRead === '0').length
  } finally {
    loading.value = false
  }
}

function reload() {
  query.page = 1
  load()
}

function goBack() {
  router.push(fromPath.value)
}

function normalizeFromPath(value: string) {
  if (!value) return '/portal/dashboard'
  const nestedPrefix = '/portal/notifications?from='
  const nestedIndex = value.indexOf(nestedPrefix)
  if (nestedIndex >= 0) {
    return normalizeFromPath(decodeURIComponent(value.slice(nestedIndex + nestedPrefix.length)))
  }
  return value.startsWith('/portal/') ? value : '/portal/dashboard'
}

async function handleReadAll() {
  await markAllNotificationsRead(query.notifyType)
  Message.success('已全部标记为已读')
  await load()
}

async function handleOpen(item: NotificationItem) {
  if (item.isRead === '0') {
    await markNotificationRead(item.notifyId)
  }
  if (item.jumpUrl) {
    if (item.jumpType === 'url') {
      window.open(item.jumpUrl, '_blank')
    } else {
      router.push(item.jumpUrl)
    }
    return
  }
  await load()
}

function typeLabel(type: string) {
  const map: Record<string, string> = {
    audit_result: '审核通知',
    contract: '签约通知',
    settlement: '结算提醒',
    system: '系统通知',
  }
  return map[type] || '消息通知'
}

function formatNotificationTitle(item: NotificationItem) {
  const title = item.title || ''
  if (/^【[^】]+】/.test(title)) {
    return title
  }
  return `【${typeLabel(item.notifyType)}】${title}`
}

function formatTime(value: string) {
  return value ? dayjs(value).format('YYYY-MM-DD HH:mm') : '-'
}
</script>

<style scoped>
.notification-page {
  color: #1d2129;
}

.notification-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
}

.notification-header h1 {
  margin: 0 0 4px;
  font-size: 22px;
  font-weight: 800;
}

.notification-header p {
  margin: 0;
  color: #86909c;
  font-size: 13px;
}

.notification-card {
  background: #fff;
  border: 1px solid #e5e6eb;
  border-radius: 12px;
  overflow: hidden;
}

.notification-card__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 18px 20px;
  border-bottom: 1px solid #e5e6eb;
}

.notification-title-wrap {
  display: flex;
  align-items: center;
  gap: 10px;
}

.notification-title-wrap h2 {
  margin: 0;
  font-size: 16px;
  font-weight: 700;
}

.meta {
  font-size: 12px;
  color: #86909c;
}

.unread-chip {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 24px;
  height: 22px;
  padding: 0 8px;
  border-radius: 999px;
  background: #ff4d4f;
  color: #fff;
  font-size: 12px;
  font-weight: 700;
}

.msg-list {
  display: flex;
  flex-direction: column;
}

.msg-item {
  display: grid;
  grid-template-columns: 10px minmax(0, 1fr) 146px;
  gap: 14px;
  align-items: start;
  width: 100%;
  padding: 18px 20px;
  border: 0;
  border-bottom: 1px solid #f0f1f5;
  background: #fff;
  text-align: left;
  cursor: pointer;
  transition: background 0.2s ease;
}

.msg-item:last-child {
  border-bottom: none;
}

.msg-item:hover {
  background: #fafbff;
}

.msg-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #ff4d4f;
  margin-top: 8px;
}

.msg-dot.read {
  background: transparent;
}

.msg-body {
  min-width: 0;
}

.msg-topline {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
  margin-bottom: 8px;
}

.msg-type {
  padding: 3px 10px;
  border-radius: 999px;
  background: #f2f3f5;
  color: #4e5969;
  font-size: 11px;
  font-weight: 700;
}

.msg-title-text {
  color: #2b2f36;
  font-size: 15px;
  font-weight: 700;
}

.msg-badge {
  padding: 2px 9px;
  border-radius: 8px;
  background: #ff4d4f;
  color: #fff;
  font-size: 11px;
  font-weight: 700;
}

.msg-desc {
  color: #4e5969;
  font-size: 13px;
  line-height: 1.8;
}

.msg-time {
  color: #a3a8b0;
  font-size: 12px;
  line-height: 24px;
}

.pager {
  display: flex;
  justify-content: flex-end;
  padding: 16px 20px;
  border-top: 1px solid #f0f1f5;
}

@media (max-width: 860px) {
  .notification-header {
    align-items: flex-start;
    flex-direction: column;
  }

  .msg-item {
    grid-template-columns: 10px minmax(0, 1fr);
  }

  .msg-time,
  .msg-time {
    grid-column: 2;
    text-align: left;
  }
}
</style>
