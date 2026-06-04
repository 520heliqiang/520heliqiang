// API 响应结构
export interface ApiResult<T = unknown> {
  code: number
  message: string
  data: T
}

// 分页响应
export interface PageResult<T = unknown> {
  total: number
  records: T[]
}

// 分页请求参数
export interface PageParams {
  current: number
  size: number
  [key: string]: unknown
}

// ──────────────── 门户端会员 ────────────────

/** 登录/注册接口返回 */
export interface LoginResult {
  token: string
  memberId: number
  realName: string
  phone: string         // 脱敏后，如 138****8000
  memberType: string    // scriptwriter | producer
  entityType: string    // personal | enterprise
  certificationStatus: string  // 0-未认证 1-已认证
  avatar?: string
  email?: string
  professionalIdentity?: string
}

/** 发送短信验证码请求 */
export interface SmsCodeParams {
  phone: string
  type: 'register' | 'login' | 'change_phone'
}

/** 注册请求 */
export interface RegisterParams {
  phone: string
  areaCode?: string
  smsCode: string
  realName: string
  memberType: string
  entityType: string
  email?: string
  professionalIdentity?: string
  yearsInIndustry?: string
  bio?: string
}

/** 登录请求 */
export interface LoginParams {
  phone: string
  loginType?: 'sms' | 'password'
  smsCode?: string
  password?: string
}

// ──────────────── 短剧管理 ────────────────

export interface DramaListItem {
  dramaId: number
  contractId?: number
  title: string
  category: string
  totalEpisodes: number
  uploadedEpisodes: number
  auditStatus: string   // draft/pending/reviewing/approved/rejected
  signStatus: string    // unsigned/pending/signed
  coverUrlH: string     // 竖版封面图
  createTime: string
}

export interface DramaListResult {
  total: number
  records: DramaListItem[]
}

export interface DramaCategoryTag {
  id: number
  parentId?: number
  tagName: string
  children?: DramaCategoryTag[]
}

export interface ScriptSubmissionFileItem {
  fileId?: number
  fileType: number
  attachmentType?: number
  versionNo?: number
  isCurrent?: number
  displayName?: string
  fileName?: string
  fileUrl?: string
  fileExt?: string
  fileSize?: number
  pageCount?: number
  uploadStatus?: number
  uploadProgress?: number
  sortNo?: number
  remark?: string
  aiRequestId?: string
  aiReviewStatus?: number
  aiReviewMessage?: string
  aiReviewResult?: string
  aiSubmitTime?: string
  aiLastQueryTime?: string
  aiResultTime?: string
}

export interface ScriptSubmissionListItem {
  scriptId: number
  contractId?: number
  scriptCode?: string
  scriptName: string
  totalEpisodes?: number
  submitStatus: number
  auditOpinion?: string
  rejectDetails?: string
  auditStatus: string
  auditStatusText: string
  signStatus: string
  signStatusText: string
  latestMainVersion?: number
  createTime: string
}

export interface ScriptSubmissionListStats {
  all: number
  reviewing: number
  approved: number
  rejected: number
}

export interface ScriptSubmissionListResult {
  total: number
  records: ScriptSubmissionListItem[]
  stats: ScriptSubmissionListStats
}

export interface ScriptSubmissionSaveParams {
  scriptId?: number
  videoProjectId?: string
  contractId?: number
  scriptName?: string
  submissionLength?: number
  workType?: number
  scriptType?: number
  authMode?: number
  authType?: string
  scriptWordCount?: number
  scriptIntro?: string
  authorName?: string
  authorPenName?: string
  authorIdNumber?: string
  totalEpisodes?: number
  genderTarget?: number
  themeType?: number
  authNature?: number
  subLicenseRight?: number
  rightsProtection?: number
  remark?: string
  files?: ScriptSubmissionFileItem[]
}

export interface ScriptSubmissionDetail {
  scriptId: number
  scriptCode?: string
  videoProjectId?: string
  contractId?: number
  scriptName: string
  submissionLength?: number
  workType?: number
  scriptType?: number
  authMode?: number
  authType?: string
  scriptWordCount?: number
  scriptIntro?: string
  authorName?: string
  authorPenName?: string
  authorIdNumber?: string
  totalEpisodes?: number
  genderTarget?: number
  themeType?: number
  authNature?: number
  subLicenseRight?: number
  rightsProtection?: number
  submitStatus: number
  auditOpinion?: string
  rejectDetails?: string
  auditStatus: string
  auditStatusText: string
  signStatus: string
  signStatusText: string
  currentStep: number
  editable: boolean
  remark?: string
  latestMainVersion?: number
  createTime: string
  updateTime: string
  files: ScriptSubmissionFileItem[]
}

