<template>
  <a-layout-header class="app-header">
    <div class="header-left">
      <component
        :is="collapsed ? IconMenuUnfold : IconMenuFold"
        class="trigger-icon"
        @click="$emit('toggle')" />
    </div>
    <div class="header-right">
      <button class="message-btn" type="button" aria-label="消息中心" @click="goNotifications">
        <IconNotification />
        <span v-if="unreadCount > 0" class="message-dot"></span>
      </button>
      <a-dropdown>
        <div class="user-info">
          <a-avatar
            :size="32"
            :src="userStore.userInfo?.avatar"
            style="background-color: #1677ff">
            {{ userStore.userInfo?.realName?.charAt(0) || 'U' }}
          </a-avatar>
          <span class="username">{{
            userStore.userInfo?.realName || '用户'
          }}</span>
        </div>
        <template #content>
          <a-doption @click="router.push('/portal/profile')">
            <span style="display: inline-flex; align-items: center; gap: 6px">
              <icon-user />
              个人信息
            </span>
          </a-doption>
          <a-doption @click="handleLogout">
            <span style="display: inline-flex; align-items: center; gap: 6px">
              <icon-export />
              退出登录
            </span>
          </a-doption>
        </template>
      </a-dropdown>
    </div>
  </a-layout-header>
</template>

<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Modal, Message } from '@arco-design/web-vue'
import {
  IconMenuFold,
  IconMenuUnfold,
  IconUser,
  IconExport,
  IconNotification,
} from '@arco-design/web-vue/es/icon'
import { useUserStore } from '@/store'
import { getUnreadNotificationCount } from '@/api/notification'

defineProps<{
  collapsed: boolean
}>()

defineEmits<{
  (e: 'toggle'): void
}>()

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const unreadCount = ref(0)

watch(
  () => route.path,
  () => {
    loadUnreadCount()
  },
)

onMounted(loadUnreadCount)

async function loadUnreadCount() {
  try {
    unreadCount.value = await getUnreadNotificationCount()
  } catch {
    unreadCount.value = 0
  }
}

function handleLogout() {
  Modal.confirm({
    title: '退出登录',
    content: '确定要退出登录吗？',
    okText: '确定',
    cancelText: '取消',
    async onOk() {
      userStore.doLogout()
      window.location.href = '/login'
    },
  })
}

function goNotifications() {
  const from = route.path.startsWith('/portal/notifications')
    ? resolveOriginalFrom()
    : route.fullPath
  router.push({
    path: '/portal/notifications',
    query: { from },
  })
}

function resolveOriginalFrom() {
  const raw = route.query.from
  if (typeof raw !== 'string') {
    return '/portal/dashboard'
  }
  const nestedIndex = raw.indexOf('/portal/notifications?from=')
  if (nestedIndex >= 0) {
    const nestedFrom = raw.slice(nestedIndex + '/portal/notifications?from='.length)
    return decodeURIComponent(nestedFrom) || '/portal/dashboard'
  }
  return raw.startsWith('/portal/') ? raw : '/portal/dashboard'
}
</script>

<style scoped>
.app-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 6px 16px;
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  position: sticky;
  top: 0;
  z-index: 100;
}

.trigger-icon {
  font-size: 18px;
  cursor: pointer;
  color: #595959;
  transition: color 0.3s;
}

.trigger-icon:hover {
  color: #1677ff;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.message-btn {
  position: relative;
  width: 36px;
  height: 36px;
  border: 0;
  border-radius: 50%;
  background: #fff;
  color: #86909c;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.message-btn:hover {
  color: #165dff;
  background: #f2f6ff;
}

.message-dot {
  position: absolute;
  top: 7px;
  right: 7px;
  width: 8px;
  height: 8px;
  border: 1px solid #fff;
  border-radius: 50%;
  background: #f53f3f;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 6px;
  transition: background 0.3s;
}

.user-info:hover {
  background: #f5f5f5;
}

.username {
  font-size: 14px;
  color: #262626;
}
</style>
