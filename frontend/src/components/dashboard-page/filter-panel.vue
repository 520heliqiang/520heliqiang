<template>
  <a-card
    :bordered="false"
    class="dashboard-filter-panel"
    :body-style="{ padding: '18px 20px' }">
    <div class="dashboard-filter-panel__head">
      <div>
        <CustomTitle :title="title" />
        <div v-if="description" class="dashboard-filter-panel__description">
          {{ description }}
        </div>
      </div>
      <slot name="header-extra" />
    </div>

    <div class="dashboard-filter-panel__shell">
      <a-row :gutter="16">
        <a-col
          v-for="item in visibleFields"
          :key="item.key"
          :xxl="6"
          :xl="8"
          :lg="8"
          :md="12"
          :sm="12"
          :xs="24"
          class="dashboard-filter-panel__col">
          <div class="dashboard-filter-panel__label">{{ item.label }}</div>

          <slot
            :name="`field-${item.key}`"
            :field="item"
            :model-value="modelValue[item.key]"
            :update-value="getFieldUpdater(item.key)">
            <a-select
              v-if="item.type === 'select'"
              :model-value="getSelectValue(item.key)"
              :multiple="item.multiple"
              :allow-clear="item.allowClear !== false"
              :placeholder="item.placeholder"
              @change="updateField(item.key, $event)">
              <a-option
                v-for="option in item.options || []"
                :key="String(option.value)"
                :value="option.value">
                {{ option.label }}
              </a-option>
            </a-select>

            <a-input
              v-else
              :model-value="getInputValue(item.key)"
              :allow-clear="item.allowClear !== false"
              :placeholder="item.placeholder"
              @input="updateField(item.key, $event)" />
          </slot>
        </a-col>
      </a-row>
    </div>

    <div class="dashboard-filter-panel__foot">
      <div></div>
      <div class="dashboard-filter-panel__actions">
        <a-button
          type="primary"
          :loading="searchLoading"
          @click="$emit('search')">
          <template #icon>
            <icon-search />
          </template>
          查询
        </a-button>
        <a-button :loading="resetLoading" @click="handleReset">
          <template #icon>
            <icon-refresh />
          </template>
          重置
        </a-button>
        <a-link v-if="showToggle" @click="isExpanded = !isExpanded">
          {{ isExpanded ? '收起' : '展开' }}
          <template #icon>
            <icon-up v-if="isExpanded" />
            <icon-down v-else />
          </template>
        </a-link>
      </div>
    </div>
  </a-card>
</template>

<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import {
  IconDown,
  IconRefresh,
  IconSearch,
  IconUp,
} from '@arco-design/web-vue/es/icon'
import CustomTitle from '@/components/custom-title/index.vue'

interface FilterOption {
  label: string
  value: string | number | boolean | Record<string, unknown>
}

interface FilterField {
  key: string
  label: string
  type?: string
  multiple?: boolean
  allowClear?: boolean
  placeholder?: string
  options?: FilterOption[]
}

type FilterModel = Record<string, unknown>
type SelectValue =
  | string
  | number
  | boolean
  | Record<string, unknown>
  | Array<string | number | boolean | Record<string, unknown>>

interface FilterPanelProps {
  title: string
  description?: string
  fields?: FilterField[]
  modelValue: FilterModel
  defaultValue: FilterModel
  searchLoading?: boolean
  resetLoading?: boolean
}

const props = withDefaults(defineProps<FilterPanelProps>(), {
  description: '',
  fields: () => [],
  searchLoading: false,
  resetLoading: false,
})

const emit = defineEmits<{
  (e: 'update:modelValue', value: FilterModel): void
  (e: 'search'): void
  (e: 'reset'): void
}>()

const viewportWidth = ref(
  typeof window === 'undefined' ? 1440 : window.innerWidth,
)
const isExpanded = ref(false)

const handleResize = () => {
  viewportWidth.value = window.innerWidth
}

const collapsedCount = computed(() => {
  if (viewportWidth.value >= 1680) {
    return 4
  }

  if (viewportWidth.value >= 1200) {
    return 3
  }

  return 2
})

const showToggle = computed(() => props.fields.length > collapsedCount.value)

const visibleFields = computed(() => {
  if (isExpanded.value) {
    return props.fields
  }

  return props.fields.slice(0, collapsedCount.value)
})

const cloneValue = (value: FilterModel): FilterModel => {
  if (typeof structuredClone === 'function') {
    return structuredClone(value)
  }

  return JSON.parse(JSON.stringify(value)) as FilterModel
}

const updateField = (key: string, value: unknown) => {
  emit('update:modelValue', {
    ...props.modelValue,
    [key]: value,
  })
}

const getFieldUpdater = (key: string) => {
  return (value: unknown) => updateField(key, value)
}

const getSelectValue = (key: string): SelectValue | undefined => {
  return props.modelValue[key] as SelectValue | undefined
}

const getInputValue = (key: string): string => {
  const value = props.modelValue[key]
  return typeof value === 'string' ? value : ''
}

const handleReset = () => {
  emit('update:modelValue', cloneValue(props.defaultValue))
  emit('reset')
}

onMounted(() => {
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.dashboard-filter-panel {
  border: 1px solid #edf0f3;
  border-radius: 14px;
  box-shadow: 0 8px 20px rgba(15, 35, 95, 0.05);
}

.dashboard-filter-panel__head,
.dashboard-filter-panel__foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.dashboard-filter-panel__description {
  margin-top: 8px;
  color: #86909c;
  font-size: 13px;
  line-height: 20px;
}

.dashboard-filter-panel__shell {
  margin-top: 16px;
  border-radius: 12px;
  padding: 16px 16px 0;
  background: linear-gradient(180deg, #fbfcff 0%, #f7f9fd 100%);
  border: 1px solid #eef2f7;
}

.dashboard-filter-panel__col {
  margin-bottom: 16px;
}

.dashboard-filter-panel__label {
  margin-bottom: 8px;
  color: #4e5969;
  font-size: 13px;
  line-height: 20px;
}

.dashboard-filter-panel__foot {
  margin-top: 16px;
}

.dashboard-filter-panel__actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

@media (max-width: 960px) {
  .dashboard-filter-panel__head,
  .dashboard-filter-panel__foot {
    flex-direction: column;
    align-items: flex-start;
  }

  .dashboard-filter-panel__actions {
    width: 100%;
    justify-content: flex-start;
  }
}
</style>