// ──────────────── 结算 ────────────────

export interface SettlementListItem {
  settlementId: number
  settlementNo?: string
  dramaId: number
  contractId: number
  dramaTitle: string
  category: string
  contractNo: string
  contractType?: string
  contentType?: string
  authType: string
  settlementPeriod?: string
  paidRevenue?: number
  freeRevenue?: number
  totalRevenue?: number
  settlementAmount: number
  paidAmount: number
  paymentDate?: string
  settlementStatus: string  // pending/processing/withdrawn
  createTime: string
}

export interface SettlementListResult {
  records: SettlementListItem[]
  total: number
  totalAmount: number
  paidAmount: number
  pendingAmount: number
  processingAmount?: number
  processingCount: number
}

export interface SettlementBillDetailItem {
  detailId: number
  dramaId: number
  dramaTitle: string
  contractNo: string
  platformName: string
  rechargeAmount: number
  settlementAmount: number
  shareRatio: number
}

export interface SettlementBillDetail {
  settlementId: number
  settlementNo?: string
  dramaTitle?: string
  contractNo?: string
  contractType?: string
  contentType?: string
  authType?: string
  settlementPeriod?: string
  paidRevenue?: number
  freeRevenue?: number
  totalRevenue?: number
  cumulativeRevenue?: number
  cooperationProfit?: number
  contractAmount?: number
  shareMethod?: string
  shareRatio?: number
  excessAmount?: number
  prevSettled?: number
  settlementAmount?: number
  taxLossAmount?: number
  paidAmount?: number
  paymentDate?: string
  settlementStatus?: string
  taxRate?: number
  payerEntity?: string
  payerTaxNo?: string
  payerBank?: string
  payerAccount?: string
  payerAddress?: string
  payerPhone?: string
  payeeEntity?: string
  payeeBank?: string
  payeeAccount?: string
  invoiceType?: string
  invoiceContent?: string
  items: SettlementBillDetailItem[]
}

export interface SettlementDataDayItem {
  statDate: string
  paidIncome: number
  freeIncome: number
  distributionIncome: number
  shareAmount: number
  /** 该行叠加的红果月结金额（后端设置，仅该月最新一条日结行有值） */
  hongguoAmount?: number
}

export interface SettlementDataSummary {
  top3: SettlementDataDayItem[]
  totalShareAmount: number
  totalCount: number
  monthSums: Record<string, number>
}

export interface SettlementDataPageResult {
  records: SettlementDataDayItem[]
  total: number
  summary: SettlementDataSummary
  hongguoByMonth: Record<string, number>
}

export interface SettlementDataDetailItem {
  dramaId: string
  dramaTitle: string
  paidIncome: number
  freeIncome: number
  distributionIncome: number
  shareAmount: number
}

export interface SettlementDataCenterItem {
  dramaId?: number
  contractId?: number
  projectId: string
  workName: string
  workType: string
  launchDate?: string
  contractNo?: string
  totalGuaranteeAmount?: number
  miniProgramShare: number
  nativeShare: number
  hongguoShare?: number
  pddShare: number
  totalShare: number
  settledAmount?: number
  taxLossAmount?: number
}

export interface SettlementDataCenterSummary {
  yesterdayEstimate: number
  yesterdayDate?: string
  yesterdayTrend: number
  monthEstimate: number
  monthLabel?: string
  monthTrend: number
  totalEstimate: number
  miniProgramShareTotal?: number
  nativeShareTotal?: number
  pddShareTotal?: number
  totalShareTotal?: number
  settledAmountTotal?: number
  taxLossAmountTotal?: number
  totalCount: number
}

export interface SettlementDataCenterPageResult {
  records: SettlementDataCenterItem[]
  total: number
  summary: SettlementDataCenterSummary
}

export interface SettlementDataCenterDetailItem {
  statDate: string
  miniProgramShare: number
  nativeShare: number
  pddShare: number
  totalShare: number
}

export interface SettlementDataCenterDetailPageResult {
  records: SettlementDataCenterDetailItem[]
  total: number
}

export interface SettlementWorkPeriodItem {
  settlementId: number
  settlementPeriod?: string
  settlementAmount?: number
  taxLossAmount?: number
  paidAmount?: number
  settlementStatus?: string
  paymentDate?: string
}

