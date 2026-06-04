<template>
  <a-layout-sider
    :collapsed="collapsed"
    :hide-trigger="true"
    collapsible
    :width="220"
    class="app-sider">
    <!-- Logo -->
    <div
      class="sider-logo"
      :class="{ 'is-collapsed': collapsed }"
      @click="router.push('/')">
      <div class="logo-mark-wrap">
        <img class="logo-mark" :src="siteLogoUrl" alt="星链版权中心" />
      </div>
      <span v-if="!collapsed" class="logo-text">星链版权中心</span>
    </div>

    <!-- 菜单 -->
    <a-menu
      v-model:selected-keys="selectedKeys"
      :collapse="collapsed"
      class="sider-menu"
      @menu-item-click="onMenuClick">
      <template v-if="isScriptwriter">
        <a-menu-item-group key="g-workbench" title="工作台">
          <a-menu-item key="/portal/dashboard">
            <template #icon><IconApps /></template>
            工作台概览
          </a-menu-item>
          <a-menu-item key="/portal/submissions">
            <template #icon><IconEdit /></template>
            剧本投稿
          </a-menu-item>
        </a-menu-item-group>

        <a-menu-item-group key="g-data" title="数据中心">
          <a-menu-item key="/portal/settlement-data">
            <template #icon><IconBarChart /></template>
            结算数据
          </a-menu-item>
        </a-menu-item-group>

        <a-menu-item-group key="g-contract" title="合同 & 结算">
          <a-menu-item key="/portal/contracts">
            <template #icon><IconFile /></template>
            我的合同
          </a-menu-item>
          <a-menu-item key="/portal/settlements">
            <template #icon><IconCommon /></template>
            {{ settlementMenuLabel }}
          </a-menu-item>
        </a-menu-item-group>

        <a-menu-item-group key="g-account" title="账号">
          <a-menu-item key="/portal/profile">
            <template #icon><IconUser /></template>
            个人中心
          </a-menu-item>
        </a-menu-item-group>
      </template>

      <template v-else>
        <a-menu-item-group key="g-workbench" title="工作台">
          <a-menu-item key="/portal/dashboard">
            <template #icon><IconApps /></template>
            工作台概览
          </a-menu-item>
          <a-menu-item key="/portal/dramas">
            <template #icon><IconPlayCircle /></template>
            短剧管理
          </a-menu-item>
        </a-menu-item-group>

        <a-menu-item-group key="g-data" title="数据中心">
          <a-menu-item key="/portal/settlement-data">
            <template #icon><IconBarChart /></template>
            结算数据
          </a-menu-item>
        </a-menu-item-group>

        <a-menu-item-group key="g-contract" title="合同 & 结算">
          <a-menu-item key="/portal/contracts">
            <template #icon><IconFile /></template>
            合同管理
          </a-menu-item>
          <a-menu-item key="/portal/settlements">
            <template #icon><IconCommon /></template>
            {{ settlementMenuLabel }}
          </a-menu-item>
        </a-menu-item-group>

        <a-menu-item-group key="g-account" title="账号">
          <a-menu-item key="/portal/profile">
            <template #icon><IconUser /></template>
            个人中心
          </a-menu-item>
        </a-menu-item-group>
      </template>
    </a-menu>
  </a-layout-sider>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  IconApps,
  IconPlayCircle,
  IconEdit,
  IconBarChart,
  IconFile,
  IconCommon,
  IconUser,
} from '@arco-design/web-vue/es/icon'
import { useUserStore } from '@/store'
import siteLogoUrl from '@/assets/home/home-logo.png'

defineProps<{ collapsed: boolean }>()

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const isScriptwriter = computed(
  () => userStore.userInfo?.memberType === 'scriptwriter',
)
const settlementMenuLabel = computed(() =>
  isScriptwriter.value ? '剧本结算中心' : '短剧结算中心',
)

const resolveSelectedKey = (path: string) => {
  if (path.startsWith('/portal/submissions')) return '/portal/submissions'
  if (path.startsWith('/portal/dramas')) return '/portal/dramas'
  if (path.startsWith('/portal/contracts')) return '/portal/contracts'
  if (path.startsWith('/portal/settlements')) return '/portal/settlements'
  if (path.startsWith('/portal/settlement-data')) return '/portal/settlement-data'
  if (path.startsWith('/portal/profile')) return '/portal/profile'
  return path
}

const resolveRouteSelectedKey = () => {
  if (route.path.startsWith('/portal/notifications')) {
    const from = route.query.from
    return resolveSelectedKey(normalizeFromPath(typeof from === 'string' ? from : ''))
  }
  return resolveSelectedKey(route.path)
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

const selectedKeys = ref<string[]>([resolveRouteSelectedKey()])

watch(
  () => [route.path, route.query.from],
  () => {
    selectedKeys.value = [resolveRouteSelectedKey()]
  },
)

function onMenuClick(key: string) {
  if (route.path === key && Object.keys(route.query || {}).length === 0) {
    return
  }
  router.push(key)
}
</script>

<style scoped>
.app-sider {
  overflow: auto;
  height: 100vh;
  position: sticky;
  top: 0;
  left: 0;
  flex-shrink: 0;
  border-right: 1px solid #f0f0f0;
}

/* Logo */
.sider-logo {
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: flex-start;
  gap: 10px;
  background: #fff;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  overflow: hidden;
  padding: 0 18px;
}
.sider-logo.is-collapsed {
  justify-content: center;
  padding: 0;
}
.logo-mark-wrap {
  width: 32px;
  height: 32px;
  overflow: hidden;
  display: flex;
  align-items: center;
  flex-shrink: 0;
}
.logo-mark {
  height: 32px;
  width: auto;
  display: block;
}
.logo-text {
  color: #1d2129;
  font-size: 14px;
  font-weight: 700;
  white-space: nowrap;
}

/* 菜单去掉右边框 */
.sider-menu {
  border-right: none !important;
}
</style>
