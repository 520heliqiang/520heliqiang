<template>
  <div class="contract-detail">
    <!-- 页面标题 -->
    <div class="page-header">
      <button class="btn-back" @click="$router.back()">← 返回</button>
      <div>
        <h1 class="page-title">{{ pageTitle }}</h1>
        <p v-if="isScriptwriter && showConfirmStep" class="page-sub">
          提交后平台将在 3 个工作日内审核并发送合同草案
        </p>
        <p v-else class="page-sub">
          合同编号：<span class="mono">{{ detail?.contractNo || '—' }}</span>
        </p>
      </div>
    </div>

    <!-- 加载中 -->
    <div v-if="loading" class="loading-wrap">
      <div class="spinner"></div>
      <span>加载中…</span>
    </div>

    <template v-else-if="detail">
      <!-- 步骤进度条 -->
      <div class="steps-card">
        <div class="cs-bar">
          <div
            v-for="(s, i) in steps"
            :key="s.label"
            class="cs-step"
            :class="{ clickable: canOpenStep(i) }"
            @click="openStep(i)">
            <div class="cs-dot" :class="csStepClass(i)">{{ csStepNum(i) }}</div>
            <div class="cs-lbl" :class="csLblClass(i)">{{ s.label }}</div>
            <div
              class="cs-sub"
              v-if="viewStep === i && viewStep !== currentStep">
              查看中
            </div>
            <div class="cs-sub" v-else-if="currentStep === i">
              {{ i === 3 ? '您尚未签署' : '当前步骤' }}
            </div>
            <div class="cs-sub" v-else-if="s.sub">{{ s.sub }}</div>
          </div>
        </div>
        <div v-if="detail.contractStatus === 'rejected'" class="reject-banner">
          ✕ 平台审核未通过，如有疑问请联系平台客服
        </div>
        <div
          v-else-if="detail.contractStatus === 'expired'"
          class="expired-banner">
          该合同已到期，如需续约请重新发起签约申请
        </div>
      </div>

      <!-- ═══ 信息确认 (pending_confirm_a) ═══ -->
      <template v-if="showConfirmStep">
        <div class="ctr-card">
          <div class="ctr-hd">
            <div class="ctr-hd-icon" style="background: #fff7e8">📄</div>
            <div>
              <div class="ctr-hd-title">签约信息</div>
              <div class="ctr-hd-desc">
                {{
                  isReadonlyHistory
                    ? '当前为历史流程查看模式，仅可查看，不能编辑'
                    : isScriptwriter
                      ? '请如实填写，平台将根据以下信息准备合同草案'
                      : '请核对以下信息，确认无误后提交，提交后平台将在 3 个工作日内审核'
                }}
              </div>
            </div>
          </div>
          <div
            class="ctr-body"
            :class="{ 'readonly-panel': isReadonlyHistory }">
            <div v-if="isScriptwriter" class="form-grid">
              <div class="fi span-2">
                <div class="fi-label">关联剧本</div>
                <div class="fi-readonly">
                  《{{ workTitle }}》
                  <span v-if="detail.totalEpisodes" class="fi-meta"
                    >· {{ detail.totalEpisodes }} 集</span
                  >
                  <span v-if="detail.scriptWordCount != null" class="fi-meta"
                    >· {{ formatCount(detail.scriptWordCount) }}</span
                  >
                </div>
              </div>

              <div class="fi span-2">
                <div class="fi-label">关联合同</div>
                <div class="fi-inline-row">
                  <div class="fi-readonly fi-inline-main">
                    {{ scriptContractName }}
                  </div>
                  <button
                    type="button"
                    class="btn-default btn-sm"
                    @click="downloadContract">
                    📄 预览合同
                  </button>
                </div>
                <div class="fi-hint">如需变更合同类型，请联系平台客服。</div>
              </div>

              <div class="fi">
                <div class="fi-label">授权地域</div>
                <div class="fi-readonly">
                  {{
                    authTerritoryLabel(
                      detail.authTerritory,
                      detail.authTerritoryOther,
                    )
                  }}
                </div>
              </div>

              <div class="fi">
                <div class="fi-label">授权类型</div>
                <div class="fi-readonly">
                  {{ authNatureLabel(detail.authNature) }}
                </div>
              </div>

              <div class="fi">
                <div class="fi-label">转授权权利</div>
                <div class="fi-readonly">
                  {{ subLicenseRightLabel(detail.subLicenseRight) }}
                </div>
              </div>

              <div class="fi">
                <div class="fi-label">维权权利</div>
                <div class="fi-readonly">
                  {{ rightsProtectionLabel(detail.rightsProtection) }}
                </div>
              </div>

              <div class="fi">
                <div class="fi-label">授权语种</div>
                <div class="fi-readonly">
                  {{
                    authLanguageLabel(
                      detail.authLanguage,
                      detail.authLanguageOther,
                    )
                  }}
                </div>
              </div>

              <div class="fi">
                <div class="fi-label">授权时间</div>
                <div class="fi-readonly">{{ authDateRangeLabel(detail) }}</div>
              </div>

              <div class="fi">
                <div class="fi-label">结算周期</div>
                <div class="fi-readonly">
                  {{ settlementCycleLabel(detail.settlementCycle) }}
                </div>
              </div>

              <div class="fi">
                <div class="fi-label">分成方式</div>
                <div class="fi-detail-block">
                  <div class="fdb-head">
                    <span class="fdb-title">{{ sharePlanTitle(detail) }}</span>
                    <span class="fdb-badge">{{
                      settlementCycleLabel(detail.settlementCycle)
                    }}</span>
                  </div>
                  <div class="fdb-rows">
                    <div class="fdb-row">
                      <span class="fdb-lbl">保底金额</span>
                      <span class="fdb-val">{{
                        baseAmountLabel(
                          detail.paymentMethod,
                          detail.contractAmount,
                        )
                      }}</span>
                    </div>
                    <div class="fdb-row">
                      <span class="fdb-lbl">付款方式</span>
                      <span class="fdb-val">{{
                        paymentMethodDesc(
                          detail.paymentMethod,
                          detail.paymentDays,
                        )
                      }}</span>
                    </div>
                    <div class="fdb-row">
                      <span class="fdb-lbl">授权期限</span>
                      <span class="fdb-val">{{
                        authDateRangeLabel(detail)
                      }}</span>
                    </div>
                    <div class="fdb-row">
                      <span class="fdb-lbl">利润分成</span>
                      <span class="fdb-val">{{
                        shareRatioDisplay(
                          detail.paymentMethod,
                          detail.shareRatio,
                        )
                      }}</span>
                    </div>
                  </div>
                </div>
              </div>

              <div class="fi span-2">
                <div class="fi-label">签约备注</div>
                <textarea
                  v-model="editRemarks"
                  class="fi-textarea"
                  :disabled="isReadonlyHistory"
                  rows="3"
                  placeholder="选填，如有特殊说明可在此填写"></textarea>
              </div>

              <div class="fi">
                <div class="fi-label">
                  发票类型 <span class="req-star">*</span>
                </div>
                <a-select
                  v-model="editInvoiceType"
                  class="fi-select-input"
                  :disabled="isReadonlyHistory"
                  placeholder="请选择">
                  <a-option value="1">增值税专用发票</a-option>
                  <a-option value="2">增值税普通发票</a-option>
                </a-select>
              </div>

              <div class="fi">
                <div class="fi-label">
                  发票税点 <span class="req-star">*</span>
                </div>
                <a-select
                  v-model="editInvoiceTaxRate"
                  class="fi-select-input"
                  :disabled="isReadonlyHistory"
                  placeholder="请选择">
                  <a-option :value="3">3%</a-option>
                  <a-option :value="6">6%</a-option>
                </a-select>
              </div>

              <div class="fi span-2">
                <div class="fi-label">
                  实名身份证明 <span class="req-star">*</span>
                </div>
                <a-select v-model="signingSubject" class="fi-select-input">
                  <a-option value="personal" :disabled="!personalReady">
                    个人 ·
                    {{ profile?.realName || userStore.userInfo?.realName || '—'
                    }}{{ !personalReady ? '（信息不完整）' : '' }}
                  </a-option>
                  <a-option value="enterprise" :disabled="!enterpriseReady">
                    {{
                      enterprise?.companyName
                        ? '企业 · ' + enterprise.companyName
                        : '企业'
                    }}{{ !enterpriseReady ? '（信息不完整）' : '' }}
                  </a-option>
                </a-select>
                <div
                  v-if="!personalReady && signingSubject === 'personal'"
                  class="fi-hint-warn">
                  个人信息未完整填写，请前往
                  <router-link to="/portal/profile">个人中心</router-link>
                  完善：姓名、身份证号、邮箱、地址为必填项。
                </div>
                <div
                  v-if="!enterpriseReady && signingSubject === 'enterprise'"
                  class="fi-hint-warn">
                  企业信息未完整填写，请前往
                  <router-link to="/portal/profile">个人中心</router-link>
                  完善：企业全称、企业类型、统一社会信用代码、联系人姓名、联系电话、企业邮箱为必填项。
                </div>
                <div
                  v-if="signingSubject === 'personal'"
                  class="identity-verified">
                  <span style="font-size: 20px; flex-shrink: 0">🪪</span>
                  <div style="flex: 1">
                    <div class="iv-name">
                      {{ userStore.userInfo?.realName || '—' }} · 个人认证
                    </div>
                    <div class="iv-phone">
                      手机：{{ userStore.userInfo?.phone || '—' }}
                    </div>
                  </div>
                  <div class="iv-badge">✓ 已验证</div>
                  <router-link to="/portal/profile" class="iv-link"
                    >前往修改 →</router-link
                  >
                </div>
                <div
                  v-else-if="signingSubject === 'enterprise' && enterprise"
                  class="identity-verified identity-enterprise">
                  <span style="font-size: 20px; flex-shrink: 0">🏢</span>
                  <div style="flex: 1">
                    <div class="iv-name">
                      {{ enterprise.companyName }} · 企业认证
                    </div>
                    <div class="iv-phone">
                      信用代码：{{ enterprise.creditCode || '—' }}
                      <span v-if="enterprise.contactName">
                        · 联系人：{{ enterprise.contactName }}</span
                      >
                    </div>
                  </div>
                  <div class="iv-badge iv-badge-blue">✓ 已认证</div>
                  <router-link to="/portal/profile" class="iv-link"
                    >前往修改 →</router-link
                  >
                </div>
              </div>

              <div
                class="fi span-2"
                style="padding-top: 6px; border-top: 1px solid #f0f0f0">
                <label class="check-item">
                  <input
                    type="checkbox"
                    v-model="checkList.c1"
                    :disabled="isReadonlyHistory" />
                  <span>我确认上述内容真实有效，授权平台处理签约事务。</span>
                </label>
              </div>
              <div class="fi span-2">
                <label class="check-item">
                  <input
                    type="checkbox"
                    v-model="checkList.c2"
                    :disabled="isReadonlyHistory" />
                  <span
                    >我已阅读并同意《平台服务协议》与《版权授权框架说明》。</span
                  >
                </label>
              </div>
              <div class="fi span-2">
                <label class="check-item">
                  <input
                    type="checkbox"
                    v-model="checkList.c3"
                    :disabled="isReadonlyHistory" />
                  <span
                    >我理解合同生效后授权条款具有法律约束力，如需变更需经双方书面确认。</span
                  >
                </label>
              </div>
            </div>

            <div v-else class="form-grid">
              <div class="fi span-2">
                <div class="fi-label">{{ workLabel }}</div>
                <div class="fi-readonly">《{{ workTitle }}》</div>
              </div>

              <div class="fi span-2">
                <div class="fi-label">合同类型</div>
                <div class="fi-readonly">
                  {{ authTypeLabel(detail.authType) }}协议
                  <span class="fi-tag">合同编号：{{ detail.contractNo }}</span>
                </div>
              </div>

              <div class="fi">
                <div class="fi-label">授权平台</div>
                <div class="fi-readonly">
                  {{ authPlatformLabel(detail.authPlatform) }}
                </div>
              </div>

              <div class="fi">
                <div class="fi-label">分成方式</div>
                <div class="fi-detail-block">
                  <div class="fdb-head">
                    <span class="fdb-title">{{
                      shareMethodLabel(detail.shareMethod) || '—'
                    }}</span>
                    <span v-if="detail.strategyType" class="fdb-badge">{{
                      strategyTypeLabel(detail.strategyType)
                    }}</span>
                  </div>
                  <div class="fdb-rows">
                    <div v-if="detail.contractAmount" class="fdb-row">
                      <span class="fdb-lbl">合同金额</span>
                      <span class="fdb-val"
                        >¥ {{ fmt(detail.contractAmount) }}</span
                      >
                    </div>
                    <div v-if="detail.shareRatio != null" class="fdb-row">
                      <span class="fdb-lbl">分成比例</span>
                      <span class="fdb-val">{{ detail.shareRatio }}%</span>
                    </div>
                    <div v-if="detail.planName" class="fdb-row">
                      <span class="fdb-lbl">收益方案</span>
                      <span class="fdb-val">{{ detail.planName }}</span>
                    </div>
                  </div>
                </div>
              </div>

              <div class="fi">
                <div class="fi-label">
                  发票类型 <span class="req-star">*</span>
                </div>
                <a-select
                  v-model="editInvoiceType"
                  class="fi-select-input"
                  :disabled="isReadonlyHistory"
                  placeholder="请选择">
                  <a-option value="1">增值税专用发票</a-option>
                  <a-option value="2">增值税普通发票</a-option>
                </a-select>
              </div>

              <div class="fi">
                <div class="fi-label">
                  发票税点 <span class="req-star">*</span>
                </div>
                <a-select
                  v-model="editInvoiceTaxRate"
                  class="fi-select-input"
                  :disabled="isReadonlyHistory"
                  placeholder="请选择">
                  <a-option :value="3">3%</a-option>
                  <a-option :value="6">6%</a-option>
                </a-select>
              </div>

              <div class="fi span-2">
                <div class="fi-label">签约备注</div>
                <textarea
                  v-model="editRemarks"
                  class="fi-textarea"
                  :disabled="isReadonlyHistory"
                  rows="3"
                  placeholder="选填，如有特殊说明可在此填写"></textarea>
              </div>

              <div class="fi span-2">
                <div class="fi-label">
                  签约主体 <span class="req-star">*</span>
                </div>
                <a-select v-model="signingSubject" class="fi-select-input">
                  <a-option value="personal" :disabled="!personalReady">
                    个人认证 ·
                    {{ profile?.realName || userStore.userInfo?.realName || '—'
                    }}{{ !personalReady ? '（信息不完整）' : '' }}
                  </a-option>
                  <a-option value="enterprise" :disabled="!enterpriseReady">
                    {{
                      enterprise?.companyName
                        ? '企业认证 · ' + enterprise.companyName
                        : '企业认证'
                    }}{{ !enterpriseReady ? '（信息不完整）' : '' }}
                  </a-option>
                </a-select>
                <div
                  v-if="!personalReady && signingSubject === 'personal'"
                  class="fi-hint-warn">
                  个人信息未完整填写，请前往
                  <router-link to="/portal/profile">个人中心</router-link>
                  完善：姓名、身份证号、邮箱、地址为必填项。
                </div>
                <div
                  v-if="!enterpriseReady && signingSubject === 'enterprise'"
                  class="fi-hint-warn">
                  企业信息未完整填写，请前往
                  <router-link to="/portal/profile">个人中心</router-link>
                  完善：企业全称、企业类型、统一社会信用代码、联系人姓名、联系电话、企业邮箱为必填项。
                </div>
                <div
                  v-if="signingSubject === 'personal'"
                  class="identity-verified">
                  <span style="font-size: 20px; flex-shrink: 0">🪪</span>
                  <div style="flex: 1">
                    <div class="iv-name">
                      {{ userStore.userInfo?.realName || '—' }} · 个人认证
                    </div>
                    <div class="iv-phone">
                      手机：{{ userStore.userInfo?.phone || '—' }}
                    </div>
                  </div>
                  <div class="iv-badge">✓ 已验证</div>
                  <router-link to="/portal/profile" class="iv-link"
                    >前往修改 →</router-link
                  >
                </div>
                <div
                  v-else-if="signingSubject === 'enterprise' && enterprise"
                  class="identity-verified identity-enterprise">
                  <span style="font-size: 20px; flex-shrink: 0">🏢</span>
                  <div style="flex: 1">
                    <div class="iv-name">
                      {{ enterprise.companyName }} · 企业认证
                    </div>
                    <div class="iv-phone">
                      信用代码：{{ enterprise.creditCode || '—' }}
                      <span v-if="enterprise.contactName">
                        · 联系人：{{ enterprise.contactName }}</span
                      >
                    </div>
                  </div>
                  <div class="iv-badge iv-badge-blue">✓ 已认证</div>
                  <router-link to="/portal/profile" class="iv-link"
                    >前往修改 →</router-link
                  >
                </div>
              </div>

              <div
                class="fi span-2"
                style="padding-top: 6px; border-top: 1px solid #f0f0f0">
                <label class="check-item">
                  <input
                    type="checkbox"
                    v-model="checkList.c1"
                    :disabled="isReadonlyHistory" />
                  <span
                    >我已仔细核对以上签约信息，确认内容真实有效，授权平台依此准备合同草案。</span
                  >
                </label>
              </div>
              <div class="fi span-2">
                <label class="check-item">
                  <input
                    type="checkbox"
                    v-model="checkList.c2"
                    :disabled="isReadonlyHistory" />
                  <span
                    >我已阅读并同意《平台服务协议》与《版权授权框架说明》，了解所选合同类型的适用范围与法律效力。</span
                  >
                </label>
              </div>
              <div class="fi span-2">
                <label class="check-item">
                  <input
                    type="checkbox"
                    v-model="checkList.c3"
                    :disabled="isReadonlyHistory" />
                  <span
                    >我理解合同生效后授权条款具有法律约束力，如需变更需经双方书面确认。</span
                  >
                </label>
              </div>
            </div>
          </div>
          <div class="confirm-footer">
            <div class="confirm-footer-hint">
              {{
                isReadonlyHistory
                  ? '当前为已走过流程查看模式'
                  : '提交后将邮件通知您进度，也可在「我的合同」页面查看状态'
              }}
            </div>
            <div style="display: flex; gap: 8px">
              <template v-if="isReadonlyHistory">
                <button
                  class="btn-default"
                  @click="$router.push('/portal/contracts')">
                  返回合同列表
                </button>
                <button class="btn-primary" @click="backToCurrentStep">
                  返回当前流程
                </button>
              </template>
              <template v-else>
                <button class="btn-default" @click="$router.back()">
                  ← 返回修改
                </button>
                <button
                  class="btn-primary"
                  :disabled="
                    confirming ||
                    !checkList.c1 ||
                    !checkList.c2 ||
                    !checkList.c3 ||
                    !editInvoiceType ||
                    editInvoiceTaxRate === ''
                  "
                  @click="handleConfirm">
                  {{ confirming ? '提交中…' : '确认信息 →' }}
                </button>
              </template>
            </div>
          </div>
        </div>

        <!-- FAQ -->
        <div class="ctr-card">
          <div class="ctr-hd">
            <div class="ctr-hd-icon">❓</div>
            <div><div class="ctr-hd-title">常见问题</div></div>
          </div>
          <div class="faq-grid">
            <div class="faq-item">
              <div class="faq-q">📋 什么是独家授权？</div>
              <div class="faq-a">
                授权期内该作品的影视改编权由本平台独家持有，作者不得再向其他公司授权相同权利。
              </div>
            </div>
            <div class="faq-item">
              <div class="faq-q">💰 稿酬如何发放？</div>
              <div class="faq-a">
                合同生效后，平台将在 5
                个工作日内完成首期付款，按合同条款分期或一次性到账。
              </div>
            </div>
            <div class="faq-item">
              <div class="faq-q">⏱️ 审核多久？</div>
              <div class="faq-a">
                平台法务团队将在 1–3
                个工作日内审核申请内容，通过后发送合同草案至您的注册邮箱。
              </div>
            </div>
            <div class="faq-item">
              <div class="faq-q">✍️ 如何签署合同？</div>
              <div class="faq-a">
                使用平台内置电子签名功能，支持手写签名上传或在线绘制，法律效力等同纸质合同。
              </div>
            </div>
          </div>
        </div>
      </template>

      <!-- ═══ 合同确认（历史查看） ═══ -->
      <template v-else-if="showConfirmReviewStep">
        <div class="ctr-card">
          <div
            class="ctr-body"
            style="text-align: center; padding: 56px 24px 52px">
            <div class="confirm-done-icon-wrap">
              <div class="confirm-done-icon">✓</div>
            </div>
            <div
              style="
                font-size: 17px;
                font-weight: 700;
                color: #1d2129;
                margin-bottom: 8px;
              ">
              平台已确认
            </div>
            <div style="font-size: 13px; color: #86909c; margin-bottom: 6px">
              平台已完成合同确认，流程已进入下一步
            </div>
            <div style="font-size: 12px; color: #c9cdd4">
              合同编号：{{ detail.contractNo || '—' }}
            </div>
          </div>
        </div>

        <div class="footer-actions">
          <button
            class="btn-default"
            @click="$router.push('/portal/contracts')">
            返回合同列表
          </button>
          <button class="btn-primary" @click="backToCurrentStep">
            返回当前流程
          </button>
        </div>
      </template>

      <!-- ═══ 等待平台确认 (pending_confirm_b) ═══ -->
      <template v-else-if="showConfirmWaitingStep">
        <div class="ctr-card">
          <div
            class="ctr-body"
            style="text-align: center; padding: 56px 24px 52px">
            <div class="wait-spin-wrap">
              <div class="wait-spin"></div>
            </div>
            <div
              style="
                font-size: 17px;
                font-weight: 700;
                color: #1d2129;
                margin-bottom: 8px;
              ">
              等待平台确认
            </div>
            <div style="font-size: 13px; color: #86909c; margin-bottom: 6px">
              您的信息已确认提交，平台正在审阅合同内容
            </div>
            <div style="font-size: 12px; color: #c9cdd4">
              确认完成后将通过站内信及邮件通知您，请注意查收
            </div>
            <div class="wait-flow">
              <div class="wf-item">
                <div style="font-size: 18px; margin-bottom: 4px">✅</div>
                <div>信息确认</div>
              </div>
              <div class="wf-line"></div>
              <div class="wf-item">
                <div
                  style="
                    font-size: 18px;
                    margin-bottom: 4px;
                    filter: grayscale(1);
                    opacity: 0.4;
                  ">
                  🔍
                </div>
                <div style="color: #ff7d00; font-weight: 600">平台确认中…</div>
              </div>
              <div class="wf-line"></div>
              <div class="wf-item" style="color: #c9cdd4">
                <div
                  style="
                    font-size: 18px;
                    margin-bottom: 4px;
                    filter: grayscale(1);
                    opacity: 0.3;
                  ">
                  ✍️
                </div>
                <div>签署合同</div>
              </div>
            </div>
          </div>
        </div>

        <div class="footer-actions">
          <button
            class="btn-default"
            @click="$router.push('/portal/contracts')">
            返回合同列表
          </button>
        </div>
      </template>

      <!-- ═══ 待甲方签署 (pending_sign_a)：等待平台发起 e签宝 ═══ -->
      <template v-else-if="showPendingSignPrepareStep">
        <div class="alert-info">
          <span class="al-icon">⏳</span>
          <div>
            您的签约申请已提交，平台正在审核并准备合同，请耐心等待。<br />合同就绪后系统将通知您完成电子签署。
          </div>
        </div>
      </template>

      <!-- ═══ e签宝签署中 (pending_sign) ═══ -->
      <template v-else-if="showSigningStep">
        <div class="ctr-card">
          <div class="ctr-hd">
            <div class="ctr-hd-icon" style="background: #e8f3ff">📋</div>
            <div>
              <div class="ctr-hd-title">合同确认</div>
              <div class="ctr-hd-desc">请确认合同信息后完成电子签署</div>
            </div>
          </div>
          <div class="ctr-body">
            <div class="tpl-row">
              <div class="tpl-left">
                <div class="tpl-icon">📜</div>
                <div>
                  <div class="tpl-title">{{ scriptContractName }}</div>
                  <div class="tpl-tags">
                    <span class="tpl-no"
                      >合同编号：{{ detail.contractNo || '—' }}</span
                    >
                  </div>
                </div>
              </div>
              <button
                type="button"
                class="btn-default btn-sm"
                @click="downloadContract">
                📄 预览合同
              </button>
            </div>
            <div class="tpl-tip">
              <span>ℹ️</span>
              <span>请先确认合同内容无误，再前往 e签宝 完成电子签名。</span>
            </div>
          </div>
        </div>

        <div class="ctr-card">
          <div class="ctr-hd">
            <div class="ctr-hd-icon" style="background: #fff7e8">📝</div>
            <div>
              <div class="ctr-hd-title">签约信息确认</div>
              <div class="ctr-hd-desc">以下信息将作为本次合同签署依据</div>
            </div>
          </div>
          <div class="ctr-body" style="padding: 0">
            <div class="info-grid-3 info-grid-bordered">
              <div class="info-cell">
                <div class="ic-lbl">关联剧本</div>
                <div class="ic-val">《{{ workTitle }}》</div>
              </div>
              <div class="info-cell">
                <div class="ic-lbl">男女频</div>
                <div class="ic-val">
                  {{ genderTargetLabel(detail.genderTarget) }}
                </div>
              </div>
              <div class="info-cell">
                <div class="ic-lbl">总集数</div>
                <div class="ic-val">
                  {{
                    detail.totalEpisodes != null
                      ? detail.totalEpisodes + ' 集'
                      : '—'
                  }}
                </div>
              </div>
              <div class="info-cell">
                <div class="ic-lbl">剧本总字数</div>
                <div class="ic-val">
                  {{ formatCount(detail.scriptWordCount) }}
                </div>
              </div>
              <div class="info-cell">
                <div class="ic-lbl">剧本类型</div>
                <div class="ic-val">
                  {{ scriptTypeLabel(detail.scriptType) }}
                </div>
              </div>
              <div class="info-cell">
                <div class="ic-lbl">作品类型</div>
                <div class="ic-val">{{ workTypeLabel(detail.workType) }}</div>
              </div>
              <div class="info-cell">
                <div class="ic-lbl">授权类型</div>
                <div class="ic-val">
                  {{ authNatureLabel(detail.authNature) }}
                </div>
              </div>
              <div class="info-cell">
                <div class="ic-lbl">授权平台</div>
                <div class="ic-val">
                  {{ authPlatformLabel(detail.authPlatform) }}
                </div>
              </div>
              <div class="info-cell">
                <div class="ic-lbl">转授权权利</div>
                <div class="ic-val">
                  {{ subLicenseRightLabel(detail.subLicenseRight) }}
                </div>
              </div>
              <div class="info-cell">
                <div class="ic-lbl">维权权利</div>
                <div class="ic-val">
                  {{ rightsProtectionLabel(detail.rightsProtection) }}
                </div>
              </div>
              <div class="info-cell">
                <div class="ic-lbl">授权语种</div>
                <div class="ic-val">
                  {{
                    authLanguageLabel(
                      detail.authLanguage,
                      detail.authLanguageOther,
                    )
                  }}
                </div>
              </div>
              <div class="info-cell">
                <div class="ic-lbl">授权地域</div>
                <div class="ic-val">
                  {{
                    authTerritoryLabel(
                      detail.authTerritory,
                      detail.authTerritoryOther,
                    )
                  }}
                </div>
              </div>
              <div class="info-cell">
                <div class="ic-lbl">授权起始</div>
                <div class="ic-val">{{ formatDateOnly(detail.startDate) }}</div>
              </div>
              <div class="info-cell">
                <div class="ic-lbl">授权到期</div>
                <div class="ic-val">{{ formatDateOnly(detail.endDate) }}</div>
              </div>
              <div class="info-cell">
                <div class="ic-lbl">保底金额</div>
                <div class="ic-val">
                  {{
                    baseAmountLabel(detail.paymentMethod, detail.contractAmount)
                  }}
                </div>
              </div>
              <div class="info-cell">
                <div class="ic-lbl">乙方打款时间</div>
                <div class="ic-val">
                  {{
                    detail.paymentDays != null
                      ? detail.paymentDays + ' 天'
                      : '—'
                  }}
                </div>
              </div>
              <div class="info-cell">
                <div class="ic-lbl">结算单提供日期</div>
                <div class="ic-val">
                  {{
                    detail.statementDays != null
                      ? detail.statementDays + ' 天'
                      : '—'
                  }}
                </div>
              </div>
              <div class="info-cell">
                <div class="ic-lbl">选择分成策略</div>
                <div class="ic-val">{{ detail.planName || '—' }}</div>
              </div>
              <div class="info-cell">
                <div class="ic-lbl">支付方式</div>
                <div class="ic-val">
                  {{ paymentMethodLabel(detail.paymentMethod) }}
                </div>
              </div>
              <div class="info-cell">
                <div class="ic-lbl">结算周期</div>
                <div class="ic-val">
                  {{ settlementCycleLabel(detail.settlementCycle) }}
                </div>
              </div>
              <div class="info-cell">
                <div class="ic-lbl">发票类型</div>
                <div class="ic-val">
                  {{ invoiceTypeLabel(detail.invoiceType) }}
                </div>
              </div>
              <div class="info-cell info-cell-span-2">
                <div class="ic-lbl">署名要求</div>
                <div class="ic-val">{{ detail.bylineRequirement || '—' }}</div>
              </div>
              <div class="info-cell">
                <div class="ic-lbl">发票税点</div>
                <div class="ic-val">
                  {{
                    detail.invoiceTaxRate != null
                      ? detail.invoiceTaxRate + '%'
                      : '—'
                  }}
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 分成比例配置 -->
        <div class="ctr-card" v-if="detail.revenuePlanId != null">
          <div class="ctr-hd">
            <div class="ctr-hd-icon" style="background: #f6ffed">💰</div>
            <div>
              <div class="ctr-hd-title">分成比例配置</div>
              <div class="ctr-hd-desc">
                本合同适用的收益分成方案，由平台配置，签署后生效
              </div>
            </div>
          </div>
          <div class="ctr-body">
            <div class="ratio-scheme">
              <span style="font-size: 16px">📋</span>
              <div>
                <div class="ratio-scheme-name">
                  {{ detail.planName || '—' }}
                </div>
                <div class="ratio-scheme-sub">
                  已由平台审核配置，合同生效后作为结算依据
                </div>
              </div>
            </div>
            <div class="ratio-table">
              <div class="rt-head">
                <div>策略类型</div>
                <div>分成方式</div>
                <div>分成比例</div>
              </div>
              <div class="rt-row">
                <div>
                  <span class="rt-tag rt-blue-badge">{{
                    strategyTypeLabel(detail.strategyType)
                  }}</span>
                </div>
                <div>
                  <span class="rt-tag rt-purple">{{
                    shareMethodLabel(detail.shareMethod)
                  }}</span>
                </div>
                <div>
                  <span class="rt-num rt-blue">{{
                    detail.shareRatio != null ? detail.shareRatio + '%' : '待定'
                  }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 我的签名 -->
        <div class="ctr-card">
          <div class="ctr-hd">
            <div class="ctr-hd-icon" style="background: #e8f3ff">✍️</div>
            <div>
              <div class="ctr-hd-title">电子签署</div>
              <div class="ctr-hd-desc">
                点击下方按钮，跳转至 e签宝 完成电子签名
              </div>
            </div>
          </div>
          <div class="ctr-body">
            <div class="esign-tip">
              <span style="font-size: 15px">🔐</span>
              <div>
                <div
                  style="
                    font-size: 13px;
                    font-weight: 600;
                    color: #1d2129;
                    margin-bottom: 3px;
                  ">
                  安全合规的电子签名
                </div>
                <div style="font-size: 12px; color: #86909c; line-height: 1.6">
                  本合同通过
                  <strong>e签宝</strong>
                  平台完成电子签名，签署前请仔细阅读合同内容。签署完成后合同即时生效，具有与纸质合同同等法律效力。
                </div>
              </div>
            </div>
            <div class="footer-actions" style="margin-top: 14px">
              <template v-if="isReadonlyHistory">
                <button
                  class="btn-default"
                  @click="$router.push('/portal/contracts')">
                  返回合同列表
                </button>
                <button class="btn-primary" @click="backToCurrentStep">
                  返回当前流程
                </button>
              </template>
              <template v-else>
                <button class="btn-default" @click="$router.back()">
                  ← 返回
                </button>
                <button class="btn-default" @click="refreshStatus">
                  🔄 刷新签署状态
                </button>
                <button
                  class="btn-primary btn-esign"
                  :disabled="loadingSignUrl"
                  @click="goEsign">
                  {{ loadingSignUrl ? '跳转中…' : '前往 e签宝 签署 →' }}
                </button>
              </template>
            </div>
          </div>
        </div>
      </template>

      <!-- ═══ 平台审核（历史查看）═══ -->
      <template v-else-if="showReviewHistoryStep">
        <div class="ctr-card">
          <div
            class="ctr-body"
            style="text-align: center; padding: 56px 24px 52px">
            <div class="confirm-done-icon-wrap">
              <div class="confirm-done-icon">✓</div>
            </div>
            <div
              style="
                font-size: 17px;
                font-weight: 700;
                color: #1d2129;
                margin-bottom: 8px;
              ">
              {{ reviewResultTitle }}
            </div>
            <div style="font-size: 13px; color: #86909c; margin-bottom: 6px">
              {{ reviewResultDesc }}
            </div>
            <div style="font-size: 12px; color: #c9cdd4">
              合同编号：{{ detail.contractNo || '—' }}
            </div>
          </div>
        </div>

        <div class="footer-actions">
          <button
            class="btn-default"
            @click="$router.push('/portal/contracts')">
            返回合同列表
          </button>
          <button class="btn-primary" @click="backToCurrentStep">
            返回当前流程
          </button>
        </div>
      </template>

      <!-- ═══ 平台审核 (pending_review) ═══ -->
      <template v-else-if="showReviewStep">
        <!-- 审核中主卡 -->
        <div class="ctr-card">
          <div
            class="ctr-body"
            style="text-align: center; padding: 52px 24px 48px">
            <div v-if="!hasReviewResult" class="audit-spin-wrap">
              <div class="audit-spin"></div>
            </div>
            <div
              v-else
              class="confirm-done-icon-wrap"
              :class="{ reject: isReviewRejected }">
              <div
                class="confirm-done-icon"
                :class="{ reject: isReviewRejected }">
                {{ isReviewRejected ? '×' : '✓' }}
              </div>
            </div>
            <div
              style="
                font-size: 17px;
                font-weight: 700;
                color: #1d2129;
                margin-bottom: 8px;
              ">
              {{ reviewResultTitle }}
            </div>
            <div style="font-size: 13px; color: #86909c; margin-bottom: 6px">
              {{ reviewResultDesc }}
            </div>
            <div style="font-size: 12px; color: #c9cdd4">
              {{ reviewResultSubText }}
            </div>
            <div class="audit-flow">
              <div class="af-item af-done">
                <div style="font-size: 18px; margin-bottom: 4px">📄</div>
                <div>提交申请</div>
              </div>
              <div class="af-line"></div>
              <div class="af-item" :class="{ 'af-done': hasReviewResult }">
                <div
                  style="font-size: 18px; margin-bottom: 4px"
                  :style="
                    hasReviewResult ? '' : 'filter:grayscale(1);opacity:.4;'
                  ">
                  {{
                    hasReviewResult ? (isReviewRejected ? '❌' : '✅') : '🔍'
                  }}
                </div>
                <div
                  :style="{
                    color: hasReviewResult
                      ? isReviewRejected
                        ? '#f53f3f'
                        : '#00b42a'
                      : '#165dff',
                    fontWeight: '600',
                  }">
                  {{ reviewFlowText }}
                </div>
              </div>
              <div class="af-line"></div>
              <div class="af-item" :class="{ 'af-dim': !hasReviewResult }">
                <div
                  style="font-size: 18px; margin-bottom: 4px"
                  :style="
                    hasReviewResult ? '' : 'filter:grayscale(1);opacity:.3;'
                  ">
                  ✅
                </div>
                <div>结果通知</div>
              </div>
            </div>
          </div>
        </div>

        <div v-if="hasReviewRecord" class="ctr-card">
          <div class="ctr-hd">
            <div
              class="ctr-hd-icon"
              :style="{ background: isReviewRejected ? '#ffece8' : '#e8ffea' }">
              📋
            </div>
            <div>
              <div class="ctr-hd-title">审核结果</div>
              <div class="ctr-hd-desc">取自平台最新审核记录</div>
            </div>
          </div>
          <div class="ctr-body">
            <div class="info-grid-3 info-grid-bordered">
              <div class="info-cell">
                <div class="ic-lbl">审核结果</div>
                <div
                  class="ic-val"
                  :class="{
                    'txt-red': isReviewRejected,
                    'txt-green': isReviewApproved,
                  }">
                  {{ reviewResultLabel(detail.reviewResult) }}
                </div>
              </div>
              <div class="info-cell">
                <div class="ic-lbl">审核人</div>
                <div class="ic-val">{{ detail.reviewer || '—' }}</div>
              </div>
              <div class="info-cell">
                <div class="ic-lbl">审核时间</div>
                <div class="ic-val">
                  {{ formatDate(detail.reviewTime || '') }}
                </div>
              </div>
              <div class="info-cell info-cell-span-3">
                <div class="ic-lbl">审核备注</div>
                <div class="ic-val">{{ detail.reviewNotes || '—' }}</div>
              </div>
            </div>
          </div>
        </div>

        <!-- 已提交信息摘要 -->
        <div class="ctr-card">
          <div class="ctr-hd">
            <div class="ctr-hd-icon" style="background: #fff7e8">📄</div>
            <div>
              <div class="ctr-hd-title">已提交信息</div>
              <div class="ctr-hd-desc">以下为本次签约申请的提交内容</div>
            </div>
          </div>
          <div class="ctr-body">
            <div class="info-grid-3">
              <div class="info-cell">
                <div class="ic-lbl">{{ workLabel }}</div>
                <div class="ic-val">《{{ workTitle }}》</div>
              </div>
              <div class="info-cell">
                <div class="ic-lbl">合同类型</div>
                <div class="ic-val">{{ authTypeLabel(detail.authType) }}</div>
              </div>
              <div class="info-cell">
                <div class="ic-lbl">平台权益</div>
                <div class="ic-val">
                  {{ authPlatformLabel(detail.authPlatform) }}
                </div>
              </div>
              <div class="info-cell">
                <div class="ic-lbl">分成方式</div>
                <div class="ic-val">
                  {{ shareMethodLabel(detail.shareMethod) }}
                </div>
              </div>
              <div class="info-cell">
                <div class="ic-lbl">分成比例</div>
                <div class="ic-val">
                  {{
                    detail.shareRatio != null ? detail.shareRatio + '%' : '—'
                  }}
                </div>
              </div>
              <div class="info-cell">
                <div class="ic-lbl">提交时间</div>
                <div class="ic-val">{{ formatDate(detail.createTime) }}</div>
              </div>
              <div
                v-if="isScriptwriter && detail.scriptWordCount != null"
                class="info-cell">
                <div class="ic-lbl">剧本总字数</div>
                <div class="ic-val">
                  {{ formatCount(detail.scriptWordCount) }}
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="footer-actions">
          <button
            class="btn-default"
            @click="$router.push('/portal/contracts')">
            返回合同列表
          </button>
        </div>
      </template>

      <!-- ═══ 审核不通过 (rejected) ═══ -->
      <template v-else-if="detail.contractStatus === 'rejected'">
        <!-- 结论横幅 -->
        <div class="reject-result-card">
          <div class="rr-icon">✕</div>
          <div>
            <div class="rr-title">审核未通过</div>
            <div class="rr-desc">
              您的签约申请未通过本次平台审核，请根据以下驳回原因修改后重新提交。如有疑问可联系平台客服。
            </div>
          </div>
        </div>

        <!-- 驳回原因 -->
        <div class="ctr-card">
          <div class="ctr-hd">
            <div class="ctr-hd-icon" style="background: #ffece8">📋</div>
            <div>
              <div class="ctr-hd-title">驳回原因</div>
              <div class="ctr-hd-desc">
                审核时间：{{
                  formatDate(detail.reviewTime || detail.createTime)
                }}
                · 审核人：{{ detail.reviewer || '平台法务团队' }}
              </div>
            </div>
          </div>
          <div class="ctr-body">
            <div class="reject-reason-item">
              <div class="rri-num">1</div>
              <div class="rri-content">
                {{
                  detail.reviewNotes ||
                  detail.auditRemark ||
                  '请联系平台客服了解详细原因'
                }}
              </div>
            </div>
          </div>
        </div>

        <!-- 原申请信息 -->
        <div class="ctr-card">
          <div class="ctr-hd">
            <div class="ctr-hd-icon" style="background: #fff7e8">📄</div>
            <div>
              <div class="ctr-hd-title">原申请信息</div>
              <div class="ctr-hd-desc">
                以下为本次被驳回的签约申请内容，修改后可重新提交
              </div>
            </div>
          </div>
          <div class="ctr-body">
            <div class="info-grid-3">
              <div class="info-cell">
                <div class="ic-lbl">{{ workLabel }}</div>
                <div class="ic-val">《{{ workTitle }}》</div>
              </div>
              <div class="info-cell">
                <div class="ic-lbl">合同类型</div>
                <div class="ic-val">{{ authTypeLabel(detail.authType) }}</div>
              </div>
              <div class="info-cell">
                <div class="ic-lbl">平台权益</div>
                <div class="ic-val">
                  {{ authPlatformLabel(detail.authPlatform) }}
                </div>
              </div>
              <div class="info-cell">
                <div class="ic-lbl">分成方式</div>
                <div class="ic-val">
                  {{ shareMethodLabel(detail.shareMethod) }}
                </div>
              </div>
              <div class="info-cell">
                <div class="ic-lbl">分成比例</div>
                <div class="ic-val">
                  {{
                    detail.shareRatio != null ? detail.shareRatio + '%' : '—'
                  }}
                </div>
              </div>
              <div class="info-cell">
                <div class="ic-lbl">提交时间</div>
                <div class="ic-val">{{ formatDate(detail.createTime) }}</div>
              </div>
            </div>
          </div>
        </div>

        <div class="footer-actions">
          <button
            class="btn-default"
            @click="$router.push('/portal/contracts')">
            查看我的合同
          </button>
          <button
            class="btn-primary"
            @click="$router.push('/portal/contracts/new')">
            修改并重新提交 →
          </button>
        </div>
      </template>

      <!-- ═══ 其他状态：信息面板 ═══ -->
      <template v-else-if="showFinalStep">
        <div class="info-card">
          <div class="card-hd2">
            <div class="hd-icon">📄</div>
            <div>
              <div class="hd-title">签约信息</div>
              <div class="hd-desc">以下为您提交的签约申请内容</div>
            </div>
            <span
              class="s-pill"
              :class="statusClass(detail.contractStatus)"
              style="margin-left: auto">
              {{ statusLabel(detail.contractStatus) }}
            </span>
          </div>

          <div class="info-grid">
            <div class="info-row">
              <span class="info-lbl">{{ workLabel }}</span>
              <span class="info-val">《{{ workTitle }}》</span>
            </div>
            <div class="info-row">
              <span class="info-lbl">合同类型</span>
              <span class="info-val">{{ authTypeLabel(detail.authType) }}</span>
            </div>
            <div class="info-row">
              <span class="info-lbl">平台权益</span>
              <span class="info-val">{{
                authPlatformLabel(detail.authPlatform)
              }}</span>
            </div>
            <div class="info-row">
              <span class="info-lbl">分成方式</span>
              <span class="info-val">
                {{ shareMethodLabel(detail.shareMethod) }}
                <span class="ratio-tag" v-if="detail.shareRatio != null"
                  >分成 {{ detail.shareRatio }}%</span
                >
                <span class="ratio-tag" v-if="detail.settlementCycle">{{
                  settlementCycleLabel(detail.settlementCycle)
                }}</span>
              </span>
            </div>
            <div class="info-row">
              <span class="info-lbl">签约备注</span>
              <span class="info-val">{{ detail.remarks || '（无）' }}</span>
            </div>
            <div class="info-row">
              <span class="info-lbl">合同金额</span>
              <span class="info-val amt-gold">{{
                detail.contractAmount != null
                  ? '¥' + fmt(detail.contractAmount)
                  : '待定'
              }}</span>
            </div>
            <div class="info-row">
              <span class="info-lbl">签约时间</span>
              <span class="info-val">{{ resolveSignDate(detail) }}</span>
            </div>
            <div class="info-row">
              <span class="info-lbl">提交时间</span>
              <span class="info-val">{{ formatDate(detail.createTime) }}</span>
            </div>
          </div>
        </div>

        <div class="footer-actions">
          <button class="btn-default" @click="$router.back()">返回列表</button>
        </div>
      </template>
    </template>

    <!-- 加载失败 -->
    <div v-else class="empty-wrap">
      <div style="font-size: 36px">😕</div>
      <div style="font-size: 15px; font-weight: 600; margin-top: 8px">
        合同不存在或无权查看
      </div>
      <button
        class="btn-primary"
        style="margin-top: 12px"
        @click="$router.push('/portal/contracts')">
        返回合同列表
      </button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { Message } from '@arco-design/web-vue'
