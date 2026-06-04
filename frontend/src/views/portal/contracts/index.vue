<template>
  <DashboardPageRoot>
    <div class="contracts-page">
      <section class="page-section">
        <DashboardFilterPanel
          v-model="filterModel"
          title="筛选条件"
          description="根据合同状态和关键字快速定位目标合同"
          :fields="filterFields"
          :default-value="defaultFilters"
          @search="applyFilter"
          @reset="resetFilter">
          <template #field-keyword="{ modelValue, updateValue }">
            <a-input
              :model-value="modelValue"
              placeholder="搜索作品名称、合同编号…"
              allow-clear
              @input="updateValue"
              @keyup.enter="applyFilter" />
          </template>
        </DashboardFilterPanel>
      </section>

      <section class="page-section">
        <DashboardSectionCard
          :title="isScriptwriter ? '我的合同' : '合同管理'"
          description="管理您的所有签约合同，查看合同详情与状态">
          <div class="kpi-grid">
            <DashboardOverviewCard
              v-for="card in overviewCards"
              :key="card.title"
              :title="card.title"
              :value="card.value"
              :tone="card.tone"
              :show-group-separator="false"
              :description="card.description" />
          </div>
        </DashboardSectionCard>
      </section>

      <section class="page-section">
        <DashboardSectionCard title="合同列表">
          <!-- 加载中 -->
          <div v-if="loading" class="loading-wrap">
            <a-spin :loading="true" tip="加载中…" />
          </div>

          <template v-else>
            <a-table
              :data="data?.records || []"
              :bordered="true"
              :pagination="false"
              :row-class="getContractRowClass">
              <template #columns>
                <a-table-column title="作品名称 / 合同编号" :width="260">
                  <template #cell="{ record }">
                    <div>
                      <div class="drama-name">
                        {{ record.dramaTitle || '—' }}
                      </div>
                      <div class="contract-no">{{ record.contractNo }}</div>
                    </div>
                  </template>
                </a-table-column>

                <a-table-column title="授权方式" :width="150">
                  <template #cell="{ record }">
                    <div class="auth-col">
                      <div v-if="record.authType">
                        {{ authTypeLabel(record.authType) }}
                      </div>
                      <div v-else class="text-placeholder">—</div>
                    </div>
                  </template>
                </a-table-column>

                <a-table-column title="合同有效期" :width="220">
                  <template #cell="{ record }">
                    <div class="validity-col">
                      <template v-if="record.startDate && record.endDate">
                        <div>{{ record.startDate }} ~ {{ record.endDate }}</div>
                        <div
                          v-if="remainDays(record.endDate) > 0"
                          class="remain-days">
                          剩余 {{ remainDays(record.endDate) }} 天
                        </div>
                        <div v-else class="expired-hint">
                          已于 {{ record.endDate }} 到期
                        </div>
                      </template>
                      <span v-else class="no-date">—</span>
                    </div>
                  </template>
                </a-table-column>

                <a-table-column title="合同金额" :width="150">
                  <template #cell="{ record }">
                    <div class="amt-col">
                      {{
                        record.contractAmount != null
                          ? fmt(record.contractAmount)
                          : '待定'
                      }}
                    </div>
                  </template>
                </a-table-column>

                <a-table-column title="状态" :width="130">
                  <template #cell="{ record }">
                    <span
                      class="s-pill"
                      :class="statusClass(statusGroup(record.contractStatus))">
                      {{ statusLabel(statusGroup(record.contractStatus)) }}
                    </span>
                  </template>
                </a-table-column>

                <a-table-column title="操作" :width="180" fixed="right">
                  <template #cell="{ record }">
                    <div class="act-col">
                      <a-link
                        :hoverable="false"
                        v-if="
                          ['pending_sign_a', 'pending_sign'].includes(
                            record.contractStatus,
                          )
                        "
                        type="primary"
                        size="mini"
                        @click="
                          $router.push(`/portal/contracts/${record.contractId}`)
                        ">
                        立即签署
                      </a-link>
                      <a-link
                        :hoverable="false"
                        @click="
                          $router.push(`/portal/contracts/${record.contractId}`)
                        ">
                        查看详情
                      </a-link>
                    </div>
                  </template>
                </a-table-column>
              </template>

              <template #empty>
                <div class="empty-wrap">
                  <div style="font-size: 36px">📄</div>
                  <div class="empty-title">暂无合同记录</div>
                  <div class="empty-sub">
                    合同由平台发起，审核通过后将在此显示
                  </div>
                </div>
              </template>
            </a-table>

            <!-- 底部：统计 + 分页 -->
            <div v-if="data?.records?.length" class="list-footer">
              <span
                >共 <strong>{{ data.total }}</strong> 份合同</span
              >
              <a-pagination
                v-model:current="currentPage"
                :total="data.total"
                :page-size="pageSize"
                :show-page-size="false"
                :show-jumper="true"
                size="small"
                @change="changePage" />
            </div>
          </template>
        </DashboardSectionCard>
      </section>
    </div>
  </DashboardPageRoot>
