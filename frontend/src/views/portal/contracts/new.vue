<template>
  <div class="contracts-new">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1 class="page-title">发起签约申请</h1>
      <p class="page-sub">提交后平台将在 3 个工作日内审核并发送合同草案</p>
    </div>

    <!-- 步骤条 -->
    <div class="steps-card">
      <div class="steps-bar">
        <div v-for="(s, i) in steps" :key="s.label" class="step-item">
          <div class="step-dot" :class="{ now: i === 0 }">{{ i + 1 }}</div>
          <div class="step-label" :class="{ now: i === 0 }">{{ s.label }}</div>
          <div class="step-sub">{{ s.sub }}</div>
          <div v-if="i < steps.length - 1" class="step-line"></div>
        </div>
      </div>
    </div>

    <!-- 签约信息表单 -->
    <div class="form-card">
      <div class="card-hd">
        <div class="hd-icon">📄</div>
        <div>
          <div class="hd-title">签约信息</div>
          <div class="hd-desc">请如实填写，平台将根据以下信息准备合同草案</div>
        </div>
      </div>

      <div class="form-body">
        <div class="form-grid">
          <!-- 关联短剧 -->
          <div class="fi span-2">
            <label>关联短剧 <span class="req">*</span></label>
            <div v-if="loadingDramas" class="select-loading">
              <div class="mini-spinner"></div>
              <span>加载可签约短剧…</span>
            </div>
            <template v-else>
              <a-select v-model="form.dramaId" class="fi-select" placeholder="请选择已通过审核的短剧">
                <a-option :value="0">请选择已通过审核的短剧</a-option>
                <a-option
                  v-for="d in approvedDramas"
                  :key="d.dramaId"
                  :value="d.dramaId">
                  《{{ d.title }}》（总 {{ d.totalEpisodes }} 集）
                </a-option>
              </a-select>
              <div v-if="!approvedDramas.length" class="fi-hint">
                暂无已审核通过的短剧，请先
                <span
                  class="link"
                  @click="$router.push('/portal/dramas/upload')"
                  >上传短剧</span
                >
                并等待审核通过后再发起签约
              </div>
            </template>
          </div>

          <!-- 合同类型 -->
          <div class="fi span-2">
            <label>合同类型 <span class="req">*</span></label>
            <div style="display: flex; gap: 10px; align-items: center">
              <a-select v-model="form.authType" class="fi-select" style="flex: 1" placeholder="请选择合同类型">
                <a-option value="exclusive">独家授权协议</a-option>
                <a-option value="non_exclusive">非独家授权协议</a-option>
                <a-option value="buyout">买断版权协议</a-option>
                <a-option value="joint">联合开发协议</a-option>
              </a-select>
              <button type="button" class="btn-preview" disabled>
                📄 预览合同
              </button>
            </div>
            <div class="fi-hint">{{ contractHint }}</div>
          </div>

          <!-- 平台权益 -->
          <div class="fi">
            <label>平台权益 <span class="req">*</span></label>
            <div
              style="display: flex; flex-wrap: wrap; gap: 12px; padding: 6px 0">
              <label
                v-for="p in authPlatformOptions"
                :key="p.value"
                style="
                  display: flex;
                  align-items: center;
                  gap: 4px;
                  cursor: pointer;
                  font-size: 14px;
                ">
                <input
                  type="checkbox"
                  :value="p.value"
                  v-model="authPlatformSelected"
                  style="accent-color: #165dff" />
                {{ p.label }}
              </label>
            </div>
          </div>

          <!-- 分成方式 -->
          <div class="fi">
            <label>分成方式 <span class="req">*</span></label>
            <a-select v-model="form.remunerationMethod" class="fi-select">
              <a-option value="buyout">一次性买断</a-option>
              <a-option value="share">分成比例</a-option>
              <a-option value="advance_share">预付金+分成</a-option>
              <a-option value="net_profit">净利润分成</a-option>
              <a-option value="negotiate">待协商</a-option>
            </a-select>
          </div>

          <!-- 发票类型 -->
          <div class="fi">
            <label>发票类型 <span class="req">*</span></label>
            <a-select v-model="form.invoiceType" class="fi-select">
              <a-option value="1">增值税专用发票</a-option>
              <a-option value="2">增值税普通发票</a-option>
            </a-select>
          </div>

          <!-- 发票税点 -->
          <div class="fi">
            <label>发票税点 <span class="req">*</span></label>
            <a-select v-model="form.invoiceTaxRate" class="fi-select">
              <a-option :value="3">3%</a-option>
              <a-option :value="6">6%</a-option>
            </a-select>
          </div>

          <!-- 签约备注 -->
          <div class="fi span-2">
            <label>签约备注 <span class="opt">（选填）</span></label>
            <textarea
              v-model="form.remarks"
              class="fi-textarea"
              rows="3"
              placeholder="如有特殊要求请在此说明，如挂名权、二次创作授权等"></textarea>
          </div>

          <!-- 实名身份证明 -->
          <div class="fi span-2">
            <label>实名身份证明 <span class="req">*</span></label>
            <div v-if="loadingProfile" class="select-loading">
              <div class="mini-spinner"></div>
              <span>加载认证信息…</span>
            </div>
            <template v-else>
              <a-select
                v-model="selectedIdentity"
                class="fi-select"
                style="margin-bottom: 10px"
                placeholder="请选择认证信息">
                <a-option value="personal" :disabled="!isPersonalCertified">
                  个人认证 · {{ profile?.realName || '—' }}
                  {{
                    isPersonalCertified
                      ? `（身份证 ${maskId(profile?.idNumber)}）`
                      : '（未完成必填信息，请前往个人中心完善）'
                  }}
                </a-option>
              </a-select>
              <!-- 已验证预览卡 -->
              <div
                v-if="selectedIdentity === 'personal' && isPersonalCertified"
                class="identity-preview">
                <span style="font-size: 22px; flex-shrink: 0">🪪</span>
                <div style="flex: 1; min-width: 0">
                  <div class="ip-name">
                    {{ profile?.realName || '—' }} · 个人认证
                  </div>
                  <div class="ip-sub">
                    身份证号：{{
                      maskId(profile?.idNumber)
                    }}&nbsp;·&nbsp;手机：{{ profile?.phone || '—' }}
                  </div>
                </div>
                <span
                  class="link"
                  style="flex-shrink: 0"
                  @click="$router.push('/portal/profile')"
                  >前往修改 →</span
                >
              </div>
              <!-- 未认证提示 -->
              <div v-else-if="!isPersonalCertified" class="warn-box">
                ⚠️ 您尚未完善实名信息，请前往
                <span class="link" @click="$router.push('/portal/profile')"
                  >个人中心</span
                >
                填写真实姓名和身份证号后再发起签约
              </div>
            </template>
          </div>

          <!-- 勾选协议 -->
          <div class="fi span-2">
            <label class="check-label">
              <input
                v-model="agreeContent"
                type="checkbox"
                class="check-input" />
              我确认上述内容真实有效，授权平台处理签约事务
            </label>
          </div>
          <div class="fi span-2">
            <label class="check-label">
              <input v-model="agreeTerms" type="checkbox" class="check-input" />
              我已阅读并同意
              <span class="link">《平台服务协议》</span>和
              <span class="link">《版权授权框架说明》</span>
            </label>
          </div>
        </div>
      </div>

      <div class="form-footer">
        <div class="footer-tip">
          提交后将邮件通知您进度，也可在「我的合同」页面查看状态
        </div>
        <div class="footer-btns">
          <button class="btn-default" @click="$router.back()">取消</button>
          <button
            class="btn-primary"
            :disabled="submitting || loadingDramas"
            @click="handleSubmit">
            {{ submitting ? '提交中…' : '提交签约申请 →' }}
          </button>
        </div>
      </div>
    </div>

    <!-- FAQ -->
    <div class="faq-card">
      <div class="faq-hd">
        <div class="hd-icon">❓</div>
        <div class="hd-title">常见问题</div>
      </div>
      <div class="faq-grid">
        <div v-for="faq in faqs" :key="faq.q" class="faq-item">
          <div class="faq-q">{{ faq.q }}</div>
          <div class="faq-a">{{ faq.a }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, reactive, watch } from 'vue'
