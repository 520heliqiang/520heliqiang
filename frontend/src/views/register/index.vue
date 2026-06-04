<template>
  <div class="register-page">
    <!-- ═══ 顶部导航 ═══ -->
    <nav class="p-nav">
      <div class="p-nav-brand" @click="router.push('/')">
        <div class="brand-icon">
          <img class="brand-logo" :src="siteLogoUrl" alt="星链版权中心" />
        </div>
      </div>
      <div class="nav-right">
        <span class="nav-tip">已有账号？</span>
        <router-link to="/login"
          ><button class="btn-nav-ghost">登录</button></router-link
        >
      </div>
    </nav>

    <!-- ═══ 注册成功页 ═══ -->
    <div v-if="registerDone" class="success-page">
      <div class="success-icon">🎉</div>
      <div class="success-title">注册成功！</div>
      <p class="success-desc">
        欢迎加入星链版权中心，您的账号已激活，现在可以立即开始使用全部功能。
      </p>

      <div class="pp-steps">
        <div class="pp-step">
          <div class="pp-dot done">✓</div>
          <div class="pp-step-label done-lbl">填写资料</div>
        </div>
        <div class="pp-step">
          <div class="pp-dot done">✓</div>
          <div class="pp-step-label done-lbl">手机验证</div>
        </div>
        <div class="pp-step">
          <div
            class="pp-dot done"
            style="background: #00b42a; border-color: #00b42a">
            ✓
          </div>
          <div class="pp-step-label done-lbl" style="color: #00b42a">
            开始使用
          </div>
        </div>
      </div>

      <div class="pp-info-card">
        <div class="info-card-head">✓ 账号已激活</div>
        <div class="meta-row">
          <span class="meta-label">姓名</span
          ><span class="meta-val">{{ registerResult?.realName }}</span>
        </div>
        <div class="meta-row">
          <span class="meta-label">注册类型</span>
          <span class="meta-val">
            <span
              class="type-badge"
              :class="
                registerResult?.memberType === 'scriptwriter'
                  ? 'badge-s'
                  : 'badge-p'
              ">
              {{
                registerResult?.memberType === 'scriptwriter'
                  ? '✍️ 剧本方'
                  : '🎬 制作方'
              }}
            </span>
          </span>
        </div>
        <div class="meta-row">
          <span class="meta-label">手机号</span
          ><span class="meta-val">{{ registerResult?.phone }}</span>
        </div>
        <div class="meta-row">
          <span class="meta-label">注册时间</span
          ><span class="meta-val">{{ registerTime }}</span>
        </div>
      </div>

      <div class="success-actions">
        <button class="btn-default" @click="router.push('/')">返回首页</button>
        <button class="btn-primary btn-lg" @click="enterWorkbench">
          进入我的工作台 →
        </button>
      </div>
    </div>

    <!-- ═══ 注册表单 ═══ -->
    <div v-else class="form-container">
      <div class="form-header">
        <h2>创建账号</h2>
        <p>使用手机号验证码注册，选择身份类型，注册后即可立即使用</p>
      </div>

      <!-- Card 1: 选择类型 -->
      <div class="card">
        <div class="card-header">
          <div class="card-header-icon">🎭</div>
          <div>
            <div class="card-header-title">选择注册类型</div>
            <div class="card-header-desc">
              不同类型账号拥有不同功能权限，请按实际身份选择
            </div>
          </div>
        </div>
        <div class="card-body">
          <div class="type-selector">
            <!-- 剧本方 -->
            <div
              class="type-card"
              :class="form.memberType === 'scriptwriter' ? 'tc-sel-s' : ''"
              @click="form.memberType = 'scriptwriter'">
              <div
                class="tc-radio"
                :class="form.memberType === 'scriptwriter' ? 'r-s' : ''">
                <div class="dot"></div>
              </div>
              <div class="tc-emoji">✍️</div>
              <div
                class="tc-name"
                :class="form.memberType === 'scriptwriter' ? 's' : ''">
                剧本方
              </div>
              <div class="tc-desc">
                编剧、剧本创作团队或个人创作者，通过平台投递作品、寻求专业制作团队合作
              </div>
              <div class="tc-tags">
                <span class="tc-tag tt-s">投递作品</span>
                <span class="tc-tag tt-s">版权保护</span>
                <span class="tc-tag tt-s">寻求合作</span>
              </div>
            </div>
            <!-- 制作方 -->
            <div
              class="type-card"
              :class="form.memberType === 'producer' ? 'tc-sel-p' : ''"
              @click="form.memberType = 'producer'">
              <div
                class="tc-radio"
                :class="form.memberType === 'producer' ? 'r-p' : ''">
                <div class="dot"></div>
              </div>
              <div class="tc-emoji">🎬</div>
              <div
                class="tc-name"
                :class="form.memberType === 'producer' ? 'p' : ''">
                制作方
              </div>
              <div class="tc-desc">
                影视制作公司、平台方或独立制片人，在平台发现优质剧本、开展版权合作开发
              </div>
              <div class="tc-tags">
                <span class="tc-tag tt-p">发现剧本</span>
                <span class="tc-tag tt-p">版权采购</span>
                <span class="tc-tag tt-p">项目开发</span>
              </div>
            </div>
          </div>

          <div class="alert al-blue">
            <span class="al-icon">{{
              form.memberType === 'scriptwriter' ? 'ℹ️' : '🎬'
            }}</span>
            <div>
              当前注册类型：<strong>{{
                form.memberType === 'scriptwriter' ? '剧本方' : '制作方'
              }}</strong
              >。 注册成功后即可立即{{
                form.memberType === 'scriptwriter'
                  ? '投递作品'
                  : '开始使用平台功能'
              }}。
            </div>
          </div>
        </div>
      </div>

      <!-- Card 2: 基本信息 -->
      <div class="card">
        <div class="card-header">
          <div class="card-header-icon">👤</div>
          <div>
            <div class="card-header-title">基本账号信息</div>
            <div class="card-header-desc">
              使用手机号注册，验证码登录，无需设置密码
            </div>
          </div>
        </div>
        <div class="card-body">
          <div class="form-grid form-grid-1">
            <!-- 真实姓名 -->
            <div class="fi">
              <label>真实姓名 <span class="req">*</span></label>
              <div class="fi-suffix-wrap">
                <input
                  v-model="form.realName"
                  class="fi-input"
                  :class="{ ok: form.realName.length >= 2 }"
                  type="text"
                  placeholder="请输入真实姓名" />
                <span v-if="form.realName.length >= 2" class="fi-suffix ok"
                  >✓</span
                >
              </div>
            </div>

            <!-- 手机号 -->
            <div class="fi">
              <label>手机号码 <span class="req">*</span></label>
              <div style="display: flex; gap: 8px">
                <div class="phone-input-wrap">
                  <a-select v-model="form.areaCode" class="fi-select area-select" :bordered="false">
                    <a-option value="+86">🇨🇳 +86</a-option>
                    <a-option value="+852">🇭🇰 +852</a-option>
                    <a-option value="+853">🇲🇴 +853</a-option>
                    <a-option value="+886">🇹🇼 +886</a-option>
                  </a-select>
                  <input
                    v-model="form.phone"
                    class="fi-input phone-num-input"
                    :class="{ ok: phoneVerified }"
                    type="tel"
                    placeholder="请输入手机号"
                    maxlength="11"
                    @blur="validatePhone()" />
                </div>
              </div>
              <div v-if="phoneError || phoneVerified" class="fi-hint">
                <span v-if="phoneError" style="color: #f53f3f">{{
                  phoneError
                }}</span>
                <span v-else-if="phoneVerified" style="color: #00b42a"
                  >✓ 手机号已通过短信验证</span
                >
              </div>
            </div>

            <!-- 短信验证码 -->
            <div class="fi">
              <label>短信验证码 <span class="req">*</span></label>
              <div style="display: flex; gap: 8px">
                <input
                  v-model="form.smsCode"
                  class="fi-input"
                  type="text"
                  placeholder="请输入6位验证码"
                  maxlength="6" />
                <button
                  class="btn"
                  :class="
                    countdown > 0 || sendingCode
                      ? 'btn-disabled'
                      : 'btn-default'
                  "
                  :disabled="countdown > 0 || sendingCode"
                  @click="handleSendCode"
                  style="flex-shrink: 0; height: 30px; white-space: nowrap">
                  {{
                    countdown > 0
                      ? `${countdown}s后重发`
                      : sendingCode
                        ? '发送中…'
                        : '获取验证码'
                  }}
                </button>
              </div>
              <div v-if="smsTip" class="fi-hint">{{ smsTip }}</div>
            </div>

            <!-- 电子邮箱 -->
            <div class="fi">
              <label
                >电子邮箱 <span class="opt">（选填，用于接收通知）</span></label
              >
              <div class="fi-suffix-wrap">
                <input
                  v-model="form.email"
                  class="fi-input"
                  :class="{ ok: isValidEmail(form.email) }"
                  type="email"
                  placeholder="example@email.com" />
                <span v-if="isValidEmail(form.email)" class="fi-suffix ok"
                  >✓</span
                >
              </div>
            </div>

            <!-- 剧本方专属字段 -->
            <template v-if="form.memberType === 'scriptwriter'">
              <div class="fi">
                <label>创作身份 <span class="opt">（选填）</span></label>
                <a-select v-model="form.professionalIdentity" class="fi-select" placeholder="请选择">
                  <a-option value="独立编剧">独立编剧</a-option>
                  <a-option value="编剧团队负责人">编剧团队负责人</a-option>
                  <a-option value="影视专业在校生">影视专业在校生</a-option>
                  <a-option value="跨界创作者">跨界创作者</a-option>
                </a-select>
              </div>
              <div class="fi">
                <label>从业年限 <span class="opt">（选填）</span></label>
                <a-select v-model="form.yearsInIndustry" class="fi-select" placeholder="请选择">
                  <a-option value="1年以下">1年以下</a-option>
                  <a-option value="1-3年">1-3年</a-option>
                  <a-option value="3-8年">3-8年</a-option>
                  <a-option value="8年以上">8年以上</a-option>
                </a-select>
              </div>
            </template>
          </div>
        </div>
      </div>

      <!-- 表单底部 -->
      <div class="form-footer">
        <div class="ff-left">
          <label class="cb" @click="agree1 = !agree1">
            <div class="cb-box" :class="{ on: agree1 }"></div>
            我已阅读并同意 <a href="#" @click.stop>《用户协议》</a> 和
            <a href="#" @click.stop>《隐私政策》</a>
          </label>
          <label class="cb" @click="agree2 = !agree2">
            <div class="cb-box" :class="{ on: agree2 }"></div>
            我已阅读
            <a href="#" @click.stop>《投递须知》</a>，保证填写信息真实有效
          </label>
        </div>
        <div class="ff-right">
          <button class="btn btn-default" @click="resetForm">重置</button>
          <button
            class="btn btn-primary btn-sm"
            :disabled="submitting"
            @click="handleRegister">
            {{ submitting ? '提交中…' : '立即注册 →' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Message } from '@arco-design/web-vue'
import { sendSmsCode, register } from '@/api/auth'
import { useUserStore } from '@/store'
import type { LoginResult } from '@/types'
import dayjs from 'dayjs'
import siteLogoUrl from '@/assets/home/home-logo.png'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// ── 表单数据 ──
const form = reactive({
  memberType: 'producer' as 'scriptwriter' | 'producer',
  realName: '',
  phone: '',
  areaCode: '+86',
  smsCode: '',
  email: '',
  professionalIdentity: '',
  yearsInIndustry: '',
})

const agree1 = ref(true)
const agree2 = ref(true)
const phoneError = ref('')
const phoneVerified = ref(false)
const smsTip = ref('')
const sendingCode = ref(false)
const countdown = ref(0)
const submitting = ref(false)
const registerDone = ref(false)
const registerResult = ref<LoginResult | null>(null)
const registerTime = ref('')

let countdownTimer: ReturnType<typeof setInterval> | null = null

function validatePhone(): boolean {
  if (!form.phone) {
    phoneError.value = '请输入手机号'
    return false
  }
  if (!/^1[3-9]\d{9}$/.test(form.phone)) {
    phoneError.value = '手机号格式不正确'
    return false
  }
  phoneError.value = ''
  return true
}

function isValidEmail(email: string): boolean {
  return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)
}

