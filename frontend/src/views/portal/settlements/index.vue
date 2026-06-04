<template>
  <DashboardPageRoot>
    <div class="settlements-page">
      <section class="page-section">
        <DashboardFilterPanel
          v-model="filterModel"
          title="筛选条件"
          description="按年份筛选结算记录"
          :fields="filterFields"
          :default-value="defaultFilters"
          :search-loading="loading"
          :reset-loading="loading"
          @search="applyFilter"
          @reset="resetFilter" />
      </section>

      <section class="page-section">
        <DashboardSectionCard :title="pageTitle" :description="pageSubtitle">
          <div class="skpi-grid">
            <DashboardOverviewCard
              v-for="card in overviewCards"
              :key="card.title"
              :title="card.title"
              :value="card.value"
              :tone="card.tone"
              :precision="2"
              unit="元"
              :footer="card.footer"
              :footer-class="card.footerClass" />
          </div>
        </DashboardSectionCard>
      </section>

      <section class="page-section">
        <DashboardSectionCard title="结算明细" body-padding="18px 20px 16px">
          <template #extra>
            <a-space>
              <a-button
                size="small"
                :disabled="!projectRecords.length"
                @click="handleExport">
                导出账单
              </a-button>
            </a-space>
          </template>

          <a-table
            class="settlement-table-arco"
            :data="projectRecords"
            :loading="loading"
            :bordered="true"
            :pagination="false"
            :scroll="{ x: 1480 }"
            row-key="projectId">
            <template #columns>
              <a-table-column :title="firstColumnTitle" :width="260">
                <template #cell="{ record }">
                  <div class="cell-work">
                    <div class="cell-title">{{ record.workName || '—' }}</div>
                  </div>
                </template>
              </a-table-column>

              <a-table-column title="合同编号" :width="180">
                <template #cell="{ record }">
                  <span class="mono">{{ record.contractNo || '—' }}</span>
                </template>
              </a-table-column>

              <a-table-column title="合同保底金" :width="160" align="right">
                <template #cell="{ record }">
                  {{ moneyText(record.totalGuaranteeAmount) }}
                </template>
              </a-table-column>

              <a-table-column
                title="小程序累计分成金额汇总"
                :width="200"
                align="right">
                <template #cell="{ record }">
                  {{ moneyText(record.miniProgramShare) }}
                </template>
              </a-table-column>

              <a-table-column
                title="端原生累计分成金额汇总"
                :width="200"
                align="right">
                <template #cell="{ record }">
                  {{ moneyText(record.nativeShare) }}
                </template>
              </a-table-column>

              <a-table-column
                title="红果累计分成金额汇总"
                :width="200"
                align="right">
                <template #cell="{ record }">
                  {{ moneyText(record.hongguoShare) }}
                </template>
              </a-table-column>

              <a-table-column
                title="拼多多累计分成金额汇总"
                :width="200"
                align="right">
                <template #cell="{ record }">
                  {{ moneyText(record.pddShare) }}
                </template>
              </a-table-column>

              <a-table-column
                title="累计分成金额汇总"
                :width="200"
                align="right">
                <template #cell="{ record }">
                  {{ moneyText(record.totalShare) }}
                </template>
              </a-table-column>

              <a-table-column title="已付金额" :width="160" align="right">
                <template #cell="{ record }">
                  {{ moneyText(record.settledAmount) }}
                </template>
              </a-table-column>

              <a-table-column title="税损金额（元）" :width="150" align="right">
                <template #cell="{ record }">
                  {{ moneyText(record.taxLossAmount) }}
                </template>
              </a-table-column>

              <a-table-column title="操作" :width="120" fixed="right">
                <template #cell="{ record }">
                  <a-button type="text" @click="openWorkDrawer(record)">
                    查看详情
                  </a-button>
                </template>
              </a-table-column>
            </template>

            <template #empty>
              <a-empty description="暂无结算记录" />
            </template>
          </a-table>

          <div v-if="projectTotal > 0" class="table-footer">
            <a-pagination
              v-model:current="projectPage"
              :total="projectTotal"
              :page-size="projectPageSize"
              :show-page-size="false"
              show-total
              @change="changeProjectPage" />
          </div>
        </DashboardSectionCard>
      </section>

      <a-drawer
        v-model:visible="workDrawerVisible"
        :width="820"
        title="结算详情"
        unmount-on-close
        @cancel="closeWorkDrawer">
        <template #title>
          {{ selectedWork?.contractNo || '结算详情' }}
        </template>

        <a-space direction="vertical" size="large" fill>
          <a-card v-if="selectedWork" :bordered="true">
            <a-descriptions :column="2" bordered>
              <a-descriptions-item label="作品名称">
                {{ selectedWork.workName || '—' }}
              </a-descriptions-item>
              <a-descriptions-item label="项目ID">
                {{ selectedWork.projectId || '—' }}
              </a-descriptions-item>
              <a-descriptions-item label="合同编号">
                <span class="mono">{{ selectedWork.contractNo || '—' }}</span>
              </a-descriptions-item>
              <a-descriptions-item label="当前收入累计">
                {{ moneyText(selectedWork.totalShare) }}
              </a-descriptions-item>
            </a-descriptions>
          </a-card>

          <a-row v-if="selectedWork" :gutter="16">
            <a-col :span="12">
              <a-card :bordered="true">
                <a-statistic
                  title="可提现"
                  :value="withdrawableAmount"
                  :precision="2"
                  :show-group-separator="true">
                  <template #prefix>¥</template>
                </a-statistic>
              </a-card>
            </a-col>
            <a-col :span="12">
              <a-card :bordered="true">
                <a-statistic
                  title="已提现"
                  :value="Number(selectedWork.settledAmount || 0)"
                  :precision="2"
                  :show-group-separator="true">
                  <template #prefix>¥</template>
                </a-statistic>
              </a-card>
            </a-col>
          </a-row>

          <a-card :bordered="true">
            <template #title>分成收益</template>

            <a-table
              :data="workPeriods"
              :loading="workPeriodsLoading"
              :bordered="true"
              :pagination="false"
              row-key="settlementId">
              <template #columns>
                <a-table-column title="账期" :width="120">
                  <template #cell="{ record }">
                    {{ periodLabel(record.settlementPeriod) }}
                  </template>
                </a-table-column>

                <a-table-column title="收益金额" :width="150" align="right">
                  <template #cell="{ record }">
                    {{ moneyText(record.settlementAmount) }}
                  </template>
                </a-table-column>

                <a-table-column title="税损金额" :width="150" align="right">
                  <template #cell="{ record }">
                    {{ moneyText(record.taxLossAmount) }}
                  </template>
                </a-table-column>

                <a-table-column title="提现状态" :width="120">
                  <template #cell="{ record }">
                    <a-tag :color="periodStatusTagColor(record)" bordered>
                      {{ periodStatusLabel(record) }}
                    </a-tag>
                  </template>
                </a-table-column>

                <a-table-column title="操作" :width="220">
                  <template #cell="{ record }">
                    <a-space wrap>
                      <template v-if="isPeriodUnavailable(record)">
                        <a-button
                          type="text"
                          @click="openBillDetail(record.settlementId)">
                          查看结算单
                        </a-button>
                      </template>
                      <template
                        v-else-if="
                          isPeriodPaid(record) || isPeriodProcessing(record)
                        ">
                        <a-button
                          type="text"
                          @click="openAttachmentModal(record)">
                          查看发票
                        </a-button>
                        <a-button
                          type="text"
                          @click="openBillDetail(record.settlementId)">
                          查看结算单
                        </a-button>
                      </template>
                      <template v-else>
                        <a-button
                          type="primary"
                          size="mini"
                          @click="openSettleModal(record)">
                          发起结算
                        </a-button>
                        <a-button
                          type="text"
                          @click="openBillDetail(record.settlementId)">
                          查看结算单
                        </a-button>
                      </template>
                    </a-space>
                  </template>
                </a-table-column>
              </template>

              <template #empty>
                <a-empty description="暂无账期数据" />
              </template>
            </a-table>
          </a-card>
        </a-space>
      </a-drawer>

      <a-modal
        v-model:visible="settleModalVisible"
        title="发起结算"
        :ok-loading="submittingAttachments"
        ok-text="确认发起结算"
        cancel-text="取消"
        :mask-closable="true"
        :on-before-ok="submitSettleAttachments"
        @cancel="closeSettleModal">
        <a-space direction="vertical" size="large" fill>
          <a-card :bordered="true">
            <template #title>上传发票</template>
            <template #extra>
              <span class="required-mark">*</span>
            </template>
            <a-upload
              :show-file-list="false"
              :custom-request="
                (option: any) => {
                  handleUploadRequest(option, 'receipt')
                  return {}
                }
              "
              accept=".pdf,.jpg,.jpeg,.png"
              multiple>
              <template #upload-button>
                <a-button :loading="receiptUploading">选择发票文件</a-button>
              </template>
            </a-upload>
            <a-list
              v-if="receiptFiles.length"
              class="file-list"
              :bordered="false">
              <a-list-item
                v-for="(file, index) in receiptFiles"
                :key="`${file.ossUrl}-${index}`">
                <template #actions>
                  <a-button
                    type="text"
                    status="danger"
                    @click="removeUploadedFile('receipt', index)">
                    删除
                  </a-button>
                </template>
                <a-list-item-meta
                  :title="file.fileName || fileNameFromUrl(file.ossUrl)"
                  :description="`${formatFileSize(file.fileSize)} · 上传成功`" />
              </a-list-item>
            </a-list>
          </a-card>

          <a-card :bordered="true">
            <template #title>上传结算附件</template>
            <template #extra>
              <span class="required-mark">*</span>
            </template>
            <a-upload
              :show-file-list="false"
              :custom-request="
                (option: any) => {
                  handleUploadRequest(option, 'document')
                  return {}
                }
              "
              accept=".pdf"
              multiple>
              <template #upload-button>
                <a-button :loading="documentUploading">选择结算附件</a-button>
              </template>
            </a-upload>
            <a-list
              v-if="documentFiles.length"
              class="file-list"
              :bordered="false">
              <a-list-item
                v-for="(file, index) in documentFiles"
                :key="`${file.ossUrl}-${index}`">
                <template #actions>
                  <a-button
                    type="text"
                    status="danger"
                    @click="removeUploadedFile('document', index)">
                    删除
                  </a-button>
                </template>
                <a-list-item-meta
                  :title="file.fileName || fileNameFromUrl(file.ossUrl)"
                  :description="`${formatFileSize(file.fileSize)} · 上传成功`" />
              </a-list-item>
            </a-list>
          </a-card>
        </a-space>
      </a-modal>

      <a-modal
        v-model:visible="attachmentModalVisible"
        title="已上传文件"
        :footer="false"
        :mask-closable="true"
        @cancel="closeAttachmentModal">
        <a-space direction="vertical" size="large" fill>
          <a-spin :loading="attachmentLoading" tip="文件加载中…">
            <a-card :bordered="true">
              <template #title>发票</template>
              <a-empty
                v-if="!attachmentGroup.receiptFiles.length"
                description="暂无发票文件" />
              <a-list v-else :bordered="false">
                <a-list-item
                  v-for="file in attachmentGroup.receiptFiles"
                  :key="file.attachmentId">
                  <template #actions>
                    <a-button type="text" @click="openFile(file.ossUrl)"
                      >预览</a-button
                    >
                    <a-button
                      type="text"
                      @click="downloadFile(file.ossUrl, file.fileName)"
                      >下载</a-button
                    >
                  </template>
                  <a-list-item-meta
                    :title="file.fileName || fileNameFromUrl(file.ossUrl)"
                    :description="`${formatFileSize(file.fileSize)} · ${file.createTime ? formatDateTime(file.createTime) : '—'}`" />
                </a-list-item>
              </a-list>
            </a-card>

            <a-card :bordered="true">
              <template #title>结算附件</template>
              <a-empty
                v-if="!attachmentGroup.documentFiles.length"
                description="暂无结算附件" />
              <a-list v-else :bordered="false">
                <a-list-item
                  v-for="file in attachmentGroup.documentFiles"
                  :key="file.attachmentId">
                  <template #actions>
                    <a-button type="text" @click="openFile(file.ossUrl)"
                      >预览</a-button
                    >
                    <a-button
                      type="text"
                      @click="downloadFile(file.ossUrl, file.fileName)"
                      >下载</a-button
                    >
                  </template>
                  <a-list-item-meta
                    :title="file.fileName || fileNameFromUrl(file.ossUrl)"
                    :description="`${formatFileSize(file.fileSize)} · ${file.createTime ? formatDateTime(file.createTime) : '—'}`" />
                </a-list-item>
              </a-list>
            </a-card>
          </a-spin>
        </a-space>
      </a-modal>

      <a-modal
        v-model:visible="billVisible"
        :title="`结算单详情`"
        :footer="false"
        :width="920"
        :mask-closable="true"
        @cancel="closeBillModal">
        <a-spin :loading="billLoading" tip="账单详情加载中…">
          <template v-if="billDetail">
            <a-space direction="vertical" size="large" fill>
              <a-alert type="info" show-icon>
                {{ billDetail.dramaTitle || selectedWork?.workName || '—' }} ·
                {{ billDetail.settlementNo || '—' }}
              </a-alert>

              <a-descriptions :column="3" bordered size="large">
                <a-descriptions-item label="结算单号">
                  <span class="mono">{{ billDetail.settlementNo || '—' }}</span>
                </a-descriptions-item>
                <a-descriptions-item label="税率">
                  {{
                    billDetail.taxRate != null ? `${billDetail.taxRate}%` : '—'
                  }}
                </a-descriptions-item>
                <a-descriptions-item label="结算周期">
                  {{ settlementPeriodLabel(billDetail.settlementPeriod) }}
                </a-descriptions-item>
              </a-descriptions>

              <a-card :bordered="true">
                <template #title>结算明细</template>
                <a-table
                  :data="[billDetail]"
                  :bordered="true"
                  :pagination="false"
                  row-key="settlementId">
                  <template #columns>
                    <a-table-column :title="firstColumnTitle">
                      <template #cell="{ record }">
                        {{ record.dramaTitle || selectedWork?.workName || '—' }}
                      </template>
                    </a-table-column>
                    <a-table-column title="合同编号" :width="180">
                      <template #cell="{ record }">
                        <span class="mono">{{ record.contractNo || '—' }}</span>
                      </template>
                    </a-table-column>
                    <a-table-column title="净利润" :width="140" align="right">
                      <template #cell="{ record }">
                        {{ moneyText(record.cooperationProfit) }}
                      </template>
                    </a-table-column>
                    <a-table-column title="税损金额" :width="140" align="right">
                      <template #cell="{ record }">
                        {{ moneyText(record.taxLossAmount) }}
                      </template>
                    </a-table-column>
                    <a-table-column title="结算金额" :width="160" align="right">
                      <template #cell="{ record }">
                        {{ moneyText(record.settlementAmount) }}
                      </template>
                    </a-table-column>
                    <a-table-column title="分成比例" :width="160" align="right">
                      <template #cell="{ record }">
                        {{
                          shareRatioText(record.shareMethod, record.shareRatio)
                        }}
                      </template>
                    </a-table-column>
                  </template>
                </a-table>
              </a-card>

              <a-descriptions :column="2" bordered size="large">
                <a-descriptions-item label="收款主体">
                  {{ billDetail.payeeEntity || '—' }}
                </a-descriptions-item>
                <a-descriptions-item label="银行">
                  {{ billDetail.payeeBank || '—' }}
                </a-descriptions-item>
                <a-descriptions-item label="卡号">
                  <span class="mono">{{ billDetail.payeeAccount || '—' }}</span>
                </a-descriptions-item>
                <a-descriptions-item label="付款主体">
                  {{ billDetail.payerEntity || '—' }}
                </a-descriptions-item>
                <a-descriptions-item label="纳税人识别号">
                  <span class="mono">{{ billDetail.payerTaxNo || '—' }}</span>
                </a-descriptions-item>
                <a-descriptions-item label="开户行及账号">
                  {{ payerBankAccountText(billDetail) }}
                </a-descriptions-item>
                <a-descriptions-item label="地址及电话">
                  {{ payerAddressPhoneText(billDetail) }}
                </a-descriptions-item>
                <a-descriptions-item label="发票类型">
                  {{ billDetail.invoiceType || '—' }}
                </a-descriptions-item>
                <a-descriptions-item label="开票内容">
                  {{ billDetail.invoiceContent || '—' }}
                </a-descriptions-item>
                <a-descriptions-item label="到账日期">
                  {{ billDetail.paymentDate || '待到账' }}
                </a-descriptions-item>
              </a-descriptions>

              <a-space class="modal-actions">
                <a-button @click="closeBillModal">关闭</a-button>
                <a-button type="primary" @click="downloadBill"
                  >下载结算单</a-button
                >
              </a-space>
            </a-space>
          </template>
        </a-spin>
      </a-modal>
    </div>
  </DashboardPageRoot>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import dayjs from 'dayjs'