import { useRouter } from 'vue-router'
import { Message } from '@arco-design/web-vue'
import { listApprovedDramas, applyContract } from '@/api/contract'
import { getProfile } from '@/api/member'
import type { DramaListItem, MemberProfile } from '@/types'

const router = useRouter()

const steps = [
  { label: '信息确认', sub: '当前步骤' },
  { label: '合同确认', sub: '核对合同' },
  { label: '平台审核', sub: '1–3 工作日' },
  { label: '双方签署', sub: '电子签名' },
  { label: '合同生效', sub: '开始履约' },
]

const CONTRACT_HINTS: Record<string, string> = {
  '': '请选择与本短剧匹配的合同类型，提交后将以此类型生成合同草案，如需变更请联系平台客服。',
  exclusive:
    '适用于将短剧全平台独家运营权授予星链版权中心，授权期内不得再向其他平台授权相同权利，作者保留署名权。',
  non_exclusive:
    '适用于同时与多家平台合作的场景，作者保留在其他平台发布或授权的权利，分成比例相对独家协议偏低。',
  buyout:
    '平台一次性买断全部版权，作者获得固定稿酬，合同生效后后续收益归属平台所有，无分成结算。',
  joint:
    '适用于平台与作者共同参与开发制作的短剧项目，双方就版权归属、成本分摊及收益分配另行约定。',
}