import {
  getContractDetail,
  getEsignUrl,
  confirmContract,
  syncSignStatus,
} from '@/api/contract'
import { getProfile, getEnterprise, getPayment } from '@/api/member'
import type {
  ContractDetail,
  MemberProfile,
  MemberEnterprise,
  MemberPayment,
} from '@/types'
import { useUserStore } from '@/store/modules/user'
import dayjs from 'dayjs'

const route = useRoute()
const userStore = useUserStore()
const loading = ref(true)
const detail = ref<ContractDetail | null>(null)
const loadingSignUrl = ref(false)
const isScriptwriter = computed(
  () => userStore.userInfo?.memberType === 'scriptwriter',
)

// pending_sign_a 确认须知（保留字段，避免 template 编译报错）
const confirm = reactive({ c1: false, c2: false, c3: false })
const signing = ref(false)
const signAgree = ref(false)
const confirming = ref(false)
const profile = ref<MemberProfile | null>(null)
const enterprise = ref<MemberEnterprise | null>(null)
const payment = ref<MemberPayment | null>(null)

/** 个人必填项是否全部填写 */
const personalReady = computed(() => {
  const p = profile.value
  if (!p) return false
  return !!(
    p.realName?.trim() &&
    p.idNumber?.trim() &&
    p.email?.trim() &&
    p.address?.trim()
  )
})

