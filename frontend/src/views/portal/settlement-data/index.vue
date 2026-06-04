<template>
  <DashboardPageRoot>
    <div class="dc-page">
      <template v-if="viewMode === 'list'">
        <section class="page-section">
          <DashboardFilterPanel
            v-model="filterModel"
            title="筛选条件"
            :fields="filterFields"
            :default-value="defaultFilters"
            :search-loading="loading"
            :reset-loading="loading"
            @search="handleQuery"
            @reset="handleReset">
            <template #field-dateRange="{ modelValue, updateValue }">
              <a-range-picker
                :model-value="modelValue"
                value-format="YYYY-MM-DD"
                class="dc-range-picker"
                allow-clear
                @change="updateValue" />
            </template>

            <template #field-keyword="{ modelValue, updateValue }">
              <a-input
                :model-value="modelValue"
                placeholder="搜索作品名称"
                allow-clear
                @input="updateValue"
                @keyup.enter="handleQuery" />
            </template>
          </DashboardFilterPanel>
        </section>

        <section class="page-section">
          <DashboardSectionCard title="结算概览" body-padding="18px 20px 20px">
            <div class="dc-kpi-grid">
              <DashboardOverviewCard
                v-for="card in overviewCards"
                :key="card.title"
                :title="card.title"
                :value="card.value"
                :tone="card.tone"
                :precision="2"
                :footer="card.footer"
                :footer-class="card.footerClass" />
            </div>
          </DashboardSectionCard>
        </section>

        <section class="page-section">
          <DashboardSectionCard title="收入明细" body-padding="18px 20px 16px">
            <template #extra>
              <a-space>
                <a-button :disabled="!total" @click="handleExport">
                  导出报表
                </a-button>
              </a-space>
            </template>

            <a-alert class="dc-tip-row" type="info" show-icon>
              该页面展示作品截止前一日扣除保底金额的预估分成金额，点击查看详情可继续查看每日数据。
            </a-alert>

            <a-table
              class="dc-table-arco"
              :data="records"
              :loading="loading"
              :bordered="true"
              :pagination="false"
              :scroll="{ x: 1360 }"
              row-key="projectId">
              <template #columns>
                <a-table-column title="作品名称" :width="260">
                  <template #cell="{ record }">
                    <div class="cell-work">
                      <div class="cw-title">{{ record.workName || '—' }}</div>
                      <div class="cw-sub">
                        项目ID {{ record.projectId || '—' }}
                      </div>
                    </div>
                  </template>
                </a-table-column>

                <a-table-column title="作品类型" :width="120" align="center">
                  <template #cell="{ record }">
                    <a-tag
                      :color="
                        record.workType === '剧本' ? 'purple' : 'arcoblue'
                      "
                      bordered>
                      {{ record.workType || '—' }}
                    </a-tag>
                  </template>
                </a-table-column>

                <a-table-column
                  title="上架日期"
                  data-index="launchDate"
                  :width="140">
                  <template #cell="{ record }">
                    {{ record.launchDate || '—' }}
                  </template>
                </a-table-column>

                <a-table-column title="保底金额" :width="160" align="right">
                  <template #cell="{ record }">
                    {{ moneyText(record.totalGuaranteeAmount) }}
                  </template>
                </a-table-column>

                <a-table-column
                  title="小程序累计分成金额"
                  :width="190"
                  align="right">
                  <template #cell="{ record }">
                    {{ moneyText(record.miniProgramShare) }}
                  </template>
                </a-table-column>

                <a-table-column
                  title="端原生累计分成金额"
                  :width="190"
                  align="right">
                  <template #cell="{ record }">
                    {{ moneyText(record.nativeShare) }}
                  </template>
                </a-table-column>

                <a-table-column
                  title="拼多多累计分成金额"
                  :width="190"
                  align="right">
                  <template #cell="{ record }">
                    {{ moneyText(record.pddShare) }}
                  </template>
                </a-table-column>

                <a-table-column
                  title="累计分成金额汇总"
                  :width="190"
                  align="right">
                  <template #cell="{ record }">
                    {{ moneyText(record.totalShare) }}
                  </template>
                </a-table-column>

                <a-table-column title="操作" :width="120" fixed="right">
                  <template #cell="{ record }">
                    <a-button type="text" @click="openDetail(record)">
                      查看详情
                    </a-button>
                  </template>
                </a-table-column>
              </template>

              <template #empty>
                <div class="dc-empty">
                  <div class="dc-empty-icon">📈</div>
                  <div class="dc-empty-title">暂无结算数据</div>
                  <p>当前筛选条件下没有可展示的作品分成记录。</p>
                </div>
              </template>
            </a-table>

            <div v-if="total > 0" class="tbl-footer">
              <a-pagination
                :current="currentPage"
                :total="total"
                :page-size="PAGE_SIZE"
                :show-page-size="false"
                show-total
                @change="changePage" />
            </div>
          </DashboardSectionCard>
        </section>
      </template>

      <template v-else>
        <section class="page-section">
          <DashboardSectionCard
            title="按日数据明细"
            :description="detailSubTitle"
            body-padding="18px 20px 16px">
            <template #extra>
              <a-button @click="backToList">返回列表</a-button>
            </template>

            <a-table
              class="detail-table-arco"
              :data="detailRows"
              :loading="detailLoading"
              :bordered="true"
              :pagination="false"
              :scroll="{ x: 980 }"
              row-key="statDate">
              <template #columns>
                <a-table-column title="日期" :width="180">
                  <template #cell="{ record }">
                    <span class="mono">{{ record.statDate }}</span>
                  </template>
                </a-table-column>
                <a-table-column
                  title="小程序累计分成金额"
                  :width="190"
                  align="right">
                  <template #cell="{ record }">
                    {{ moneyText(record.miniProgramShare) }}
                  </template>
                </a-table-column>
                <a-table-column
                  title="端原生累计分成金额"
                  :width="190"
                  align="right">
                  <template #cell="{ record }">
                    {{ moneyText(record.nativeShare) }}
                  </template>
                </a-table-column>
                <a-table-column
                  title="拼多多累计分成金额"
                  :width="190"
                  align="right">
                  <template #cell="{ record }">
                    {{ moneyText(record.pddShare) }}
                  </template>
                </a-table-column>
                <a-table-column
                  title="累计分成金额汇总"
                  :width="190"
                  align="right">
                  <template #cell="{ record }">
                    <span
                      class="amount"
                      :class="Number(record.totalShare || 0) >= 0 ? 'green' : 'red'">{{
                      moneyText(record.totalShare)
                    }}</span>
                  </template>
                </a-table-column>
              </template>

              <template #empty>
                <div class="dc-empty">
                  <div class="dc-empty-icon">📄</div>
                  <div class="dc-empty-title">暂无按日明细</div>
                  <p>当前筛选条件下没有可展示的按日分成记录。</p>
                </div>
              </template>
            </a-table>

            <a-card
              v-if="detailRows.length && !detailLoading"
              class="detail-summary-card"
              :bordered="true">
              <a-space size="large" wrap>
                <div class="summary-item">
                  <span class="summary-label">小程序合计</span>
                  <span class="summary-value">{{
                    moneyText(detailTotals.miniProgramShare)
                  }}</span>
                </div>
                <div class="summary-item">
                  <span class="summary-label">端原生合计</span>
                  <span class="summary-value">{{
                    moneyText(detailTotals.nativeShare)
                  }}</span>
                </div>
                <div class="summary-item">
                  <span class="summary-label">拼多多合计</span>
                  <span class="summary-value">{{
                    moneyText(detailTotals.pddShare)
                  }}</span>
                </div>
                <div class="summary-item total">
                  <span class="summary-label">累计合计</span>
                  <span
                    class="summary-value"
                    :class="Number(detailTotals.totalShare || 0) >= 0 ? 'positive' : 'negative'">{{
                    moneyText(detailTotals.totalShare)
                  }}</span>
                </div>
              </a-space>
            </a-card>

            <div v-if="detailTotal > 0 && !detailLoading" class="tbl-footer">
              <a-pagination
                :current="detailCurrentPage"
                :total="detailTotal"
                :page-size="DETAIL_PAGE_SIZE"
                :show-page-size="false"
                show-total
                @change="changeDetailPage" />
            </div>
          </DashboardSectionCard>
        </section>
      </template>
    </div>
  </DashboardPageRoot>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { Message } from '@arco-design/web-vue'
