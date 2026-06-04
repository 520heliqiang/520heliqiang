<template>
  <div class="profile-wrap">
    <!-- ── 标签导航 ── -->
    <a-tabs
      v-model:active-key="activeTab"
      class="ptabs"
      type="line"
      hide-content>
      <a-tab-pane key="info" title="账号信息" />
      <a-tab-pane key="sec" title="账号安全" />
    </a-tabs>

    <!-- ── 滚动内容区 ── -->
    <div class="pcontent">
      <!-- 加载中 -->
      <div v-if="loading" class="loading-wrap">
        <a-spin :loading="true" tip="加载中…" />
      </div>

      <template v-else-if="profile">
        <!-- ═══ 账号信息 ═══ -->
        <div v-if="activeTab === 'info'">
          <div class="info-hd">
            <div>
              <div class="section-title">
                {{ localEntityType === 'personal' ? '个人信息' : '企业信息' }}
              </div>
              <div class="section-desc">
                {{
                  localEntityType === 'personal'
                    ? '用于身份核验与合同签署，请确保与证件信息一致'
                    : '请确保与营业执照完全一致，用于合同签署与发票开具'
                }}
              </div>
            </div>
            <div class="entity-switch">
              <a-radio-group
                v-model="localEntityType"
                type="button"
                size="small">
                <a-radio value="personal">👤 个人</a-radio>
                <a-radio value="enterprise">🏢 企业</a-radio>
              </a-radio-group>
            </div>
          </div>

          <!-- 个人信息表单 -->
          <div
            v-if="localEntityType === 'personal'"
            class="card"
            style="margin-bottom: 14px">
            <div class="card-body">
              <a-form
                ref="personalFormRef"
                :model="form"
                :rules="personalRules"
                layout="vertical"
                class="fi-form">
                <div class="form-grid">
                  <div class="fi">
                    <a-form-item field="realName" label="真实姓名" required>
                      <a-input
                        v-model="form.realName"
                        @input="onRealNameInput"
                        placeholder="请输入真实姓名" />
                    </a-form-item>
                  </div>
                  <div class="fi">
                    <a-form-item field="idNumber" label="身份证号" required>
                      <a-input
                        v-if="profile.certificationStatus === '1'"
                        class="mono"
                        :value="maskIdNumber(form.idNumber)"
                        readonly
                        style="letter-spacing: 1px" />
                      <a-input
                        v-else
                        v-model="form.idNumber"
                        class="mono"
                        placeholder="请输入身份证号"
                        :max-length="18"
                        style="letter-spacing: 1px" />
                    </a-form-item>
                  </div>
                  <div class="fi">
                    <a-form-item label="手机号码" required>
                      <a-input :model-value="profile.phone" readonly />
                    </a-form-item>
                  </div>
                  <div class="fi">
                    <a-form-item field="email" label="电子邮箱" required>
                      <a-input
                        v-model="form.email"
                        placeholder="用于接收合同草案和通知" />
                    </a-form-item>
                  </div>
                  <div class="fi span-2">
                    <a-form-item label="地址">
                      <a-input
                        v-model="form.address"
                        placeholder="请输入您的常用地址" />
                    </a-form-item>
                  </div>
                  <div class="fi">
                    <a-form-item label="创作身份">
                      <a-select
                        v-model="form.professionalIdentity"
                        allow-clear
                        placeholder="请选择">
                        <a-option value="独立编剧">独立编剧</a-option>
                        <a-option value="编剧团队负责人"
                          >编剧团队负责人</a-option
                        >
                        <a-option value="影视专业在校生"
                          >影视专业在校生</a-option
                        >
                        <a-option value="跨界创作者">跨界创作者</a-option>
                      </a-select>
                    </a-form-item>
                  </div>
                  <div class="fi">
                    <a-form-item label="从业年限">
                      <a-select
                        v-model="form.yearsInIndustry"
                        allow-clear
                        placeholder="请选择">
                        <a-option value="1年以下">1年以下</a-option>
                        <a-option value="1-3年">1-3年</a-option>
                        <a-option value="3-8年">3-8年</a-option>
                        <a-option value="8年以上">8年以上</a-option>
                      </a-select>
                    </a-form-item>
                  </div>
                  <div class="fi span-2">
                    <a-form-item label="个人简介">
                      <a-textarea
                        v-model="form.bio"
                        placeholder="简单介绍您的创作经历和风格偏好（50-500 字）"
                        :max-length="500"
                        :auto-size="{ minRows: 4, maxRows: 8 }" />
                    </a-form-item>
                    <div class="fi-hint">
                      <span>已输入 {{ form.bio?.length ?? 0 }} 字</span>
                      <span style="color: #c9cdd4">50–500 字</span>
                    </div>
                  </div>
                </div>
              </a-form>

              <!-- 收款信息 -->
              <div class="pay-section">
                <div class="pay-title">收款信息</div>
                <a-form
                  ref="bankFormRef"
                  :model="bankForm"
                  :rules="bankRules"
                  layout="vertical"
                  class="fi-form">
                  <div class="form-grid">
                    <div class="fi">
                      <a-form-item
                        field="accountType"
                        label="账户类型"
                        required>
                        <a-select
                          v-model="bankForm.accountType"
                          placeholder="请选择">
                          <a-option value="saving">个人储蓄卡</a-option>
                          <a-option value="corporate">对公账户</a-option>
                        </a-select>
                      </a-form-item>
                    </div>
                    <div class="fi">
                      <a-form-item field="bankName" label="开户银行" required>
                        <a-select
                          v-model="bankForm.bankName"
                          placeholder="请选择开户银行">
                          <a-option value="招商银行">招商银行</a-option>
                          <a-option value="工商银行">工商银行</a-option>
                          <a-option value="建设银行">建设银行</a-option>
                          <a-option value="农业银行">农业银行</a-option>
                          <a-option value="中国银行">中国银行</a-option>
                          <a-option value="交通银行">交通银行</a-option>
                          <a-option value="邮储银行">邮储银行</a-option>
                          <a-option value="浦发银行">浦发银行</a-option>
                          <a-option value="其他">其他</a-option>
                        </a-select>
                      </a-form-item>
                    </div>
                    <div class="fi">
                      <a-form-item field="branch" label="开户支行" required>
                        <a-input
                          v-model="bankForm.branch"
                          placeholder="如：上海市静安支行" />
                      </a-form-item>
                    </div>
                    <div class="fi">
                      <a-form-item field="accountName" label="账户名" required>
                        <a-input
                          v-model="bankForm.accountName"
                          placeholder="请输入账户持有人姓名" />
                      </a-form-item>
                    </div>
                    <div class="fi span-2">
                      <a-form-item field="accountNo" label="银行账号" required>
                        <a-input
                          v-model="bankForm.accountNo"
                          class="mono"
                          placeholder="请输入银行卡号"
                          style="letter-spacing: 2px" />
                      </a-form-item>
                    </div>
                  </div>
                </a-form>
                <div class="tax-section">
                  <div class="tax-title">税务信息</div>
                  <a-form :model="taxForm" layout="vertical" class="fi-form">
                    <div class="form-grid">
                      <div class="fi">
                        <a-form-item label="纳税人类型">
                          <a-select v-model="taxForm.taxpayerType">
                            <a-option value="personal"
                              >个人（代扣代缴）</a-option
                            >
                            <a-option value="self_employed"
                              >个体工商户</a-option
                            >
                            <a-option value="general">一般纳税人</a-option>
                          </a-select>
                        </a-form-item>
                      </div>
                      <div class="fi">
                        <a-form-item label="发票类型">
                          <a-select v-model="taxForm.invoiceType">
                            <a-option value="none">无需发票</a-option>
                            <a-option value="normal">增值税普通发票</a-option>
                            <a-option value="special">增值税专用发票</a-option>
                          </a-select>
                        </a-form-item>
                      </div>
                    </div>
                  </a-form>
                </div>
              </div>
            </div>
          </div>

          <!-- 企业信息表单 -->
          <div v-else class="card" style="margin-bottom: 14px">
            <div class="card-body">
              <div class="alert-warn" style="margin-bottom: 14px">
                <span>⚠️</span>
                <div>
                  请上传营业执照完成企业认证，认证完成前无法使用企业签约功能。
                </div>
              </div>
              <a-form
                ref="enterpriseFormRef"
                :model="companyForm"
                :rules="enterpriseRules"
                layout="vertical"
                class="fi-form">
                <div class="form-grid">
                  <div class="fi">
                    <a-form-item field="companyName" label="企业全称" required>
                      <a-input
                        v-model="companyForm.companyName"
                        placeholder="与营业执照完全一致" />
                    </a-form-item>
                  </div>
                  <div class="fi">
                    <a-form-item field="companyType" label="企业类型" required>
                      <a-select
                        v-model="companyForm.companyType"
                        placeholder="请选择">
                        <a-option value="llc">有限责任公司</a-option>
                        <a-option value="sole">个人独资企业</a-option>
                        <a-option value="partner">合伙企业</a-option>
                        <a-option value="self">个体工商户</a-option>
                      </a-select>
                    </a-form-item>
                  </div>
                  <div class="fi">
                    <a-form-item
                      field="creditCode"
                      label="统一社会信用代码"
                      required>
                      <a-input
                        v-model="companyForm.creditCode"
                        class="mono"
                        placeholder="18位信用代码" />
                    </a-form-item>
                  </div>
                  <div class="fi">
                    <a-form-item
                      field="contactName"
                      label="联系人姓名"
                      required>
                      <a-input
                        v-model="companyForm.contactName"
                        placeholder="法人或授权经办人" />
                    </a-form-item>
                  </div>
                  <div class="fi">
                    <a-form-item label="联系人职位">
                      <a-input
                        v-model="companyForm.contactTitle"
                        placeholder="如：制片人、版权总监" />
                    </a-form-item>
                  </div>
                  <div class="fi">
                    <a-form-item field="contactPhone" label="联系电话" required>
                      <a-input
                        v-model="companyForm.contactPhone"
                        placeholder="企业联系电话" />
                    </a-form-item>
                  </div>
                  <div class="fi">
                    <a-form-item field="contactEmail" label="企业邮箱" required>
                      <a-input
                        v-model="companyForm.contactEmail"
                        placeholder="用于接收合同草案和通知" />
                    </a-form-item>
                  </div>
                  <div class="fi span-2">
                    <a-form-item label="注册地址">
                      <a-input
                        v-model="companyForm.address"
                        placeholder="企业注册地址" />
                    </a-form-item>
                  </div>
                  <div class="fi span-2">
                    <a-form-item label="营业执照" required>
                      <div v-if="companyForm.licenseUrl" class="upload-done">
                        <img
                          :src="companyForm.licenseUrl"
                          class="license-preview" />
                        <a-button
                          size="small"
                          class="btn-sm"
                          @click.stop="companyForm.licenseUrl = ''"
                          >重新上传</a-button
                        >
                      </div>
                      <div
                        v-else
                        class="upload-zone"
                        :class="{ uploading: uploadingLicense }"
                        @click="triggerLicenseUpload">
                        <span class="uz-icon">📋</span>
                        <div>
                          <div class="uz-title">
                            {{
                              uploadingLicense ? '上传中…' : '点击上传营业执照'
                            }}
                          </div>
                          <div class="uz-sub">JPG / PNG · ≤ 5MB</div>
                        </div>
                        <input
                          ref="licenseInput"
                          type="file"
                          accept="image/*"
                          style="display: none"
                          @change="onLicenseChange" />
                      </div>
                    </a-form-item>
                  </div>
                </div>
              </a-form>

              <!-- 收款信息 -->
              <div class="pay-section">
                <div class="pay-title">收款信息</div>
                <a-form
                  ref="bankFormRef"
                  :model="bankForm"
                  :rules="bankRules"
                  layout="vertical"
                  class="fi-form">
                  <div class="form-grid">
                    <div class="fi">
                      <a-form-item
                        field="accountType"
                        label="账户类型"
                        required>
                        <a-select
                          v-model="bankForm.accountType"
                          placeholder="请选择">
                          <a-option value="saving">个人储蓄卡</a-option>
                          <a-option value="corporate">对公账户</a-option>
                        </a-select>
                      </a-form-item>
                    </div>
                    <div class="fi">
                      <a-form-item field="bankName" label="开户银行" required>
                        <a-select
                          v-model="bankForm.bankName"
                          placeholder="请选择开户银行">
                          <a-option value="招商银行">招商银行</a-option>
                          <a-option value="工商银行">工商银行</a-option>
                          <a-option value="建设银行">建设银行</a-option>
                          <a-option value="农业银行">农业银行</a-option>
                          <a-option value="中国银行">中国银行</a-option>
                          <a-option value="交通银行">交通银行</a-option>
                          <a-option value="邮储银行">邮储银行</a-option>
                          <a-option value="浦发银行">浦发银行</a-option>
                          <a-option value="其他">其他</a-option>
                        </a-select>
                      </a-form-item>
                    </div>
                    <div class="fi">
                      <a-form-item field="branch" label="开户支行" required>
                        <a-input
                          v-model="bankForm.branch"
                          placeholder="如：上海市静安支行" />
                      </a-form-item>
                    </div>
                    <div class="fi">
                      <a-form-item field="accountName" label="账户名" required>
                        <a-input
                          v-model="bankForm.accountName"
                          placeholder="请输入账户持有人姓名" />
                      </a-form-item>
                    </div>
                    <div class="fi span-2">
                      <a-form-item field="accountNo" label="银行账号" required>
                        <a-input
                          v-model="bankForm.accountNo"
                          class="mono"
                          placeholder="请输入银行卡号"
                          style="letter-spacing: 2px" />
                      </a-form-item>
                    </div>
                  </div>
                </a-form>
                <div class="tax-section">
                  <div class="tax-title">税务信息</div>
                  <a-form :model="taxForm" layout="vertical" class="fi-form">
                    <div class="form-grid">
                      <div class="fi">
                        <a-form-item label="纳税人类型">
                          <a-select v-model="taxForm.taxpayerType">
                            <a-option value="personal"
                              >个人（代扣代缴）</a-option
                            >
                            <a-option value="self_employed"
                              >个体工商户</a-option
                            >
                            <a-option value="general">一般纳税人</a-option>
                          </a-select>
                        </a-form-item>
                      </div>
                      <div class="fi">
                        <a-form-item label="发票类型">
                          <a-select v-model="taxForm.invoiceType">
                            <a-option value="none">无需发票</a-option>
                            <a-option value="normal">增值税普通发票</a-option>
                            <a-option value="special">增值税专用发票</a-option>
                          </a-select>
                        </a-form-item>
                      </div>
                    </div>
                  </a-form>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- ═══ 账号安全 ═══ -->
        <div v-else-if="activeTab === 'sec'">
          <div class="section-hd">
            <div class="section-title">账号安全</div>
            <div class="section-desc">管理您的登录方式与安全设置</div>
          </div>
          <div class="card">
            <div class="card-body" style="padding: 0">
              <div class="sec-row">
                <div>
                  <div class="sec-item-title">登录手机号</div>
                  <div class="sec-item-sub">
                    {{ profile.phone }} · 用于登录与验证
                  </div>
                </div>
                <a-button type="primary" size="mini" @click="openPhoneModal">
                  更换
                </a-button>
              </div>
              <div class="sec-row last">
                <div>
                  <div class="sec-item-title">登录密码</div>
                  <div class="sec-item-sub">
                    {{
                      passwordSet
                        ? '已设置密码，可使用手机号 + 密码登录'
                        : '未设置密码，仅支持验证码登录'
                    }}
                  </div>
                </div>
                <a-button type="primary" size="mini" @click="openPasswordModal">
                  {{ passwordSet ? '修改' : '设置' }}
                </a-button>
              </div>
            </div>
          </div>
        </div>
      </template>
    </div>
    <!-- /pcontent -->

    <!-- ── 更换手机号弹窗 ── -->
    <a-modal
      v-model:visible="phoneModal.visible"
      title="更换手机号"
      title-align="start"
      :mask-closable="true"
      :ok-loading="phoneModal.saving"
      ok-text="确定"
      cancel-text="取消"
      @ok="confirmPhoneUpdate">
      <a-form
        ref="phoneFormRef"
        :model="phoneModal"
        :rules="phoneRules"
        layout="vertical"
        class="fi-form">
        <a-form-item field="phone" label="新手机号" required>
          <a-input
            v-model="phoneModal.phone"
            placeholder="请输入新手机号"
            :max-length="11" />
        </a-form-item>
        <a-form-item
          field="code"
          label="验证码"
          required
          class="phone-code-item">
          <div class="phone-code-row">
            <div class="phone-code-input-wrap">
              <a-input
                v-model="phoneModal.code"
                placeholder="请输入验证码"
                :max-length="6"
                class="phone-code-input" />
            </div>
            <a-button
              :disabled="phoneModal.countdown > 0 || phoneModal.sending"
              :loading="phoneModal.sending"
              @click="sendPhoneCode"
              style="flex-shrink: 0">
              {{
                phoneModal.countdown > 0
                  ? `${phoneModal.countdown}s 后重发`
                  : '发送验证码'
              }}
            </a-button>
          </div>
        </a-form-item>
      </a-form>
    </a-modal>

    <!-- ── 设置/修改密码弹窗 ── -->
    <a-modal
      v-model:visible="passwordModal.visible"
      :title="passwordSet ? '修改登录密码' : '设置登录密码'"
      title-align="start"
      :mask-closable="true"
      :ok-loading="passwordModal.saving"
      :ok-text="passwordSet ? '确认修改' : '确认设置'"
      cancel-text="取消"
      :hide-cancel="registerPasswordGuideMode"
      @ok="confirmPasswordUpdate"
      @cancel="handlePasswordModalClose"
      @close="handlePasswordModalClose">
      <a-form :model="passwordModal" layout="vertical" class="fi-form">
        <a-form-item v-if="passwordSet" label="当前密码" required>
          <a-input-password
            v-model="passwordModal.currentPassword"
            placeholder="请输入当前密码"
            allow-clear />
        </a-form-item>
        <a-form-item label="新密码" required>
          <a-input-password
            v-model="passwordModal.newPassword"
            placeholder="请输入新密码"
            allow-clear />
        </a-form-item>
        <a-form-item label="确认密码" required>
          <a-input-password
            v-model="passwordModal.confirmPassword"
            placeholder="请再次输入新密码"
            allow-clear />
        </a-form-item>
        <div class="modal-desc">密码长度 8-20 位，不能包含空格。</div>
      </a-form>
    </a-modal>

    <a-modal
      v-model:visible="registerSkipModal.visible"
      title="未设置密码"
      title-align="start"
      ok-text="先进入工作台"
      cancel-text="继续设置"
      @ok="goDashboardAfterRegister"
      @cancel="openPasswordModal">
      <div class="modal-desc">
        后续只能通过短信验证码登录，也可以在个人中心的账号安全中继续设置。
      </div>
    </a-modal>

    <a-modal
      v-model:visible="registerSuccessModal.visible"
      title="密码设置成功"
      title-align="start"
      ok-text="进入工作台"
      :hide-cancel="true"
      @ok="goDashboardAfterRegister">
      <div class="modal-desc">您现在可以使用手机号 + 密码登录。</div>
    </a-modal>

    <!-- ── 底部操作栏 ── -->
    <div class="pfooter" v-if="!loading && profile && activeTab === 'info'">
      <a-button @click="resetAll">重置信息</a-button>
      <a-button type="primary" :loading="saving" @click="handleSaveAll">
        保存修改
      </a-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onBeforeUnmount, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Message } from '@arco-design/web-vue'
