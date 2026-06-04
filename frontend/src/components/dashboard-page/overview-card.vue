<template>
  <a-card
    class="dashboard-overview-card"
    :class="`is-${tone}`"
    :bordered="false"
    :body-style="{ padding: bodyPadding }">
    <div class="dashboard-overview-card__body">
      <div class="dashboard-overview-card__top">
        <div class="dashboard-overview-card__title-group">
          <div class="dashboard-overview-card__label">
            {{ title }}
          </div>
          <span v-if="tag" class="dashboard-overview-card__badge">
            {{ tag }}
          </span>
        </div>
      </div>

      <a-statistic
        :value="value"
        :precision="precision"
        :show-group-separator="showGroupSeparator"
        :animation="animation"
        :value-from="valueFrom"
        class="dashboard-overview-card__value">
        <template v-if="$slots.suffix || suffix || unit" #suffix>
          <slot name="suffix">{{ suffix || unit }}</slot>
        </template>
      </a-statistic>

      <div
        v-if="$slots.footer || footer"
        class="dashboard-overview-card__footer"
        :class="footerClass">
        <slot name="footer">{{ footer }}</slot>
      </div>
      <div v-else-if="description" class="dashboard-overview-card__meta">
        {{ description }}
      </div>
    </div>
  </a-card>
</template>

<script setup lang="ts">
type FooterClass =
  | string
  | string[]
  | Record<string, boolean>
  | Record<string, string>

interface OverviewCardProps {
  title: string
  tag?: string
  value?: number
  tone?: string
  description?: string
  footer?: string
  footerClass?: FooterClass
  suffix?: string
  unit?: string
  precision?: number
  showGroupSeparator?: boolean
  animation?: boolean
  valueFrom?: number
  bodyPadding?: string
}

withDefaults(defineProps<OverviewCardProps>(), {
  tag: '',
  value: 0,
  tone: 'blue',
  description: '',
  footer: '',
  footerClass: '',
  suffix: '',
  unit: '',
  precision: 0,
  showGroupSeparator: true,
  animation: true,
  valueFrom: 0,
  bodyPadding: '14px 18px 14px',
})
</script>

<style scoped>
.dashboard-overview-card {
  position: relative;
  background: linear-gradient(180deg, #3861fb0d, #3861fb03 52%, #fff), #fff;
  border: 1px solid #e8ecf3;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px #0f235f0a;
  transition:
    border-color 0.2s ease,
    box-shadow 0.2s ease,
    transform 0.2s ease;
}

:deep(.dashboard-overview-card > .arco-card-body) {
  position: relative;
  z-index: 1;
}

.dashboard-overview-card:hover {
  border-color: #d5def2;
  box-shadow: 0 6px 16px rgba(15, 35, 95, 0.08);
  transform: translateY(-1px);
}

.dashboard-overview-card__body {
  position: relative;
  z-index: 1;
  display: flex;
  min-height: 82px;
  flex-direction: column;
  justify-content: space-between;
  gap: 10px;
}

.dashboard-overview-card__top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.dashboard-overview-card__title-group {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
}

.dashboard-overview-card__label {
  color: #1f2329;
  font-size: 14px;
  font-weight: 600;
  line-height: 20px;
  min-width: 0;
}

.dashboard-overview-card__badge {
  display: inline-flex;
  align-items: center;
  height: 20px;
  padding: 0 8px;
  border-radius: 999px;
  background: rgba(56, 97, 251, 0.08);
  color: #3861fb;
  font-size: 12px;
  font-weight: 600;
  line-height: 20px;
  white-space: nowrap;
}

.dashboard-overview-card__value {
  margin-top: 2px;
}

.dashboard-overview-card__value :deep(.arco-statistic-content) {
  display: flex;
  align-items: baseline;
  gap: 2px;
}

.dashboard-overview-card__value :deep(.arco-statistic-value),
.dashboard-overview-card__value :deep(.arco-statistic-value-decimal),
.dashboard-overview-card__value :deep(.arco-statistic-value-integer),
.dashboard-overview-card__value :deep(.arco-statistic-value-separator),
.dashboard-overview-card__value :deep(.arco-statistic-value-suffix),
.dashboard-overview-card__value :deep(.arco-statistic-content-suffix) {
  color: #1f2430;
  font-size: 24px;
  line-height: 1.15;
  font-weight: 700;
  letter-spacing: 0.2px;
}

.dashboard-overview-card__value :deep(.arco-statistic-content-suffix) {
  font-size: 14px;
  color: #4e5969;
}

.dashboard-overview-card__meta,
.dashboard-overview-card__footer {
  color: #86909c;
  font-size: 12px;
  line-height: 18px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.dashboard-overview-card__footer.up {
  color: var(--success);
}

.dashboard-overview-card__footer.down {
  color: var(--danger);
}

@media (max-width: 768px) {
  .dashboard-overview-card__value :deep(.arco-statistic-value),
  .dashboard-overview-card__value :deep(.arco-statistic-value-decimal),
  .dashboard-overview-card__value :deep(.arco-statistic-value-integer),
  .dashboard-overview-card__value :deep(.arco-statistic-value-separator),
  .dashboard-overview-card__value :deep(.arco-statistic-value-suffix),
  .dashboard-overview-card__value :deep(.arco-statistic-content-suffix) {
    font-size: 18px;
  }

  .dashboard-overview-card__value :deep(.arco-statistic-content-suffix) {
    font-size: 12px;
  }
}
</style>
