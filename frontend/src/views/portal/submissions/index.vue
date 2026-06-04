<template>
  <DashboardPageRoot>
    <div class="submissions-page">
      <section class="page-section">
        <DashboardFilterPanel
          v-model="filterModel"
          title="筛选条件"
          description="管理您投递的全部剧本作品"
          :fields="filterFields"
          :default-value="defaultFilters"
          :search-loading="loading"
          :reset-loading="loading"
          @search="handleSearch"
          @reset="handleReset">
          <template #header-extra>
            <div class="status-tabs-wrap">
              <div class="status-tabs">
                <button
                  v-for="tab in tabs"
                  :key="tab.key"
                  class="status-tab"
                  :class="{ active: statusTab === tab.key }"
                  @click="switchTab(tab.key)">
                  {{ tab.label }}
                  <strong>{{ tab.count }}</strong>
                </button>
              </div>
            </div>
          </template>

          <template #field-keyword="{ modelValue, updateValue }">
            <a-input
              :model-value="modelValue"
              placeholder="请输入剧本名称/剧本ID"
              allow-clear
              @input="updateValue"
              @keyup.enter="handleSearch" />
          </template>
        </DashboardFilterPanel>
      </section>

      <section class="page-section">
        <DashboardSectionCard title="剧本列表" body-padding="18px 20px 16px">
          <template #extra>
            <a-space>
              <a-button @click="showGuide">使用指南</a-button>
              <a-button :disabled="!records.length" @click="handleExport">
                导出列表
              </a-button>
              <a-button type="primary" @click="startCreate">
                + 投递剧本
              </a-button>
            </a-space>
          </template>

          <a-table
            class="submission-table-arco"
            :data="records"
            :loading="loading"
            :bordered="true"
            :pagination="false"
            :scroll="{ x: 1180 }"
            row-key="scriptId">
            <template #columns>
              <a-table-column title="剧本信息" :width="340" align="left">
                <template #cell="{ record }">
                  <div class="script-cell">
                    <div class="script-cover">📖</div>
                    <div class="cell-work">
                      <div class="script-name">{{ record.scriptName || '未命名剧本' }}</div>
                      <div class="script-meta">剧本ID：{{ record.scriptCode || '未生成' }}</div>
                      <div class="script-meta">总集数：{{ record.totalEpisodes || '未填写' }} 集</div>
                    </div>
                  </div>
                </template>
              </a-table-column>

              <a-table-column title="审核状态" :width="140">
                <template #cell="{ record }">
                  <span class="status-pill" :class="auditClass(record.auditStatus)">
                    {{ rowAuditText(record) }}
                  </span>
                </template>
              </a-table-column>

              <a-table-column title="签约状态" :width="140">
                <template #cell="{ record }">
                  <span class="status-pill" :class="signClass(record.signStatus)">
                    {{ rowSignText(record) }}
                  </span>
                </template>
              </a-table-column>

              <a-table-column title="投递时间" :width="190">
                <template #cell="{ record }">
                  {{ formatDateTime(record.createTime) }}
                </template>
              </a-table-column>

              <a-table-column title="操作" :width="260" fixed="right">
                <template #cell="{ record }">
                  <a-space class="action-space">
                    <a-button type="text" @click="openDetail(record)">
                      {{ record.auditStatus === 'draft' ? '继续填写' : '查看详情' }}
                    </a-button>
                    <a-button
                      v-if="['approved', 'rejected'].includes(record.auditStatus)"
                      type="text"
                      status="success"
                      @click="openReviewResult(record)">
                      审核结果
                    </a-button>
                    <a-button
                      v-if="record.signStatus === 'pending'"
                      type="primary"
                      size="mini"
                      @click="handleConfirmSign(record)">
                      确认签约
                    </a-button>
                    <a-button
                      v-if="record.auditStatus === 'draft'"
                      type="text"
                      status="danger"
                      @click="removeDraft(record)">
                      删除
                    </a-button>
                  </a-space>
                </template>
              </a-table-column>
            </template>

            <template #empty>
              <div class="empty-wrap">
                <div class="empty-icon">📝</div>
                <div class="empty-title">暂无剧本投稿</div>
                <div class="empty-sub">点击右上角“投递剧本”开始创建。</div>
              </div>
            </template>
          </a-table>

          <div v-if="total > 0" class="tbl-footer">
            <a-pagination
              :current="page"
              :total="total"
              :page-size="size"
              :show-page-size="false"
              show-total
              @change="changePage" />
          </div>
        </DashboardSectionCard>
      </section>

      <a-modal
        v-model:visible="reviewModal.visible"
        :title="'剧本评审结果'"
        :footer="false"
        :width="760"
        :mask-closable="true"
        title-align="start"
        @cancel="closeReviewModal">
        <a-space direction="vertical" size="large" fill>
          <a-alert type="info" show-icon>
            {{ reviewModal.title || '—' }}
          </a-alert>

          <a-spin :loading="reviewModal.loading" tip="加载评审结果中…">
            <template v-if="reviewModal.error">
              <a-empty :description="reviewModal.error" />
            </template>
            <template v-else>
              <a-card :bordered="true">
                <template #title>总体潜力评分</template>
                <a-table :data="[reviewModal]" :pagination="false" :bordered="true" row-key="title">
                  <template #columns>
                    <a-table-column title="维度">
                      <template #cell>剧本综合潜力指数</template>
                    </a-table-column>
                    <a-table-column title="评分" :width="120" align="center">
                      <template #cell>{{ reviewModal.score || '—' }}</template>
                    </a-table-column>
                    <a-table-column title="等级" :width="120" align="center">
                      <template #cell>
                        <span class="review-grade" :class="gradeClass(reviewModal.grade)">
                          {{ reviewModal.grade || '—' }}
                        </span>
                      </template>
                    </a-table-column>
                  </template>
                </a-table>
              </a-card>

              <a-card v-if="reviewModal.coreAdvice" :bordered="true">
                <template #title>核心建议</template>
                <div class="review-advice-text">{{ reviewModal.coreAdvice }}</div>
              </a-card>

              <a-card :bordered="true">
                <template #title>评审详情</template>
                <div
                  v-if="reviewModal.detailHtml"
                  class="review-markdown"
                  v-html="reviewModal.detailHtml"></div>
                <a-empty v-else description="暂无评审详情" />
              </a-card>
            </template>
          </a-spin>
        </a-space>
      </a-modal>
    </div>
  </DashboardPageRoot>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import dayjs from 'dayjs'