async function handleSendCode() {
  if (!validatePhone()) return
  sendingCode.value = true
  try {
    const res = await sendSmsCode({ phone: form.phone, type: 'register' })
    smsTip.value = `验证码已发送至 ${form.phone.slice(0, 3)}****${form.phone.slice(7)}，1分钟内有效`
    countdown.value = 60
    countdownTimer = setInterval(() => {
      if (--countdown.value <= 0) {
        clearInterval(countdownTimer!)
        countdownTimer = null
      }
    }, 1000)
  } catch (e: any) {
    Message.error(e?.message || '发送失败，请稍后重试')
  } finally {
    sendingCode.value = false
  }
}

async function handleRegister() {
  // 基础校验
  if (!form.realName.trim()) {
    Message.warning('请输入真实姓名')
    return
  }
  if (!validatePhone()) return
  if (!form.smsCode) {
    Message.warning('请输入验证码')
    return
  }
  if (!agree1.value || !agree2.value) {
    Message.warning('请阅读并同意相关协议')
    return
  }

  submitting.value = true
  try {
    const result = await register({
      phone: form.phone,
      areaCode: form.areaCode,
      smsCode: form.smsCode,
      realName: form.realName,
      memberType: form.memberType,
      entityType: 'personal',
      email: form.email || undefined,
      professionalIdentity: form.professionalIdentity || undefined,
      yearsInIndustry: form.yearsInIndustry || undefined,
    })
    // 写入登录状态
    userStore.setLoginResult(result)
    phoneVerified.value = true
    registerResult.value = result
    registerTime.value = dayjs().format('YYYY-MM-DD HH:mm')
    registerDone.value = true
  } catch (e: any) {
    Message.error(e?.message || '注册失败，请稍后重试')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  const type = route.query.type as string
  if (type === 'producer' || type === 'scriptwriter') {
    form.memberType = type
  }
})