import { Message } from '@arco-design/web-vue'
import {
  confirmSettlement,
  downloadSettlementBillExcel,
  getSettlementCenterList,
  getSettlementAttachments,
  getSettlementBillDetail,
  getSettlementWorkPeriods,
  listSettlements,
  saveSettlementAttachments,
} from '@/api/settlement'
import { uploadFile } from '@/api/file'
import { useUserStore } from '@/store'
import DashboardFilterPanelRaw from '@/components/dashboard-page/filter-panel.vue'
import DashboardOverviewCardRaw from '@/components/dashboard-page/overview-card.vue'
import DashboardPageRootRaw from '@/components/dashboard-page/root.vue'
import DashboardSectionCardRaw from '@/components/dashboard-page/section-card.vue'
import type {
  SettlementAttachmentGroup,
  SettlementAttachmentSaveFile,
  SettlementBillDetail,
  SettlementDataCenterItem,
  SettlementDataCenterPageResult,
  SettlementDataCenterSummary,
  SettlementListItem,
  SettlementListResult,
  SettlementWorkPeriodItem,
} from '@/types'

const DashboardFilterPanel = DashboardFilterPanelRaw as any
const DashboardOverviewCard = DashboardOverviewCardRaw as any
const DashboardPageRoot = DashboardPageRootRaw as any
const DashboardSectionCard = DashboardSectionCardRaw as any

