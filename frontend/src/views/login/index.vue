<template>
  <div class="login-page">
    <div class="login-shell">
      <section class="login-hero">
        <div class="hero-orb hero-orb-lg"></div>
        <div class="hero-orb hero-orb-md"></div>
        <div class="hero-orb hero-orb-sm"></div>

        <div class="hero-content">
          <div class="hero-mark">🎬</div>
          <div class="hero-title">星链影视投稿平台</div>
          <div class="hero-subtitle">
            优质内容，从这里起航
            <br />
            连接创作者与影视制作的桥梁
          </div>

          <div class="hero-features">
            <div class="feature-item">
              <div class="feature-icon">✍️</div>
              <div>
                <div class="feature-title">专业剧本投递</div>
                <div class="feature-desc">多类型短剧，一站式投递管理</div>
              </div>
            </div>
            <div class="feature-item">
              <div class="feature-icon">📋</div>
              <div>
                <div class="feature-title">电子合同签约</div>
                <div class="feature-desc">在线签署，合法合规有保障</div>
              </div>
            </div>
            <div class="feature-item">
              <div class="feature-icon">💰</div>
              <div>
                <div class="feature-title">透明稿酬结算</div>
                <div class="feature-desc">实时账单，按期打款不拖延</div>
              </div>
            </div>
          </div>
        </div>
      </section>

      <section class="login-panel">
        <div class="panel-inner">
          <div class="panel-brand" @click="router.push('/')">
            <img
              class="panel-brand-logo"
              :src="siteLogoUrl"
              alt="星链版权中心" />
          </div>

          <div class="panel-head">
            <h1>欢迎回来</h1>
            <p>登录你的账号</p>
          </div>

          <div class="login-tabs">
            <button
              class="login-tab"
              :class="{ active: activeTab === 'sms' }"
              @click="switchTab('sms')">
              验证码登录
            </button>
            <button
              class="login-tab"
              :class="{ active: activeTab === 'password' }"
              @click="switchTab('password')">
              密码登录
            </button>
          </div>

          <div class="field">
            <label>手机号</label>
            <div
              class="phone-wrap"
              :class="{ focused: phoneFocused, error: phoneError }">
              <div class="phone-prefix">+86</div>
              <input
                v-model.trim="form.phone"
                type="tel"
                maxlength="11"
                placeholder="请输入手机号"
                @focus="phoneFocused = true"
                @blur="handlePhoneBlur"
                @keydown.enter="handleSubmit" />
            </div>
            <div class="field-hint error-text" v-if="phoneError">
              {{ phoneError }}
            </div>
          </div>

          <template v-if="activeTab === 'sms'">
            <div class="field">
              <label>验证码</label>
              <div class="code-row">
                <div class="code-wrap" :class="{ focused: codeFocused }">
                  <input
                    v-model.trim="form.smsCode"
                    type="text"
                    maxlength="6"
                    placeholder="请输入验证码"
                    @focus="codeFocused = true"
                    @blur="codeFocused = false"
                    @keydown.enter="handleSubmit" />
                </div>
                <button
                  class="ghost-btn"
                  :disabled="countdown > 0 || sendingCode"
                  @click="handleSendCode">
                  {{
                    countdown > 0
                      ? `${countdown}s 后重发`
                      : sendingCode
                        ? '发送中…'
                        : '获取验证码'
                  }}
                </button>
              </div>
              <div class="field-hint" :class="{ 'success-text': !!smsTip }">
                {{ smsTip || '验证码 1 分钟内有效' }}
              </div>
            </div>
          </template>

          <template v-else>
            <div class="field">
              <label>密码</label>
              <div
                class="password-wrap"
                :class="{ focused: passwordFocused, error: passwordError }">
                <input
                  v-model="form.password"
                  :type="showPassword ? 'text' : 'password'"
                  placeholder="请输入登录密码"
                  @focus="passwordFocused = true"
                  @blur="handlePasswordBlur"
                  @keydown.enter="handleSubmit" />
                <button
                  class="pwd-toggle"
                  type="button"
                  @click="showPassword = !showPassword">
                  {{ showPassword ? '隐藏' : '显示' }}
                </button>
              </div>
              <div class="field-hint error-text" v-if="passwordError">
                {{ passwordError }}
              </div>
              <div class="password-actions">
                <button
                  class="text-link"
                  type="button"
                  @click="fallbackToSmsLogin">
                  忘记密码？
                </button>
              </div>
            </div>
          </template>

          <button
            class="submit-btn"
            :disabled="submitting"
            @click="handleSubmit">
            {{ submitting ? '登录中…' : '登录' }}
          </button>

          <div class="register-divider">
            <span>还没有账号？</span>
          </div>

          <router-link class="register-btn" to="/register"
            >立即注册</router-link
          >

          <div class="agreement">
            登录即代表你同意
            <a href="javascript:void(0)">《用户服务协议》</a>
            和
            <a href="javascript:void(0)">《隐私政策》</a>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onBeforeUnmount, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Message } from '@arco-design/web-vue'