function resetForm() {
  form.realName = ''
  form.phone = ''
  form.smsCode = ''
  form.email = ''
  form.professionalIdentity = ''
  form.yearsInIndustry = ''
  phoneError.value = ''
  smsTip.value = ''
  phoneVerified.value = false
}

function enterWorkbench() {
  router.push({
    path: '/portal/profile',
    query: {
      tab: 'sec',
      openPassword: '1',
      fromRegister: '1',
    },
  })
}
</script>

<style scoped>
/* ─── CSS 变量 ─── */
.register-page {
  --primary: #165dff;
  --primary-1: #e8f3ff;
  --primary-2: #bedaff;
  --success: #00b42a;
  --success-1: #e8ffea;
  --warning: #ff7d00;
  --warning-1: #fff7e8;
  --danger: #f53f3f;
  --purple: #7816ff;
  --purple-1: #f5e8ff;
  --purple-2: #c08aff;
  --text-1: #1d2129;
  --text-2: #4e5969;
  --text-3: #86909c;
  --text-4: #c9cdd4;
  --bg-1: #ffffff;
  --bg-2: #f7f8fa;
  --border: #e5e6eb;
  --border-2: #c9cdd4;
  --radius-sm: 2px;
  --radius-md: 4px;
  --radius-lg: 8px;
  --shadow-1: 0 1px 4px rgba(0, 0, 0, 0.08);
  min-height: 100vh;
  background: var(--bg-2);
  font-family:
    -apple-system, BlinkMacSystemFont, 'PingFang SC', 'Noto Sans SC', sans-serif;
  font-size: 14px;
  color: var(--text-1);
}