const userStore = useUserStore()
const isScriptwriter = computed(
  () => userStore.userInfo?.memberType === 'scriptwriter',
)
const pageTitle = computed(() =>
  isScriptwriter.value ? '剧本结算中心' : '短剧结算中心',
)
const pageSubtitle = computed(() =>
  isScriptwriter.value ? '剧本版权稿酬结算记录' : '全部稿酬结算记录',
)
const firstColumnTitle = computed(() =>
  isScriptwriter.value ? '剧本名称' : '短剧名称',
)
const overviewCards = computed(() => [
  {
    title: '可结算金额',
    value: availableAmount.value,
    tone: 'green',
    footer: availableTip.value,
    footerClass: '',
  },
  {
    title: '提现中金额',
    value: processingAmount.value,
    tone: 'blue',
    footer: '处理中 · 预计 3 个工作日内到账',
    footerClass: '',
  },
  {
    title: '已结算金额',
    value: paidAmount.value,
    tone: 'orange',
    footer: `含本年度 ${fmt(yearPaidAmount.value)}`,
    footerClass: 'up',
  },
  {
    title: '总金额',
    value: totalAmount.value,
    tone: 'gray',
    footer: '可结算 + 提现中 + 已结算',
    footerClass: '',
  },
])

const loading = ref(true)
const overview = ref<SettlementListResult | null>(null)
const projectRecords = ref<SettlementDataCenterItem[]>([])
const projectSummary = ref<SettlementDataCenterSummary | null>(null)
const projectTotal = ref(0)
const projectPage = ref(1)
const projectPageSize = ref(10)
const filterModel = ref({ year: 'all' })
const defaultFilters = { year: 'all' }
const activeYear = ref('all')