/** 企业必填项是否全部填写 */
const enterpriseReady = computed(() => {
  const e = enterprise.value
  if (!e) return false
  return !!(
    e.companyName?.trim() &&
    e.companyType?.trim() &&
    e.creditCode?.trim() &&
    e.contactName?.trim() &&
    e.contactPhone?.trim() &&
    e.companyEmail?.trim()
  )
})
const checkList = reactive({ c1: false, c2: false, c3: false })
const signingSubject = ref<'personal' | 'enterprise'>('personal')
const editInvoiceType = ref('')
const editInvoiceTaxRate = ref<number | ''>('')
const editRemarks = ref('')

async function handleConfirm() {
  if (signingSubject.value === 'personal' && !personalReady.value) {
    Message.warning(
      '请先前往个人中心完善个人信息（姓名、身份证号、邮箱、地址）',
    )
    return
  }
  if (signingSubject.value === 'enterprise' && !enterpriseReady.value) {
    Message.warning(
      '请先前往个人中心完善企业信息（企业全称、企业类型、统一社会信用代码、联系人姓名、联系电话、企业邮箱）',
    )
    return
  }
  confirming.value = true
  try {
    await confirmContract(Number(route.params.id), {
      signingSubject: signingSubject.value,
      invoiceType: editInvoiceType.value || undefined,
      invoiceTaxRate:
        editInvoiceTaxRate.value !== ''
          ? Number(editInvoiceTaxRate.value)
          : undefined,
      remarks: editRemarks.value,
    })
    if (detail.value) detail.value.contractStatus = 'pending_confirm_b'
    Message.success('信息已提交，等待平台确认')
  } catch (e: any) {
    if (!e?.shown) Message.error('提交失败，请稍后重试')
  } finally {
    confirming.value = false
  }
}

