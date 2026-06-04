<template>
  <div class="page-placeholder-root">
    <template v-if="iframeUrl">
      <iframe
        :src="iframeUrl"
        class="page-placeholder-iframe"
        frameborder="0" />
    </template>
    <template v-else-if="slots.default">
      <slot />
    </template>
    <template v-else>
      <div class="page-placeholder-empty">
        <div class="page-placeholder-title">{{ pageTitle }}</div>
        <div class="page-placeholder-path">{{ route.path }}</div>
        <div class="page-placeholder-desc">
          页面文件已创建，后续可以在这里接入真实业务内容。
        </div>
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import { computed, useSlots } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const slots = useSlots()

const pageTitle = computed(() => {
  return String(route.meta?.title || route.name || '页面占位')
})

const iframeUrl = computed(() => {
  const url = route.meta?.iframeUrl
  return typeof url === 'string' ? url : ''
})
</script>

<style scoped>
.page-placeholder-root {
  width: 100%;
}

.page-placeholder-iframe {
  display: block;
  width: 100%;
  height: 100%;
  min-height: calc(100vh - 140px);
  border: 0;
}

.page-placeholder-empty {
  min-height: 240px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
  text-align: center;
}

.page-placeholder-title {
  color: #1d2129;
  font-size: 24px;
  font-weight: 600;
}

.page-placeholder-path {
  color: #86909c;
  font-size: 14px;
}

.page-placeholder-desc {
  color: #4e5969;
  font-size: 14px;
}
</style>