const billVisible = ref(false)
const billLoading = ref(false)
const billDetail = ref<SettlementBillDetail | null>(null)

const workDrawerVisible = ref(false)
const workPeriodsLoading = ref(false)
const selectedWork = ref<SettlementDataCenterItem | null>(null)
const workPeriods = ref<SettlementWorkPeriodItem[]>([])

const settleModalVisible = ref(false)
const submittingAttachments = ref(false)
const selectedPeriod = ref<SettlementWorkPeriodItem | null>(null)
const receiptUploading = ref(false)
const documentUploading = ref(false)
const receiptFiles = ref<SettlementAttachmentSaveFile[]>([])
const documentFiles = ref<SettlementAttachmentSaveFile[]>([])

const attachmentModalVisible = ref(false)
const attachmentLoading = ref(false)
const attachmentGroup = ref<SettlementAttachmentGroup>({
  receiptFiles: [],
  documentFiles: [],
})

const currentYear = dayjs().format('YYYY')

const overviewRecords = computed(() => overview.value?.records ?? [])
const filteredOverviewRecords = computed(() =>
  overviewRecords.value.filter((item) => {
    if (activeYear.value === 'all') return true
    return getYear(item) === activeYear.value
  }),
)

const yearOptions = computed(() => {
  const years = new Set<string>([currentYear])
  overviewRecords.value.forEach((item) => {
    const year = getYear(item)
    if (year) years.add(year)
  })
  projectRecords.value.forEach((item) => {
    const year = String(item.launchDate || '').slice(0, 4)
    if (year) years.add(year)
  })
  return Array.from(years)
    .filter(Boolean)
    .sort((a, b) => Number(b) - Number(a))
})

