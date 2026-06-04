<template>
  <a-layout style="min-height: 100vh">
    <!-- 全局顶部加载条 -->
    <div class="global-loading-bar" :class="{ active: globalLoading }"></div>

    <AppSidebar :collapsed="collapsed" />
    <a-layout>
      <AppHeader :collapsed="collapsed" @toggle="collapsed = !collapsed" />
      <a-layout-content class="portal-content">
        <RouterView v-slot="{ Component, route }">
          <Transition name="portal-page" mode="out-in">
            <component :is="Component" :key="route.path" />
          </Transition>
        </RouterView>
      </a-layout-content>
    </a-layout>
  </a-layout>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import AppSidebar from './components/AppSidebar.vue'
import AppHeader from './components/AppHeader.vue'
import { globalLoading } from '@/utils/loading'

const collapsed = ref(false)
</script>

<style scoped>
.portal-content {
  padding: 20px 24px;
  background: #f7f8fa;
  min-height: calc(100vh - 64px);
}

/* 内容区页面切换过渡 */
.portal-page-leave-active {
  transition: opacity 0.15s ease, transform 0.15s ease;
}
.portal-page-enter-active {
  transition: opacity 0.2s ease, transform 0.2s ease;
}
.portal-page-leave-to {
  opacity: 0;
  transform: translateY(-4px);
}
.portal-page-enter-from {
  opacity: 0;
  transform: translateY(8px);
}

/* 全局加载条 */
.global-loading-bar {
  position: fixed;
  top: 0;
  left: 0;
  height: 3px;
  width: 0;
  z-index: 9999;
  background: linear-gradient(90deg, #165dff, #7816ff, #165dff);
  background-size: 200% 100%;
  opacity: 0;
  transition: opacity 0.2s ease;
  pointer-events: none;
}
.global-loading-bar.active {
  width: 100%;
  opacity: 1;
  animation: bar-slide 1.4s linear infinite;
}
@keyframes bar-slide {
  0%   { background-position: 100% 0; }
  100% { background-position: -100% 0; }
}
</style>
