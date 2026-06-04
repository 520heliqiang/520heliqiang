<template>
  <a-layout-header class="navbar">
    <div class="navbar-inner">
      <!-- Logo -->
      <div class="navbar-logo" @click="router.push('/')">
        <span class="logo-icon">©</span>
        <span class="logo-text">版权对外服务系统</span>
      </div>

      <!-- 导航菜单 -->
      <a-menu
        v-model:selectedKeys="selectedKeys"
        mode="horizontal"
        class="navbar-menu"
        :style="{ borderBottom: 'none', flex: 1 }"
      >
        <a-menu-item key="/portal/dashboard">
          <router-link to="/portal/dashboard">工作台</router-link>
        </a-menu-item>
      </a-menu>

      <!-- 右侧操作区 -->
      <div class="navbar-actions">
        <template v-if="userStore.token && userStore.userInfo">
          <button class="message-btn" type="button" aria-label="消息中心" @click="goNotifications">
            <IconNotification />
            <span v-if="unreadCount > 0" class="message-dot"></span>
          </button>
          <a-dropdown>
            <div class="user-info">
              <a-avatar
                :size="32"
                :src="userStore.userInfo.avatar"
                style="background-color: #1677ff; cursor: pointer"
              >
                {{ userStore.userInfo.realName?.charAt(0) || 'U' }}
              </a-avatar>
              <span class="username">{{ userStore.userInfo.realName }}</span>
              <IconDown style="font-size: 12px; color: #8c8c8c" />
            </div>
            <template #content>
              <a-menu>
                <a-menu-item key="profile">
                  <icon-user /> 个人中心
                </a-menu-item>
                <a-divider style="margin: 4px 0" />
                <a-menu-item key="logout" @click="handleLogout">
                  <icon-export /> 退出登录
                </a-menu-item>
              </a-menu>
            </template>
          </a-dropdown>
        </template>
        <template v-else>
          <a-button type="text" @click="router.push('/login')">登录</a-button>
          <a-button type="primary" @click="router.push('/register')">注册</a-button>
        </template>
      </div>
    </div>
  </a-layout-header>
</template>

<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Modal, Message } from '@arco-design/web-vue'
import { IconUser, IconExport, IconDown, IconNotification } from '@arco-design/web-vue/es/icon'
import { useUserStore } from '@/store'
import { getUnreadNotificationCount } from '@/api/notification'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const selectedKeys = ref<string[]>([route.path])
const unreadCount = ref(0)

watch(() => route.path, (path) => {
  selectedKeys.value = [path]
  if (userStore.token) {
    loadUnreadCount()
  }
})

onMounted(() => {
  if (userStore.token) {
    loadUnreadCount()
  }
})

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
      await userStore.doLogout()
      window.location.href = '/login'
    }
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
.navbar {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  position: sticky;
  top: 0;
  z-index: 100;
  padding: 0;
}

.navbar-inner {
  display: flex;
  align-items: center;
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
  height: 64px;
  gap: 24px;
}

.navbar-logo {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  flex-shrink: 0;
}

.logo-icon {
  font-size: 22px;
  font-weight: bold;
  color: #1677ff;
}

.logo-text {
  font-size: 16px;
  font-weight: 600;
  color: #262626;
  white-space: nowrap;
}

.navbar-menu {
  background: transparent;
}

.navbar-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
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
  gap: 6px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 6px;
  transition: background 0.2s;
}

.user-info:hover {
  background: #f5f5f5;
}

.username {
  font-size: 14px;
  color: #262626;
}
</style>
