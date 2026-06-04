<template>
  <a-card
    :bordered="false"
    class="dashboard-section-card"
    :body-style="{ padding: bodyPadding }">
    <div class="dashboard-section-card__head">
      <div>
        <CustomTitle :title="title" />
        <div v-if="description" class="dashboard-section-card__description">
          {{ description }}
        </div>
      </div>
      <slot name="extra" />
    </div>

    <div class="dashboard-section-card__body">
      <slot />
    </div>
  </a-card>
</template>

<script setup lang="ts">
import CustomTitle from '@/components/custom-title/index.vue'

interface SectionCardProps {
  title: string
  description?: string
  bodyPadding?: string
}

withDefaults(defineProps<SectionCardProps>(), {
  description: '',
  bodyPadding: '18px 20px 20px',
})
</script>

<style scoped>
.dashboard-section-card {
  border: 1px solid #edf0f3;
  border-radius: 14px;
  box-shadow: 0 8px 20px rgba(15, 35, 95, 0.05);
}

.dashboard-section-card__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.dashboard-section-card__description {
  margin-top: 8px;
  color: #86909c;
  font-size: 13px;
  line-height: 20px;
}

.dashboard-section-card__body {
  margin-top: 16px;
}

@media (max-width: 960px) {
  .dashboard-section-card__head {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