export interface SettlementAttachmentItem {
  attachmentId: number
  settlementId: number
  attachmentType: string
  fileName?: string
  fileSize?: number
  fileType?: string
  ossUrl?: string
  remark?: string
  createTime?: string
}

export interface SettlementAttachmentGroup {
  receiptFiles: SettlementAttachmentItem[]
  documentFiles: SettlementAttachmentItem[]
}

export interface SettlementAttachmentSaveFile {
  fileName?: string
  fileSize?: number
  fileType?: string
  ossUrl: string
  remark?: string
}

export interface SettlementAttachmentSaveParams {
  receiptFiles?: SettlementAttachmentSaveFile[]
  documentFiles?: SettlementAttachmentSaveFile[]
}

// ──────────────── 个人中心 ────────────────

export interface MemberProfile {
  memberId: number
  realName: string
  idNumber: string
  phone: string
  email: string
  address?: string
  memberType: string
  entityType: string
  professionalIdentity: string
  yearsInIndustry: string
  bio: string
  certificationStatus: string
  avatar: string
}

export interface UpdateProfileParams {
  realName: string
  idNumber?: string
  email: string
  address?: string
  professionalIdentity: string
  yearsInIndustry: string
  bio: string
  avatar?: string
}

export interface MemberPayment {
  paymentId?: number
  accountType: string       // bank / alipay / wechat
  bankName?: string
  branchName?: string
  accountName?: string
  accountNumber?: string
  taxpayerType?: string
  invoiceType?: string
  verifyStatus?: string
}

export interface MemberEnterprise {
  id?: number
  memberId?: number
  companyName?: string
  companyType?: string
  creditCode?: string
  contactName?: string
  contactTitle?: string
  contactPhone?: string
  companyEmail?: string
  address?: string
  licenseUrl?: string
}

export interface UpdatePasswordParams {
  currentPassword?: string
  newPassword: string
}

// ──────────────── 合同 ────────────────

export interface DramaSupplementActor {
  name: string
  gender: string
  bio: string
}

export interface DramaSupplementMaterial {
  materialType: string
  fileName?: string
  fileUrl?: string
  fileSize?: number
}

export interface DramaSupplement {
  productionBudget?: string
  productionCompany?: string
  producer?: string
  director?: string
  editor?: string
  plotNotes?: string
  synopsis?: string
  actors?: DramaSupplementActor[]
  platforms?: string     // 逗号分隔
  materials?: DramaSupplementMaterial[]
  costTableUrl?: string
  rightsDeclUrl?: string
  productionProofUrl?: string
  copyrightProofUrl?: string
}

export interface ContractApplyParams {
  dramaId: number
  authType: string            // exclusive/non_exclusive/buyout/joint
  authPlatform: string        // 逗号分隔：1=乙方自有平台、2=乙方端原生平台、3=乙方转授权平台、4=其他
  remunerationMethod: string
  invoiceType: string         // '1'-增值税专用；'2'-增值税普通
  invoiceTaxRate: number      // 3 或 6
  remarks?: string
}

export interface DramaCreateParams {
  dramaId?: number            // 更新草稿时传入
  title?: string
  synopsis?: string
  totalEpisodes?: number
  aiIdentifier?: string       // '0'-否 '1'-是
  category?: string
  dramaType?: number          // 1-短剧 2-AI真人剧 3-漫剧 4-解说漫剧
  genderType?: string         // male/female/universal
  paidAlias?: string
  freeAlias?: string
  coverUrl?: string
  coverUrlH?: string
  uploadMethod?: string       // direct/baidu
  netdiskLink?: string
  netdiskCode?: string
  netdiskNotes?: string
  authType?: string           // 合同类型：exclusive/non_exclusive/buyout/joint
  totalDuration?: number      // 总时长（分钟）
  isFirstRelease?: number     // 1-首发；2-非首发
  firstReleaseTimeType?: number  // 1-乙方自定；2-指定时间
  firstReleaseTime?: string   // ISO datetime
  freeTimeType?: number       // 1-乙方自定；2-指定时间
  freeTime?: string           // ISO datetime
  authNature?: number         // 1-独占；2-排他；3-普通
  subLicenseRight?: number    // 1-含；2-不含
  rightsProtection?: number   // 1-含；2-不含
  operationMode?: number      // 1-付费；2-免费；3-付费+免费
}

