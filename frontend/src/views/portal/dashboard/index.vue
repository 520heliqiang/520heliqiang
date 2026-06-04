<template>
  <DashboardPageRoot>
    <div class="dashboard-page">
      <section class="page-section">
        <DashboardTopPanel
          title="工作台"
          :description="`${today} · 欢迎回来，${username}`" />
      </section>

      <a-spin :loading="loading" tip="加载中..." style="width: 100%">
        <template v-if="overview">
          <section class="page-section">
            <DashboardSectionCard title="业务概览">
              <div class="kpi-grid">
                <div
                  v-for="card in overviewCards"
                  :key="card.title"
                  class="kpi-item"
                  @click="card.onClick">
                  <DashboardOverviewCard
                    :title="card.title"
                    :value="card.value"
                    :tone="card.tone"
                    :tag="card.tag"
                    :footer="card.footer" />
                </div>
              </div>
            </DashboardSectionCard>
          </section>

          <section class="page-section">
            <DashboardSectionCard title="平台收益">
              <a-row :gutter="12" class="platform-grid">
                <a-col
                  v-for="item in platformIncomeCards"
                  :key="item.name"
                  :xl="6"
                  :lg="12"
                  :sm="12"
                  :xs="24">
                  <a-card class="platform-card" :bordered="false">
                    <div class="platform-head">
                      <div class="platform-title">
                        <span
                          class="platform-dot"
                          :style="{ background: item.color }"></span>
                        <span>{{ item.name }}</span>
                      </div>
                      <a-tooltip :content="item.tip">
                        <icon-question-circle class="help-icon" />
                      </a-tooltip>
                    </div>
                    <div class="platform-amount">
                      <span>{{ fmtMoney(item.value) }}</span>
                    </div>
                  </a-card>
                </a-col>
              </a-row>
            </DashboardSectionCard>
          </section>

          <section class="page-section">
            <DashboardSectionCard title="消息中心">
              <template #extra>
                <a-link :hoverable="false" @click="goNotifications">
                  查看全部
                </a-link>
              </template>

              <a-empty
                v-if="!notificationRows.length"
                description="暂无消息通知" />

              <div v-else class="notification-preview-list">
                <button
                  v-for="item in notificationRows"
                  :key="item.notifyId"
                  class="notification-preview-item"
                  type="button"
                  @click="goNotifications">
                  <span class="notification-preview-dot" :class="{ read: item.isRead === '1' }"></span>
                  <div class="notification-preview-main">
                    <div class="notification-preview-top">
                      <span class="notification-preview-type">{{ notificationTypeLabel(item.notifyType) }}</span>
                      <span class="notification-preview-title">{{ formatNotificationTitle(item) }}</span>
                    </div>
                  </div>
                  <div class="notification-preview-time">
                    {{ formatDateTime(item.createTime) }}
                  </div>
                </button>
              </div>
            </DashboardSectionCard>
          </section>

          <section class="page-section">
            <DashboardSectionCard title="我的作品">
              <template #extra>
                <a-link :hoverable="false" @click="goWorkList()">
                  查看全部
                </a-link>
              </template>

              <a-empty
                v-if="!recentRows.length"
                :description="
                  isScriptwriter ? '暂无剧本投稿记录' : '暂无短剧投稿记录'
                " />

              <a-table
                v-else
                :data="recentRows"
                :pagination="false"
                :bordered="true"
                row-key="dramaId"
                class="drama-table">
                <template #columns>
                  <a-table-column title="作品信息" :width="360">
                    <template #cell="{ record }">
                      <div class="drama-cell">
                        <div
                          class="drama-cover"
                          :class="{ 'script-cover': isScriptwriter }">
                          <template v-if="isScriptwriter">📖</template>
                          <template v-else>
                            <img
                              v-if="record.coverUrlH"
                              :src="record.coverUrlH"
                              :alt="record.title"
                              class="drama-cover-img" />
                            <span v-else class="drama-cover-empty">无图</span>
                          </template>
                        </div>
                        <div class="drama-main">
                          <div class="drama-title">
                            {{ record.title || '—' }}
                          </div>
                          <div class="drama-meta">
                            {{ record.totalEpisodes }} 集 ·
                            {{ record.category || '未分类' }} ·
                            {{ formatDate(record.createTime) }}
                          </div>
                        </div>
                      </div>
                    </template>
                  </a-table-column>
                  <a-table-column title="审核状态" :width="160">
                    <template #cell="{ record }">
                      <a-tag :color="auditTagColor(record.auditStatus)">
                        {{ auditTagLabel(record.auditStatus) }}
                      </a-tag>
                    </template>
                  </a-table-column>
                  <a-table-column title="签约状态" :width="160">
                    <template #cell="{ record }">
                      <a-tag
                        v-if="
                          record.signStatus && record.signStatus !== 'unsigned'
                        "
                        :color="signTagColor(record.signStatus)">
                        {{ signTagLabel(record.signStatus) }}
                      </a-tag>
                      <span v-else class="status-text">未签约</span>
                    </template>
                  </a-table-column>
                  <a-table-column title="创建时间" :width="180">
                    <template #cell="{ record }">
                      {{ formatDate(record.createTime) }}
                    </template>
                  </a-table-column>
                </template>
              </a-table>
            </DashboardSectionCard>
          </section>
        </template>
      </a-spin>
    </div>
  </DashboardPageRoot>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { IconQuestionCircle } from '@arco-design/web-vue/es/icon'
