<template>
  <PagePlaceholder>
    <div class="dashboard-page-root">
      <slot />
    </div>
  </PagePlaceholder>
</template>

<script setup lang="ts">
import PagePlaceholder from '@/components/page-placeholder/index.vue'
</script>

<style scoped>
.dashboard-page-root {
  margin: -8px;
  padding: 8px;
}

@media (max-width: 640px) {
  .dashboard-page-root {
    margin: -6px;
    padding: 6px;
  }
}
</style>