/* ─── 导航 ─── */
.p-nav {
  background: rgba(8, 8, 16, 0.92);
  border-bottom: 1px solid rgba(255, 255, 255, 0.07);
  height: 56px;
  display: flex;
  align-items: center;
  padding: 0 36px;
  position: sticky;
  top: 0;
  z-index: 100;
  backdrop-filter: blur(12px);
}
.p-nav-brand {
  font-size: 15px;
  font-weight: 700;
  color: #fff;
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  flex: 1;
}
.brand-icon {
  height: 30px;
  display: flex;
  align-items: center;
}
.brand-logo {
  height: 30px;
  width: auto;
  display: block;
  filter: drop-shadow(0 2px 12px rgba(255, 255, 255, 0.12));
}
.nav-right {
  display: flex;
  align-items: center;
  gap: 10px;
}
.nav-right a {
  text-decoration: none;
}
.nav-tip {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.4);
}
.btn-nav-ghost {
  height: 30px;
  padding: 0 14px;
  background: rgba(255, 255, 255, 0.07);
  border: 1px solid rgba(255, 255, 255, 0.15);
  border-radius: 4px;
  color: rgba(255, 255, 255, 0.75);
  font-size: 13px;
  cursor: pointer;
  font-family: inherit;
  transition: all 0.15s;
}
.btn-nav-ghost:hover {
  background: rgba(255, 255, 255, 0.12);
  color: #fff;
}

