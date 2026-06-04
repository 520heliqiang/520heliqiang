<template>
  <DashboardPageRoot>
    <section class="page-section">
      <DashboardFilterPanel
        v-model="filterModel"
        title="筛选条件"
        description="管理您上传的全部短剧作品"
        :fields="filterFields"
        :default-value="defaultFilters"
        @search="handleQuery"
        @reset="handleReset">
        <template #header-extra>
          <div class="status-tabs-wrap">
            <div class="status-tabs">
              <button
                v-for="tab in tabs"
                :key="tab.key"
                class="status-tab"
                :class="{ active: activeTab === tab.key }"
                @click="switchTab(tab.key)">
                {{ tab.label }}
                <strong>{{ tab.count || 0 }}</strong>
              </button>
            </div>
          </div>
        </template>

        <template #field-keyword="{ modelValue, updateValue }">
          <a-input
            :model-value="modelValue"
            placeholder="请输入短剧名称"
            allow-clear
            @input="updateValue"
            @keyup.enter="handleQuery" />
        </template>
      </DashboardFilterPanel>
    </section>

    <section class="page-section">
      <DashboardSectionCard title="短剧列表" body-padding="18px 20px 16px">
        <template #extra>
          <a-space>
            <a-button disabled title="功能暂未开放">使用指南</a-button>
            <a-button :loading="exporting" @click="exportToExcel">
              导出短剧
            </a-button>
            <a-button
              type="primary"
              @click="router.push('/portal/dramas/upload')"
              >+ 上传短剧</a-button
            >
          </a-space>
        </template>

        <a-table
          class="drama-table"
          :data="list"
          :loading="loading"
          :bordered="true"
          :pagination="false"
          :scroll="{ x: 1280 }"
          :row-class="getRowClassName">
          <template #columns>
            <a-table-column title="剧集信息" :width="320" align="left">
              <template #cell="{ record }">
                <div class="drama-info">
                  <div
                    class="drama-thumb"
                    :class="{
                      'draft-thumb': record.auditStatus === 'draft',
                      'cover-thumb':
                        record.auditStatus !== 'draft' &&
                        !!record.coverUrlH &&
                        !failedCovers.has(record.dramaId),
                      'no-cover-thumb':
                        record.auditStatus !== 'draft' &&
                        (!record.coverUrlH || failedCovers.has(record.dramaId)),
                    }"
                    :style="
                      record.auditStatus === 'draft'
                        ? {}
                        : record.coverUrlH && !failedCovers.has(record.dramaId)
                          ? {
                              backgroundImage: `url(${record.coverUrlH})`,
                            }
                          : thumbStyle(record)
                    ">
                    <img
                      v-if="
                        record.auditStatus !== 'draft' &&
                        record.coverUrlH &&
                        !failedCovers.has(record.dramaId)
                      "
                      :src="record.coverUrlH"
                      style="display: none"
                      @error="onCoverError(record.dramaId)" />
                    <span v-if="record.auditStatus === 'draft'">📝</span>
                    <span
                      v-else-if="
                        !record.coverUrlH || failedCovers.has(record.dramaId)
                      "
                      >🎬</span
                    >
                  </div>
                  <div class="cell-work">
                    <div class="cw-title">
                      {{ record.title || '（未命名草稿）' }}
                    </div>
                    <div class="cw-sub">
                      {{
                        record.auditStatus === 'draft'
                          ? categoryLabel(record.category, '分类未填') +
                            ' · ' +
                            (record.totalEpisodes
                              ? record.totalEpisodes + ' 集'
                              : '集数未填')
                          : '承诺总集数: ' + record.totalEpisodes
                      }}
                    </div>
                    <div
                      v-if="
                        record.uploadedEpisodes &&
                        record.auditStatus !== 'draft'
                      "
                      class="cw-sub">
                      已上传: {{ record.uploadedEpisodes }} 集
                    </div>
                  </div>
                </div>
              </template>
            </a-table-column>

            <a-table-column
              data-index="auditStatus"
              title="审核状态"
              :width="130">
              <template #cell="{ record }">
                <span
                  class="status-pill"
                  :class="auditClass(record.auditStatus)"
                  >{{ auditLabel(record.auditStatus) }}</span
                >
              </template>
            </a-table-column>

            <a-table-column
              data-index="signStatus"
              title="签约状态"
              :width="130">
              <template #cell="{ record }">
                <span
                  class="status-pill"
                  :class="signClass(record.signStatus)"
                  >{{ signLabel(record.signStatus) }}</span
                >
              </template>
            </a-table-column>

            <a-table-column
              data-index="createTime"
              title="创建时间"
              :width="180">
              <template #cell="{ record }">
                {{ formatDate(record.createTime) }}
              </template>
            </a-table-column>

            <a-table-column data-index="category" title="分类" :width="140">
              <template #cell="{ record }">
                {{ categoryLabel(record.category) }}
              </template>
            </a-table-column>

            <a-table-column title="操作" :width="180" fixed="right">
              <template #cell="{ record }">
                <template v-if="record.auditStatus === 'draft'">
                  <a-button
                    type="text"
                    @click="
                      router.push(
                        `/portal/dramas/upload?dramaId=${record.dramaId}`,
                      )
                    "
                    >继续编辑</a-button
                  >
                  <a-button
                    status="danger"
                    type="text"
                    @click="handleDeleteDraft(record.dramaId)"
                    >删除</a-button
                  >
                </template>
                <template v-else>
                  <a-button
                    type="text"
                    @click="
                      router.push(
                        `/portal/dramas/upload?dramaId=${record.dramaId}`,
                      )
                    "
                    >查看详情</a-button
                  >
                  <a-button
                    v-if="pendingContractDramaIds.has(record.dramaId)"
                    type="primary"
                    size="mini"
                    @click="handleConfirmSign(record)"
                    >确认签约</a-button
                  >
                  <span
                    v-else-if="record.signStatus === 'signed'"
                    class="signed-chip"
                    >🤝 已签约</span
                  >
                </template>
              </template>
            </a-table-column>
          </template>

          <template #empty>
            <div class="empty-wrap">
              <div class="empty-icon">🎬</div>
              <div class="empty-text">暂无短剧记录</div>
              <div class="empty-sub">上传您的第一部短剧开始合作</div>
            </div>
          </template>
        </a-table>

        <div v-if="total > 0" class="tbl-footer">
          <a-pagination
            :current="currentPage"
            :total="total"
            :page-size="pageSize"
            :show-page-size="false"
            show-total
            @change="changePage" />
        </div>
      </DashboardSectionCard>
    </section>
  </DashboardPageRoot>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Message } from '@arco-design/web-vue'