const form = reactive({
  dramaId: 0,
  authType: '',
  authPlatform: '',
  remunerationMethod: 'buyout',
  invoiceType: '1',
  invoiceTaxRate: 6,
  remarks: '',
})

const authPlatformOptions = [
  { value: '1', label: '乙方自有平台' },
  { value: '2', label: '乙方端原生平台' },
  { value: '3', label: '乙方转授权平台' },
  { value: '4', label: '其他' },
]
// 复选框绑定数组，同步到 form.authPlatform（逗号分隔字符串）
const authPlatformSelected = ref<string[]>([])
watch(authPlatformSelected, (val) => {
  form.authPlatform = val.join(',')
})

const agreeContent = ref(false)
const agreeTerms = ref(false)
const submitting = ref(false)
const loadingDramas = ref(true)
const loadingProfile = ref(true)
const approvedDramas = ref<DramaListItem[]>([])
const profile = ref<MemberProfile | null>(null)
const selectedIdentity = ref('')

const contractHint = computed(
  () => CONTRACT_HINTS[form.authType] ?? CONTRACT_HINTS[''],
)

// 个人认证：realName + idNumber 均已填写
const isPersonalCertified = computed(
  () => !!profile.value?.realName?.trim() && !!profile.value?.idNumber?.trim(),
)
// 企业认证：realName + idNumber 均已填写（企业专项字段暂未上线，使用相同判断）
const isEnterpriseCertified = computed(
  () => !!profile.value?.realName?.trim() && !!profile.value?.idNumber?.trim(),
)

function maskId(id?: string) {
  if (!id || id.length < 8) return id || '—'
  return (
    id.substring(0, 3) + '*'.repeat(id.length - 7) + id.substring(id.length - 4)
  )
}

onMounted(async () => {
  const [dramasRes, profileRes] = await Promise.allSettled([
    listApprovedDramas(),
    getProfile(),
  ])
  if (dramasRes.status === 'fulfilled') {
    approvedDramas.value = dramasRes.value.records
  } else {
    Message.error('获取短剧列表失败，请刷新重试')
  }
  if (profileRes.status === 'fulfilled') {
    profile.value = profileRes.value
    // 自动选中已认证身份
    if (
      profile.value?.entityType === 'enterprise' &&
      isEnterpriseCertified.value
    ) {
      selectedIdentity.value = 'enterprise'
    } else if (isPersonalCertified.value) {
      selectedIdentity.value = 'personal'
    }
  }
  loadingDramas.value = false
  loadingProfile.value = false
})