const steps = [
  { label: '信息确认', sub: '' },
  { label: '合同确认', sub: '核对合同条款' },
  { label: '平台审核', sub: '1–3 工作日' },
  { label: '双方签署', sub: '电子签名' },
  { label: '合同生效', sub: '开始履约' },
]

const currentStep = computed(() => {
  switch (detail.value?.contractStatus) {
    case 'draft':
    case 'pending_confirm_a':
      return 0 // 流程1
    case 'pending_confirm_b':
      return 1 // 流程2
    case 'pending_review':
      return 2 // 流程3
    case 'pending_sign_a':
    case 'pending_sign_b':
    case 'pending_sign':
      return 3 // 流程4
    case 'active':
    case 'expired':
      return 4 // 流程5
    case 'rejected':
      return -1
    default:
      return 0
  }
})

const viewedStep = ref<number | null>(null)
const viewStep = computed(() => viewedStep.value ?? currentStep.value)
const isReadonlyHistory = computed(
  () => viewedStep.value !== null && viewedStep.value < currentStep.value,
)

const showConfirmStep = computed(() => viewStep.value === 0)
const showConfirmReviewStep = computed(
  () => viewStep.value === 1 && isReadonlyHistory.value,
)
const showConfirmWaitingStep = computed(
  () => viewStep.value === 1 && !isReadonlyHistory.value,
)
const showReviewHistoryStep = computed(
  () => viewStep.value === 2 && isReadonlyHistory.value,
)
const showReviewStep = computed(
  () => viewStep.value === 2 && !isReadonlyHistory.value,
)
const showPendingSignPrepareStep = computed(
  () =>
    !isReadonlyHistory.value &&
    detail.value?.contractStatus === 'pending_sign_a',
)
const showSigningStep = computed(
  () => viewStep.value === 3 && !showPendingSignPrepareStep.value,
)
const showFinalStep = computed(() => viewStep.value === 4)
const pageTitle = computed(() => {
  if (isScriptwriter.value && showConfirmStep.value) return '信息确认'
  return isScriptwriter.value ? '我的合同' : '合同详情'
})
const isTextContract = computed(
  () => detail.value?.contractType === 'text' || isScriptwriter.value,
)
const workLabel = computed(() =>
  isTextContract.value ? '关联剧本' : '关联短剧',
)
const workTitle = computed(() => detail.value?.dramaTitle || '—')
const contractDocumentTitle = computed(() =>
  isTextContract.value ? '剧本版权合同' : '短剧版权合同',
)
const scriptContractName = computed(() => '微短剧剧本授权合作协议')
const hasReviewRecord = computed(
  () =>
    !!(
      detail.value?.reviewResult ||
      detail.value?.reviewNotes ||
      detail.value?.reviewer ||
      detail.value?.reviewTime
    ),
)
const hasReviewResult = computed(
  () =>
    !!detail.value?.reviewResult &&
    ['approved', 'rejected'].includes(detail.value.reviewResult),
)
const isReviewApproved = computed(
  () => detail.value?.reviewResult === 'approved',
)
const isReviewRejected = computed(
  () => detail.value?.reviewResult === 'rejected',
)
const reviewResultTitle = computed(() => {
  if (isReviewApproved.value) return '审核通过'
  if (isReviewRejected.value) return '审核不通过'
  return '审核中'
})
const reviewResultDesc = computed(() => {
  if (isReviewApproved.value) return '平台已完成审核，流程已进入下一步'
  if (isReviewRejected.value) return '平台审核未通过，请查看审核结果'
  return '您的签约申请已提交，平台将在 1–3 个工作日内完成审核'
})
const reviewResultSubText = computed(() => {
  if (hasReviewResult.value)
    return detail.value?.reviewTime
      ? `审核时间：${formatDate(detail.value.reviewTime)}`
      : '审核结果来自平台最新审核记录'
  return '审核结果将通过站内信及邮件通知您，请注意查收'
})
const reviewFlowText = computed(() => {
  if (isReviewApproved.value) return '审核通过'
  if (isReviewRejected.value) return '审核不通过'
  return '审核中…'
})
const contractWorkClause = computed(() => {
  const title = `《${workTitle.value}》`
  if (!isTextContract.value) {
    return `${title}（以下简称"作品"）。`
  }
  const words =
    detail.value?.scriptWordCount != null
      ? `，共约 ${formatCount(detail.value.scriptWordCount)}`
      : ''
  return `${title}全本剧本（原创作品，著作权人为甲方）${words}。`
})