import { listDramas, deleteDrama, listDramaCategoryTags } from '@/api/drama'
import { listContracts } from '@/api/contract'
import DashboardFilterPanelRaw from '@/components/dashboard-page/filter-panel.vue'
import DashboardPageRootRaw from '@/components/dashboard-page/root.vue'
import DashboardSectionCardRaw from '@/components/dashboard-page/section-card.vue'
import type { DramaCategoryTag, DramaListItem } from '@/types'
import dayjs from 'dayjs'
import * as XLSX from 'xlsx'

const DashboardFilterPanel = DashboardFilterPanelRaw as any
const DashboardPageRoot = DashboardPageRootRaw as any
const DashboardSectionCard = DashboardSectionCardRaw as any

const router = useRouter()
const route = useRoute()

const loading = ref(true)
const exporting = ref(false)
const list = ref<DramaListItem[]>([])
const categoryTags = ref<DramaCategoryTag[]>([])
const failedCovers = ref(new Set<number>())
const pendingContractDramaIds = ref(new Set<number>())

function onCoverError(dramaId: number) {
  failedCovers.value = new Set([...failedCovers.value, dramaId])
}

const total = ref(0)
const currentPage = ref(1)
const pageSize = 10
const activeTab = ref('all')

const filterModel = ref({ keyword: '' })
const defaultFilters = { keyword: '' }
const filterFields = [
  {
    key: 'keyword',
    label: '短剧名称',
    type: 'slot',
  },
]

const counts = ref({ all: 0, approved: 0, rejected: 0, signed: 0, pending: 0 })

const tabs = computed(() => [
  { key: 'all', label: '全部', count: counts.value.all },
  { key: 'approved', label: '通过', count: counts.value.approved },
  { key: 'rejected', label: '未通过', count: counts.value.rejected },
  { key: 'signed', label: '已签约', count: counts.value.signed },
  { key: 'pending', label: '待签约', count: counts.value.pending },
])

const categoryNameMap = computed(() => {
  const map = new Map<string, string>()
  for (const parent of categoryTags.value) {
    for (const child of parent.children || []) {
      map.set(String(child.id), child.tagName)
    }
  }
  return map
})

function categoryLabel(category?: string, emptyText = '—') {
  if (!category) return emptyText
  return categoryNameMap.value.get(String(category)) || category
}