import type { FieldRule, FormInstance } from '@arco-design/web-vue'
import {
  getProfile,
  updateProfile,
  getPayment,
  updatePayment,
  updatePhone,
  getPasswordStatus,
  updatePassword,
  getEnterprise,
  updateEnterprise,
} from '@/api/member'
import { sendSmsCode } from '@/api/auth'
import { uploadFile } from '@/api/file'
import { useUserStore } from '@/store'
import type { MemberProfile, MemberPayment, MemberEnterprise } from '@/types'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(true)
const saving = ref(false)
const profile = ref<MemberProfile | null>(null)
const passwordSet = ref(false)
const registerPasswordGuideMode = ref(false)

const activeTab = ref<'info' | 'sec'>('info')
const localEntityType = ref<'personal' | 'enterprise'>('personal')
const uploadingLicense = ref(false)
const licenseInput = ref<HTMLInputElement | null>(null)

const personalFormRef = ref<FormInstance>()
const enterpriseFormRef = ref<FormInstance>()
const bankFormRef = ref<FormInstance>()
const phoneFormRef = ref<FormInstance>()

// ── 个人信息表单 ──
const form = reactive({
  realName: '',
  idNumber: '',
  email: '',
  address: '',
  professionalIdentity: '',
  yearsInIndustry: '',
  bio: '',
})