import { useRoute, useRouter } from 'vue-router'
import {
  getProducerSettlementDataCenter,
  getProducerSettlementDataCenterDetail,
  getScriptwriterSettlementDataCenter,
  getScriptwriterSettlementDataCenterDetail,
} from '@/api/settlement'
import DashboardFilterPanelRaw from '@/components/dashboard-page/filter-panel.vue'
import DashboardOverviewCardRaw from '@/components/dashboard-page/overview-card.vue'
import DashboardPageRootRaw from '@/components/dashboard-page/root.vue'
import DashboardSectionCardRaw from '@/components/dashboard-page/section-card.vue'
import { useUserStore } from '@/store/modules/user'
import type {
  SettlementDataCenterDetailItem,
  SettlementDataCenterDetailPageResult,
  SettlementDataCenterItem,
  SettlementDataCenterPageResult,
  SettlementDataCenterSummary,
} from '@/types'

const PAGE_SIZE = 10
const DETAIL_PAGE_SIZE = 20
const EMPTY_SUMMARY: SettlementDataCenterSummary = {
  yesterdayEstimate: 0,
  yesterdayDate: '',
  yesterdayTrend: 0,
  monthEstimate: 0,
  monthLabel: '',
  monthTrend: 0,
  totalEstimate: 0,
  totalCount: 0,
}

