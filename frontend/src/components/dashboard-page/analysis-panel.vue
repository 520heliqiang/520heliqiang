<template>
  <section class="dashboard-analysis-panel" :class="panelClassName">
    <div class="dashboard-analysis-panel__head">
      <div>
        <div class="dashboard-analysis-panel__title">{{ title }}</div>
        <div v-if="description" class="dashboard-analysis-panel__caption">
          {{ description }}
        </div>
      </div>
      <slot name="head-extra" />
    </div>

    <div
      v-if="$slots['toolbar-left'] || $slots['toolbar-right']"
      class="dashboard-analysis-panel__toolbar">
      <div class="dashboard-analysis-panel__toolbar-left">
        <slot name="toolbar-left" />
      </div>
      <div class="dashboard-analysis-panel__toolbar-right">
        <slot name="toolbar-right" />
      </div>
    </div>

    <div class="dashboard-analysis-panel__body">
      <slot />
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed } from 'vue'

interface AnalysisPanelProps {
  title: string
  description?: string
  secondary?: boolean
}

const props = withDefaults(defineProps<AnalysisPanelProps>(), {
  description: '',
  secondary: false,
})

const panelClassName = computed(() => {
  return props.secondary ? 'dashboard-analysis-panel--secondary' : ''
})
</script>

<style scoped>
.dashboard-analysis-panel {
  height: 100%;
  border: 1px solid #eef1f4;
  border-radius: 14px;
  background: linear-gradient(180deg, #ffffff 0%, #fcfcfd 100%);
  padding: 18px 20px 16px;
  box-shadow: 0 8px 20px rgba(15, 35, 95, 0.05);
}

.dashboard-analysis-panel--secondary {
  background: linear-gradient(180deg, #ffffff 0%, #fafbfd 100%);
}

.dashboard-analysis-panel__head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.dashboard-analysis-panel__title {
  color: #1d2129;
  font-size: 16px;
  font-weight: 600;
}

.dashboard-analysis-panel__caption {
  margin-top: 6px;
  color: #86909c;
  font-size: 12px;
  line-height: 20px;
}

.dashboard-analysis-panel__toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  min-height: 32px;
  margin-top: 12px;
  border-radius: 10px;
  background: #f7f8fa;
  padding: 10px 12px;
  color: #86909c;
  font-size: 12px;
}

.dashboard-analysis-panel__toolbar-left,
.dashboard-analysis-panel__toolbar-right {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.dashboard-analysis-panel__body {
  margin-top: 18px;
}

@media (max-width: 960px) {
  .dashboard-analysis-panel__head,
  .dashboard-analysis-panel__toolbar {
    flex-direction: column;
    align-items: flex-start;
  }

  .dashboard-analysis-panel__toolbar-left,
  .dashboard-analysis-panel__toolbar-right {
    width: 100%;
    justify-content: flex-start;
  }
}
</style>