import { sendSmsCode } from '@/api/auth'
import { useUserStore } from '@/store'
import siteLogoUrl from '@/assets/home/home-logo.png'

type LoginTab = 'sms' | 'password'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const activeTab = ref<LoginTab>('sms')
const form = ref({
  phone: '',
  smsCode: '',
  password: '',
})

const phoneFocused = ref(false)
const codeFocused = ref(false)
const passwordFocused = ref(false)
const showPassword = ref(false)
const phoneError = ref('')
const passwordError = ref('')
const smsTip = ref('')
const sendingCode = ref(false)
const countdown = ref(0)
const submitting = ref(false)
let countdownTimer: ReturnType<typeof setInterval> | null = null

function switchTab(tab: LoginTab) {
  activeTab.value = tab
  passwordError.value = ''
  if (tab === 'sms') {
    form.value.password = ''
  } else {
    form.value.smsCode = ''
    smsTip.value = ''
  }
}

function validatePhone(): boolean {
  if (!form.value.phone) {
    phoneError.value = '请输入手机号'
    return false
  }
  if (!/^1[3-9]\d{9}$/.test(form.value.phone)) {
    phoneError.value = '手机号格式不正确'
    return false
  }
  phoneError.value = ''
  return true
}

function validatePassword(): boolean {
  if (activeTab.value !== 'password') return true
  if (!form.value.password) {
    passwordError.value = '请输入登录密码'
    return false
  }
  passwordError.value = ''
  return true
}

function handlePhoneBlur() {
  phoneFocused.value = false
  validatePhone()
}

function handlePasswordBlur() {
  passwordFocused.value = false
  validatePassword()
}

async function handleSendCode() {
  if (!validatePhone()) return
  sendingCode.value = true
  try {
    await sendSmsCode({ phone: form.value.phone, type: 'login' })
    smsTip.value = `验证码已发送至 ${maskPhone(form.value.phone)}`
    resetCountdown()
    countdown.value = 60
    countdownTimer = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) {
        clearCountdown()
      }
    }, 1000)
  } catch (e: any) {
    if (!e?.shown) Message.error(e?.message || '发送失败')
  } finally {
    sendingCode.value = false
  }
}

async function handleSubmit() {
  if (!validatePhone()) return

  if (activeTab.value === 'sms') {
    if (!/^\d{6}$/.test(form.value.smsCode)) {
      Message.warning('请输入 6 位验证码')
      return
    }
  } else if (!validatePassword()) {
    return
  }

  submitting.value = true
  try {
    await userStore.doLogin({
      phone: form.value.phone,
      loginType: activeTab.value,
      smsCode: activeTab.value === 'sms' ? form.value.smsCode : undefined,
      password:
        activeTab.value === 'password' ? form.value.password : undefined,
    })
    Message.success('登录成功')
    router.push((route.query.redirect as string) || '/portal/dashboard')
  } catch (e: any) {
    if (!e?.shown) Message.error(e?.message || '登录失败')
  } finally {
    submitting.value = false
  }
}

function fallbackToSmsLogin() {
  switchTab('sms')
  Message.info('请使用验证码登录，或先在账号安全中设置密码')
}

function maskPhone(phone: string) {
  if (phone.length < 11) return phone
  return `${phone.slice(0, 3)}****${phone.slice(7)}`
}

function clearCountdown() {
  if (countdownTimer) {
    clearInterval(countdownTimer)
    countdownTimer = null
  }
  countdown.value = 0
}