function tabToParams(tab: string) {
  if (tab === 'approved') return { auditStatus: 'approved' }
  if (tab === 'rejected') return { auditStatus: 'rejected' }
  if (tab === 'signed') return { signStatus: 'signed' }
  if (tab === 'pending') return { signStatus: 'pending' }
  return {}
}

async function loadData() {
  loading.value = true
  try {
    const extra = tabToParams(activeTab.value)
    const res = await listDramas({
      page: currentPage.value,
      size: pageSize,
      keyword: filterModel.value.keyword || undefined,
      ...extra,
    })
    list.value = res.records
    total.value = res.total
    if (activeTab.value === 'all') {
      counts.value.all = res.total
    }
  } finally {
    loading.value = false
  }
}

async function loadCounts() {
  try {
    const [all, approved, rejected, signed, pending] = await Promise.all([
      listDramas({ page: 1, size: 1 }),
      listDramas({ page: 1, size: 1, auditStatus: 'approved' }),
      listDramas({ page: 1, size: 1, auditStatus: 'rejected' }),
      listDramas({ page: 1, size: 1, signStatus: 'signed' }),
      listDramas({ page: 1, size: 1, signStatus: 'pending' }),
    ])
    counts.value = {
      all: all.total,
      approved: approved.total,
      rejected: rejected.total,
      signed: signed.total,
      pending: pending.total,
    }
  } catch {
    // ignore
  }
}

function switchTab(key: string) {
  activeTab.value = key
  currentPage.value = 1
  loadData()
}

function changePage(p: number) {
  currentPage.value = p
  loadData()
}

function handleQuery() {
  currentPage.value = 1
  loadData()
}

function handleReset() {
  filterModel.value = { ...defaultFilters }
  activeTab.value = 'all'
  currentPage.value = 1
  loadData()
}

function getRowClassName(record: DramaListItem) {
  return record.auditStatus === 'draft' ? 'draft-row' : ''
}

async function exportToExcel() {
  exporting.value = true
  try {
    const extra = tabToParams(activeTab.value)
    const res = await listDramas({
      page: 1,
      size: 10000,
      keyword: filterModel.value.keyword || undefined,
      ...extra,
    })
    const rows = res.records.map((item) => ({
      短剧名称: item.title || '（未命名草稿）',
      分类: categoryLabel(item.category),
      承诺总集数: item.totalEpisodes ?? '—',
      已上传集数: item.uploadedEpisodes ?? '—',
      审核状态: auditLabel(item.auditStatus),
      签约状态: signLabel(item.signStatus),
      创建时间: formatDate(item.createTime),
    }))
    const ws = XLSX.utils.json_to_sheet(rows)
    const wb = XLSX.utils.book_new()
    XLSX.utils.book_append_sheet(wb, ws, '短剧列表')
    XLSX.writeFile(wb, `短剧列表_${dayjs().format('YYYYMMDD_HHmm')}.xlsx`)
  } catch {
    Message.error('导出失败，请稍后重试')
  } finally {
    exporting.value = false
  }
}

async function loadPendingContracts() {
  try {
    const res = await listContracts()
    const ids = new Set<number>()
    for (const c of res.records) {
      if (
        c.dramaId &&
        !['active', 'expired', 'rejected'].includes(c.contractStatus)
      ) {
        ids.add(c.dramaId)
      }
    }
    pendingContractDramaIds.value = ids
  } catch {
    // ignore
  }
}

async function loadCategoryTags() {
  try {
    categoryTags.value = await listDramaCategoryTags()
  } catch {
    // 分类加载失败时保留原始 category 值展示
  }
}

function handleConfirmSign(item: DramaListItem) {
  if (item.contractId) {
    router.push(`/portal/contracts/${item.contractId}`)
    return
  }
  router.push('/portal/contracts')
}

async function handleDeleteDraft(id: number) {
  try {
    await deleteDrama(id)
    Message.success('草稿已删除')
    loadData()
    loadCounts()
  } catch {
    Message.error('删除失败，请重试')
  }
}

onMounted(() => {
  const qs = route.query.auditStatus as string | undefined
  const ss = route.query.signStatus as string | undefined
  if (qs === 'approved') activeTab.value = 'approved'
  else if (qs === 'rejected') activeTab.value = 'rejected'
  else if (ss === 'signed') activeTab.value = 'signed'
  else if (ss === 'pending') activeTab.value = 'pending'

  loadData()
  loadCounts()
  loadPendingContracts()
  loadCategoryTags()
})