export interface DramaDetail {
  dramaId: number
  title: string
  synopsis: string
  totalEpisodes: number
  aiIdentifier: string
  category: string
  dramaType: number | null
  genderType: string
  paidAlias: string
  freeAlias: string
  coverUrl: string
  coverUrlH: string
  uploadMethod: string
  netdiskLink: string
  netdiskCode: string
  netdiskNotes: string
  uploadedEpisodes: number
  auditStatus: string
  signStatus: string
  authType: string
  createTime: string
  auditOpinion?: string
  contractNo?: string
  totalDuration: number | null
  isFirstRelease: number | null
  firstReleaseTimeType: number | null
  firstReleaseTime: string | null
  freeTimeType: number | null
  freeTime: string | null
  authNature: number | null
  subLicenseRight: number | null
  rightsProtection: number | null
  operationMode: number | null
}

export interface ContractListItem {
  contractId: number
  contractNo: string
  contractType?: string
  dramaId: number
  dramaTitle: string
  authType: string
  authNature: number | null   // 1-独占授权 2-排他授权 3-普通授权
  startDate?: string
  endDate?: string
  contractAmount: number
  paidAmount: number
  contractStatus: string      // draft/pending_review/pending_sign_a/pending_sign_b/active/expired/rejected
  createTime: string
}

export interface ContractListResult {
  records: ContractListItem[]
  total: number
  kpiTotal: number
  active: number
  pendingSign: number
  expired: number
}

export interface DramaItem {
  dramaId: number
  title: string
  category: string
  totalEpisodes: number
  auditStatus: string   // draft/pending/reviewing/approved/rejected
  signStatus: string    // unsigned/pending/signed
  coverUrlH?: string
  createTime: string
}

export interface NotificationItem {
  notifyId: number
  notifyType: string    // audit_result/contract/settlement/system
  notifySubType?: string | null
  title: string
  content: string | null
  bizType?: string | null
  bizId?: number | null
  bizExtra?: string | null
  jumpType?: string | null
  jumpUrl?: string | null
  jumpParams?: string | null
  isRead: string        // 0-未读 1-已读
  readTime?: string | null
  publishTime?: string | null
  createTime: string
}

export interface ContractDetail {
  contractId: number
  contractNo: string
  contractType?: string
  dramaId: number
  dramaTitle: string
  authType: string
  authNature?: number | null
  authPeriod?: string | null
  authPeriodYears?: number | null
  startDate?: string | null
  endDate?: string | null
  authPlatform: string
  authPlatformOther?: string | null
  authTerritory?: string | null
  authTerritoryOther?: string | null
  authLanguage?: string | null
  authLanguageOther?: string | null
  paymentMethod?: string | null
  paymentDays?: number | null
  statementDays?: number | null
  bylineRequirement?: string | null
  settlementCycle?: string | null
  contractUrl?: string | null
  remarks: string
  auditRemark?: string | null
  contractAmount: number
  invoiceType?: string
  invoiceTaxRate?: number
  signingSubject?: string
  contractStatus: string
  reviewResult?: string | null
  reviewNotes?: string | null
  reviewer?: string | null
  reviewTime?: string | null
  esignStatusA: string | null   // PENDING / SIGNED
  esignStatusB: string | null   // PENDING / SIGNED
  signTimestampA: number | null  // 甲方签署时间（毫秒时间戳）
  signTimestampB: number | null  // 乙方签署时间（毫秒时间戳）
  signDate?: string | null
  scriptWordCount?: number | null
  totalEpisodes?: number | null
  workType?: number | null
  scriptType?: number | null
  genderTarget?: number | null
  subLicenseRight?: number | null
  rightsProtection?: number | null
  createTime: string
  revenuePlanId: number | null
  planName: string | null
  shareMethod: string | null
  shareRatio: number | null
  strategyType: string | null
}

export interface ContractItem {
  contractId: number
  contractNo: string
  authType: string      // exclusive/non_exclusive/buyout/joint
  contractAmount: number
  contractStatus: string
  createTime: string
}

export interface DashboardOverview {
  dramaTotal: number
  dramaAuditing: number
  dramaApproved: number
  dramaRejected: number
  dramaSigned: number
  dramaPending: number
  contractTotal: number
  contractActive: number
  settlementTotal: number
  platformIncome: DashboardPlatformIncome
  unreadCount: number
  recentDramas: DramaItem[]
  recentNotifications: NotificationItem[]
  recentContracts: ContractItem[]
}

export interface NotificationPageResult {
  total: number
  records: NotificationItem[]
}

export interface DashboardPlatformIncome {
  douyinMiniAppIncome?: number
  weixinMiniAppIncome?: number
  nativeIncome?: number
  contentDistributionIncome?: number
  miniProgramShareTotal: number
  nativeShareTotal: number
  pddShareTotal: number
  totalShareTotal: number
}