const DashboardFilterPanel = DashboardFilterPanelRaw as any
const DashboardOverviewCard = DashboardOverviewCardRaw as any
const DashboardPageRoot = DashboardPageRootRaw as any
const DashboardSectionCard = DashboardSectionCardRaw as any

const userStore = useUserStore()
const route = useRoute()
const router = useRouter()
const isScriptwriter = computed(
  () => userStore.userInfo?.memberType === 'scriptwriter',
)
const workTypeLabel = computed(() => (isScriptwriter.value ? '剧本' : '短剧'))

const loading = ref(false)
const detailLoading = ref(false)
const currentPage = ref(1)
const total = ref(0)
const records = ref<SettlementDataCenterItem[]>([])
const summary = ref<SettlementDataCenterSummary>({ ...EMPTY_SUMMARY })
const viewMode = ref<'list' | 'detail'>('list')
const selectedItem = ref<SettlementDataCenterItem | null>(null)
const detailRows = ref<SettlementDataCenterDetailItem[]>([])
const detailTotal = ref(0)
const detailCurrentPage = ref(1)
const filterModel = ref<{ dateRange: string[]; keyword: string }>({
  dateRange: [],
  keyword: '',
})
const defaultFilters = {
  dateRange: [] as string[],
  keyword: '',
}
const filterFields = [
  { key: 'dateRange', label: '日期范围', type: 'slot' },
  { key: 'keyword', label: '作品名称', type: 'slot' },
]

const overviewCards = computed(() => [
  {
    title: '昨日预估分成（元）',
    value: Number(summary.value.yesterdayEstimate || 0),
    tone: 'green',
    footer: dayTrendText.value,
    footerClass: trendClass(summary.value.yesterdayTrend)
      ? `trend-${trendClass(summary.value.yesterdayTrend)}`
      : '',
  },
  {
    title: '本月预估分成（元）',
    value: Number(summary.value.monthEstimate || 0),
    tone: 'blue',
    footer: monthTrendText.value,
    footerClass: trendClass(summary.value.monthTrend)
      ? `trend-${trendClass(summary.value.monthTrend)}`
      : '',
  },
  {
    title: '累计预估分成',
    value: Number(summary.value.totalEstimate || 0),
    tone: 'orange',
    footer: monthCompletionText.value,
    footerClass: '',
  },
])

const totalPages = computed(() =>
  Math.max(1, Math.ceil(total.value / PAGE_SIZE)),
)
const detailTotalPages = computed(() =>
  Math.max(1, Math.ceil(detailTotal.value / DETAIL_PAGE_SIZE)),
)

const dayTrendText = computed(() => {
  if (!summary.value.yesterdayDate) return '较昨日 ↑ 0.00%'
  const trend = Number(summary.value.yesterdayTrend || 0)
  return `较昨日 ${trend < 0 ? '↓' : '↑'} ${fmtPercent(Math.abs(trend))}`
})