// ── 企业信息表单 ──
const companyForm = reactive({
  companyName: '',
  companyType: '',
  creditCode: '',
  contactName: '',
  contactTitle: '',
  contactPhone: '',
  contactEmail: '',
  address: '',
  licenseUrl: '',
})

// ── 收款信息（个人/企业独立缓存）──
const personalBankCache = reactive({
  accountType: '',
  bankName: '招商银行',
  branch: '',
  accountName: '',
  accountNo: '',
})
const personalTaxCache = reactive({
  taxpayerType: 'personal',
  invoiceType: 'none',
})
const enterpriseBankCache = reactive({
  accountType: '',
  bankName: '招商银行',
  branch: '',
  accountName: '',
  accountNo: '',
})
const enterpriseTaxCache = reactive({
  taxpayerType: 'general',
  invoiceType: 'none',
})

// 模板直接绑定的表单（普通 reactive，不使用 computed 避免 v-model 写入失效）
const bankForm = reactive({
  accountType: '',
  bankName: '招商银行',
  branch: '',
  accountName: '',
  accountNo: '',
})
const taxForm = reactive({ taxpayerType: 'personal', invoiceType: 'none' })

const personalRules: Record<string, FieldRule[]> = {
  realName: [
    { required: true, message: '真实姓名不能为空' },
    {
      validator: (value: unknown, callback: (error?: string) => void) => {
        const text = String(value ?? '').trim()
        if (!text || /^[\u4e00-\u9fa5·]{2,20}$/.test(text)) {
          callback()
          return
        }
        callback('真实姓名只能输入中文')
      },
    },
  ],
  idNumber: [
    {
      validator: (value: unknown, callback: (error?: string) => void) => {
        if (profile.value?.certificationStatus === '1') {
          callback()
          return
        }
        const text = String(value ?? '').trim()
        if (!text) {
          callback('身份证号不能为空')
          return
        }
        if (!/^\d{17}[\dXx]$/.test(text)) {
          callback('身份证号格式不正确，请输入18位有效证件号')
          return
        }
        callback()
      },
    },
  ],
  email: [
    { required: true, message: '电子邮箱不能为空' },
    {
      validator: (value: unknown, callback: (error?: string) => void) => {
        if (!value || /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(String(value).trim())) {
          callback()
          return
        }
        callback('邮箱格式不正确')
      },
    },
  ],
}

