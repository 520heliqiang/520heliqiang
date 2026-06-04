<template>
  <section class="dashboard-top-panel">
    <div class="dashboard-top-panel__head">
      <div class="dashboard-top-panel__main">
        <slot name="head-left">
          <div v-if="title || description">
            <CustomTitle v-if="title" :title="title" />
            <div v-if="description" class="dashboard-top-panel__description">
              {{ description }}
            </div>
          </div>
        </slot>
      </div>

      <div v-if="$slots.actions" class="dashboard-top-panel__actions">
        <slot name="actions" />
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import CustomTitle from '@/components/custom-title/index.vue'

interface TopPanelProps {
  title?: string
  description?: string
}

withDefaults(defineProps<TopPanelProps>(), {
  title: '',
  description: '',
})
</script>

<style scoped>
.dashboard-top-panel {
  border: 1px solid #edf0f3;
  border-radius: 16px;
  background:
    radial-gradient(
      circle at top right,
      rgba(22, 93, 255, 0.08),
      transparent 32%
    ),
    linear-gradient(180deg, #ffffff 0%, #fbfcff 100%);
  padding: 18px 20px;
  box-shadow: 0 8px 20px rgba(15, 35, 95, 0.05);
}

.dashboard-top-panel__head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  min-height: 40px;
}

.dashboard-top-panel__main {
  min-width: 0;
  flex: 1;
}

.dashboard-top-panel__description {
  margin-top: 8px;
  color: #86909c;
  font-size: 13px;
  line-height: 20px;
}

.dashboard-top-panel__actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 12px;
  flex-wrap: wrap;
}

@media (max-width: 960px) {
  .dashboard-top-panel__head {
    flex-direction: column;
    align-items: flex-start;
  }

  .dashboard-top-panel__actions {
    width: 100%;
    justify-content: flex-start;
  }
}
</style>