const filterFields = computed(() => [
  {
    key: 'year',
    label: '年份',
    type: 'select',
    placeholder: '全部年份',
    options: [
      { label: '全部年份', value: 'all' },
      ...yearOptions.value.map((year) => ({ label: year, value: year })),
    ],
  },
])

const projectTotalShare = computed(() =>
  Number(
    projectSummary.value?.totalShareTotal ??
      sumBy(projectRecords.value, 'totalShare'),
  ),
)
const projectSettledAmount = computed(() =>
  Number(
    projectSummary.value?.settledAmountTotal ??
      sumBy(projectRecords.value, 'settledAmount'),
  ),
)
const projectOutstandingAmount = computed(() =>
  Math.max(projectTotalShare.value - projectSettledAmount.value, 0),
)
const projectProcessingAmount = computed(() =>
  filteredOverviewRecords.value
    .filter((item) => item.settlementStatus === 'processing')
    .reduce((sum, item) => sum + outstandingAmount(item), 0),
)

const totalAmount = computed(() =>
  availableAmount.value + processingAmount.value + paidAmount.value,
)
const paidAmount = computed(() =>
  filteredOverviewRecords.value
    .filter((item) => {
      const settlementAmount = Number(item.settlementAmount || 0)
      const paid = Number(item.paidAmount || 0)
      return (
        item.settlementStatus === 'withdrawn' ||
        (settlementAmount > 0 && paid >= settlementAmount)
      )
    })
    .reduce((sum, item) => sum + Number(item.settlementAmount || 0), 0),
)
const processingAmount = computed(() => projectProcessingAmount.value)
const projectWithdrawableAmount = computed(() =>
  Math.max(projectOutstandingAmount.value - processingAmount.value, 0),
)
const availableAmount = computed(() =>
  filteredOverviewRecords.value
    .filter((item) => {
      const settlementAmount = Number(item.settlementAmount || 0)
      const paid = Number(item.paidAmount || 0)
      const isPaid =
        item.settlementStatus === 'withdrawn' ||
        (settlementAmount > 0 && paid >= settlementAmount)
      const isProcessing = item.settlementStatus === 'processing'
      const isUnavailable = settlementAmount < 0
      return !isPaid && !isProcessing && !isUnavailable
    })
    .reduce((sum, item) => sum + outstandingAmount(item), 0),
)
const yearPaidAmount = computed(() => paidAmount.value)
const availableTip = computed(() => '待发起结算款项')
const withdrawableAmount = computed(() =>
  Math.max(
    Number(selectedWork.value?.totalShare || 0) -
      Number(selectedWork.value?.settledAmount || 0),
    0,
  ),
)