const enterpriseRules: Record<string, FieldRule[]> = {
  companyName: [{ required: true, message: '企业全称不能为空' }],
  companyType: [{ required: true, message: '请选择企业类型' }],
  creditCode: [
    { required: true, message: '统一社会信用代码不能为空' },
    {
      validator: (value: unknown, callback: (error?: string) => void) => {
        if (!value || /^[0-9A-HJ-NP-RT-Y]{18}$/.test(String(value).trim())) {
          callback()
          return
        }
        callback('统一社会信用代码格式不正确，请输入18位有效代码')
      },
    },
  ],
  contactName: [{ required: true, message: '联系人姓名不能为空' }],
  contactPhone: [
    { required: true, message: '联系电话不能为空' },
    {
      validator: (value: unknown, callback: (error?: string) => void) => {
        if (!value || /^1[3-9]\d{9}$/.test(String(value).trim())) {
          callback()
          return
        }
        callback('联系电话格式不正确，请输入11位手机号')
      },
    },
  ],
  contactEmail: [
    { required: true, message: '企业邮箱不能为空' },
    {
      validator: (value: unknown, callback: (error?: string) => void) => {
        if (!value || /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(String(value).trim())) {
          callback()
          return
        }
        callback('企业邮箱格式不正确')
      },
    },
  ],
}