/* ─── 表单容器 ─── */
.form-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px 20px 40px;
}
.form-header {
  margin-bottom: 16px;
}
.form-header h2 {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-1);
  margin: 0 0 4px;
}
.form-header p {
  font-size: 13px;
  color: var(--text-3);
  margin: 0;
}

/* ─── Card ─── */
.card {
  background: var(--bg-1);
  border: 1px solid var(--border);
  border-radius: var(--radius-lg);
  margin-bottom: 14px;
  overflow: hidden;
}
.card-header {
  padding: 12px 18px;
  border-bottom: 1px solid var(--border);
  display: flex;
  align-items: center;
  gap: 10px;
}
.card-header-icon {
  width: 30px;
  height: 30px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  background: var(--primary-1);
  flex-shrink: 0;
}
.card-header-title {
  font-weight: 600;
  color: var(--text-1);
  font-size: 12px;
  margin-bottom: 4px;
}
.card-header-desc {
  font-size: 12px;
  color: var(--text-3);
  margin-top: 1px;
}
.card-body {
  padding: 18px;
}

/* ─── 类型选择 ─── */
.type-selector {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
  margin-bottom: 12px;
}
.type-card {
  border: 1.5px solid var(--border);
  border-radius: var(--radius-lg);
  padding: 12px 16px;
  cursor: pointer;
  transition: all 0.2s;
  background: var(--bg-1);
  position: relative;
  overflow: hidden;
}
.type-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: transparent;
  transition: background 0.2s;
}
.type-card:hover {
  border-color: var(--border-2);
  background: var(--bg-2);
}
.tc-sel-s {
  border-color: var(--primary) !important;
  background: #fafcff !important;
}
.tc-sel-s::before {
  background: var(--primary) !important;
}
.tc-sel-p {
  border-color: var(--purple) !important;
  background: #fdfaff !important;
}
.tc-sel-p::before {
  background: var(--purple) !important;
}
.tc-disabled {
  opacity: 0.55;
  cursor: not-allowed !important;
  position: relative;
}
.tc-disabled:hover {
  border-color: var(--border) !important;
  background: var(--bg-1) !important;
}
.tc-not-open {
  position: absolute;
  top: 10px;
  left: 10px;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.5px;
  color: #fff;
  background: #86909c;
  padding: 2px 8px;
  border-radius: 3px;
}
.tc-radio {
  position: absolute;
  top: 12px;
  right: 12px;
  width: 15px;
  height: 15px;
  border-radius: 50%;
  border: 1.5px solid var(--border-2);
  background: var(--bg-1);
  display: flex;
  align-items: center;
  justify-content: center;
}
.tc-radio.r-s {
  background: var(--primary);
  border-color: var(--primary);
}
.tc-radio.r-p {
  background: var(--purple);
  border-color: var(--purple);
}
.tc-radio .dot {
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: #fff;
  display: none;
}
.tc-radio.r-s .dot,
.tc-radio.r-p .dot {
  display: block;
}
.tc-emoji {
  font-size: 24px;
  margin-bottom: 8px;
}
.tc-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-1);
  margin-bottom: 4px;
}
.tc-name.s {
  color: var(--primary);
}
.tc-name.p {
  color: var(--purple);
}
.tc-desc {
  font-size: 12px;
  color: var(--text-3);
  line-height: 1.6;
  margin-bottom: 10px;
}
.tc-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}
.tc-tag {
  font-size: 11px;
  font-weight: 500;
  padding: 2px 7px;
  border-radius: var(--radius-sm);
  border: 1px solid;
}
.tt-s {
  background: var(--primary-1);
  color: var(--primary);
  border-color: var(--primary-2);
}
.tt-p {
  background: var(--purple-1);
  color: var(--purple);
  border-color: var(--purple-2);
}

/* ─── Alert ─── */
.alert {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  border: 1px solid;
  border-radius: var(--radius-md);
  font-size: 13px;
}
.al-icon {
  font-size: 14px;
  flex-shrink: 0;
  margin-top: 1px;
}
.al-blue {
  background: var(--primary-1);
  border-color: var(--primary-2);
  color: #0040b6;
}
.al-warn {
  background: var(--warning-1);
  border-color: #ffcf8b;
  color: #7c4500;
}

