<template>
  <a-config-provider :locale="zhCN">
    <RouterView v-slot="{ Component, route }">
      <Transition name="page" mode="out-in">
        <component :is="Component" :key="route.matched[0]?.path ?? route.path" />
      </Transition>
    </RouterView>
  </a-config-provider>
</template>

<script setup lang="ts">
import zhCN from '@arco-design/web-vue/es/locale/lang/zh-cn'
</script>

<style>
/* ── 页面切换过渡 ── */
.page-leave-active {
  transition: opacity 0.2s ease, transform 0.2s ease;
}
.page-enter-active {
  transition: opacity 0.28s ease, transform 0.28s ease;
}
.page-leave-to {
  opacity: 0;
  transform: translateY(-6px) scale(0.99);
}
.page-enter-from {
  opacity: 0;
  transform: translateY(10px) scale(0.99);
}
</style>