const bankRules: Record<string, FieldRule[]> = {
  accountType: [{ required: true, message: '请选择账户类型' }],
  bankName: [{ required: true, message: '请选择开户银行' }],
  branch: [{ required: true, message: '开户支行不能为空' }],
  accountName: [{ required: true, message: '账户名不能为空' }],
  accountNo: [{ required: true, message: '银行账号不能为空' }],
}

const phoneRules: Record<string, FieldRule[]> = {
  phone: [
    { required: true, message: '请输入新手机号' },
    {
      validator: (value: unknown, callback: (error?: string) => void) => {
        if (!value || /^1[3-9]\d{9}$/.test(String(value).trim())) {
          callback()
          return
        }
        callback('请输入正确的手机号')
      },
    },
  ],
  code: [{ required: true, message: '请输入验证码' }],
}

async function validateWithRule(formRef?: FormInstance) {
  if (!formRef) return true
  const errors = await formRef.validate()
  if (!errors) return true
  const firstField = Object.keys(errors)[0]
  const firstError = (errors as Record<string, any>)[firstField]
  const firstMessage = Array.isArray(firstError)
    ? firstError[0]?.message
    : firstError?.message
  if (firstMessage) Message.warning(firstMessage)
  return false
}

function loadBankFromCache(type: 'personal' | 'enterprise') {
  const bc = type === 'enterprise' ? enterpriseBankCache : personalBankCache
  const tc = type === 'enterprise' ? enterpriseTaxCache : personalTaxCache
  Object.assign(bankForm, bc)
  Object.assign(taxForm, tc)
}
function saveBankToCache(type: 'personal' | 'enterprise') {
  const bc = type === 'enterprise' ? enterpriseBankCache : personalBankCache
  const tc = type === 'enterprise' ? enterpriseTaxCache : personalTaxCache
  Object.assign(bc, bankForm)
  Object.assign(tc, taxForm)
}