onMounted(async () => {
  try {
    await Promise.all([fetchOverview(), fetchProjectList()])
  } finally {
    loading.value = false
  }
})

async function fetchOverview() {
  overview.value = await listSettlements()
}

async function fetchProjectList(page = projectPage.value) {
  const result: SettlementDataCenterPageResult = await getSettlementCenterList({
    year: activeYear.value === 'all' ? undefined : activeYear.value,
    page,
    pageSize: projectPageSize.value,
  })
  projectPage.value = page
  projectRecords.value = result.records ?? []
  projectTotal.value = result.total ?? 0
  projectSummary.value = result.summary ?? null
}

function changeProjectPage(page: number) {
  fetchProjectList(page)
}

function applyFilter() {
  activeYear.value = filterModel.value.year || 'all'
  fetchProjectList(1)
}

function resetFilter() {
  filterModel.value = { ...defaultFilters }
  activeYear.value = 'all'
  fetchProjectList(1)
}

async function openWorkDrawer(item: SettlementDataCenterItem) {
  selectedWork.value = item
  workDrawerVisible.value = true
  workPeriodsLoading.value = true
  try {
    workPeriods.value = await getSettlementWorkPeriods(
      item.projectId,
      Number(item.contractId),
    )
  } finally {
    workPeriodsLoading.value = false
  }
}

function closeWorkDrawer() {
  workDrawerVisible.value = false
  selectedWork.value = null
  workPeriods.value = []
}

function isPeriodPaid(row: SettlementWorkPeriodItem) {
  const settlementAmount = Number(row.settlementAmount || 0)
  const paid = Number(row.paidAmount || 0)
  return (
    row.settlementStatus === 'withdrawn' ||
    (settlementAmount > 0 && paid >= settlementAmount)
  )
}

function isPeriodProcessing(row: SettlementWorkPeriodItem) {
  return row.settlementStatus === 'processing'
}

function isPeriodUnavailable(row: SettlementWorkPeriodItem) {
  return Number(row.settlementAmount || 0) < 0
}

function periodStatusLabel(row: SettlementWorkPeriodItem) {
  if (isPeriodUnavailable(row)) return '不可提现'
  if (isPeriodPaid(row)) return '已提现'
  if (isPeriodProcessing(row)) return '提现中'
  return '可提现'
}

function periodStatusTagColor(row: SettlementWorkPeriodItem) {
  if (isPeriodUnavailable(row)) return 'gray'
  if (isPeriodPaid(row)) return 'arcoblue'
  if (isPeriodProcessing(row)) return 'gold'
  return 'green'
}

function periodLabel(value?: string) {
  return settlementPeriodLabel(value)
}

async function openSettleModal(row: SettlementWorkPeriodItem) {
  selectedPeriod.value = row
  settleModalVisible.value = true
  receiptFiles.value = []
  documentFiles.value = []
  try {
    const group = await getSettlementAttachments(row.settlementId)
    receiptFiles.value = (group.receiptFiles || []).map(toSaveFile)
    documentFiles.value = (group.documentFiles || []).map(toSaveFile)
  } catch {
    receiptFiles.value = []
    documentFiles.value = []
  }
}

function closeSettleModal() {
  settleModalVisible.value = false
  selectedPeriod.value = null
  receiptFiles.value = []
  documentFiles.value = []
}