const monthTrendText = computed(() => {
  if (!summary.value.monthLabel) return '较上月 ↑ 0.00%'
  const trend = Number(summary.value.monthTrend || 0)
  return `较上月 ${trend < 0 ? '↓' : '↑'} ${fmtPercent(Math.abs(trend))}`
})

const monthCompletionText = computed(() => {
  const rate = calcMonthCompletionRate(summary.value.yesterdayDate)
  return `本月完成率 ${fmtPercent(rate)}`
})

const detailSubTitle = computed(() => {
  const name = selectedItem.value?.workName || '—'
  const [dateFrom, dateTo] = getDateRange()
  if (dateFrom && dateTo) return `${name} · ${dateFrom} 至 ${dateTo}`
  if (dateFrom) return `${name} · ${dateFrom} 起`
  if (dateTo) return `${name} · 截止 ${dateTo}`
  return `${name} · 全部日期`
})

const detailTotals = computed(() =>
  detailRows.value.reduce(
    (acc, row) => {
      acc.miniProgramShare += Number(row.miniProgramShare || 0)
      acc.nativeShare += Number(row.nativeShare || 0)
      acc.pddShare += Number(row.pddShare || 0)
      acc.totalShare += Number(row.totalShare || 0)
      return acc
    },
    {
      miniProgramShare: 0,
      nativeShare: 0,
      pddShare: 0,
      totalShare: 0,
    },
  ),
)

onMounted(() => {
  syncFromRoute()
})

watch(
  () => route.fullPath,
  () => {
    syncFromRoute()
  },
)

async function fetchList(page = currentPage.value) {
  loading.value = true
  try {
    const [dateFrom, dateTo] = getDateRange()
    const data = await fetchPageResult({
      page,
      pageSize: PAGE_SIZE,
      keyword: filterModel.value.keyword || undefined,
      dateFrom,
      dateTo,
    })
    records.value = data.records || []
    total.value = data.total || 0
    summary.value = data.summary || { ...EMPTY_SUMMARY }
    currentPage.value = page
  } finally {
    loading.value = false
  }
}

async function syncFromRoute() {
  const queryDateFrom =
    typeof route.query.dateFrom === 'string' ? route.query.dateFrom : ''
  const queryDateTo =
    typeof route.query.dateTo === 'string' ? route.query.dateTo : ''
  const queryKeyword =
    typeof route.query.keyword === 'string' ? route.query.keyword : ''
  filterModel.value = {
    dateRange:
      queryDateFrom || queryDateTo
        ? [queryDateFrom || '', queryDateTo || '']
        : [],
    keyword: queryKeyword,
  }

  const pageFromRoute = Number(route.query.page || 1)
  currentPage.value =
    Number.isFinite(pageFromRoute) && pageFromRoute > 0 ? pageFromRoute : 1

  const projectId =
    typeof route.query.projectId === 'string' ? route.query.projectId : ''
  const workName =
    typeof route.query.workName === 'string' ? route.query.workName : ''
  const workType =
    typeof route.query.workType === 'string'
      ? route.query.workType
      : workTypeLabel.value
  const launchDate =
    typeof route.query.launchDate === 'string' ? route.query.launchDate : ''
  const totalShare = Number(route.query.totalShare || 0)

  if (projectId) {
    viewMode.value = 'detail'
    selectedItem.value = {
      dramaId: route.query.dramaId ? Number(route.query.dramaId) : undefined,
      contractId: route.query.contractId
        ? Number(route.query.contractId)
        : undefined,
      projectId,
      workName,
      workType,
      launchDate,
      miniProgramShare: 0,
      nativeShare: 0,
      pddShare: 0,
      totalShare,
    }
    const detailPage = Number(route.query.detailPage || 1)
    detailCurrentPage.value =
      Number.isFinite(detailPage) && detailPage > 0 ? detailPage : 1
    await fetchDetail(projectId, detailCurrentPage.value)
    return
  }

  viewMode.value = 'list'
  detailRows.value = []
  detailTotal.value = 0
  selectedItem.value = null
  detailCurrentPage.value = 1
  await fetchList(currentPage.value)
}