// 切换个人/企业时：先把当前表单数据存入旧缓存，再从新缓存加载
watch(localEntityType, (newType, oldType) => {
  saveBankToCache(oldType)
  loadBankFromCache(newType)
})

function fillForm(p: MemberProfile) {
  form.realName = p.realName ?? ''
  form.idNumber = p.idNumber ?? ''
  form.email = p.email ?? ''
  form.address = p.address ?? ''
  form.professionalIdentity = p.professionalIdentity ?? ''
  form.yearsInIndustry = p.yearsInIndustry ?? ''
  form.bio = p.bio ?? ''
  localEntityType.value =
    p.entityType === 'enterprise' ? 'enterprise' : 'personal'
}

function onRealNameInput(value: string) {
  form.realName = value.replace(/[^\u4e00-\u9fa5·]/g, '')
}

function maskIdNumber(id: string) {
  if (!id || id.length < 8) return id
  return (
    id.substring(0, 3) + '*'.repeat(id.length - 7) + id.substring(id.length - 4)
  )
}

function fillPayForm(pay: MemberPayment, type: 'personal' | 'enterprise') {
  const bc = type === 'enterprise' ? enterpriseBankCache : personalBankCache
  const tc = type === 'enterprise' ? enterpriseTaxCache : personalTaxCache
  bc.bankName = pay.bankName || '招商银行'
  bc.branch = pay.branchName || ''
  bc.accountName = pay.accountName || ''
  bc.accountNo = pay.accountNumber || ''
  bc.accountType =
    pay.accountType || (type === 'enterprise' ? 'corporate' : 'saving')
  tc.taxpayerType =
    pay.taxpayerType || (type === 'enterprise' ? 'general' : 'personal')
  tc.invoiceType = pay.invoiceType || 'none'
  // 如果正好是当前激活类型，同步到表单
  if (localEntityType.value === type) loadBankFromCache(type)
}

function fillCompanyForm(e: MemberEnterprise) {
  companyForm.companyName = e.companyName ?? ''
  companyForm.companyType = e.companyType ?? ''
  companyForm.creditCode = e.creditCode ?? ''
  companyForm.contactName = e.contactName ?? ''
  companyForm.contactTitle = e.contactTitle ?? ''
  companyForm.contactPhone = e.contactPhone ?? ''
  companyForm.contactEmail = e.companyEmail ?? ''
  companyForm.address = e.address ?? ''
  companyForm.licenseUrl = e.licenseUrl ?? ''
}

function syncActiveTab(tab?: string | null | Array<string | null>) {
  const value = Array.isArray(tab) ? tab[0] : tab
  if (value === 'sec' || value === 'info') {
    activeTab.value = value
    return
  }
  activeTab.value = 'info'
}

watch(
  () => route.query.tab,
  (tab) => {
    syncActiveTab(tab)
  },
  { immediate: true },
)

watch(
  () =>
    [
      route.query.openPassword,
      route.query.fromRegister,
      loading.value,
      passwordSet.value,
    ] as const,
  ([openPassword, fromRegister, isLoading, hasPassword]) => {
    registerPasswordGuideMode.value = fromRegister === '1'
    if (isLoading) return
    if (openPassword === '1' && !hasPassword) {
      activeTab.value = 'sec'
      openPasswordModal()
    }
  },
  { immediate: true },
)

onMounted(async () => {
  try {
    const [p, payPersonal, payEnterprise, ent, passwordReady] =
      await Promise.all([
        getProfile(),
        getPayment('personal'),
        getPayment('enterprise'),
        getEnterprise(),
        getPasswordStatus(),
      ])
    profile.value = p
    passwordSet.value = passwordReady
    fillForm(p)
    if (payPersonal) fillPayForm(payPersonal, 'personal')
    if (payEnterprise) fillPayForm(payEnterprise, 'enterprise')
    if (ent) fillCompanyForm(ent)
  } catch {
    Message.error('获取个人信息失败')
  } finally {
    loading.value = false
  }
})

async function handleSaveAll() {
  const bankOk = await validateWithRule(bankFormRef.value)
  if (!bankOk) return

  if (localEntityType.value === 'enterprise') {
    const enterpriseOk = await validateWithRule(enterpriseFormRef.value)
    if (!enterpriseOk) return

    saving.value = true
    try {
      await Promise.all([
        updateEnterprise({ ...companyForm }),
        updatePayment({
          entityType: 'enterprise',
          accountType: bankForm.accountType,
          bankName: bankForm.bankName,
          branchName: bankForm.branch,
          accountName: bankForm.accountName,
          accountNumber: bankForm.accountNo,
          taxpayerType: taxForm.taxpayerType,
          invoiceType: taxForm.invoiceType,
        }),
      ])
      Message.success('信息已保存')
    } catch {
      Message.error('保存失败，请稍后重试')
    } finally {
      saving.value = false
    }
    return
  }

  const personalOk = await validateWithRule(personalFormRef.value)
  if (!personalOk) return

  saving.value = true
  try {
    await Promise.all([
      updateProfile(form),
      updatePayment({
        entityType: 'personal',
        accountType: bankForm.accountType,
        bankName: bankForm.bankName,
        branchName: bankForm.branch,
        accountName: bankForm.accountName,
        accountNumber: bankForm.accountNo,
        taxpayerType: taxForm.taxpayerType,
        invoiceType: taxForm.invoiceType,
      }),
    ])
    if (profile.value) Object.assign(profile.value, form)
    Message.success('保存成功')
  } catch {
    Message.error('保存失败，请稍后重试')
  } finally {
    saving.value = false
  }
}