import { useUserStore } from '@/store'
import { getDashboardOverview } from '@/api/dashboard'
import DashboardOverviewCardRaw from '@/components/dashboard-page/overview-card.vue'
import DashboardPageRootRaw from '@/components/dashboard-page/root.vue'
import DashboardSectionCardRaw from '@/components/dashboard-page/section-card.vue'
import DashboardTopPanelRaw from '@/components/dashboard-page/top-panel.vue'
import type { DashboardOverview } from '@/types'
import type { NotificationItem } from '@/types'
import dayjs from 'dayjs'

const DashboardOverviewCard = DashboardOverviewCardRaw as any
const DashboardPageRoot = DashboardPageRootRaw as any
const DashboardSectionCard = DashboardSectionCardRaw as any
const DashboardTopPanel = DashboardTopPanelRaw as any

const router = useRouter()
const userStore = useUserStore()
const loading = ref(true)
const overview = ref<DashboardOverview | null>(null)
const isScriptwriter = computed(
  () => userStore.userInfo?.memberType === 'scriptwriter',
)
const workTotalLabel = computed(() =>
  isScriptwriter.value ? '已投稿剧本' : '已上传短剧',
)
const today = dayjs().format('YYYY年MM月DD日')
const username = computed(() => userStore.userInfo?.realName || '创作者')
const recentRows = computed(() => overview.value?.recentDramas ?? [])
const notificationRows = computed(() => overview.value?.recentNotifications ?? [])

interface OverviewCardItem {
  title: string
  value: number
  tone: string
  tag: string
  footer: string
  onClick: () => void
}

const overviewCards = computed<OverviewCardItem[]>(() => {
  const data = overview.value
  return [
    {
      title: workTotalLabel.value,
      value: data?.dramaTotal ?? 0,
      tone: 'blue',
      tag: '📤',
      footer: '查看全部作品',
      onClick: () => goWorkList(),
    },
    {
      title: '审核通过',
      value: data?.dramaApproved ?? 0,
      tone: 'green',
      tag: '✅',
      footer: '查看通过列表',
      onClick: () => goWorkList('approved'),
    },
    {
      title: '未通过审核',
      value: data?.dramaRejected ?? 0,
      tone: 'red',
      tag: '❌',
      footer: '查看未通过列表',
      onClick: () => goWorkList('rejected'),
    },
    {
      title: '已签约',
      value: data?.dramaSigned ?? 0,
      tone: 'purple',
      tag: '🤝',
      footer: '跳转签约管理',
      onClick: () => router.push('/portal/contracts'),
    },
    {
      title: '待签约',
      value: data?.dramaPending ?? 0,
      tone: 'orange',
      tag: '⏳',
      footer: '查看待签约项',
      onClick: () =>
        router.push({
          path: '/portal/contracts',
          query: { contractStatus: 'pending_sign_a' },
        }),
    },
  ]
})

const platformIncomeCards = computed(() => {
  const income = overview.value?.platformIncome
  return [
    {
      name: '小程序累计分成金额',
      value: income?.miniProgramShareTotal ?? 0,
      color: '#165dff',
      tip: '取结算数据汇总',
    },
    {
      name: '端原生累计分成金额',
      value: income?.nativeShareTotal ?? 0,
      color: '#ff7d00',
      tip: '取结算数据汇总',
    },
    {
      name: '拼多多累计分成金额',
      value: income?.pddShareTotal ?? 0,
      color: '#e91e63',
      tip: '取结算数据汇总',
    },
    {
      name: '累计分成金额汇总',
      value: income?.totalShareTotal ?? 0,
      color: '#00b96b',
      tip: '取结算数据汇总',
    },
  ]
})

onMounted(async () => {
  try {
    overview.value = await getDashboardOverview()
  } finally {
    loading.value = false
  }
})

function goWorkList(status?: 'approved' | 'rejected') {
  const path = isScriptwriter.value ? '/portal/submissions' : '/portal/dramas'
  if (!status) {
    router.push(path)
    return
  }
  router.push({
    path,
    query: isScriptwriter.value ? { status } : { auditStatus: status },
  })
}

function goNotifications() {
  router.push({
    path: '/portal/notifications',
    query: { from: '/portal/dashboard' },
  })
}

function formatDate(s: string) {
  return s ? dayjs(s).format('YYYY-MM-DD') : '-'
}

function formatDateTime(s: string) {
  return s ? dayjs(s).format('YYYY-MM-DD HH:mm') : '-'
}

function notificationTypeLabel(type: string) {
  const map: Record<string, string> = {
    audit_result: '审核通知',
    contract: '签约通知',
    settlement: '结算提醒',
    system: '系统通知',
  }
  return map[type] || '消息通知'
}