import { Message } from '@arco-design/web-vue'
import { deleteScriptSubmission, getScriptSubmission, listScriptSubmissions } from '@/api/submission'
import DashboardFilterPanelRaw from '@/components/dashboard-page/filter-panel.vue'
import DashboardPageRootRaw from '@/components/dashboard-page/root.vue'
import DashboardSectionCardRaw from '@/components/dashboard-page/section-card.vue'
import type { ScriptSubmissionDetail, ScriptSubmissionListItem } from '@/types'

type StatusTab = 'all' | 'reviewing' | 'approved' | 'rejected'

const DashboardFilterPanel = DashboardFilterPanelRaw as any
const DashboardPageRoot = DashboardPageRootRaw as any
const DashboardSectionCard = DashboardSectionCardRaw as any

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const records = ref<ScriptSubmissionListItem[]>([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const filterModel = ref({ keyword: '' })
const defaultFilters = { keyword: '' }
const filterFields = [
  {
    key: 'keyword',
    label: '剧本名称 / ID',
    type: 'slot',
  },
]
const statusTab = ref<StatusTab>('all')
const stats = ref({ all: 0, reviewing: 0, approved: 0, rejected: 0 })
const reviewCache = new Map<number, ScriptSubmissionDetail>()
const reviewModal = ref({
  visible: false,
  loading: false,
  error: '',
  title: '',
  score: '',
  grade: '',
  coreAdvice: '',
  detailHtml: '',
})

const tabs = computed(() => [
  { key: 'all', label: '全部', count: stats.value.all },
  { key: 'reviewing', label: '审核中', count: stats.value.reviewing },
  { key: 'approved', label: '已通过', count: stats.value.approved },
  { key: 'rejected', label: '未通过', count: stats.value.rejected },
])

onMounted(() => {
  const queryStatus = route.query.status
  if (typeof queryStatus === 'string' && ['reviewing', 'approved', 'rejected'].includes(queryStatus)) {
    statusTab.value = queryStatus as StatusTab
  }
  loadList()
})

async function loadList() {
  loading.value = true
  try {
    const result = await listScriptSubmissions({
      page: page.value,
      size: size.value,
      status: statusTab.value,
      keyword: filterModel.value.keyword || undefined,
    })
    records.value = result.records || []
    total.value = result.total || 0
    stats.value = result.stats || { all: 0, reviewing: 0, approved: 0, rejected: 0 }
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

function switchTab(tab: string) {
  statusTab.value = tab as StatusTab
  page.value = 1
  loadList()
}

function handleSearch() {
  page.value = 1
  loadList()
}

function handleReset() {
  filterModel.value = { ...defaultFilters }
  page.value = 1
  loadList()
}

function changePage(nextPage: number) {
  page.value = nextPage
  loadList()
}

function showGuide() {
  Message.info('请先填写完整的剧本信息，再上传主剧本文件后提交审核。')
}

function handleExport() {
  const header = ['剧本名称', '剧本ID', '总集数', '审核状态', '签约状态', '投递时间']
  const rows = records.value.map((item) => [
    item.scriptName || '',
    item.scriptCode || '',
    item.totalEpisodes || '',
    item.auditStatusText || '',
    item.signStatusText || '',
    formatDateTime(item.createTime),
  ])
  const csv = [header, ...rows]
    .map((row) => row.map((cell) => `"${String(cell ?? '').replace(/"/g, '""')}"`).join(','))
    .join('\n')
  const blob = new Blob(['﻿' + csv], { type: 'text/csv;charset=utf-8;' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = `剧本投稿列表_${dayjs().format('YYYYMMDDHHmmss')}.csv`
  link.click()
  URL.revokeObjectURL(url)
}

function startCreate() {
  router.push('/portal/submissions/upload')
}

function openDetail(row: ScriptSubmissionListItem) {
  router.push({
    path: '/portal/submissions/upload',
    query: { scriptId: String(row.scriptId) },
  })
}

function handleConfirmSign(row: ScriptSubmissionListItem) {
  if (row.contractId) {
    router.push(`/portal/contracts/${row.contractId}`)
    return
  }
  router.push('/portal/contracts')
}

async function openReviewResult(row: ScriptSubmissionListItem) {
  reviewModal.value.visible = true
  reviewModal.value.loading = true
  reviewModal.value.error = ''
  reviewModal.value.title = `${row.scriptName || '未命名剧本'} · ${row.scriptCode || '未生成'}`
  reviewModal.value.score = ''
  reviewModal.value.grade = ''
  reviewModal.value.coreAdvice = ''
  reviewModal.value.detailHtml = ''
  try {
    const detail = reviewCache.get(row.scriptId) || await getScriptSubmission(row.scriptId)
    reviewCache.set(row.scriptId, detail)
    const report = resolveAiReviewResult(detail)
    if (!report) {
      reviewModal.value.error = '暂无评审结果'
      return
    }
    const parsed = parseReviewReport(report)
    reviewModal.value.score = parsed.score
    reviewModal.value.grade = parsed.grade
    reviewModal.value.coreAdvice = parsed.coreAdvice
    reviewModal.value.detailHtml = parsed.detailHtml
  } catch (error) {
    console.error(error)
    reviewModal.value.error = '获取评审结果失败，请稍后重试'
  } finally {
    reviewModal.value.loading = false
  }
}

function closeReviewModal() {
  reviewModal.value.visible = false
}

async function removeDraft(row: ScriptSubmissionListItem) {
  if (!window.confirm('确认删除该草稿吗？')) return
  try {
    await deleteScriptSubmission(row.scriptId)
    Message.success('草稿已删除')
    if (records.value.length === 1 && page.value > 1) {
      page.value -= 1
    }
    loadList()
  } catch (error) {
    console.error(error)
  }
}

function auditClass(status?: string) {
  return {
    draft: status === 'draft',
    warning: status === 'submitted' || status === 'reviewing',
    success: status === 'approved',
    danger: status === 'rejected',
  }
}

function signClass(status?: string) {
  return {
    plain: status === 'none' || status === 'unsigned',
    pending: status === 'pending',
    signed: status === 'signed',
  }
}

function rowAuditText(row: ScriptSubmissionListItem) {
  return row.auditStatusText || '—'
}

function rowSignText(row: ScriptSubmissionListItem) {
  return row.signStatusText || '—'
}

function formatDateTime(value?: string) {
  return value ? dayjs(value).format('YYYY-MM-DD HH:mm:ss') : '—'
}

function resolveAiReviewResult(detail: ScriptSubmissionDetail) {
  const files = detail.files || []
  const currentMain = files.find((file) => file.fileType === 1 && file.isCurrent === 1 && file.aiReviewResult)
  if (currentMain?.aiReviewResult) return currentMain.aiReviewResult
  const latestMain = [...files]
    .filter((file) => file.fileType === 1 && file.aiReviewResult)
    .sort((a, b) => (b.versionNo || 0) - (a.versionNo || 0) || (b.fileId || 0) - (a.fileId || 0))[0]
  if (latestMain?.aiReviewResult) return latestMain.aiReviewResult
  return files.find((file) => file.aiReviewResult)?.aiReviewResult || ''
}

function parseReviewReport(report: string) {
  const normalized = (report || '').replace(/\r\n/g, '\n').trim()
  const scoreMatch = normalized.match(/总体潜力评分[:：]\s*(\d{1,3})\s*\/\s*100[（(]([^）)]+)[）)]/)
  const score = scoreMatch?.[1] || ''
  const grade = scoreMatch?.[2] || ''
  const coreAdvice = extractCoreAdvice(normalized)
  return {
    score,
    grade,
    coreAdvice,
    detailHtml: renderMarkdown(cleanReviewReport(normalized)),
  }
}

function cleanReviewReport(report: string) {
  const lines = report.split('\n')
  const filtered: string[] = []
  let skipNextMatchExplain = false

  for (const raw of lines) {
    const line = raw.trim()
    if (
      line === '《短剧商业潜力评估报告》' ||
      line === 'AI智能诊断｜商业适配度·结构风险·变现潜力' ||
      line.startsWith('## 收稿匹配度：') ||
      line.startsWith('收稿匹配度：')
    ) {
      skipNextMatchExplain = true
      continue
    }
    if (
      skipNextMatchExplain &&
      (line.startsWith('**匹配度说明：**') || line.startsWith('匹配度说明：'))
    ) {
      skipNextMatchExplain = false
      continue
    }
    if (line) {
      skipNextMatchExplain = false
    }
    filtered.push(raw)
  }

  return filtered.join('\n').replace(/\n{3,}/g, '\n\n').trim()
}

function extractCoreAdvice(report: string) {
  const patterns = [
    /\*\*核心建议[:：]\*\*\s*([^\n]+)/,
    /核心建议[:：]\s*([^\n]+)/,
  ]
  for (const pattern of patterns) {
    const match = report.match(pattern)
    if (match?.[1]) return cleanAdviceText(match[1])
  }

  const lines = report.split('\n')
  const adviceLineIndex = lines.findIndex((line) => line.includes('核心建议'))
  if (adviceLineIndex >= 0) {
    const current = lines[adviceLineIndex].replace(/^[-*\s]*/, '')
    const inlineValue = current.split(/核心建议[:：]/)[1]?.trim()
    if (inlineValue) return cleanAdviceText(inlineValue)
    for (let i = adviceLineIndex + 1; i < lines.length; i += 1) {
      const next = lines[i].trim()
      if (!next) continue
      if (/^(#{1,6}\s|---+$|\d+\.\s)/.test(next)) break
      return cleanAdviceText(next.replace(/^[-*]\s*/, ''))
    }
  }

  const suggestionMatch = report.match(/综合可操作建议[\s\S]*?\n\s*1\.\s+\*\*([^*]+)\*\*\s*([\s\S]*?)(?:\n\s*\n\s*2\.|\n\s*2\.|$)/)
  if (suggestionMatch) {
    const title = cleanAdviceText(suggestionMatch[1])
    const body = cleanAdviceText(suggestionMatch[2])
    return body ? `${title} ${body}` : title
  }

  const numberedMatch = report.match(/综合可操作建议[\s\S]*?\n\s*1\.\s+([^\n]+)/)
  if (numberedMatch?.[1]) {
    return cleanAdviceText(numberedMatch[1])
  }

  return ''
}

function cleanAdviceText(value: string) {
  return value
    .replace(/\*\*/g, '')
    .replace(/\|/g, ' ')
    .replace(/\s+/g, ' ')
    .trim()
}

function renderMarkdown(markdown: string) {
  const lines = markdown.split('\n')
  const html: string[] = []
  let paragraph: string[] = []
  let listType: 'ul' | 'ol' | '' = ''
  let inTable = false

  const flushParagraph = () => {
    if (!paragraph.length) return
    html.push(`<p>${inlineFormat(paragraph.join('<br>'))}</p>`)
    paragraph = []
  }
  const closeList = () => {
    if (!listType) return
    html.push(listType === 'ul' ? '</ul>' : '</ol>')
    listType = ''
  }
  const closeTable = () => {
    if (!inTable) return
    html.push('</tbody></table>')
    inTable = false
  }

  for (const raw of lines) {
    const line = raw.trim()
    if (!line) {
      flushParagraph()
      closeList()
      closeTable()
      continue
    }
    if (/^---+$/.test(line) || /^------+$/.test(line)) {
      flushParagraph()
      closeList()
      closeTable()
      html.push('<hr>')
      continue
    }
    if (line.startsWith('|') && line.endsWith('|')) {
      flushParagraph()
      closeList()
      const cells = line.split('|').slice(1, -1).map((item) => item.trim())
      if (cells.every((cell) => /^-+$/.test(cell.replace(/:/g, '')))) {
        continue
      }
      if (!inTable) {
        html.push('<table><tbody>')
        inTable = true
      }
      html.push(`<tr>${cells.map((cell) => `<td>${inlineFormat(cell)}</td>`).join('')}</tr>`)
      continue
    }
    closeTable()
    const heading = line.match(/^(#{1,6})\s+(.*)$/)
    if (heading) {
      flushParagraph()
      closeList()
      const level = Math.min(heading[1].length + 1, 6)
      html.push(`<h${level}>${inlineFormat(heading[2])}</h${level}>`)
      continue
    }
    const ordered = line.match(/^\d+\.\s+(.*)$/)
    if (ordered) {
      flushParagraph()
      if (listType !== 'ol') {
        closeList()
        html.push('<ol>')
        listType = 'ol'
      }
      html.push(`<li>${inlineFormat(ordered[1])}</li>`)
      continue
    }
    const unordered = line.match(/^[-*]\s+(.*)$/)
    if (unordered) {
      flushParagraph()
      if (listType !== 'ul') {
        closeList()
        html.push('<ul>')
        listType = 'ul'
      }
      html.push(`<li>${inlineFormat(unordered[1])}</li>`)
      continue
    }
    closeList()
    paragraph.push(escapeHtml(line))
  }

  flushParagraph()
  closeList()
  closeTable()
  return html.join('')
}

function inlineFormat(value: string) {
  return value
    .replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
    .replace(/\*(.+?)\*/g, '<em>$1</em>')
    .replace(/`(.+?)`/g, '<code>$1</code>')
}

function escapeHtml(value: string) {
  return value
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#39;')
}

function gradeClass(grade?: string) {
  if (!grade) return ''
  if (grade.startsWith('A') || grade.startsWith('S')) return 'grade-a'
  if (grade.startsWith('B')) return 'grade-b'
  if (grade.startsWith('C')) return 'grade-c'
  return 'grade-d'
}
</script>

<style scoped>
.submissions-page {
  color: #1d2129;
  padding: 0;
}

.page-section {
  margin-top: 16px;
}

.status-tabs-wrap {
  display: flex;
  justify-content: flex-end;
}

.status-tabs {
  display: flex;
  gap: 4px;
  background: #f2f3f5;
  padding: 4px;
  border-radius: 6px;
  flex-wrap: wrap;
}

.status-tab {
  padding: 6px 14px;
  font-size: 12px;
  border: none;
  border-radius: 4px;
  background: transparent;
  color: #86909c;
  cursor: pointer;
  font-family: inherit;
  white-space: nowrap;
  transition: all 0.15s;
}

.status-tab strong {
  margin-left: 4px;
  font-weight: 600;
}

.status-tab.active {
  background: #165dff;
  color: #fff;
  font-weight: 600;
}

.tbl-footer {
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
}

.action-space {
  flex-wrap: nowrap;
  gap: 4px;
}

:deep(.action-space .arco-space-item) {
  flex-shrink: 0;
}

:deep(.action-space.arco-space .arco-space-item) {
  margin-right: 0 !important;
}

:deep(.action-space .arco-btn-size-mini) {
  padding-inline: 10px;
}

.script-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.cell-work {
  min-width: 0;
}

.file-name-wrap {
  display: flex;
  gap: 10px;
  align-items: center;
}

.script-cover {
  width: 44px;
  height: 60px;
  border-radius: 4px;
  background: linear-gradient(145deg,#0d1b2a,#1a4080,#4d88e0);
  display: flex;
  align-items: center;
  justify-content: center;
  color: rgba(255,255,255,.85);
  font-size: 18px;
  flex-shrink: 0;
}

.file-icon {
  width: 36px;
  height: 36px;
  border-radius: 4px;
  background: #e8f3ff;
  color: #165dff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  flex-shrink: 0;
}

.script-name,
.file-name {
  font-size: 14px;
  font-weight: 600;
  color: #1d2129;
  margin-bottom: 4px;
}

.script-meta,
.file-meta {
  font-size: 12px;
  color: #86909c;
}

.status-pill {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 2px 8px;
  border-radius: 3px;
  border: 1px solid;
  font-size: 11px;
  font-weight: 500;
  white-space: nowrap;
}

.status-pill.success,
.status-pill.signed {
  background: #e8ffea;
  color: #00b42a;
  border-color: #b7eb8f;
}

.status-pill.warning,
.status-pill.pending {
  background: #fff7e8;
  color: #ff7d00;
  border-color: #ffd591;
}

.status-pill.danger {
  background: #ffece8;
  color: #f53f3f;
  border-color: #ffb0ad;
}

.status-pill.draft,
.status-pill.plain {
  background: #f2f3f5;
  color: #86909c;
  border-color: #e5e6eb;
}

.link-btn {
  font-size: 12px;
  color: #165dff;
  cursor: pointer;
  white-space: nowrap;
}

.link-btn:hover {
  text-decoration: underline;
}

.action-btn-sign {
  font-size: 12px;
  color: #fff;
  background: #165dff;
  padding: 3px 10px;
  border-radius: 4px;
  cursor: pointer;
  white-space: nowrap;
}

.action-btn-sign:hover {
  background: #4080ff;
}

.action-btn-del {
  font-size: 12px;
  color: #f53f3f;
  cursor: pointer;
  white-space: nowrap;
}

.action-btn-del:hover {
  text-decoration: underline;
}

.review-result-btn {
  font-size: 12px;
  color: #00b42a;
  cursor: pointer;
  white-space: nowrap;
}

.review-result-btn:hover {
  text-decoration: underline;
}

.footer-actions,
.pager-actions {
  display: flex;
  gap: 8px;
  align-items: center;
  flex-wrap: wrap;
}

.empty-wrap {
  padding: 48px 0;
  text-align: center;
  color: #86909c;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
}

.empty-icon {
  font-size: 36px;
}

.empty-title {
  font-size: 15px;
  font-weight: 600;
  color: #1d2129;
}

.empty-sub {
  font-size: 13px;
  color: #86909c;
}

.review-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 180px;
  color: #86909c;
  font-size: 13px;
  text-align: center;
}

.review-section + .review-section {
  margin-top: 20px;
}

.review-section-label {
  font-size: 11px;
  color: #86909c;
  margin-bottom: 12px;
}

.review-advice-card {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 10px 14px;
  margin-bottom: 14px;
  background: #fafafa;
  border: 1px solid #f0f0f0;
  border-radius: 6px;
}

.review-advice-label {
  flex-shrink: 0;
  font-size: 12px;
  font-weight: 600;
  color: #86909c;
  white-space: nowrap;
  margin-top: 1px;
}

.review-advice-text {
  font-size: 13px;
  color: #555;
  line-height: 1.8;
}

.review-grade {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 56px;
  padding: 3px 12px;
  border-radius: 4px;
  font-size: 13px;
  font-weight: 700;
  color: #fff;
}

.grade-a { background: #00b96b; }
.grade-b { background: #faad14; }
.grade-c { background: #ff7d00; }
.grade-d { background: #f53f3f; }

.review-markdown {
  color: #333;
  line-height: 1.8;
  font-size: 13px;
}

.review-markdown :deep(h2),
.review-markdown :deep(h3),
.review-markdown :deep(h4) {
  margin: 16px 0 8px;
  color: #1d2129;
  font-weight: 700;
}

.review-markdown :deep(h2) {
  font-size: 16px;
}

.review-markdown :deep(h3) {
  font-size: 14px;
}

.review-markdown :deep(h4) {
  font-size: 13px;
}

.review-markdown :deep(p) {
  margin: 0 0 10px;
}

.review-markdown :deep(hr) {
  border: none;
  border-top: 1px solid #f0f0f0;
  margin: 16px 0;
}

.review-markdown :deep(table) {
  width: 100%;
  border-collapse: collapse;
  margin: 10px 0 14px;
  font-size: 12px;
}

.review-markdown :deep(td) {
  border: 1px solid #f0f0f0;
  padding: 8px 10px;
  vertical-align: top;
}

.review-markdown :deep(tr:first-child td) {
  background: #fafafa;
  color: #86909c;
  font-weight: 600;
}

.review-markdown :deep(ul),
.review-markdown :deep(ol) {
  margin: 0 0 12px 18px;
  padding: 0;
}

.review-markdown :deep(li) {
  margin-bottom: 6px;
}

.review-markdown :deep(code) {
  padding: 1px 6px;
  border-radius: 4px;
  background: #f2f3f5;
  font-size: 12px;
}

.crumb-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 14px;
}

.crumb-link {
  border: none;
  background: transparent;
  color: #165dff;
  font-size: 13px;
  cursor: pointer;
  padding: 0;
  font-family: inherit;
}

.crumb-split {
  color: #c9cdd4;
}

.crumb-title {
  font-size: 15px;
  font-weight: 700;
  color: #1d2129;
}

.steps-card {
  padding: 18px 24px;
  display: flex;
  align-items: center;
  overflow-x: auto;
  margin-bottom: 14px;
}

.step-item {
  display: flex;
  align-items: center;
  flex-shrink: 0;
}

.step-dot {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: #e8e8e8;
  color: #999;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 700;
}

.step-dot.active,
.step-dot.done {
  background: #165dff;
  color: #fff;
}

.step-text {
  margin-left: 7px;
  color: #999;
  font-size: 13px;
  white-space: nowrap;
}

.step-text.active {
  color: #165dff;
  font-weight: 600;
}

.step-line {
  flex: 1;
  width: 60px;
  min-width: 24px;
  max-width: 60px;
  height: 1px;
  background: #e0e0e0;
  margin: 0 10px;
}

.step-line.done {
  background: #165dff;
}

.form-card {
  padding: 24px 32px 32px;
  overflow: visible;
}

.readonly-banner {
  margin-bottom: 18px;
  padding: 10px 12px;
  border-radius: 6px;
  background: #fff7e8;
  color: #ff7d00;
  border: 1px solid #ffd591;
  font-size: 13px;
}

.section-block + .section-block {
  margin-top: 24px;
  padding-top: 24px;
  border-top: 1px solid #f0f0f0;
}

.section-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 16px;
}

.section-title {
  font-size: 15px;
  font-weight: 700;
  color: #1a1a2e;
}

.section-desc {
  font-size: 12px;
  color: #86909c;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px 24px;
}

.field-row {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.field-row.full {
  grid-column: 1 / -1;
}

.field-label {
  font-size: 13px;
  font-weight: 500;
  color: #333;
}

.field-label.required::before {
  content: '*';
  color: #f53f3f;
  margin-right: 4px;
}

.field-main,
.textarea-wrap,
.inline-field {
  position: relative;
}

.field-input,
.field-select,
.field-textarea,
.mini-select {
  width: 100%;
  box-sizing: border-box;
  border: 1px solid #e5e6eb;
  border-radius: 6px;
  background: #f7f8fa;
  padding: 9px 12px;
  font-size: 13px;
  color: #333;
  outline: none;
  font-family: inherit;
}

.field-input:focus,
.field-select:focus,
.field-textarea:focus,
.mini-select:focus {
  border-color: #165dff;
  background: #fff;
}

.field-input:disabled,
.field-select:disabled,
.field-textarea:disabled,
.mini-select:disabled {
  background: #f7f8fa;
  color: #86909c;
}

.field-textarea {
  min-height: 108px;
  resize: vertical;
  line-height: 1.7;
}

.field-count {
  position: absolute;
  right: 12px;
  bottom: 8px;
  font-size: 12px;
  color: #c9cdd4;
}

.inline-field .field-input {
  padding-right: 48px;
}

.field-unit {
  position: absolute;
  right: 14px;
  top: 50%;
  transform: translateY(-50%);
  color: #86909c;
  font-size: 13px;
}

.radio-group {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  min-height: 36px;
  align-items: center;
}

.radio-item {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #333;
  cursor: pointer;
  white-space: nowrap;
}

.radio-item input {
  accent-color: #165dff;
}

.radio-item.active {
  color: #165dff;
  font-weight: 500;
}

.radio-item.disabled {
  cursor: not-allowed;
  color: #86909c;
}

.upload-panel {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 240px;
  gap: 14px;
  margin-bottom: 16px;
}

.upload-main,
.upload-side {
  border: 1px dashed #d0d9ff;
  border-radius: 8px;
  background: #f5f8ff;
  padding: 24px;
}

.upload-main {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}

.upload-icon {
  font-size: 32px;
  margin-bottom: 10px;
}

.upload-title {
  font-size: 14px;
  font-weight: 700;
  color: #1a1a2e;
}

.upload-desc,
.upload-side-tip {
  margin: 6px 0 16px;
  font-size: 12px;
  color: #86909c;
  line-height: 1.7;
}

.upload-side {
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.hidden-input {
  display: none;
}

.file-table-wrap {
  border: 1px solid #e5e6eb;
  border-radius: 8px;
  overflow: hidden;
  background: #fff;
}

.mini-select {
  width: auto;
  height: 28px;
  padding: 0 8px;
  background: #fff;
}

.mono {
  font-family: monospace;
}

.summary-block {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
}

.summary-item {
  padding: 14px;
  border-radius: 8px;
  background: #f7f8fa;
  display: flex;
  flex-direction: column;
  gap: 5px;
  color: #86909c;
  font-size: 12px;
}

.summary-item strong {
  color: #1d2129;
  font-size: 13px;
}

.footer-actions {
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
  justify-content: flex-end;
}

.footer-actions.center {
  justify-content: center;
}

.success-card {
  max-width: 600px;
  margin: 0 auto;
  padding: 60px 32px;
  text-align: center;
}

.success-icon {
  width: 72px;
  height: 72px;
  margin: 0 auto 20px;
  border-radius: 50%;
  background: #f0fff7;
  border: 2px solid #00b96b;
  color: #00b96b;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
}

.success-title {
  font-size: 20px;
  font-weight: 700;
  color: #1a1a2e;
  margin-bottom: 10px;
}

.success-desc {
  font-size: 13px;
  line-height: 1.8;
  color: #666;
  margin-bottom: 28px;
}

.success-meta {
  margin: 0 auto 24px;
  border-radius: 8px;
  background: #f7f8fa;
  padding: 16px 20px;
  text-align: left;
  line-height: 2;
  color: #666;
  font-size: 13px;
}

.success-meta strong {
  color: #1a1a2e;
}

@media (max-width: 1200px) {
  .page-top,
  .toolbar-card {
    flex-direction: column;
    align-items: stretch;
  }

  .toolbar-actions {
    margin-left: 0;
  }

  .upload-panel,
  .form-grid,
  .summary-block {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .submission-table,
  .file-table {
    min-width: 760px;
  }

  .table-card,
  .file-table-wrap {
    overflow-x: auto;
  }

  .form-card,
  .steps-card,
  .success-card {
    padding: 18px;
  }

  .search-box {
    flex-basis: auto;
  }
}


/* 投递剧本表单：贴近上传短剧页面 */
.form-steps-card {
  padding: 14px 18px 18px;
}
.steps-bar {
  display: flex;
  align-items: flex-start;
  position: relative;
  width: 100%;
}
.form-steps-card .step-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
  text-align: center;
}
.form-steps-card .step-dot {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  border: 2px solid #e5e6eb;
  background: #fff;
  color: #86909c;
  margin-bottom: 6px;
  position: relative;
  z-index: 1;
}
.form-steps-card .step-dot.now {
  border-color: #165dff;
  background: #165dff;
  color: #fff;
}
.form-steps-card .step-dot.done {
  border-color: #00b42a;
  background: #00b42a;
  color: #fff;
}
.form-steps-card .step-label {
  font-size: 12px;
  font-weight: 600;
  color: #86909c;
}
.form-steps-card .step-label.now {
  color: #165dff;
}
.form-steps-card .step-sub {
  font-size: 11px;
  color: #c9cdd4;
  margin-top: 2px;
}
.form-steps-card .step-line {
  position: absolute;
  top: 13px;
  left: 50%;
  right: -50%;
  width: auto;
  min-width: 0;
  max-width: none;
  height: 2px;
  background: #e5e6eb;
  z-index: 0;
  margin: 0;
}
.form-steps-card .step-line.done {
  background: #00b42a;
}
.submission-upload-card {
  padding: 0;
  overflow: hidden;
}
.card-hd {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 18px;
  border-bottom: 1px solid #f0f0f0;
}
.hd-icon {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  background: #e8f3ff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  flex-shrink: 0;
}
.hd-title {
  font-size: 14px;
  font-weight: 600;
}
.hd-desc {
  font-size: 12px;
  color: #86909c;
  margin-top: 2px;
}
.readonly-tip {
  margin: 16px 18px 0;
  padding: 10px 14px;
  background: #fffbe6;
  border-left: 3px solid #faad14;
  border-radius: 4px;
  font-size: 12px;
  color: #ad6800;
}
.readonly-panel {
  opacity: .88;
}
.submission-upload-card .form-body {
  padding: 24px 32px 32px;
}
.submission-upload-card .req {
  color: #f53f3f;
}
.s-hd {
  font-size: 15px;
  font-weight: 700;
  color: #1a1a2e;
  margin-bottom: 16px;
}
.fr {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
}
.fr-lbl {
  width: 110px;
  flex-shrink: 0;
  text-align: right;
  padding-right: 16px;
  font-size: 13px;
  color: #333;
  line-height: 1.5;
}
.fr-val {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.inp-box,
.sel-box {
  display: flex;
  align-items: center;
  background: #f7f8fa;
  border: 1px solid #e8e8e8;
  border-radius: 6px;
  overflow: hidden;
  transition: border-color .15s;
}
.inp-box:focus-within,
.sel-box:focus-within {
  border-color: #165dff;
  background: #fff;
}
.fr-input,
.fr-select {
  flex: 1;
  border: none;
  outline: none;
  padding: 9px 12px;
  font-size: 13px;
  background: transparent;
  color: #333;
  font-family: inherit;
}
.fr-select {
  appearance: none;
  cursor: pointer;
}
.inp-cnt {
  font-size: 12px;
  color: #bbb;
  padding: 0 12px;
  white-space: nowrap;
  flex-shrink: 0;
}
.inp-unit {
  font-size: 13px;
  color: #666;
  padding: 8px 14px;
  border-left: 1px solid #e8e8e8;
  background: #f0f0f0;
  white-space: nowrap;
  flex-shrink: 0;
}
.sel-caret {
  font-size: 14px;
  color: #999;
  padding: 0 12px;
  pointer-events: none;
  flex-shrink: 0;
}
.ta-box {
  background: #f7f8fa;
  border: 1px solid #e8e8e8;
  border-radius: 6px;
  padding: 10px 12px;
  transition: border-color .15s;
}
.ta-box:focus-within {
  border-color: #165dff;
  background: #fff;
}
.fr-textarea {
  width: 100%;
  border: none;
  outline: none;
  background: transparent;
  font-size: 13px;
  color: #333;
  resize: none;
  font-family: inherit;
  line-height: 1.7;
  box-sizing: border-box;
}
.ta-cnt {
  text-align: right;
  font-size: 12px;
  color: #bbb;
  margin-top: 4px;
}
.fr-radio-group {
  display: flex;
  gap: 24px;
  flex-wrap: wrap;
}
.fr-radio {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  font-size: 13px;
  color: #333;
  user-select: none;
}
.fr-radio input[type="radio"] {
  display: none;
}
.fr-radio::before {
  content: '';
  width: 16px;
  height: 16px;
  border-radius: 50%;
  border: 2px solid #d9d9d9;
  flex-shrink: 0;
  display: inline-block;
  transition: all .15s;
}
.fr-radio.active::before {
  border-color: #165dff;
  background: #165dff;
  box-shadow: inset 0 0 0 3px #fff;
}
.file-section-hd {
  margin-top: 28px;
  padding-top: 24px;
  border-top: 1px solid #f0f0f0;
  margin-bottom: 6px;
}
.file-section-desc {
  font-size: 13px;
  color: #999;
  margin-bottom: 16px;
}
.drop-zone {
  border: 2px dashed #c8d8ff;
  border-radius: 8px;
  background: #f5f8ff;
  padding: 32px;
  text-align: center;
  margin-bottom: 16px;
  cursor: pointer;
  transition: all .2s;
}
.drop-zone:hover {
  border-color: #165dff;
  background: #eef3ff;
}
.drop-zone.disabled {
  cursor: default;
}
.drop-icon {
  font-size: 36px;
  margin-bottom: 10px;
}
.drop-text {
  font-size: 14px;
  color: #333;
  margin-bottom: 4px;
}
.drop-sub {
  font-size: 12px;
  color: #999;
  margin-bottom: 3px;
}
.link {
  color: #165dff;
  text-decoration: underline;
  cursor: pointer;
}
.ep-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}
.ep-bar-title {
  font-size: 13px;
  font-weight: 600;
  color: #1d2129;
}
.btn-attach {
  padding: 6px 12px;
}
.no-episodes {
  padding: 16px;
  text-align: center;
  color: #86909c;
  border: 1px solid #f0f0f0;
  border-radius: 6px;
  background: #fafafa;
  font-size: 13px;
}
.ep-head,
.ep-row {
  display: grid;
  grid-template-columns: 2fr 90px 90px 130px 100px 90px;
  align-items: center;
}
.ep-head {
  padding: 8px 12px;
  background: #fafafa;
  border: 1px solid #f0f0f0;
  border-radius: 6px 6px 0 0;
  font-size: 12px;
  color: #86909c;
}
.ep-row {
  padding: 10px 12px;
  border: 1px solid #f0f0f0;
  border-top: none;
  background: #fff;
}
.ep-row:last-child {
  border-radius: 0 0 6px 6px;
}
.ep-name {
  font-size: 12px;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.ep-size {
  font-size: 12px;
  color: #666;
}
.ep-status {
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 3px;
}
.ep-status.success {
  border: 1px solid #b7eb8f;
  color: #00b42a;
  background: #e8ffea;
}
.link-red {
  border: none;
  background: transparent;
  padding: 0;
  font-size: 12px;
  color: #f53f3f;
  cursor: pointer;
  font-family: inherit;
}
.link-red:hover {
  text-decoration: underline;
}
.submission-upload-card .form-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 18px;
  border-top: 1px solid #f0f0f0;
  margin: 0;
}
.footer-right {
  display: flex;
  gap: 10px;
}
.btn-outline {
  padding: 8px 20px;
  border: 1px solid #165dff;
  border-radius: 6px;
  background: #fff;
  font-size: 13px;
  color: #165dff;
  cursor: pointer;
  font-family: inherit;
}
.btn-outline:hover:not(:disabled) {
  background: #e8f3ff;
}
.submission-upload-card .btn-default,
.submission-upload-card .btn-primary {
  height: auto;
  padding: 8px 20px;
}
.submission-upload-card .btn-primary {
  padding: 8px 22px;
  border: none;
  font-weight: 600;
}
.script-summary-block {
  margin-top: 20px;
}
@media (max-width: 900px) {
  .fr {
    align-items: flex-start;
    flex-direction: column;
  }
  .fr-lbl {
    width: auto;
    text-align: left;
    padding-right: 0;
  }
  .ep-head,
  .ep-row {
    grid-template-columns: 220px 90px 90px 130px 100px 90px;
    min-width: 720px;
  }
  .script-file-list {
    overflow-x: auto;
  }
}



/* new-ui-style-overrides */
.submission-page,
.submissions-page,
.page-top,
.page-card,
.tbl-wrap,
.filter-bar,
.stat-card,
.empty-wrap,
.upload-entry-card {
  border-radius: 14px;
}

</style>