async function handleUploadRequest(option: any, kind: 'receipt' | 'document') {
  const target = kind === 'receipt' ? receiptFiles : documentFiles
  const loadingRef = kind === 'receipt' ? receiptUploading : documentUploading
  const file = option?.fileItem?.file || option?.file
  if (!file) return
  loadingRef.value = true
  try {
    const url = await uploadFile(file, 'settlement')
    target.value.push({
      fileName: file.name,
      fileSize: file.size,
      fileType: normalizeFileType(file),
      ossUrl: url,
    })
    option?.onSuccess?.()
  } catch (error) {
    option?.onError?.(error)
    Message.error('文件上传失败，请稍后重试')
  } finally {
    loadingRef.value = false
  }
}

function removeUploadedFile(kind: 'receipt' | 'document', index: number) {
  const target = kind === 'receipt' ? receiptFiles : documentFiles
  target.value.splice(index, 1)
}

async function submitSettleAttachments() {
  if (!selectedPeriod.value?.settlementId) return false
  if (!receiptFiles.value.length) {
    Message.warning('请先上传发票文件')
    return false
  }
  if (!documentFiles.value.length) {
    Message.warning('请先上传结算附件')
    return false
  }
  submittingAttachments.value = true
  try {
    const settlementId = selectedPeriod.value.settlementId
    await saveSettlementAttachments(settlementId, {
      receiptFiles: receiptFiles.value,
      documentFiles: documentFiles.value,
    })
    await confirmSettlement(settlementId)
    const target = workPeriods.value.find(
      (item) => item.settlementId === settlementId,
    )
    if (target) target.settlementStatus = 'processing'
    selectedPeriod.value.settlementStatus = 'processing'
    await fetchOverview().catch(() => undefined)
    Message.success('发起结算成功')
    closeSettleModal()
    return true
  } catch {
    Message.error('发起结算失败，请稍后重试')
    return false
  } finally {
    submittingAttachments.value = false
  }
}

async function openAttachmentModal(row: SettlementWorkPeriodItem) {
  attachmentModalVisible.value = true
  attachmentLoading.value = true
  try {
    attachmentGroup.value = await getSettlementAttachments(row.settlementId)
  } finally {
    attachmentLoading.value = false
  }
}

function closeAttachmentModal() {
  attachmentModalVisible.value = false
  attachmentGroup.value = { receiptFiles: [], documentFiles: [] }
}

async function openBillDetail(settlementId: number) {
  billVisible.value = true
  billLoading.value = true
  try {
    billDetail.value = await getSettlementBillDetail(settlementId)
  } finally {
    billLoading.value = false
  }
}

function closeBillModal() {
  billVisible.value = false
  billLoading.value = false
  billDetail.value = null
}

async function downloadBill() {
  if (!billDetail.value) return
  try {
    const response = await downloadSettlementBillExcel(
      billDetail.value.settlementId,
    )
    const blob = new Blob([response.data], {
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
    })
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `结算单-${billDetail.value.settlementNo || billDetail.value.settlementId}.xlsx`
    a.click()
    URL.revokeObjectURL(url)
  } catch (error: any) {
    Message.error(error?.response?.data?.message || '下载结算单失败')
  }
}

function openFile(url?: string) {
  if (!url) return
  window.open(url, '_blank', 'noopener,noreferrer')
}

function downloadFile(url?: string, fileName?: string) {
  if (!url) return
  const a = document.createElement('a')
  a.href = url
  a.target = '_blank'
  a.rel = 'noopener noreferrer'
  a.download = fileName || fileNameFromUrl(url)
  a.click()
}

function handleExport() {
  if (!projectRecords.value.length) {
    Message.warning('暂无可导出的结算记录')
    return
  }
  const header = [
    firstColumnTitle.value,
    '合同编号',
    '合同保底金',
    '小程序累计分成金额汇总',
    '端原生累计分成金额汇总',
    '红果累计分成金额汇总',
    '拼多多累计分成金额汇总',
    '累计分成金额汇总',
    '已付金额',
    '税损金额（元）',
  ]
  const rows = projectRecords.value.map((item) => [
    item.workName || '—',
    item.contractNo || '—',
    toCsvMoney(item.totalGuaranteeAmount),
    toCsvMoney(item.miniProgramShare),
    toCsvMoney(item.nativeShare),
    toCsvMoney(item.hongguoShare),
    toCsvMoney(item.pddShare),
    toCsvMoney(item.totalShare),
    toCsvMoney(item.settledAmount),
    toCsvMoney(item.taxLossAmount),
  ])
  downloadCsv(`${pageTitle.value}-${Date.now()}.csv`, [header, ...rows])
}