function formatNotificationTitle(item: NotificationItem) {
  const title = item.title || ''
  if (/^【[^】]+】/.test(title)) {
    return title
  }
  return `【${notificationTypeLabel(item.notifyType)}】${title}`
}

function fmtMoney(value?: number) {
  return Number(value || 0).toLocaleString('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  })
}

const auditMap: Record<string, { label: string; color: string }> = {
  draft: { label: '草稿', color: 'gray' },
  pending: { label: '待审核', color: 'orange' },
  reviewing: { label: '审核中', color: 'arcoblue' },
  approved: { label: '已通过', color: 'green' },
  rejected: { label: '未通过', color: 'red' },
}

function auditTagLabel(status: string) {
  return auditMap[status]?.label ?? status
}

function auditTagColor(status: string) {
  return auditMap[status]?.color ?? 'gray'
}

const signMap: Record<string, { label: string; color: string }> = {
  pending: { label: '待签约', color: 'orange' },
  signed: { label: '已签约', color: 'purple' },
}

function signTagLabel(status: string) {
  return signMap[status]?.label ?? status
}

function signTagColor(status: string) {
  return signMap[status]?.color ?? 'gray'
}
</script>

<style scoped>
.dashboard-page {
  color: #1d2129;
  padding: 0;
}

.page-section {
  margin-top: 16px;
}

.kpi-grid {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 12px;
}

.kpi-item {
  cursor: pointer;
}

.platform-grid {
  margin-top: 2px;
}

.platform-card {
  border: 1px solid #ecf0f5;
  border-radius: 12px;
  background: linear-gradient(180deg, #fafcff 0%, #ffffff 72%);
  transition:
    border-color 0.2s ease,
    box-shadow 0.2s ease;
}

.platform-card:hover {
  border-color: #d7e3ff;
  box-shadow: 0 6px 14px rgba(15, 35, 95, 0.08);
}

.platform-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;
}

.platform-title {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #1d2129;
  font-weight: 700;
}

.platform-dot {
  width: 11px;
  height: 11px;
  border-radius: 50%;
}

.help-icon {
  color: #a8b0bf;
  cursor: help;
}

.platform-amount {
  display: inline-flex;
  align-items: baseline;
  gap: 6px;
  color: #1f2430;
  font-size: 24px;
  font-weight: 700;
}

.platform-currency {
  color: #4e5969;
  font-size: 14px;
  font-weight: 600;
}

.drama-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.drama-cover {
  width: 60px;
  height: 80px;
  border-radius: 4px;
  flex-shrink: 0;
  overflow: hidden;
  background: #f2f3f5;
  display: flex;
  align-items: center;
  justify-content: center;
}

.script-cover {
  width: 44px;
  height: 60px;
  border-radius: 4px;
  background: linear-gradient(145deg, #0d1b2a, #1a4080, #4d88e0);
  color: rgba(255, 255, 255, 0.85);
  font-size: 18px;
}

.drama-cover-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.drama-cover-empty {
  color: #86909c;
  font-size: 11px;
}

.drama-main {
  min-width: 0;
}

.drama-title {
  font-size: 13px;
  font-weight: 600;
  color: #1d2129;
  line-height: 20px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.drama-meta {
  font-size: 12px;
  color: #86909c;
}

.status-text {
  color: #86909c;
  font-size: 12px;
}

.notification-preview-list {
  display: flex;
  flex-direction: column;
}

.notification-preview-item {
  display: grid;
  grid-template-columns: 10px minmax(0, 1fr) 136px;
  gap: 12px;
  align-items: start;
  width: 100%;
  padding: 14px 0;
  border: 0;
  border-bottom: 1px solid #f0f1f5;
  background: transparent;
  text-align: left;
  cursor: pointer;
}

.notification-preview-item:last-child {
  border-bottom: none;
}

.notification-preview-item:hover .notification-preview-title {
  color: #165dff;
}

.notification-preview-dot {
  width: 8px;
  height: 8px;
  margin-top: 7px;
  border-radius: 50%;
  background: #f53f3f;
}

.notification-preview-dot.read {
  background: #d9dde5;
}

.notification-preview-main {
  min-width: 0;
}

.notification-preview-top {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
}

.notification-preview-type {
  flex-shrink: 0;
  padding: 2px 8px;
  border-radius: 999px;
  background: #f2f3f5;
  color: #4e5969;
  font-size: 11px;
  font-weight: 700;
}

.notification-preview-title {
  min-width: 0;
  overflow: hidden;
  color: #1d2129;
  font-size: 14px;
  font-weight: 700;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notification-preview-time {
  color: #86909c;
  font-size: 12px;
  line-height: 22px;
  text-align: right;
}

@media (max-width: 1320px) {
  .kpi-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
}

@media (max-width: 960px) {
  .kpi-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 640px) {
  .kpi-grid {
    grid-template-columns: 1fr;
  }

  .notification-preview-item {
    grid-template-columns: 10px minmax(0, 1fr);
  }

  .notification-preview-time {
    grid-column: 2;
    text-align: left;
  }
}
</style>