function resetAll() {
  if (profile.value) fillForm(profile.value)
  const isEnt = localEntityType.value === 'enterprise'
  bankForm.accountType = ''
  bankForm.bankName = '招商银行'
  bankForm.branch = ''
  bankForm.accountName = ''
  bankForm.accountNo = ''
  taxForm.taxpayerType = isEnt ? 'general' : 'personal'
  taxForm.invoiceType = 'none'
}

function triggerLicenseUpload() {
  licenseInput.value?.click()
}

async function onLicenseChange(e: Event) {
  const file = (e.target as HTMLInputElement).files?.[0]
  if (!file) return
  if (file.size > 5 * 1024 * 1024) {
    Message.warning('文件大小不能超过 5MB')
    return
  }
  uploadingLicense.value = true
  try {
    const url = await uploadFile(file, 'license')
    companyForm.licenseUrl = url
  } catch {
    Message.error('上传失败，请重试')
  } finally {
    uploadingLicense.value = false
    ;(e.target as HTMLInputElement).value = ''
  }
}

// ── 更换手机号弹窗 ──
const phoneModal = reactive({
  visible: false,
  phone: '',
  code: '',
  sending: false,
  saving: false,
  countdown: 0,
})
const passwordModal = reactive({
  visible: false,
  currentPassword: '',
  newPassword: '',
  confirmPassword: '',
  saving: false,
})
const registerSkipModal = reactive({ visible: false })
const registerSuccessModal = reactive({ visible: false })
let countdownTimer: ReturnType<typeof setInterval> | null = null

function openPhoneModal() {
  phoneModal.phone = ''
  phoneModal.code = ''
  phoneModal.countdown = 0
  phoneModal.visible = true
}

function openPasswordModal() {
  registerSkipModal.visible = false
  passwordModal.currentPassword = ''
  passwordModal.newPassword = ''
  passwordModal.confirmPassword = ''
  passwordModal.visible = true
}

function handlePasswordModalClose() {
  passwordModal.visible = false
  if (registerPasswordGuideMode.value && !passwordSet.value) {
    registerSkipModal.visible = true
  }
}

function goDashboardAfterRegister() {
  registerSkipModal.visible = false
  registerSuccessModal.visible = false
  registerPasswordGuideMode.value = false
  router.replace('/portal/dashboard')
}

async function sendPhoneCode() {
  const phoneValid = await phoneFormRef.value?.validateField('phone')
  if (phoneValid) {
    const firstField = Object.keys(phoneValid)[0]
    const firstError = (phoneValid as Record<string, any>)[firstField]
    const firstMessage = Array.isArray(firstError)
      ? firstError[0]?.message
      : firstError?.message
    if (firstMessage) Message.warning(firstMessage)
    return
  }
  phoneModal.sending = true
  try {
    await sendSmsCode({ phone: phoneModal.phone, type: 'change_phone' })
    Message.success('验证码已发送，1分钟内有效')
    phoneModal.countdown = 60
    countdownTimer = setInterval(() => {
      phoneModal.countdown--
      if (phoneModal.countdown <= 0) {
        clearInterval(countdownTimer!)
        countdownTimer = null
      }
    }, 1000)
  } catch (e: any) {
    if (!e?.shown) Message.error('发送失败，请稍后重试')
  } finally {
    phoneModal.sending = false
  }
}

async function confirmPhoneUpdate() {
  const phoneFormOk = await validateWithRule(phoneFormRef.value)
  if (!phoneFormOk) return

  phoneModal.saving = true
  try {
    await updatePhone(phoneModal.phone, phoneModal.code)
    Message.success('手机号更换成功，请重新登录')
    phoneModal.visible = false
    userStore.doLogout()
    window.location.href = '/login'
  } catch (e: any) {
    if (!e?.shown) Message.error('更换失败，请稍后重试')
  } finally {
    phoneModal.saving = false
  }
}

async function confirmPasswordUpdate() {
  const wasPasswordSet = passwordSet.value
  if (passwordSet.value && !passwordModal.currentPassword) {
    Message.warning('请输入当前密码')
    return false
  }
  if (!/^\S{8,20}$/.test(passwordModal.newPassword)) {
    Message.warning('密码长度需为 8-20 位且不能包含空格')
    return false
  }
  if (passwordModal.newPassword !== passwordModal.confirmPassword) {
    Message.warning('两次输入的密码不一致')
    return false
  }

  passwordModal.saving = true
  try {
    await updatePassword({
      currentPassword: passwordSet.value
        ? passwordModal.currentPassword
        : undefined,
      newPassword: passwordModal.newPassword,
    })
    passwordSet.value = true
    passwordModal.visible = false
    if (registerPasswordGuideMode.value && !wasPasswordSet) {
      registerSuccessModal.visible = true
      return true
    }
    Message.success(wasPasswordSet ? '登录密码已更新' : '登录密码已设置')
    return true
  } catch (e: any) {
    if (!e?.shown) Message.error('密码设置失败，请稍后重试')
    return false
  } finally {
    passwordModal.saving = false
  }
}

onBeforeUnmount(() => {
  if (countdownTimer) clearInterval(countdownTimer)
})
</script>