function resetCountdown() {
  clearCountdown()
}

onBeforeUnmount(() => {
  clearCountdown()
})
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  background: #fff;
  font-family: -apple-system, BlinkMacSystemFont, 'PingFang SC', sans-serif;
}

.login-shell {
  min-height: 100vh;
  width: 100%;
  display: grid;
  grid-template-columns: minmax(0, 1.7fr) minmax(460px, 0.9fr);
  overflow: hidden;
}

.login-hero {
  position: relative;
  overflow: hidden;
  padding: 72px 56px;
  background: linear-gradient(150deg, #1a2980 0%, #165dff 58%, #26d0ce 100%);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
}

.hero-orb {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.08);
}

.hero-orb-lg {
  width: 420px;
  height: 420px;
  top: -100px;
  left: -110px;
}

.hero-orb-md {
  width: 280px;
  height: 280px;
  right: -60px;
  bottom: -40px;
  background: rgba(255, 255, 255, 0.06);
}

.hero-orb-sm {
  width: 160px;
  height: 160px;
  left: 44px;
  bottom: 112px;
}

.hero-content {
  position: relative;
  z-index: 1;
  max-width: 420px;
  text-align: center;
}

.hero-mark {
  width: 76px;
  height: 76px;
  border-radius: 22px;
  background: rgba(255, 255, 255, 0.16);
  border: 1px solid rgba(255, 255, 255, 0.24);
  backdrop-filter: blur(10px);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  margin-bottom: 26px;
  margin-left: auto;
  margin-right: auto;
}

.hero-title {
  font-size: 28px;
  line-height: 1.2;
  font-weight: 800;
  margin-bottom: 12px;
  letter-spacing: 0.5px;
}

.hero-subtitle {
  font-size: 15px;
  line-height: 1.8;
  color: rgba(255, 255, 255, 0.78);
  margin-bottom: 42px;
}

.hero-features {
  display: flex;
  flex-direction: column;
  gap: 16px;
  align-items: center;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 14px;
  width: 100%;
  max-width: 320px;
  text-align: left;
}

.feature-icon {
  width: 34px;
  height: 34px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.16);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  font-size: 15px;
}

.feature-title {
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 4px;
}

.feature-desc {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.66);
}

.login-panel {
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px 56px;
}

.panel-inner {
  width: 100%;
  max-width: 372px;
}

.panel-brand {
  display: inline-flex;
  cursor: pointer;
  margin-bottom: 28px;
}

.panel-brand-logo {
  height: 34px;
  width: auto;
  display: block;
}

.panel-head {
  margin-bottom: 28px;
}

.panel-head h1 {
  margin: 0 0 8px;
  color: #1d2129;
  font-size: 24px;
  line-height: 1.2;
  font-weight: 800;
}

.panel-head p {
  margin: 0;
  color: #86909c;
  font-size: 14px;
}

.login-tabs {
  display: flex;
  border-bottom: 2px solid #f2f3f5;
  margin-bottom: 24px;
}

.login-tab {
  flex: 1;
  height: 44px;
  border: none;
  background: transparent;
  color: #86909c;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  border-bottom: 2px solid transparent;
  margin-bottom: -2px;
  transition:
    color 0.2s,
    border-color 0.2s;
  font-family: inherit;
}

.login-tab.active {
  color: #165dff;
  border-bottom-color: #165dff;
}

.field {
  margin-bottom: 18px;
}

.field label {
  display: block;
  margin-bottom: 8px;
  color: #1d2129;
  font-size: 13px;
  font-weight: 500;
}

.phone-wrap,
.code-wrap,
.password-wrap {
  display: flex;
  align-items: center;
  min-height: 48px;
  border: 1.5px solid #e5e6eb;
  border-radius: 10px;
  background: #fff;
  transition:
    border-color 0.2s,
    box-shadow 0.2s;
}

.phone-wrap.focused,
.code-wrap.focused,
.password-wrap.focused {
  border-color: #165dff;
  box-shadow: 0 0 0 4px rgba(22, 93, 255, 0.08);
}

.phone-wrap.error,
.password-wrap.error {
  border-color: #f53f3f;
}