async function handleSubmit() {
  if (!form.dramaId) {
    Message.warning('请选择关联短剧')
    return
  }
  if (!form.authType) {
    Message.warning('请选择合同类型')
    return
  }
  if (!form.invoiceType) {
    Message.warning('请选择发票类型')
    return
  }
  if (!form.invoiceTaxRate) {
    Message.warning('请选择发票税点')
    return
  }
  if (!selectedIdentity.value) {
    Message.warning('请选择实名身份证明')
    return
  }
  const certified =
    selectedIdentity.value === 'enterprise'
      ? isEnterpriseCertified.value
      : isPersonalCertified.value
  if (!certified) {
    Message.warning('请先在个人中心完善必填信息后再发起签约')
    return
  }
  if (!agreeContent.value || !agreeTerms.value) {
    Message.warning('请勾选同意协议')
    return
  }

  submitting.value = true
  try {
    await applyContract({
      dramaId: form.dramaId,
      authType: form.authType,
      authPlatform: form.authPlatform,
      remunerationMethod: form.remunerationMethod,
      invoiceType: form.invoiceType,
      invoiceTaxRate: form.invoiceTaxRate,
      remarks: form.remarks || undefined,
    })
    Message.success('签约申请已提交，平台将在 3 个工作日内审核')
    router.push('/portal/contracts')
  } catch {
    Message.error('提交失败，请稍后重试')
  } finally {
    submitting.value = false
  }
}

const faqs = [
  {
    q: '📋 什么是独家授权？',
    a: '授权期内该剧本的影视改编权由本平台独家持有，作者不得再向其他公司授权相同权利。',
  },
  {
    q: '💰 稿酬如何发放？',
    a: '合同生效后，平台将在 5 个工作日内完成首期付款，按合同条款分期或一次性到账。',
  },
  {
    q: '⏱️ 审核多久？',
    a: '平台法务团队将在 1–3 个工作日内审核申请内容，通过后发送合同草案至您的注册邮箱。',
  },
  {
    q: '✍️ 如何签署合同？',
    a: '使用平台内置电子签名功能，支持手写签名上传或在线绘制，法律效力等同纸质合同。',
  },
]
</script>

<style scoped>
.contracts-new {
  font-family: -apple-system, BlinkMacSystemFont, 'PingFang SC', sans-serif;
  font-size: 14px;
  color: #1d2129;
  max-width: 1100px;
  margin: 0 auto;
}

/* 页面标题 */
.page-header {
  margin-bottom: 18px;
}
.page-title {
  font-size: 18px;
  font-weight: 700;
  margin: 0 0 3px;
}
.page-sub {
  font-size: 12px;
  color: #86909c;
  margin: 0;
}

/* 步骤条 */
.steps-card {
  background: #fff;
  border: 1px solid #e5e6eb;
  border-radius: 8px;
  padding: 14px 18px 18px;
  margin-bottom: 14px;
}
.steps-bar {
  display: flex;
  align-items: flex-start;
  position: relative;
}
.step-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
  text-align: center;
}
.step-dot {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  border: 2px solid #e5e6eb;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 700;
  color: #86909c;
  margin-bottom: 6px;
  position: relative;
  z-index: 1;
}
.step-dot.now {
  border-color: #165dff;
  background: #165dff;
  color: #fff;
}
.step-dot.done {
  border-color: #00b42a;
  background: #00b42a;
  color: #fff;
}
.step-label {
  font-size: 12px;
  font-weight: 600;
  color: #86909c;
}
.step-label.now {
  color: #165dff;
}
.step-sub {
  font-size: 11px;
  color: #c9cdd4;
  margin-top: 2px;
}
.step-line {
  position: absolute;
  top: 13px;
  left: 50%;
  right: -50%;
  height: 2px;
  background: #e5e6eb;
  z-index: 0;
}

/* 表单卡片 */
.form-card {
  background: #fff;
  border: 1px solid #e5e6eb;
  border-radius: 8px;
  margin-bottom: 14px;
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
  background: #fff7e8;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  flex-shrink: 0;
}
.hd-title {
  font-size: 14px;
  font-weight: 600;
  color: #1d2129;
}
.hd-desc {
  font-size: 12px;
  color: #86909c;
  margin-top: 2px;
}

.form-body {
  padding: 18px;
}