/* ─── 表单元素 ─── */
.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px 18px;
}
.form-grid-1 {
  grid-template-columns: 1fr !important;
}
.span-2 {
  grid-column: 1 / -1;
}
.fi {
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.fi label {
  font-size: 13px;
  font-weight: 500;
  color: var(--text-2);
  display: flex;
  align-items: center;
  gap: 4px;
}
.req {
  color: var(--danger);
  font-size: 13px;
}
.opt {
  color: var(--text-4);
  font-size: 12px;
  font-weight: 400;
}
.fi-input,
.fi-select,
.fi-textarea {
  height: 30px;
  border: 1px solid var(--border);
  border-radius: var(--radius-md);
  padding: 0 10px;
  font-size: 13px;
  color: var(--text-1);
  background: var(--bg-1);
  font-family: inherit;
  outline: none;
  transition:
    border-color 0.15s,
    box-shadow 0.15s;
  width: 100%;
}
.fi-input:focus,
.fi-select:focus {
  border-color: var(--primary);
  box-shadow: 0 0 0 2px var(--primary-1);
}
.fi-input::placeholder {
  color: var(--text-4);
}
.fi-input.ok {
  border-color: var(--success);
  background: #f6fff8;
}
.fi-select {
  appearance: none;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 16 16'%3E%3Cpath fill='%2386909c' d='M4 6l4 4 4-4'/%3E%3C/svg%3E");
  background-repeat: no-repeat;
  background-position: right 8px center;
  background-size: 14px;
  padding-right: 26px;
  cursor: pointer;
}
.fi-textarea {
  height: auto;
  min-height: 80px;
  padding: 7px 10px;
  resize: vertical;
  line-height: 1.5715;
}
.fi-hint {
  font-size: 12px;
  color: var(--text-3);
  display: flex;
  justify-content: space-between;
  min-height: 18px;
}
.fi-suffix-wrap {
  position: relative;
}
.fi-suffix-wrap .fi-input {
  padding-right: 32px;
}
.fi-suffix {
  position: absolute;
  right: 9px;
  top: 50%;
  transform: translateY(-50%);
  color: var(--text-3);
  font-size: 13px;
}
.fi-suffix.ok {
  color: var(--success);
}

/* 手机号 */
.phone-input-wrap {
  display: flex;
  flex: 1;
}
.area-select {
  width: 90px;
  flex-shrink: 0;
  border-radius: var(--radius-md) 0 0 var(--radius-md) !important;
  z-index: 2;
}
.phone-num-input {
  border-radius: 0 var(--radius-md) var(--radius-md) 0 !important;
  flex: 1;
  border-left: none !important;
}

/* ─── 按钮 ─── */
.btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 5px;
  height: 32px;
  padding: 0 15px;
  border-radius: var(--radius-md);
  font-size: 13px;
  font-weight: 500;
  font-family: inherit;
  cursor: pointer;
  border: 1px solid transparent;
  outline: none;
  transition: all 0.15s;
  white-space: nowrap;
}
.btn-default {
  background: var(--bg-1);
  border-color: var(--border);
  color: var(--text-2);
}
.btn-default:hover {
  border-color: var(--primary);
  color: var(--primary);
  background: var(--primary-1);
}
.btn-primary {
  background: var(--primary);
  color: #fff;
  border-color: var(--primary);
}
.btn-primary:hover {
  background: #4080ff;
}
.btn-primary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
.btn-disabled {
  background: var(--bg-1);
  border-color: var(--border);
  color: var(--text-4);
  cursor: not-allowed;
}
.btn-sm {
  height: 26px;
  padding: 0 10px;
  font-size: 12px;
}
.btn-lg {
  height: 36px;
  padding: 0 20px;
  font-size: 14px;
}

/* ─── 复选框 ─── */
.cb {
  display: flex;
  align-items: center;
  gap: 7px;
  cursor: pointer;
  font-size: 13px;
  color: var(--text-2);
  user-select: none;
}
.cb a {
  color: var(--primary);
  text-decoration: none;
}
.cb-box {
  width: 14px;
  height: 14px;
  border: 1.5px solid var(--border-2);
  border-radius: 2px;
  background: var(--bg-1);
  flex-shrink: 0;
  position: relative;
}
.cb-box.on {
  background: var(--primary);
  border-color: var(--primary);
}
.cb-box.on::after {
  content: '';
  position: absolute;
  width: 4px;
  height: 7px;
  border: 1.5px solid #fff;
  border-top: none;
  border-left: none;
  transform: rotate(45deg) translate(-1px, -1px);
  display: block;
  left: 4px;
  top: 3px;
}