function canOpenStep(i: number) {
  return currentStep.value >= 0 && i <= currentStep.value
}

function openStep(i: number) {
  if (!canOpenStep(i)) return
  viewedStep.value = i === currentStep.value ? null : i
}

function backToCurrentStep() {
  viewedStep.value = null
}

function stepStatus(i: number): 'done' | 'active' | 'pending' {
  if (currentStep.value === -1) return i <= 2 ? 'done' : 'pending'
  if (i < currentStep.value) return 'done'
  if (i === currentStep.value) return 'active'
  return 'pending'
}
function csStepClass(i: number) {
  if (viewStep.value === i && viewStep.value !== currentStep.value)
    return 'viewing'
  const s = stepStatus(i)
  return s === 'done' ? 'done' : s === 'active' ? 'now' : ''
}
function csLblClass(i: number) {
  if (viewStep.value === i && viewStep.value !== currentStep.value)
    return 'viewing'
  const s = stepStatus(i)
  return s === 'done' ? 'done' : s === 'active' ? 'now' : ''
}
function csStepNum(i: number): string {
  return stepStatus(i) === 'done' ? '✓' : String(i + 1)
}

/** 跳转 e签宝 签署页面 */
async function goEsign() {
  loadingSignUrl.value = true
  try {
    const { signUrl } = await getEsignUrl(Number(route.params.id))
    window.open(signUrl, '_blank')
    Message.info('已在新标签页打开签署页面，完成签署后请点击"刷新签署状态"')
  } catch (e: any) {
    if (!e?.shown) Message.error('获取签署链接失败，请稍后重试')
  } finally {
    loadingSignUrl.value = false
  }
}

/** 刷新合同状态：先主动同步 e签宝，再刷新页面数据 */
async function refreshStatus() {
  try {
    const id = Number(route.params.id)
    // 主动向 e签宝 查询最新状态并写库
    const sync = await syncSignStatus(id)
    // 重新拉取合同详情
    detail.value = await getContractDetail(id)

    const aSign = sync.esignStatusA === 'SIGNED'
    const bSign = sync.esignStatusB === 'SIGNED'
    if (sync.contractStatus === 'active') {
      Message.success('签署成功！合同已生效')
    } else if (aSign && bSign) {
      Message.info('双方均已签署，合同即将生效，请稍后再刷新')
    } else if (!aSign && !bSign) {
      Message.info('双方均未完成签署，请在 e签宝 完成签署后再刷新')
    } else if (!aSign) {
      Message.info('您尚未完成签署，请前往 e签宝 完成签署后再刷新')
    } else {
      Message.info('您已签署，等待平台完成签署')
    }
  } catch (e: any) {
    if (!e?.shown) Message.error('刷新失败，请稍后重试')
  }
}

onMounted(async () => {
  try {
    detail.value = await getContractDetail(Number(route.params.id))
    if (detail.value?.signingSubject) {
      signingSubject.value = detail.value.signingSubject as
        | 'personal'
        | 'enterprise'
    }
    editInvoiceType.value = detail.value?.invoiceType ?? ''
    editInvoiceTaxRate.value = detail.value?.invoiceTaxRate ?? ''
    editRemarks.value = detail.value?.remarks ?? ''
    const [prof, ent, pay] = await Promise.all([
      getProfile(),
      getEnterprise(),
      getPayment(),
    ])
    profile.value = prof
    enterprise.value = ent
    payment.value = pay
  } catch {
    detail.value = null
  } finally {
    loading.value = false
  }
})