</template>

<script setup lang="ts">
import { computed, ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { listContracts } from '@/api/contract'
import { useUserStore } from '@/store/modules/user'
import DashboardFilterPanelRaw from '@/components/dashboard-page/filter-panel.vue'
import DashboardOverviewCardRaw from '@/components/dashboard-page/overview-card.vue'
import DashboardPageRootRaw from '@/components/dashboard-page/root.vue'
import DashboardSectionCardRaw from '@/components/dashboard-page/section-card.vue'
import type { ContractListResult } from '@/types'
import dayjs from 'dayjs'

const DashboardFilterPanel = DashboardFilterPanelRaw as any
const DashboardOverviewCard = DashboardOverviewCardRaw as any
const DashboardPageRoot = DashboardPageRootRaw as any
const DashboardSectionCard = DashboardSectionCardRaw as any

const userStore = useUserStore()
const isScriptwriter = computed(
  () => userStore.userInfo?.memberType === 'scriptwriter',
)

const loading = ref(true)
const data = ref<ContractListResult | null>(null)
const keyword = ref('')
const filterStatus = ref('')
const currentPage = ref(1)
const pageSize = 10

const filterModel = ref({ keyword: '', contractStatus: '' })
const defaultFilters = { keyword: '', contractStatus: '' }
const overviewCards = computed(() => [
  {
    title: '合同总数',
    value: data.value?.kpiTotal ?? 0,
    tone: 'blue',
    description: '累计签约合同',
  },
  {
    title: '生效中',
    value: data.value?.active ?? 0,
    tone: 'green',
    description: '合同有效期内',
  },
  {
    title: '待签署',
    value: data.value?.pendingSign ?? 0,
    tone: 'orange',
    description: '等待您签署确认',
  },
  {
    title: '已到期',
    value: data.value?.expired ?? 0,
    tone: 'gray',
    description: '合同期限已届满',
  },
])

const filterFields = [
  { key: 'keyword', label: '关键字', type: 'slot' },
  {
    key: 'contractStatus',
    label: '合同状态',
    type: 'select',
    placeholder: '全部状态',
    options: [
      { label: '签约申请中', value: 'applying' },
      { label: '签约完成', value: 'completed' },
      { label: '终止签约', value: 'terminated' },
    ],
  },
]

const route = useRoute()

async function fetchList(page = currentPage.value) {
  loading.value = true
  try {
    data.value = await listContracts({
      page,
      size: pageSize,
      keyword: keyword.value || undefined,
      contractStatus: filterStatus.value || undefined,
    })
    currentPage.value = page
  } catch {
    // ignore — empty state will show
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  if (route.query.contractStatus) {
    filterStatus.value = normalizeFilterStatus(
      route.query.contractStatus as string,
    )
  }
  filterModel.value.keyword = keyword.value
  filterModel.value.contractStatus = filterStatus.value
  await fetchList(1)
})

function applyFilter() {
  keyword.value = filterModel.value.keyword || ''
  filterStatus.value = filterModel.value.contractStatus || ''
  fetchList(1)
}

function resetFilter() {
  filterModel.value = { ...defaultFilters }
  keyword.value = ''
  filterStatus.value = ''
  fetchList(1)
}

function changePage(page: number) {
  fetchList(page)
}

function remainDays(endDate: string): number {
  return dayjs(endDate).diff(dayjs().startOf('day'), 'day')
}

function getContractRowClass(record: any) {
  return ['pending_sign_a', 'pending_sign_b', 'pending_sign'].includes(
    record.contractStatus,
  )
    ? 'row-pending'
    : ''
}

function fmt(n: number) {
  return Number(n).toLocaleString('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  })
}

const authTypeMap: Record<string, string> = {
  exclusive: '独家授权',
  non_exclusive: '非独家',
  buyout: '买断版权',
  joint: '联合开发',
}
function authTypeLabel(s: string) {
  return authTypeMap[s] ?? s
}

const statusMap: Record<string, { label: string; cls: string }> = {
  applying: { label: '签约申请中', cls: 'sp-blue' },
  completed: { label: '签约完成', cls: 'sp-green' },
  terminated: { label: '终止签约', cls: 'sp-red' },
}
function statusLabel(s: string) {
  return statusMap[s]?.label ?? s
}
function statusClass(s: string) {
  return statusMap[s]?.cls ?? ''
}

function statusGroup(s: string) {
  if (
    [
      'pending_confirm_a',
      'pending_confirm_b',
      'pending_review',
      'pending_sign_a',
      'pending_sign_b',
      'pending_sign',
    ].includes(s)
  ) {
    return 'applying'
  }
  if (['active', 'expired'].includes(s)) {
    return 'completed'
  }
  if (s === 'rejected') {
    return 'terminated'
  }
  return s
}

function normalizeFilterStatus(s: string) {
  return ['applying', 'completed', 'terminated'].includes(s)
    ? s
    : statusGroup(s)
}
</script>

<style scoped>
.contracts-page {
  font-family:
    -apple-system, BlinkMacSystemFont, 'PingFang SC', 'Noto Sans SC', sans-serif;
  font-size: 14px;
  color: #1d2129;
  padding: 0;
}

.page-section {
  margin-top: 16px;
}

/* KPI */
.kpi-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
  margin-bottom: 16px;
}

/* Loading */
.loading-wrap {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 200px;
}

/* 字段样式 */
.drama-name {
  font-size: 13px;
  font-weight: 600;
  color: #1d2129;
}
.contract-no {
  font-size: 11px;
  color: #86909c;
  margin-top: 2px;
  font-family: monospace;
}

.auth-col {
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.validity-col {
  font-size: 12px;
  line-height: 1.6;
}
.remain-days {
  font-size: 11px;
  color: #86909c;
  margin-top: 1px;
}
.expired-hint {
  font-size: 11px;
  color: #c9cdd4;
  margin-top: 1px;
}
.no-date {
  color: #c9cdd4;
}
.amt-col {
  font-size: 14px;
  font-weight: 700;
  color: #1d2129;
}

/* Status pills */
.s-pill {
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 3px;
  border: 1px solid;
  font-weight: 500;
  white-space: nowrap;
  display: inline-block;
}
.sp-gray {
  background: #fafafa;
  color: #86909c;
  border-color: #d9d9d9;
}
.sp-blue {
  background: #e8f3ff;
  color: #165dff;
  border-color: #bedaff;
}
.sp-orange {
  background: #fffbe6;
  color: #ff7d00;
  border-color: #ffd591;
}
.sp-green {
  background: #f0fff7;
  color: #00b42a;
  border-color: #00b42a;
}
.sp-red {
  background: #ffece8;
  color: #f53f3f;
  border-color: #ffb0ad;
}

/* 操作按钮 */
.act-col {
  display: flex;
  align-items: center;
  gap: 6px;
}

/* 底部统计 + 分页 */
.list-footer {
  padding: 12px 16px;
  background: #fafafa;
  font-size: 12px;
  color: #86909c;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-top: 1px solid #f0f0f0;
}

/* 空状态 */
.empty-wrap {
  padding: 60px 0;
  text-align: center;
}
.empty-title {
  font-size: 15px;
  font-weight: 600;
  color: #1d2129;
  margin-top: 8px;
}
.empty-sub {
  font-size: 13px;
  color: #86909c;
  margin-top: 4px;
}
</style>