async function fetchPageResult(params: {
  page: number
  pageSize: number
  keyword?: string
  dateFrom?: string
  dateTo?: string
}): Promise<SettlementDataCenterPageResult> {
  if (isScriptwriter.value) {
    return getScriptwriterSettlementDataCenter(params)
  }
  return getProducerSettlementDataCenter(params)
}

async function fetchDetail(projectId: string, page = detailCurrentPage.value) {
  detailLoading.value = true
  try {
    const [dateFrom, dateTo] = getDateRange()
    const params = {
      contractId: selectedItem.value?.contractId,
      dateFrom,
      dateTo,
      page,
      pageSize: DETAIL_PAGE_SIZE,
    }
    const result: SettlementDataCenterDetailPageResult = isScriptwriter.value
      ? await getScriptwriterSettlementDataCenterDetail(projectId, params)
      : await getProducerSettlementDataCenterDetail(projectId, params)
    detailRows.value = result.records || []
    detailTotal.value = result.total || 0
    detailCurrentPage.value = page
  } finally {
    detailLoading.value = false
  }
}

async function handleQuery() {
  const [dateFrom, dateTo] = getDateRange()
  if (dateFrom && dateTo && dateFrom > dateTo) {
    Message.warning('开始日期不能晚于结束日期')
    return
  }
  router.push({
    path: '/portal/settlement-data',
    query: buildListQuery(1),
  })
}

async function handleReset() {
  filterModel.value = { ...defaultFilters }
  router.push({
    path: '/portal/settlement-data',
    query: { page: '1' },
  })
}

async function changePage(page: number) {
  if (page < 1 || page > totalPages.value || page === currentPage.value) return
  router.push({
    path: '/portal/settlement-data',
    query: buildListQuery(page),
  })
}

async function openDetail(item: SettlementDataCenterItem) {
  router.push({
    path: '/portal/settlement-data',
    query: buildDetailQuery(item, 1),
  })
}

function backToList() {
  router.push({
    path: '/portal/settlement-data',
    query: buildListQuery(currentPage.value),
  })
}

async function changeDetailPage(page: number) {
  if (
    page < 1 ||
    page > detailTotalPages.value ||
    page === detailCurrentPage.value
  ) {
    return
  }
  if (!selectedItem.value) return
  router.push({
    path: '/portal/settlement-data',
    query: buildDetailQuery(selectedItem.value, page),
  })
}

async function handleExport() {
  if (!total.value) {
    Message.warning('暂无可导出的结算数据')
    return
  }
  const [dateFrom, dateTo] = getDateRange()
  const data = await fetchPageResult({
    page: 1,
    pageSize: 9999,
    keyword: filterModel.value.keyword || undefined,
    dateFrom,
    dateTo,
  })
  const header = [
    '作品名称',
    '作品类型',
    '上架日期',
    '保底金额',
    '小程序累计分成金额',
    '端原生累计分成金额',
    '拼多多累计分成金额',
    '累计分成金额汇总',
  ]
  const rows = (data.records || []).map((item) => [
    item.workName || '',
    item.workType || '',
    item.launchDate || '',
    toCsvMoney(item.totalGuaranteeAmount),
    toCsvMoney(item.miniProgramShare),
    toCsvMoney(item.nativeShare),
    toCsvMoney(item.pddShare),
    toCsvMoney(item.totalShare),
  ])
  downloadCsv(`结算数据中心-${Date.now()}.csv`, [header, ...rows])
}

function buildListQuery(page: number) {
  const [dateFrom, dateTo] = getDateRange()
  return {
    ...(dateFrom ? { dateFrom } : {}),
    ...(dateTo ? { dateTo } : {}),
    ...(filterModel.value.keyword
      ? { keyword: filterModel.value.keyword }
      : {}),
    page: String(page),
  }
}

function buildDetailQuery(item: SettlementDataCenterItem, detailPage: number) {
  return {
    ...buildListQuery(currentPage.value),
    ...(item.dramaId ? { dramaId: String(item.dramaId) } : {}),
    ...(item.contractId ? { contractId: String(item.contractId) } : {}),
    projectId: item.projectId,
    workName: item.workName,
    workType: item.workType,
    ...(item.launchDate ? { launchDate: item.launchDate } : {}),
    totalShare: String(item.totalShare || 0),
    detailPage: String(detailPage),
  }
}