function fmt(n: number) {
  return Number(n).toLocaleString('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  })
}
function formatCount(n: number | null | undefined) {
  return n == null ? '—' : `${Number(n).toLocaleString('zh-CN')} 字`
}
function hasAuthPeriod(detail: ContractDetail | null) {
  return !!(
    detail?.authPeriodYears ||
    detail?.startDate ||
    detail?.endDate ||
    detail?.authPeriod
  )
}
function authPeriodLabel(detail: ContractDetail | null | undefined) {
  if (!detail) return '按约定'
  if (detail.authPeriodYears) {
    if (detail.startDate && detail.endDate)
      return `${detail.authPeriodYears}年（${detail.startDate} 至 ${detail.endDate}）`
    return `${detail.authPeriodYears}年`
  }
  if (detail.startDate && detail.endDate)
    return `${detail.startDate} 至 ${detail.endDate}`
  if (detail.authPeriod)
    return detail.authPeriod.replace('year', '年').replace('month', '个月')
  return '按约定'
}
function authDateRangeLabel(detail: ContractDetail | null | undefined) {
  if (!detail) return '—'
  if (detail.startDate && detail.endDate)
    return `${dayjs(detail.startDate).format('YYYY年M月D日')}至${dayjs(detail.endDate).format('YYYY年M月D日')}`
  if (detail.authPeriodYears) return `${detail.authPeriodYears}年`
  return '按约定'
}
function settlementCycleLabel(s: string | null | undefined) {
  if (!s) return '—'
  return (
    ({ monthly: '按月结算', quarterly: '按季结算' } as Record<string, string>)[
      s
    ] ?? s
  )
}
function resolveSignDate(detail: ContractDetail | null | undefined) {
  if (!detail) return '未签署'
  const ts = detail.signTimestampA || detail.signTimestampB
  if (ts) return formatTimestamp(ts)
  if (detail.contractStatus === 'active' || detail.contractStatus === 'expired')
    return formatDate(detail.createTime)
  return '未签署'
}
function downloadContract() {
  if (detail.value?.contractUrl) {
    window.open(detail.value.contractUrl, '_blank')
    return
  }
  Message.warning('暂无可预览的合同文件')
}
function formatDate(s: string) {
  return s ? dayjs(s).format('YYYY-MM-DD HH:mm') : '—'
}

function formatDateOnly(s: string | null | undefined) {
  return s ? dayjs(s).format('YYYY-MM-DD') : '—'
}

function formatTimestamp(ms: number | null | undefined) {
  return ms ? dayjs(ms).format('YYYY-MM-DD HH:mm') : '____________'
}

const authTypeMap: Record<string, string> = {
  exclusive: '独家授权',
  non_exclusive: '非独家授权',
  buyout: '买断版权',
  joint: '联合开发',
}
function authTypeLabel(s: string) {
  return authTypeMap[s] ?? s
}

const authPlatformMap: Record<string, string> = {
  '1': '乙方自有平台',
  '2': '乙方端原生平台',
  '3': '乙方转授权平台',
  '4': '其他',
}
function authPlatformLabel(s: string | null | undefined) {
  if (!s) return '—'
  return s
    .split(',')
    .map((v) => authPlatformMap[v.trim()] ?? v)
    .join('、')
}

const authNatureMap: Record<number, string> = {
  1: '独占授权',
  2: '排他授权',
  3: '普通授权',
}
function authNatureLabel(v: number | null | undefined) {
  return v != null ? (authNatureMap[v] ?? `类型${v}`) : '—'
}

const authTerritoryMap: Record<string, string> = {
  '1': '全球',
  '2': '中华人民共和国大陆地区(不含香港及澳门特别行政区、台湾省)',
  '3': '其他',
}
function authTerritoryLabel(
  value: string | null | undefined,
  other?: string | null,
) {
  if (!value) return '—'
  return value
    .split(',')
    .map((item) => {
      const key = item.trim()
      if (key === '3' || key.toLowerCase() === 'other') return other || '其他'
      return authTerritoryMap[key] ?? key
    })
    .join('、')
}

const authLanguageMap: Record<string, string> = {
  all: '全语种',
  zh: '中文汉语',
  en: '英文',
  other: '其他',
}
function authLanguageLabel(
  value: string | null | undefined,
  other?: string | null,
) {
  if (!value) return '—'
  return value
    .split(',')
    .map((item) => {
      const key = item.trim().toLowerCase()
      if (key === 'other') return other || '其他'
      return authLanguageMap[key] ?? item.trim()
    })
    .join('、')
}

function subLicenseRightLabel(value: number | null | undefined) {
  return value === 1 ? '含转授权权利' : value === 2 ? '不含转授权权利' : '—'
}

function rightsProtectionLabel(value: number | null | undefined) {
  return value === 1 ? '含维权权利' : value === 2 ? '不含维权权利' : '—'
}

function genderTargetLabel(value: number | null | undefined) {
  return (
    ({ 1: '男频', 2: '女频', 3: '男女通用' } as Record<number, string>)[
      value ?? -1
    ] ?? '—'
  )
}

function scriptTypeLabel(value: number | null | undefined) {
  return (
    ({ 1: '真人短剧', 2: 'AI漫剧', 3: 'AI真人剧' } as Record<number, string>)[
      value ?? -1
    ] ?? '—'
  )
}

function workTypeLabel(value: number | null | undefined) {
  return (
    ({ 1: '剧本', 2: '小说' } as Record<number, string>)[value ?? -1] ?? '—'
  )
}

const shareMethodMap: Record<string, string> = {
  net_profit: '净利润分成',
  gross_profit: '流水分成',
  ladder: '阶梯分成',
}
function shareMethodLabel(s: string | null | undefined) {
  return s ? (shareMethodMap[s] ?? s) : '—'
}

function sharePlanTitle(detail: ContractDetail | null | undefined) {
  if (!detail) return '—'
  return paymentMethodLabel(detail.paymentMethod)
}

const paymentMethodMap: Record<string, string> = {
  '1': '仅保底授权使用费，无分成',
  '2': '保底授权使用费+分成授权使用费',
  '3': '纯分成授权使用费，无保底',
}
function paymentMethodLabel(value: string | null | undefined) {
  if (!value) return '—'
  return paymentMethodMap[value] ?? value
}
function paymentMethodDesc(
  value: string | null | undefined,
  days: number | null | undefined,
) {
  const daysText = days
    ? `乙方收到增值税专用发票后 ${days} 个工作日内打款`
    : '乙方收到增值税专用发票后按约定时间打款'
  return daysText
}
function baseAmountLabel(
  value: string | null | undefined,
  amount: number | null | undefined,
) {
  if (value === '3') return '无保底'
  return `¥ ${fmt(amount || 0)}`
}
function shareRatioDisplay(
  value: string | null | undefined,
  ratio: number | null | undefined,
) {
  if (value === '1') return '无分成'
  return ratio != null ? `${ratio}%` : '—'
}

const strategyTypeMap: Record<string, string> = {
  paid: '付费',
  free: '免费',
}
function strategyTypeLabel(s: string | null | undefined) {
  if (!s) return '—'
  return s
    .split(',')
    .map((v) => strategyTypeMap[v.trim()] ?? v.trim())
    .join('+')
}

const invoiceTypeMap: Record<string, string> = {
  '1': '增值税专用发票',
  '2': '增值税普通发票',
}
function invoiceTypeLabel(s: string | null | undefined) {
  return s ? (invoiceTypeMap[s] ?? s) : '—'
}

const reviewResultMap: Record<string, string> = {
  approved: '审核通过',
  rejected: '审核不通过',
  pending_confirm_a: '待甲方确认',
  pending_confirm_b: '待乙方确认',
  pending_review: '申请审核中',
  pending_sign_a: '待甲方签署',
  pending_sign_b: '待乙方签署',
  pending_sign: '待双方签署',
}
function reviewResultLabel(value: string | null | undefined) {
  return value ? (reviewResultMap[value] ?? value) : '审核中'
}

const statusMap: Record<string, { label: string; cls: string }> = {
  draft: { label: '草案', cls: 'sp-gray' },
  pending_confirm_a: { label: '待甲方确认', cls: 'sp-blue' },
  pending_confirm_b: { label: '待乙方确认', cls: 'sp-blue' },
  pending_review: { label: '申请审核中', cls: 'sp-blue' },
  pending_sign_a: { label: '待甲方签署', cls: 'sp-orange' },
  pending_sign_b: { label: '待乙方签署', cls: 'sp-orange' },
  pending_sign: { label: '待双方签署', cls: 'sp-orange' },
  active: { label: '已生效', cls: 'sp-green' },
  expired: { label: '已到期', cls: 'sp-gray' },
  rejected: { label: '已拒绝', cls: 'sp-red' },
}
function statusLabel(s: string) {
  return statusMap[s]?.label ?? s
}
function statusClass(s: string) {
  return statusMap[s]?.cls ?? ''
}
</script>

<style scoped>
.contract-detail {
  font-family: -apple-system, BlinkMacSystemFont, 'PingFang SC', sans-serif;
  font-size: 14px;
  color: #1d2129;
  width: 100%;
  max-width: none;
  min-width: 0;
  box-sizing: border-box;
  margin: 0 auto;
}

/* 顶部 */
.page-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 20px;
}
.btn-back {
  padding: 6px 14px;
  border: 1px solid #e5e6eb;
  border-radius: 6px;
  background: #fff;
  font-size: 13px;
  color: #4e5969;
  cursor: pointer;
  white-space: nowrap;
  font-family: inherit;
}
.btn-back:hover {
  border-color: #165dff;
  color: #165dff;
}
.page-title {
  font-size: 20px;
  font-weight: 800;
  margin: 0 0 3px;
}
.page-sub {
  font-size: 13px;
  color: #86909c;
  margin: 0;
}
.mono {
  font-family: monospace;
}

/* 加载 */
.loading-wrap {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  min-height: 200px;
  color: #86909c;
}
.spinner {
  width: 20px;
  height: 20px;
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

/* ── 步骤条 (cs-bar) ── */
.steps-card {
  background: #fff;
  border: 1px solid #e5e6eb;
  border-radius: 10px;
  padding: 6px 18px 16px;
  margin-bottom: 14px;
}
.cs-bar {
  display: flex;
  align-items: flex-start;
  padding: 18px 0 10px;
  position: relative;
}
.cs-bar::before {
  content: '';
  position: absolute;
  top: 31px;
  left: 30px;
  right: 30px;
  height: 2px;
  background: #e5e6eb;
  z-index: 0;
}
.cs-step {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  position: relative;
  z-index: 1;
}
.cs-step.clickable {
  cursor: pointer;
}
.cs-dot {
  width: 26px;
  height: 26px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 11px;
  font-weight: 700;
  border: 2px solid #e5e6eb;
  background: #fff;
  color: #c9cdd4;
}
.cs-dot.done {
  background: #00b42a;
  border-color: #00b42a;
  color: #fff;
}
.cs-dot.now {
  background: #165dff;
  border-color: #165dff;
  color: #fff;
  box-shadow: 0 0 0 4px #e8f3ff;
}
.cs-dot.viewing {
  background: #f0f5ff;
  border-color: #165dff;
  color: #165dff;
}
.cs-lbl {
  font-size: 11px;
  color: #86909c;
  text-align: center;
  white-space: nowrap;
}
.cs-lbl.done {
  color: #00b42a;
  font-weight: 500;
}
.cs-lbl.now {
  color: #165dff;
  font-weight: 600;
}
.cs-lbl.viewing {
  color: #165dff;
  font-weight: 600;
}
.cs-sub {
  font-size: 10px;
  color: #c9cdd4;
  text-align: center;
}
.cs-step.clickable:hover .cs-lbl,
.cs-step.clickable:hover .cs-sub {
  color: #165dff;
}

/* 状态横幅 */
.reject-banner {
  margin-top: 12px;
  padding: 10px 14px;
  background: #ffece8;
  color: #f53f3f;
  border: 1px solid #ffb0ad;
  border-radius: 6px;
  font-size: 13px;
}
.expired-banner {
  margin-top: 12px;
  padding: 10px 14px;
  background: #f2f3f5;
  color: #86909c;
  border: 1px solid #e5e6eb;
  border-radius: 6px;
  font-size: 13px;
}

/* ── 通用卡片 (ctr-card) ── */
.ctr-card {
  background: #fff;
  border: 1px solid #e5e6eb;
  border-radius: 10px;
  overflow: hidden;
  margin-bottom: 14px;
}
.ctr-hd {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 14px 18px;
  border-bottom: 1px solid #f0f0f0;
}
.ctr-hd-icon {
  width: 34px;
  height: 34px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  flex-shrink: 0;
}
.ctr-hd-title {
  font-size: 14px;
  font-weight: 700;
}
.ctr-hd-desc {
  font-size: 12px;
  color: #86909c;
  margin-top: 2px;
}
.ctr-body {
  padding: 16px 18px;
}
.readonly-panel {
  opacity: 0.9;
}
.readonly-panel input,
.readonly-panel textarea,
.readonly-panel select,
.readonly-panel button,
.readonly-panel a,
.readonly-panel .check-item,
.readonly-panel .iv-link {
  pointer-events: none;
}
.readonly-panel input,
.readonly-panel textarea,
.readonly-panel select {
  background: #f7f8fa !important;
  color: #4e5969 !important;
}

/* 合同模板行 */
.tpl-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
  border: 1px solid #e5e6eb;
  border-radius: 8px;
  background: #f7f8fa;
  margin-bottom: 12px;
}
.tpl-left {
  display: flex;
  align-items: center;
  gap: 12px;
}
.tpl-icon {
  width: 42px;
  height: 42px;
  border-radius: 8px;
  background: #e8f3ff;
  border: 1px solid #bedaff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex-shrink: 0;
}
.tpl-title {
  font-size: 14px;
  font-weight: 700;
  color: #1d2129;
  margin-bottom: 5px;
}
.tpl-tags {
  display: flex;
  align-items: center;
  gap: 6px;
  flex-wrap: wrap;
}
.tpl-tag {
  font-size: 11px;
  padding: 2px 8px;
  background: #e8f3ff;
  border: 1px solid #bedaff;
  border-radius: 3px;
  color: #165dff;
}
.tpl-no {
  font-size: 11px;
  color: #86909c;
}
.tpl-tip {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 10px 14px;
  background: #f7f8fa;
  border-radius: 6px;
  font-size: 12px;
  color: #4e5969;
  line-height: 1.6;
}