/* 表单网格 */
.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}
.fi {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.fi.span-2 {
  grid-column: span 2;
}
.fi label {
  font-size: 13px;
  font-weight: 500;
  color: #1d2129;
}
.req {
  color: #f53f3f;
}
.opt {
  font-size: 11px;
  color: #86909c;
  font-weight: 400;
}

.fi-select,
.fi-input {
  height: 36px;
  border: 1px solid #e5e6eb;
  border-radius: 6px;
  padding: 0 12px;
  font-size: 13px;
  font-family: inherit;
  outline: none;
  background: #fff;
  transition: border-color 0.15s;
}
.fi-select:focus,
.fi-input:focus {
  border-color: #165dff;
}
.fi-textarea {
  border: 1px solid #e5e6eb;
  border-radius: 6px;
  padding: 8px 12px;
  font-size: 13px;
  font-family: inherit;
  outline: none;
  resize: vertical;
  min-height: 80px;
  transition: border-color 0.15s;
}
.fi-textarea:focus {
  border-color: #165dff;
}
.fi-hint {
  font-size: 12px;
  color: #86909c;
  line-height: 1.6;
}

/* 预览合同按钮 */
.btn-preview {
  height: 36px;
  padding: 0 14px;
  border: 1px solid #e5e6eb;
  border-radius: 6px;
  background: #f7f8fa;
  font-size: 12px;
  font-family: inherit;
  color: #c9cdd4;
  cursor: not-allowed;
  white-space: nowrap;
  flex-shrink: 0;
}

/* 加载中 */
.select-loading {
  display: flex;
  align-items: center;
  gap: 8px;
  height: 36px;
  padding: 0 12px;
  border: 1px solid #e5e6eb;
  border-radius: 6px;
  background: #f7f8fa;
  font-size: 13px;
  color: #86909c;
}
.mini-spinner {
  width: 14px;
  height: 14px;
  flex-shrink: 0;
  border: 2px solid #e5e6eb;
  border-top-color: #165dff;
  border-radius: 50%;
  animation: spin 0.7s linear infinite;
}
@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

/* 实名认证预览卡 */
.identity-preview {
  display: flex;
  align-items: center;
  gap: 12px;
  border: 1px solid #00b42a;
  border-radius: 6px;
  background: #e8ffea;
  padding: 12px 16px;
}
.ip-name {
  font-size: 13px;
  font-weight: 600;
  color: #1d2129;
  margin-bottom: 3px;
}
.ip-sub {
  font-size: 12px;
  color: #86909c;
}
.ip-badge {
  flex-shrink: 0;
  font-size: 12px;
  font-weight: 600;
  color: #00b42a;
  background: #fff;
  border: 1px solid #00b42a;
  padding: 3px 10px;
  border-radius: 3px;
  white-space: nowrap;
}

/* 未认证警告 */
.warn-box {
  padding: 10px 14px;
  background: #fff7e8;
  border: 1px solid #ffd591;
  border-radius: 6px;
  font-size: 12px;
  color: #ff7d00;
}

/* 勾选 */
.check-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #4e5969;
  cursor: pointer;
}
.check-input {
  width: 14px;
  height: 14px;
  cursor: pointer;
  flex-shrink: 0;
}

/* 链接 */
.link {
  color: #165dff;
  cursor: pointer;
}
.link:hover {
  text-decoration: underline;
}

/* 底部 */
.form-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 18px;
  border-top: 1px solid #f0f0f0;
  gap: 12px;
}
.footer-tip {
  font-size: 12px;
  color: #86909c;
}
.footer-btns {
  display: flex;
  gap: 10px;
}
.btn-default {
  padding: 8px 20px;
  border: 1px solid #e5e6eb;
  border-radius: 6px;
  background: #fff;
  font-size: 13px;
  color: #1d2129;
  cursor: pointer;
  font-family: inherit;
}
.btn-default:hover {
  border-color: #165dff;
  color: #165dff;
}
.btn-primary {
  padding: 8px 22px;
  border: none;
  border-radius: 6px;
  background: #165dff;
  color: #fff;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  font-family: inherit;
}
.btn-primary:hover {
  background: #4080ff;
}
.btn-primary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

/* FAQ */
.faq-card {
  background: #fff;
  border: 1px solid #e5e6eb;
  border-radius: 8px;
  overflow: hidden;
}
.faq-hd {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 14px 18px;
  border-bottom: 1px solid #f0f0f0;
}
.faq-hd .hd-icon {
  background: #f2f3f5;
  font-size: 16px;
}
.faq-hd .hd-title {
  font-size: 14px;
  font-weight: 600;
}
.faq-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
  padding: 16px 18px;
}
.faq-q {
  font-size: 12px;
  font-weight: 600;
  color: #1d2129;
  margin-bottom: 4px;
}
.faq-a {
  font-size: 12px;
  color: #86909c;
  line-height: 1.7;
}
</style>