<style scoped>
/* ── 整体布局：撑满内容区，固定底部操作栏 ── */
.profile-wrap {
  margin: -20px -24px;
  display: flex;
  flex-direction: column;
  min-height: calc(100vh - 64px);
  font-family: -apple-system, BlinkMacSystemFont, 'PingFang SC', sans-serif;
  font-size: 14px;
  color: #1d2129;
}

/* ── 标签导航 ── */
.ptabs {
  background: #fff;
  border-bottom: 1px solid #e5e6eb;
  padding: 0 24px;
  flex-shrink: 0;
}

.ptabs :deep(.arco-tabs-nav::before) {
  display: none;
}

.ptabs :deep(.arco-tabs-nav-tab) {
  margin-right: 28px;
  padding: 14px 0;
  font-size: 13px;
}

/* ── 内容区 ── */
.pcontent {
  flex: 1;
  overflow-y: auto;
  padding: 20px 24px;
  background: #f7f8fa;
}

/* ── 底部操作栏 ── */
.pfooter {
  flex-shrink: 0;
  background: #fff;
  border-top: 1px solid #e5e6eb;
  padding: 14px 24px;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 10px;
}

/* ── 账号信息 tab ── */
.info-hd {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}
.entity-switch {
  flex-shrink: 0;
}

.entity-switch :deep(.arco-radio-button) {
  font-size: 12px;
}

/* ── 区段标题 ── */
.section-hd {
  margin-bottom: 16px;
}
.section-title {
  font-size: 15px;
  font-weight: 700;
  color: #1d2129;
  margin-bottom: 2px;
}
.section-desc {
  font-size: 12px;
  color: #86909c;
}

/* ── 卡片 ── */
.card {
  background: #fff;
  border: 1px solid #e5e6eb;
  border-radius: 8px;
  overflow: hidden;
}
.card-body {
  padding: 18px;
}

/* ── 表单 ── */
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

.fi-form :deep(.arco-form-item) {
  margin-bottom: 0;
}

.phone-code-row {
  display: flex;
  gap: 8px;
  width: 100%;
}

.phone-code-input-wrap {
  flex: 1 1 0;
  min-width: 0;
}

.phone-code-item {
  margin-top: 16px;
}

.phone-code-item :deep(.arco-form-item-control-children) {
  width: 100%;
}

.phone-code-input-wrap :deep(.arco-input-wrapper) {
  width: 100%;
}

.phone-code-input-wrap :deep(.arco-input) {
  width: 100%;
}

.fi-hint {
  display: flex;
  justify-content: space-between;
  font-size: 11px;
  color: #86909c;
  margin-top: 2px;
}

.mono {
  font-family: 'SF Mono', 'Fira Code', monospace;
}

/* 营业执照上传 */
.upload-zone {
  display: flex;
  align-items: center;
  gap: 12px;
  border: 1px dashed #c9cdd4;
  border-radius: 6px;
  padding: 18px 20px;
  cursor: pointer;
  transition: all 0.15s;
  background: #fafafa;
}
.upload-zone:hover,
.upload-zone.uploading {
  border-color: #165dff;
  background: #f0f4ff;
}
.uz-icon {
  font-size: 22px;
  flex-shrink: 0;
}
.uz-title {
  font-size: 13px;
  font-weight: 500;
  color: #1d2129;
}
.uz-sub {
  font-size: 11px;
  color: #86909c;
  margin-top: 2px;
}
.upload-done {
  display: flex;
  align-items: center;
  gap: 12px;
}
.license-preview {
  width: 100px;
  height: 70px;
  object-fit: cover;
  border: 1px solid #e5e6eb;
  border-radius: 6px;
}

/* 收款信息分区 */
.pay-section {
  padding-top: 20px;
  margin-top: 20px;
  border-top: 1px solid #f0f0f0;
}
.pay-title {
  font-size: 13px;
  font-weight: 700;
  color: #1d2129;
  margin-bottom: 14px;
}

/* 税务信息 */
.tax-section {
  padding-top: 16px;
  margin-top: 16px;
  border-top: 1px solid #f0f0f0;
}
.tax-title {
  font-size: 12px;
  font-weight: 600;
  color: #86909c;
  margin-bottom: 10px;
}

/* 辅助按钮 */
.btn-sm {
  flex-shrink: 0;
  height: 36px;
  padding: 0 12px;
  border: 1px solid #e5e6eb;
  border-radius: 6px;
  background: #fff;
  font-size: 12px;
  font-family: inherit;
  color: #4e5969;
  cursor: pointer;
  white-space: nowrap;
  transition: all 0.15s;
}
.btn-sm:hover {
  border-color: #165dff;
  color: #165dff;
}

/* 警告提示 */
.alert-warn {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  background: #fff7e8;
  border: 1px solid #ffd591;
  border-radius: 6px;
  padding: 10px 12px;
  font-size: 12px;
  color: #ff7d00;
}

/* ── 账号安全 ── */
.sec-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 18px;
  border-bottom: 1px solid #f0f0f0;
}
.sec-row.last {
  border-bottom: none;
}
.sec-item-title {
  font-size: 13px;
  font-weight: 600;
  color: #1d2129;
  margin-bottom: 4px;
}
.sec-item-sub {
  font-size: 12px;
  color: #86909c;
}

.modal-desc {
  font-size: 12px;
  color: #86909c;
  line-height: 1.7;
}

/* ── 加载 ── */
.loading-wrap {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  min-height: 300px;
  color: #86909c;
}
</style>