const gradients = [
  'linear-gradient(145deg,#0d1b2a,#1a4080,#4d88e0)',
  'linear-gradient(145deg,#1a0022,#6b0f8e,#c44ddb)',
  'linear-gradient(145deg,#1a0500,#8b1a00,#e53935)',
  'linear-gradient(145deg,#002200,#006622,#00b85a)',
  'linear-gradient(145deg,#1a1a00,#666600,#cccc00)',
]

function thumbStyle(item: DramaListItem) {
  return { background: gradients[item.dramaId % gradients.length] }
}

function formatDate(s: string) {
  return s ? dayjs(s).format('YYYY-MM-DD HH:mm') : '—'
}

const auditMap: Record<string, { label: string; cls: string }> = {
  draft: { label: '草稿', cls: 'st-gray' },
  pending: { label: '待审核', cls: 'st-orange' },
  reviewing: { label: '审核中', cls: 'st-blue' },
  approved: { label: '✓ 审核通过', cls: 'st-green' },
  rejected: { label: '✗ 未通过', cls: 'st-red' },
}

const signMap: Record<string, { label: string; cls: string }> = {
  unsigned: { label: '未签约', cls: 'st-gray' },
  pending: { label: '⏳ 待签约', cls: 'st-orange' },
  signed: { label: '🤝 已签约', cls: 'st-purple' },
}

function auditLabel(s: string) {
  return auditMap[s]?.label ?? s
}

function auditClass(s: string) {
  return auditMap[s]?.cls ?? 'st-gray'
}

function signLabel(s: string) {
  return signMap[s]?.label ?? s
}

function signClass(s: string) {
  return signMap[s]?.cls ?? 'st-gray'
}
</script>

<style scoped>
.page-section {
  margin-top: 16px;
}

.status-tabs-wrap {
  display: inline-flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.status-tabs {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.status-tab {
  border: 1px solid #d8dbe3;
  background: #eff1f5;
  color: #6f7787;
  border-radius: 14px;
  height: 32px;
  padding: 0 12px;
  font-size: 13px;
  cursor: pointer;
  font-weight: 500;
  transition: all 0.2s ease;
}

.status-tab strong {
  margin-left: 8px;
  font-weight: 600;
  color: inherit;
}

.status-tab.active {
  background: #165dff;
  border-color: #165dff;
  color: #fff;
  box-shadow: 0 8px 16px rgba(22, 93, 255, 0.24);
}

.drama-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.drama-thumb {
  width: 60px;
  height: 80px;
  border-radius: 4px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  overflow: hidden;
}

.cover-thumb {
  background-size: cover;
  background-position: center top;
  font-size: 0;
}

.no-cover-thumb {
  color: rgba(255, 255, 255, 0.75);
}

.draft-thumb {
  background: #f5f0e0;
}

.cell-work {
  line-height: 1.3;
}

.cw-title {
  font-size: 13px;
  font-weight: 600;
  color: #1d2129;
  margin-bottom: 3px;
}

.cw-sub {
  font-size: 12px;
  color: #86909c;
}

.status-pill {
  display: inline-block;
  padding: 2px 10px;
  border-radius: 999px;
  border: 1px solid;
  font-size: 12px;
  font-weight: 500;
  white-space: nowrap;
}

.st-gray {
  background: #f2f3f5;
  color: #86909c;
  border-color: #e5e6eb;
}

.st-blue {
  background: #e8f3ff;
  color: #165dff;
  border-color: #bedaff;
}

.st-orange {
  background: #fff7e8;
  color: #ff7d00;
  border-color: #ffd591;
}

.st-green {
  background: #e8ffea;
  color: #00b42a;
  border-color: #b7eb8f;
}

.st-red {
  background: #ffece8;
  color: #f53f3f;
  border-color: #ffb0ad;
}

.st-purple {
  background: #f5e8ff;
  color: #7816ff;
  border-color: #d3adf7;
}

.signed-chip {
  display: inline-block;
  font-size: 12px;
  color: #7816ff;
  background: #f5e8ff;
  padding: 3px 10px;
  border-radius: 12px;
  border: 1px solid #d3adf7;
  white-space: nowrap;
}

.tbl-footer {
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
}

.empty-wrap {
  padding: 36px 0;
  text-align: center;
  color: #86909c;
}

.empty-icon {
  font-size: 34px;
}

.empty-text {
  margin-top: 6px;
  font-size: 15px;
  font-weight: 600;
  color: #1d2129;
}

.empty-sub {
  margin-top: 2px;
  font-size: 13px;
}

@media (max-width: 768px) {
  .status-tabs-wrap {
    width: 100%;
  }

  .tbl-footer {
    justify-content: flex-start;
    overflow-x: auto;
  }
}
</style>