/* 信息分组（3列网格） */
.info-section {
  padding: 14px 18px 10px;
  border-bottom: 1px solid #f0f0f0;
}
.info-section:last-child {
  border-bottom: none;
}
.info-section-title {
  font-size: 12px;
  font-weight: 600;
  color: #86909c;
  letter-spacing: 0.5px;
  margin-bottom: 10px;
}
.info-grid-3 {
  display: grid;
  grid-template-columns: 1fr 1fr 1fr;
  gap: 12px 20px;
}
.info-cell {
}
.info-grid-bordered {
  gap: 0;
}
.info-grid-bordered .info-cell {
  padding: 12px 16px;
  border-right: 1px solid #e5e6eb;
  border-bottom: 1px solid #e5e6eb;
}
.info-grid-bordered .info-cell-span-2 {
  grid-column: span 2;
}
.info-grid-bordered .info-cell-span-3 {
  grid-column: span 3;
  border-right: none;
}
.info-grid-bordered .info-cell-span-2 + .info-cell {
  border-right: none;
}
.info-grid-bordered .info-cell:nth-child(3n) {
  border-right: none;
}
.ic-lbl {
  font-size: 11px;
  color: #86909c;
  margin-bottom: 3px;
}
.ic-val {
  font-size: 13px;
  font-weight: 600;
  color: #1d2129;
}
.txt-green {
  color: #00b42a;
}
.txt-red {
  color: #f53f3f;
}

/* 确认须知复选框 */
.check-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.check-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  cursor: pointer;
  font-size: 13px;
  color: #4e5969;
  line-height: 1.6;
}
.check-item input[type='checkbox'] {
  margin-top: 2px;
  flex-shrink: 0;
  cursor: pointer;
  width: 15px;
  height: 15px;
}

/* ── 截止警告 ── */
.alert-warn {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 12px 16px;
  background: #fff7e8;
  border: 1px solid #ffd591;
  border-radius: 8px;
  margin-bottom: 14px;
  font-size: 13px;
  color: #7c4500;
  line-height: 1.6;
}
.alert-info {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 12px 16px;
  background: #e8f3ff;
  border: 1px solid #bedaff;
  border-radius: 8px;
  margin-bottom: 14px;
  font-size: 13px;
  color: #1a4f99;
  line-height: 1.6;
}
.al-icon {
  font-size: 16px;
  flex-shrink: 0;
  margin-top: 1px;
}

/* ── 合同纸 ── */
.contract-paper {
  background: linear-gradient(170deg, #fdfcf8, #f8f6ee);
  border: 1px solid #ddd4b0;
  border-radius: 10px;
  padding: 28px 32px;
  position: relative;
  overflow: hidden;
  margin-bottom: 14px;
}
.contract-paper::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: linear-gradient(90deg, #c9a84c, #e8c96a, #c9a84c);
}
.cp-wm {
  position: absolute;
  right: 18px;
  top: 18px;
  font-size: 64px;
  opacity: 0.04;
  pointer-events: none;
  user-select: none;
}
.cp-title {
  font-size: 17px;
  font-weight: 800;
  color: #2c1a00;
  text-align: center;
  letter-spacing: 1.5px;
  margin-bottom: 4px;
}
.cp-subtitle {
  font-size: 11px;
  color: #9a7f40;
  text-align: center;
  margin-bottom: 18px;
}
.cp-hr {
  border: none;
  border-top: 1px solid #d4c89a;
  margin: 12px 0;
}
.cp-body {
  font-size: 12.5px;
  color: #3a2800;
  line-height: 2.1;
}
.cp-clause {
  margin-bottom: 8px;
}
.cp-num {
  font-weight: 700;
  color: #8a6820;
  margin-right: 5px;
}
.cp-key {
  font-weight: 600;
  color: #1a0a00;
}
.cp-sign-row {
  display: flex;
  gap: 32px;
  margin-top: 22px;
  padding-top: 18px;
  border-top: 1px solid #d4c89a;
}
.cp-party {
  flex: 1;
}
.cp-party-lbl {
  font-size: 11px;
  color: #8a6820;
  margin-bottom: 8px;
}
.cp-party-line {
  border-bottom: 1px solid #c8b870;
  min-height: 34px;
  position: relative;
  margin-bottom: 4px;
}
.cp-sig {
  font-size: 20px;
  color: #1a3a8a;
  font-style: italic;
  font-weight: 700;
  position: absolute;
  bottom: 4px;
  left: 4px;
  font-family: cursive;
  opacity: 0.9;
}
.cp-sig-pending {
  font-size: 13px;
  color: #aaa;
  opacity: 0.5;
  font-style: normal;
  font-family: inherit;
  font-weight: 400;
}
.cp-signed-badge {
  font-size: 10px;
  font-style: normal;
  font-weight: 600;
  color: #52c41a;
  margin-left: 6px;
}
.cp-seal-pending {
  opacity: 0.25;
  filter: grayscale(1);
}
.cp-seal {
  width: 52px;
  height: 52px;
  border-radius: 50%;
  border: 2px solid rgba(180, 30, 30, 0.65);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 8px;
  color: rgba(180, 30, 30, 0.75);
  font-weight: 700;
  text-align: center;
  line-height: 1.3;
  letter-spacing: 0.5px;
  transform: rotate(-12deg);
  position: absolute;
  right: 22px;
  bottom: 16px;
  box-shadow: inset 0 0 0 4px rgba(180, 30, 30, 0.1);
}

/* ── 分成比例 ── */
.ratio-scheme {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 14px;
  background: #f6ffed;
  border: 1px solid #b7eb8f;
  border-radius: 6px;
  margin-bottom: 14px;
}
.ratio-scheme-name {
  font-size: 13px;
  font-weight: 600;
  color: #135200;
}
.ratio-scheme-sub {
  font-size: 11px;
  color: #52c41a;
  margin-top: 1px;
}
.ratio-table {
  border: 1px solid #e5e6eb;
  border-radius: 6px;
  overflow: hidden;
}
.rt-head {
  display: grid;
  grid-template-columns: 1fr 1fr 1.2fr;
  padding: 8px 14px;
  background: #fafafa;
  border-bottom: 1px solid #e5e6eb;
  font-size: 11px;
  color: #86909c;
  font-weight: 600;
  gap: 8px;
}
.rt-row {
  display: grid;
  grid-template-columns: 1fr 1fr 1.2fr;
  padding: 12px 14px;
  align-items: center;
  gap: 8px;
}
.rt-tag {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  font-weight: 500;
  padding: 2px 10px;
  border-radius: 10px;
}
.rt-blue-badge {
  background: #e6f4ff;
  color: #165dff;
  border: 1px solid #91caff;
}
.rt-purple {
  background: #f9f0ff;
  color: #531dab;
  border: 1px solid #d3adf7;
}
.rt-num {
  font-size: 16px;
  font-weight: 700;
}
.rt-blue {
  color: #165dff;
}

/* ── 签名画布 ── */
.sig-canvas-wrap {
  border: 1.5px solid #e5e6eb;
  border-radius: 8px;
  height: 110px;
  background: #f7f8fa;
  position: relative;
  overflow: hidden;
  margin-bottom: 10px;
  cursor: crosshair;
}
.sig-canvas {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  display: block;
}
.sig-placeholder {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  pointer-events: none;
}
.sig-btn-row {
  display: flex;
  gap: 8px;
  margin-bottom: 4px;
}

/* ── 其他状态信息卡 ── */
.info-card {
  background: #fff;
  border: 1px solid #e5e6eb;
  border-radius: 10px;
  padding: 20px 24px;
  margin-bottom: 16px;
}
.card-hd2 {
  display: flex;
  align-items: center;
  gap: 10px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 16px;
}
.hd-icon {
  font-size: 20px;
}
.hd-title {
  font-size: 15px;
  font-weight: 700;
}
.hd-desc {
  font-size: 12px;
  color: #86909c;
  margin-top: 2px;
}
.info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0;
}
.info-row {
  display: flex;
  align-items: baseline;
  padding: 10px 0;
  border-bottom: 1px solid #f5f5f5;
}
.info-row.span-2 {
  grid-column: span 2;
}
.info-lbl {
  flex: 0 0 90px;
  font-size: 12px;
  color: #86909c;
}
.info-val {
  flex: 1;
  font-size: 13px;
  color: #1d2129;
}
.amt-gold {
  color: #ff7d00;
  font-weight: 700;
}
.amt-green {
  color: #00b42a;
  font-weight: 700;
}
.ratio-tag {
  display: inline-block;
  margin-left: 8px;
  padding: 1px 7px;
  border-radius: 4px;
  font-size: 11px;
  font-weight: 600;
  background: #e8f3ff;
  color: #165dff;
  border: 1px solid #bedaff;
}
.ratio-tag.ratio-platform {
  background: #e8ffea;
  color: #00b42a;
  border-color: #aff0b5;
}

/* Status pills */
.s-pill {
  font-size: 11px;
  padding: 3px 8px;
  border-radius: 4px;
  border: 1px solid;
  font-weight: 500;
  white-space: nowrap;
}
.sp-gray {
  background: #f2f3f5;
  color: #86909c;
  border-color: #e5e6eb;
}
.sp-blue {
  background: #e8f3ff;
  color: #165dff;
  border-color: #bedaff;
}
.sp-orange {
  background: #fff7e8;
  color: #ff7d00;
  border-color: #ffd591;
}
.sp-green {
  background: #e8ffea;
  color: #00b42a;
  border-color: #aff0b5;
}
.sp-red {
  background: #ffece8;
  color: #f53f3f;
  border-color: #ffb0ad;
}