function moneyText(value?: number) {
  return `${fmtMoney(value)}`
}

function fmtMoney(value?: number) {
  const amount = Number(value || 0)
  return amount.toLocaleString('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  })
}

function fmtPercent(value?: number) {
  return (
    Number(value || 0).toLocaleString('zh-CN', {
      minimumFractionDigits: 2,
      maximumFractionDigits: 2,
    }) + '%'
  )
}

function trendClass(value?: number) {
  const amount = Number(value || 0)
  if (amount > 0) return 'up'
  if (amount < 0) return 'down'
  return 'up'
}

function calcMonthCompletionRate(dateText?: string) {
  if (!dateText) return 0
  const match = /^(\d{4})-(\d{2})-(\d{2})$/.exec(dateText)
  if (!match) return 0
  const year = Number(match[1])
  const month = Number(match[2])
  const day = Number(match[3])
  if (!year || month < 1 || month > 12 || day < 1) return 0
  const daysInMonth = new Date(year, month, 0).getDate()
  if (!daysInMonth) return 0
  return Math.min(day, daysInMonth) / daysInMonth * 100
}

function toCsvMoney(value?: number) {
  return Number(value || 0).toFixed(2)
}

function downloadCsv(fileName: string, rows: Array<Array<string>>) {
  const content =
    '\ufeff' + rows.map((row) => row.map(csvEscape).join(',')).join('\n')
  const blob = new Blob([content], { type: 'text/csv;charset=utf-8;' })
  const url = URL.createObjectURL(blob)
  const anchor = document.createElement('a')
  anchor.href = url
  anchor.download = fileName
  anchor.click()
  URL.revokeObjectURL(url)
}

function csvEscape(value: string) {
  return `"${String(value).replace(/"/g, '""')}"`
}

function getDateRange() {
  const range = filterModel.value.dateRange
  if (!Array.isArray(range) || range.length < 2) {
    return [undefined, undefined] as const
  }
  const [dateFrom, dateTo] = range
  return [dateFrom || undefined, dateTo || undefined] as const
}
</script>

<style scoped>
.dc-page {
  color: #1d2129;
  padding: 0;
}

.page-section {
  margin-top: 16px;
}

.dc-range-picker {
  width: 280px;
}

.dc-kpi-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 0;
}

:deep(.dashboard-overview-card__footer.trend-up) {
  color: #00b42a;
}

:deep(.dashboard-overview-card__footer.trend-down) {
  color: #f53f3f;
}

.dc-tip-row {
  margin-bottom: 16px;
}

.dc-count {
  font-size: 12px;
  color: #86909c;
}

.cell-work {
  min-width: 0;
}

.cw-title {
  font-size: 14px;
  font-weight: 500;
  color: #1d2129;
}

.cw-sub {
  margin-top: 4px;
  font-size: 12px;
  color: #86909c;
}

.amount {
  font-weight: 600;
}

.amount.gold {
  color: #a07010;
}

.amount.green {
  color: #00b42a;
}

.amount.red {
  color: #f53f3f;
}

.mono {
  font-family: 'SF Mono', 'Fira Code', monospace;
}

.dc-empty {
  padding: 56px 16px;
  text-align: center;
}

.dc-empty-icon {
  font-size: 36px;
  margin-bottom: 10px;
}

.dc-empty-title {
  font-size: 15px;
  font-weight: 600;
  margin-bottom: 6px;
}

.dc-empty p {
  font-size: 13px;
  color: #86909c;
}

.tbl-footer {
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
}

.detail-summary-card {
  margin-top: 16px;
  background: #f7f8fa;
}

.summary-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
  min-width: 150px;
}

.summary-item.total .summary-value.positive {
  color: #00b42a;
}

.summary-item.total .summary-value.negative {
  color: #f53f3f;
}

.summary-label {
  font-size: 12px;
  color: #86909c;
}

.summary-value {
  font-size: 14px;
  font-weight: 700;
  color: #1d2129;
}

@media (max-width: 1100px) {
  .dc-kpi-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 768px) {
  .dc-kpi-grid {
    grid-template-columns: 1fr;
  }

  .tbl-footer {
    justify-content: flex-start;
    overflow-x: auto;
  }
}
</style>