/* ─── 表单底部 ─── */
.form-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 18px;
  border-top: 1px solid var(--border);
  background: var(--bg-1);
  gap: 12px;
  flex-wrap: wrap;
  border-radius: var(--radius-lg);
  border: 1px solid var(--border);
}
.ff-left {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.ff-right {
  display: flex;
  gap: 8px;
  align-items: center;
}

/* ─── 注册成功页 ─── */
.success-page {
  min-height: calc(100vh - 56px);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 24px;
  text-align: center;
  background: var(--bg-2);
}
.success-icon {
  font-size: 56px;
  margin-bottom: 10px;
}
.success-title {
  font-size: 22px;
  font-weight: 700;
  color: var(--success);
  margin-bottom: 8px;
}
.success-desc {
  font-size: 13px;
  color: var(--text-3);
  line-height: 1.8;
  max-width: 380px;
  margin: 0 0 0;
}

.pp-steps {
  display: flex;
  gap: 0;
  margin: 24px 0;
  max-width: 480px;
  width: 100%;
}
.pp-step {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 5px;
  position: relative;
}
.pp-step:not(:last-child)::after {
  content: '';
  position: absolute;
  top: 13px;
  right: 0;
  width: calc(100% - 28px);
  height: 1px;
  background: var(--border);
  transform: translateX(50%);
}
.pp-dot {
  width: 26px;
  height: 26px;
  border-radius: 50%;
  border: 1.5px solid var(--border-2);
  background: var(--bg-1);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 11px;
  font-weight: 700;
  color: var(--text-3);
  position: relative;
  z-index: 1;
}
.pp-dot.done {
  background: var(--success);
  border-color: var(--success);
  color: #fff;
}
.pp-step-label {
  font-size: 11px;
  color: var(--text-3);
  text-align: center;
}
.done-lbl {
  color: var(--primary);
  font-weight: 600;
}

.pp-info-card {
  background: var(--success-1);
  border: 1px solid var(--success);
  border-left: 3px solid var(--success);
  border-radius: var(--radius-lg);
  padding: 14px 18px;
  text-align: left;
  max-width: 320px;
  width: 100%;
}
.info-card-head {
  font-size: 11px;
  color: var(--success);
  letter-spacing: 1px;
  text-transform: uppercase;
  margin-bottom: 10px;
  font-weight: 700;
}
.meta-row {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  padding: 4px 0;
  border-bottom: 1px solid rgba(0, 180, 42, 0.15);
}
.meta-row:last-child {
  border-bottom: none;
}
.meta-label {
  color: var(--text-3);
}
.meta-val {
  color: var(--text-1);
  font-weight: 500;
}
.type-badge {
  font-size: 11px;
  padding: 1px 7px;
  border-radius: var(--radius-sm);
  border: 1px solid;
}
.badge-s {
  background: var(--primary-1);
  color: var(--primary);
  border-color: var(--primary-2);
}
.badge-p {
  background: var(--purple-1);
  color: var(--purple);
  border-color: var(--purple-2);
}

.success-actions {
  display: flex;
  gap: 8px;
  margin-top: 18px;
  justify-content: center;
}
.btn-default {
  display: inline-flex;
  align-items: center;
  height: 32px;
  padding: 0 15px;
  border: 1px solid var(--border);
  background: var(--bg-1);
  color: var(--text-2);
  font-size: 13px;
  border-radius: var(--radius-md);
  cursor: pointer;
  font-family: inherit;
  transition: all 0.15s;
}
.btn-default:hover {
  border-color: var(--primary);
  color: var(--primary);
}
.btn-primary {
  display: inline-flex;
  align-items: center;
  height: 32px;
  padding: 0 20px;
  background: var(--primary);
  color: #fff;
  font-size: 14px;
  border: none;
  border-radius: var(--radius-md);
  cursor: pointer;
  font-family: inherit;
  font-weight: 500;
  transition: all 0.15s;
}
.btn-primary:hover {
  background: #4080ff;
}
</style>