/* ── 底部操作 ── */
.footer-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
  padding-top: 4px;
  margin-bottom: 20px;
}
.btn-default {
  padding: 8px 18px;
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
.btn-sm {
  padding: 5px 12px;
  font-size: 12px;
}
.btn-primary {
  padding: 8px 20px;
  border: none;
  border-radius: 6px;
  background: #165dff;
  color: #fff;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  font-family: inherit;
}
.btn-primary:hover:not(:disabled) {
  background: #4080ff;
}
.btn-primary:disabled {
  background: #c9cdd4;
  cursor: not-allowed;
}

/* ── 平台审核中 ── */
.audit-spin-wrap {
  margin: 0 auto 20px;
  width: 64px;
  height: 64px;
  border-radius: 50%;
  background: #e8f3ff;
  display: flex;
  align-items: center;
  justify-content: center;
}
.audit-spin {
  width: 36px;
  height: 36px;
  border: 3px solid #165dff;
  border-top-color: transparent;
  border-radius: 50%;
  animation: audspin 1s linear infinite;
}
@keyframes audspin {
  to {
    transform: rotate(360deg);
  }
}
.audit-flow {
  margin-top: 28px;
  display: inline-flex;
  align-items: center;
  gap: 20px;
  padding: 12px 28px;
  background: #f2f3f5;
  border-radius: 8px;
  font-size: 12px;
  color: #86909c;
}
.af-item {
  text-align: center;
}
.af-line {
  flex: 1;
  height: 1px;
  background: #e5e6eb;
  min-width: 32px;
}
.af-dim {
  color: #c9cdd4;
}

/* ── 审核不通过 ── */
.reject-result-card {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  padding: 20px 22px;
  background: #ffece8;
  border: 1px solid #f53f3f;
  border-radius: 10px;
  margin-bottom: 14px;
}
.rr-icon {
  width: 40px;
  height: 40px;
  flex-shrink: 0;
  border-radius: 50%;
  background: #f53f3f;
  color: #fff;
  font-size: 18px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
}
.rr-title {
  font-size: 15px;
  font-weight: 700;
  color: #f53f3f;
  margin-bottom: 4px;
}
.rr-desc {
  font-size: 13px;
  color: #4e5969;
  line-height: 1.7;
}

.reject-reason-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 14px 16px;
  background: #f2f3f5;
  border-radius: 6px;
  border-left: 3px solid #f53f3f;
}
.rri-num {
  width: 20px;
  height: 20px;
  flex-shrink: 0;
  border-radius: 50%;
  background: #f53f3f;
  color: #fff;
  font-size: 11px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: 1px;
}
.rri-content {
  font-size: 13px;
  color: #4e5969;
  line-height: 1.7;
}

/* ── 空状态 ── */
.empty-wrap {
  padding: 60px 0;
  text-align: center;
}

/* ── e签宝 ── */
.esign-tip {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 14px 16px;
  background: #f0f5ff;
  border: 1px solid #adc6ff;
  border-radius: 8px;
  margin-bottom: 4px;
}
.btn-esign {
  font-size: 14px;
  padding: 9px 22px;
}

/* ── 等待平台确认（pending_confirm_b）── */
.wait-spin-wrap {
  margin: 0 auto 20px;
  width: 64px;
  height: 64px;
  border-radius: 50%;
  background: #fff7e8;
  display: flex;
  align-items: center;
  justify-content: center;
}
.wait-spin {
  width: 36px;
  height: 36px;
  border: 3px solid #ff7d00;
  border-top-color: transparent;
  border-radius: 50%;
  animation: audspin 1s linear infinite;
}
.wait-flow {
  margin-top: 32px;
  display: inline-flex;
  align-items: center;
  gap: 20px;
  padding: 12px 28px;
  background: #f2f3f5;
  border-radius: 8px;
  font-size: 12px;
  color: #86909c;
}
.wf-item {
  text-align: center;
}
.wf-line {
  flex: 1;
  height: 1px;
  background: #e5e6eb;
  min-width: 32px;
}

.confirm-done-icon-wrap {
  margin: 0 auto 20px;
  width: 64px;
  height: 64px;
  border-radius: 50%;
  background: #e8ffea;
  display: flex;
  align-items: center;
  justify-content: center;
}
.confirm-done-icon-wrap.reject {
  background: #ffece8;
}
.confirm-done-icon {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #00b42a;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  font-weight: 800;
}
.confirm-done-icon.reject {
  background: #f53f3f;
}

/* ── 合同确认（pending_confirm_a）── */
.confirm-section {
  padding: 14px 18px 12px;
  border-bottom: 1px solid #f0f0f0;
}
.confirm-section-title {
  font-size: 12px;
  font-weight: 600;
  color: #86909c;
  letter-spacing: 0.5px;
  margin-bottom: 10px;
}

/* 复选框列表 */
.check-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.check-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  cursor: pointer;
  font-size: 13px;
  color: #4e5969;
  line-height: 1.6;
}
.check-item input[type='checkbox'] {
  margin-top: 3px;
  flex-shrink: 0;
  cursor: pointer;
  width: 15px;
  height: 15px;
  accent-color: #165dff;
}

/* ── 信息确认第1步 ── */
.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px 18px;
}
.fi {
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.fi.span-2 {
  grid-column: 1 / -1;
}
.fi-label {
  font-size: 12px;
  font-weight: 500;
  color: #86909c;
}
.fi-readonly {
  min-height: 34px;
  padding: 0 12px;
  border: 1px solid #e5e6eb;
  border-radius: 6px;
  background: #f7f8fa;
  color: #4e5969;
  font-size: 13px;
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: not-allowed;
}
.fi-inline-row {
  display: flex;
  align-items: center;
  gap: 10px;
}
.fi-inline-main {
  flex: 1;
}
.fi-meta {
  color: #86909c;
  font-size: 12px;
}
.fi-hint {
  margin-top: 6px;
  font-size: 12px;
  color: #86909c;
  line-height: 1.5;
}
.fi-remark {
  min-height: 60px;
  padding: 8px 12px;
  align-items: flex-start;
  line-height: 1.6;
}
.fi-tag {
  margin-left: auto;
  font-size: 11px;
  color: #86909c;
  white-space: nowrap;
  flex-shrink: 0;
}
.fi-detail-block {
  border: 1px solid #e5e6eb;
  border-radius: 6px;
  background: #f7f8fa;
  overflow: hidden;
}
.fdb-head {
  padding: 8px 12px 6px;
  display: flex;
  align-items: center;
  gap: 8px;
  border-bottom: 1px solid #e5e6eb;
}
.fdb-title {
  font-size: 13px;
  font-weight: 600;
  color: #4e5969;
}
.fdb-badge {
  font-size: 11px;
  padding: 1px 7px;
  border-radius: 3px;
  background: #e8f3ff;
  color: #165dff;
  font-weight: 600;
}
.fdb-rows {
  padding: 8px 12px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.fdb-row {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
}
.fdb-lbl {
  color: #86909c;
}
.fdb-val {
  color: #1d2129;
  font-weight: 600;
}

/* 签约主体 select */
.req-star {
  color: #f53f3f;
  margin-left: 2px;
}
.fi-select-input {
  height: 34px;
  padding: 0 30px 0 10px;
  border: 1px solid #e5e6eb;
  border-radius: 6px;
  background: #fff;
  color: #1d2129;
  font-size: 13px;
  font-family: inherit;
  outline: none;
  cursor: pointer;
  appearance: none;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 16 16'%3E%3Cpath fill='%2386909c' d='M4 6l4 4 4-4'/%3E%3C/svg%3E");
  background-repeat: no-repeat;
  background-position: right 8px center;
  background-size: 14px;
  transition:
    border-color 0.15s,
    box-shadow 0.15s;
  margin-bottom: 10px;
}
.fi-select-input:focus {
  border-color: #165dff;
  box-shadow: 0 0 0 2px #e8f3ff;
}
.fi-hint-warn {
  margin-top: 6px;
  padding: 8px 10px;
  background: #fff7e8;
  border: 1px solid #ffe58f;
  border-radius: 6px;
  font-size: 12px;
  color: #7d4e00;
  line-height: 1.5;
}
.fi-hint-warn a {
  color: #165dff;
  text-decoration: underline;
}
.fi-textarea {
  width: 100%;
  padding: 8px 10px;
  border: 1px solid #e5e6eb;
  border-radius: 6px;
  background: #fff;
  color: #1d2129;
  font-size: 13px;
  font-family: inherit;
  resize: vertical;
  line-height: 1.6;
  transition:
    border-color 0.15s,
    box-shadow 0.15s;
  box-sizing: border-box;
}
.fi-textarea:focus {
  outline: none;
  border-color: #165dff;
  box-shadow: 0 0 0 2px #e8f3ff;
}
.fi-textarea::placeholder {
  color: #c9cdd4;
}

/* 签约主体预览 */
.identity-verified {
  border: 1px solid #00b42a;
  border-radius: 6px;
  background: #e8ffea;
  padding: 10px 14px;
  display: flex;
  align-items: center;
  gap: 12px;
}
.identity-enterprise {
  border-color: #165dff;
  background: #e8f3ff;
}
.iv-name {
  font-size: 13px;
  font-weight: 600;
  color: #1d2129;
  margin-bottom: 2px;
}
.iv-phone {
  font-size: 12px;
  color: #86909c;
}
.iv-badge {
  font-size: 12px;
  padding: 3px 10px;
  background: #fff;
  border: 1px solid #00b42a;
  border-radius: 4px;
  color: #00b42a;
  font-weight: 600;
  white-space: nowrap;
}
.iv-badge-blue {
  border-color: #165dff;
  color: #165dff;
}
.iv-link {
  font-size: 12px;
  color: #165dff;
  text-decoration: none;
  white-space: nowrap;
  flex-shrink: 0;
}
.iv-link:hover {
  text-decoration: underline;
}

/* 确认底栏 */
.confirm-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 18px;
  border-top: 1px solid #f0f0f0;
  background: #f7f8fa;
  gap: 12px;
  flex-wrap: wrap;
}
.confirm-footer-hint {
  font-size: 12px;
  color: #86909c;
}

/* FAQ */
.faq-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
  padding: 14px 18px;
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

/* new-ui-style-overrides */
.contract-detail {
  padding: 0;
}

.page-header,
.steps-card,
.info-card,
.section-card,
.status-card,
.card,
.ctr-card,
.doc-card,
.esign-card,
.sign-card,
.audit-card {
  border: 1px solid #edf0f3;
  border-radius: 14px;
  background: #fff;
  box-shadow: 0 8px 20px rgba(15, 35, 95, 0.05);
}

.page-header {
  padding: 18px 20px;
  background:
    radial-gradient(
      circle at top right,
      rgba(22, 93, 255, 0.08),
      transparent 32%
    ),
    linear-gradient(180deg, #ffffff 0%, #fbfcff 100%);
}

.page-title,
.sec-title,
.ctr-title,
.info-title {
  position: relative;
  padding-left: 10px;
  font-size: 16px;
  font-weight: 600;
}

.page-title::after,
.sec-title::after,
.ctr-title::after,
.info-title::after {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 5px;
  height: 80%;
  background: #165dff;
}
</style>