function outstandingAmount(item: SettlementListItem) {
  const total = Number(item.settlementAmount || 0)
  const paid = Number(item.paidAmount || 0)
  return Math.max(total - paid, 0)
}

function getYear(item: SettlementListItem) {
  return String(
    item.paymentDate || item.settlementPeriod || item.createTime || '',
  ).slice(0, 4)
}

function fmt(value?: number) {
  return Number(value || 0).toLocaleString('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  })
}

function moneyText(value?: number) {
  return `¥ ${fmt(value)}`
}

function sumBy<T extends Record<string, any>>(rows: T[], key: keyof T) {
  return rows.reduce((sum, row) => sum + Number(row[key] || 0), 0)
}

function toCsvMoney(value?: number) {
  return Number(value || 0).toFixed(2)
}

function payerBankAccountText(detail?: SettlementBillDetail | null) {
  const bank = detail?.payerBank?.trim()
  const account = detail?.payerAccount?.trim()
  if (!bank && !account) return '—'
  if (!bank) return `账号:${account}`
  if (!account) return bank
  return `${bank} 账号:${account}`
}

function payerAddressPhoneText(detail?: SettlementBillDetail | null) {
  const address = detail?.payerAddress?.trim()
  const phone = detail?.payerPhone?.trim()
  if (!address && !phone) return '—'
  if (!address) return phone || '—'
  if (!phone) return address
  return `${address} ${phone}`
}

const shareMethodLabelMap: Record<string, string> = {
  net_profit: '净利',
  gross_profit: '毛利',
  ladder: '阶梯',
}

function shareRatioText(method?: string, ratio?: number) {
  if (ratio == null && !method) return '—'
  const label = shareMethodLabelMap[method || ''] || method || ''
  const ratioStr = ratio != null ? `${Number(ratio).toFixed(2)}%` : ''
  return [label, ratioStr].filter(Boolean).join(' ')
}

function settlementPeriodLabel(value?: string) {
  if (!value) return '—'
  if (/^\d{4}-\d{2}$/.test(value)) return `${value} 月`
  return value
}

function normalizeFileType(file: File) {
  if (file.type) return file.type
  const ext = file.name.split('.').pop()
  return ext ? ext.toLowerCase() : 'file'
}

function toSaveFile(file: any): SettlementAttachmentSaveFile {
  return {
    fileName: file.fileName,
    fileSize: file.fileSize,
    fileType: file.fileType,
    ossUrl: file.ossUrl,
    remark: file.remark,
  }
}

function fileNameFromUrl(url?: string) {
  if (!url) return '未命名文件'
  return decodeURIComponent(url.split('/').pop() || '未命名文件')
}

function formatFileSize(size?: number) {
  const value = Number(size || 0)
  if (!value) return '—'
  if (value < 1024) return `${value} B`
  if (value < 1024 * 1024) return `${(value / 1024).toFixed(1)} KB`
  return `${(value / 1024 / 1024).toFixed(1)} MB`
}

function formatDateTime(value?: string) {
  if (!value) return '—'
  return dayjs(value).format('YYYY-MM-DD HH:mm')
}

function downloadCsv(fileName: string, rows: Array<Array<string>>) {
  const content =
    '\ufeff' + rows.map((row) => row.map(csvEscape).join(',')).join('\n')
  const blob = new Blob([content], {
    type: 'text/csv;charset=utf-8;',
  })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = fileName
  a.click()
  URL.revokeObjectURL(url)
}

function csvEscape(value: string) {
  return `"${String(value).replace(/"/g, '""')}"`
}
</script>

<style scoped>
.settlements-page {
  color: #1d2129;
  padding: 0;
}

.page-section {
  margin-top: 16px;
}

.skpi-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 0;
}

.table-count {
  font-size: 12px;
  color: #86909c;
}

.table-footer {
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
}

.cell-work {
  min-width: 0;
}

.cell-title {
  font-size: 14px;
  font-weight: 500;
  color: #1d2129;
}

.cell-sub {
  margin-top: 4px;
  font-size: 12px;
  color: #86909c;
}

.mono {
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace;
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

.amount.strong {
  color: #1d2129;
}

.required-mark {
  color: #f53f3f;
}

.file-list {
  margin-top: 12px;
}

.modal-actions {
  width: 100%;
  justify-content: flex-end;
}

:deep(.dashboard-overview-card__footer.up) {
  color: #00b42a;
}

@media (max-width: 1200px) {
  .skpi-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 768px) {
  .skpi-grid {
    grid-template-columns: 1fr;
  }

  .table-footer {
    justify-content: flex-start;
    overflow-x: auto;
  }
}
</style>