.phone-prefix {
  height: 46px;
  padding: 0 14px;
  display: flex;
  align-items: center;
  color: #1d2129;
  font-size: 13px;
  font-weight: 600;
  background: #f7f8fa;
  border-right: 1px solid #e5e6eb;
  white-space: nowrap;
}

.phone-wrap input,
.code-wrap input,
.password-wrap input {
  width: 100%;
  height: 46px;
  border: none;
  outline: none;
  background: transparent;
  color: #1d2129;
  font-size: 14px;
  padding: 0 14px;
  font-family: inherit;
}

.phone-wrap input::placeholder,
.code-wrap input::placeholder,
.password-wrap input::placeholder {
  color: #c9cdd4;
}

.code-row {
  display: flex;
  gap: 10px;
}

.code-wrap {
  flex: 1;
}

.ghost-btn {
  width: 126px;
  height: 48px;
  flex-shrink: 0;
  border: 1.5px solid #165dff;
  border-radius: 10px;
  background: #fff;
  color: #165dff;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
  font-family: inherit;
}

.ghost-btn:hover:not(:disabled) {
  background: #f5f8ff;
}

.ghost-btn:disabled {
  opacity: 0.55;
  cursor: not-allowed;
}

.pwd-toggle {
  border: none;
  background: transparent;
  color: #165dff;
  font-size: 12px;
  font-weight: 600;
  padding: 0 14px;
  cursor: pointer;
  white-space: nowrap;
  font-family: inherit;
}

.password-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 8px;
}

.text-link {
  border: none;
  background: transparent;
  padding: 0;
  color: #165dff;
  font-size: 12px;
  cursor: pointer;
  font-family: inherit;
}

.field-hint {
  min-height: 18px;
  margin-top: 6px;
  color: #86909c;
  font-size: 12px;
}

.error-text {
  color: #f53f3f;
}

.success-text {
  color: #165dff;
}

.submit-btn {
  width: 100%;
  height: 48px;
  border: none;
  border-radius: 10px;
  background: linear-gradient(90deg, #165dff, #4080ff);
  color: #fff;
  font-size: 15px;
  font-weight: 700;
  cursor: pointer;
  box-shadow: 0 10px 24px rgba(22, 93, 255, 0.22);
  transition:
    transform 0.2s,
    box-shadow 0.2s,
    opacity 0.2s;
  font-family: inherit;
}

.submit-btn:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow: 0 12px 28px rgba(22, 93, 255, 0.28);
}

.submit-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.register-divider {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 20px 0;
  color: #c9cdd4;
  font-size: 12px;
}

.register-divider::before,
.register-divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: #f2f3f5;
}

.register-btn {
  width: 100%;
  height: 44px;
  border: 1.5px solid #e5e6eb;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #1d2129;
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.2s;
}

.register-btn:hover {
  border-color: #165dff;
  color: #165dff;
}

.agreement {
  margin-top: 22px;
  color: #c9cdd4;
  font-size: 12px;
  line-height: 1.8;
  text-align: center;
}

.agreement a {
  color: #165dff;
  text-decoration: none;
}

@media (max-width: 1080px) {
  .login-shell {
    grid-template-columns: minmax(0, 1fr);
  }

  .login-hero {
    min-height: 320px;
    padding: 48px 36px;
  }

  .login-panel {
    padding: 40px 32px 48px;
  }
}

@media (max-width: 640px) {
  .login-page {
    background: linear-gradient(180deg, #1a43b0 0%, #f4f7fb 40%);
  }

  .login-shell {
    min-height: 100vh;
  }

  .login-hero {
    min-height: auto;
    padding: 36px 24px 28px;
  }

  .hero-mark {
    width: 60px;
    height: 60px;
    border-radius: 18px;
    font-size: 22px;
    margin-bottom: 18px;
  }

  .hero-title {
    font-size: 24px;
  }

  .hero-subtitle {
    margin-bottom: 28px;
  }

  .feature-item:last-child {
    display: none;
  }

  .login-panel {
    padding: 28px 20px 40px;
  }

  .panel-brand {
    margin-bottom: 20px;
  }

  .code-row {
    flex-direction: column;
  }

  .ghost-btn {
    width: 100%;
  }
}
</style>
