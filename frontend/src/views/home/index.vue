<template>
  <div class="home-page">
    <div class="home-bg" :style="{ backgroundImage: `url(${homeBackgroundUrl})` }"></div>
    <div class="home-shade"></div>

    <header class="home-header">
      <img class="site-logo" :src="siteLogoUrl" alt="星链版权中心" />

      <ul class="nav-list">
        <li v-for="item in navItems" :key="item" class="nav-item" :class="{ active: item === '首页' }">
          {{ item }}
        </li>
      </ul>

      <div class="header-right">
        <a-dropdown v-if="userStore.token && userStore.userInfo">
          <button class="user-trigger" type="button">
            <a-avatar :size="28" class="user-avatar">
              {{ userStore.userInfo.realName?.charAt(0) || 'U' }}
            </a-avatar>
            <span>{{ userStore.userInfo.realName }}</span>
          </button>
          <template #content>
            <a-menu>
              <a-menu-item key="logout" @click="handleLogout">退出登录</a-menu-item>
            </a-menu>
          </template>
        </a-dropdown>
        <img class="company-logo" :src="companyLogoUrl" alt="欢瑞世纪" />
      </div>
    </header>

    <main class="home-main">
      <section class="hero-copy" aria-label="平台介绍">
        <h1 class="hero-title">
          <img :src="heroTitleUrl" alt="让好内容有好收益" />
        </h1>
        <p class="hero-subtitle">面向编剧，短剧/漫剧机构，工作室的一站式发行服务平台</p>
        <div class="hero-values">
          <img v-for="item in valueItems" :key="item.alt" :src="item.icon" :alt="item.alt" />
        </div>
      </section>

      <section v-if="!userStore.token" class="auth-panel">
        <template v-if="authMode === 'register'">
          <h2 class="auth-title">创建账号</h2>
          <div class="role-grid">
            <button
              class="role-card"
              :class="{ active: registerForm.memberType === 'scriptwriter' }"
              type="button"
              @click="registerForm.memberType = 'scriptwriter'">
              <span class="role-icon">剧</span>
              <span class="role-name">剧本方</span>
              <span class="radio"></span>
            </button>
            <button
              class="role-card"
              :class="{ active: registerForm.memberType === 'producer' }"
              type="button"
              @click="registerForm.memberType = 'producer'">
              <span class="role-icon">制</span>
              <span class="role-name">制作方</span>
              <span class="radio"></span>
            </button>
          </div>
          <div class="fields">
            <div class="field">
              <label>手机号</label>
              <input v-model.trim="registerForm.phone" class="input" type="tel" maxlength="11" placeholder="请输入手机号" />
            </div>
            <div class="field">
              <label>短信验证码</label>
              <div class="code-row">
                <input v-model.trim="registerForm.smsCode" class="input" type="text" maxlength="6" placeholder="请输入验证码" />
                <button class="code-btn" type="button" :disabled="registerCountdown > 0 || sendingRegisterCode" @click="handleSendRegisterCode">
                  {{ registerCountdown > 0 ? `${registerCountdown}s` : sendingRegisterCode ? '发送中' : '获取验证码' }}
                </button>
              </div>
              <div class="hint" :class="{ success: !!registerSmsTip }">{{ registerSmsTip }}</div>
            </div>
            <div class="field">
              <label>电子邮箱</label>
              <input v-model.trim="registerForm.email" class="input" type="email" placeholder="example@email.com" />
            </div>
          </div>
          <label class="agreement">
            <input v-model="registerAgree" type="checkbox" />
            <span>我已阅读并同意《用户协议》与《隐私政策》，理解版权登记的法律效力</span>
          </label>
          <div class="submit-wrap">
            <button class="submit-btn" type="button" :disabled="submittingRegister" @click="handleRegister">
              {{ submittingRegister ? '创建中...' : '创建账号' }}
            </button>
          </div>
          <div class="auth-inline">
            <span class="muted">已有账号?</span>
            <button class="link" type="button" @click="showAuth('login')">立即登录</button>
            <span class="arrow">›</span>
          </div>
        </template>

        <template v-else>
          <h2 class="auth-title">登录账号</h2>
          <div class="login-tabs">
            <button class="login-tab" :class="{ active: loginTab === 'sms' }" type="button" @click="switchLoginTab('sms')">验证码登录</button>
            <button class="login-tab" :class="{ active: loginTab === 'password' }" type="button" @click="switchLoginTab('password')">密码登录</button>
          </div>
          <div class="fields">
            <div class="field">
              <label>手机号</label>
              <input v-model.trim="loginForm.phone" class="input" type="tel" maxlength="11" placeholder="请输入手机号" />
              <div class="hint error">{{ loginPhoneError }}</div>
            </div>
            <div v-if="loginTab === 'sms'" class="field">
              <label>短信验证码</label>
              <div class="code-row">
                <input v-model.trim="loginForm.smsCode" class="input" type="text" maxlength="6" placeholder="请输入验证码" />
                <button class="code-btn" type="button" :disabled="loginCountdown > 0 || sendingLoginCode" @click="handleSendLoginCode">
                  {{ loginCountdown > 0 ? `${loginCountdown}s` : sendingLoginCode ? '发送中' : '获取验证码' }}
                </button>
              </div>
              <div class="hint" :class="{ success: !!loginSmsTip }">{{ loginSmsTip || '验证码 1 分钟内有效' }}</div>
            </div>
            <div v-else class="field">
              <label>密码</label>
              <input v-model="loginForm.password" class="input" type="password" placeholder="请输入登录密码" />
              <div class="forgot">
                <button type="button" @click="switchLoginTab('sms')">忘记密码？</button>
              </div>
            </div>
          </div>
          <div class="submit-wrap">
            <button class="submit-btn" type="button" :disabled="submittingLogin" @click="handleLogin">
              {{ submittingLogin ? '登录中...' : '登录' }}
            </button>
          </div>
          <div class="auth-inline">
            <span class="muted">还没有账号?</span>
            <button class="link" type="button" @click="showAuth('register')">立即注册</button>
            <span class="arrow">›</span>
          </div>
          <div class="agreement-text">
            登录即代表你同意 <a href="javascript:void(0)">《用户服务协议》</a> 和 <a href="javascript:void(0)">《隐私政策》</a>
          </div>
        </template>
      </section>
    </main>

    <section class="process-panel" aria-label="合作流程">
      <article v-for="step in processSteps" :key="step.no" class="process-item">
        <strong>{{ step.no }}</strong>
        <span class="process-icon">
          <img :src="step.icon" :alt="step.title" />
        </span>
        <div>
          <h3>{{ step.title }}</h3>
          <p>{{ step.desc }}</p>
        </div>
      </article>
    </section>
  </div>
</template>

<script setup lang="ts">
import { onBeforeUnmount, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Message } from '@arco-design/web-vue'
import { register, sendSmsCode } from '@/api/auth'
import { useUserStore } from '@/store'
import homeBackgroundUrl from '@/assets/home/slices/login-bg@2x.webp'
import heroTitleUrl from '@/assets/home/slices/hero-title@2x.webp'
import siteLogoUrl from '@/assets/home/slices/company-logo@2x.png'
import companyLogoUrl from '@/assets/home/slices/site-logo@2x.png'
import valueDataUrl from '@/assets/home/slices/value-data@2x.png'
import valueShareUrl from '@/assets/home/slices/value-share@2x.png'
import valueSettleUrl from '@/assets/home/slices/value-settle@2x.png'
import processRegisterUrl from '@/assets/home/slices/process-register@2x.png'
import processSubmitUrl from '@/assets/home/slices/process-submit@2x.png'
import processAuditUrl from '@/assets/home/slices/process-audit@2x.png'
import processContractUrl from '@/assets/home/slices/process-contract@2x.png'

type LoginTab = 'sms' | 'password'
type AuthMode = 'login' | 'register'
type MemberType = 'scriptwriter' | 'producer'

const router = useRouter()
const userStore = useUserStore()
const navItems = ['首页', '投递须知', '栏目介绍', '帮助中心']
const valueItems = [
  { icon: valueSettleUrl, alt: '真数据' },
  { icon: valueDataUrl, alt: '真分成' },
  { icon: valueShareUrl, alt: '真结算' },
]
const processSteps = [
  {
    no: '01',
    icon: processRegisterUrl,
    title: '注册账号',
    desc: '剧本方/制作方 分钟级完成注册',
  },
  {
    no: '02',
    icon: processSubmitUrl,
    title: '投递作品',
    desc: '填写完整信息，一键提交审核',
  },
  {
    no: '03',
    icon: processAuditUrl,
    title: '平台审核',
    desc: '专业编审团队，48小时内反馈',
  },
  {
    no: '04',
    icon: processContractUrl,
    title: '签约合作',
    desc: '在线签约，全程版权有保障',
  },
]
const authMode = ref<AuthMode>('login')
const loginTab = ref<LoginTab>('sms')
const loginForm = reactive({ phone: '', smsCode: '', password: '' })
const registerForm = reactive({
  memberType: 'scriptwriter' as MemberType,
  realName: '',
  phone: '',
  smsCode: '',
  email: '',
})
const registerAgree = ref(true)
const loginPhoneError = ref('')
const loginSmsTip = ref('')
const registerSmsTip = ref('')
const sendingLoginCode = ref(false)
const sendingRegisterCode = ref(false)
const submittingLogin = ref(false)
const submittingRegister = ref(false)
const loginCountdown = ref(0)
const registerCountdown = ref(0)
let loginTimer: ReturnType<typeof setInterval> | null = null
let registerTimer: ReturnType<typeof setInterval> | null = null

function showAuth(mode: AuthMode, type?: MemberType) {
  authMode.value = mode
  if (type) registerForm.memberType = type
}

function switchLoginTab(tab: LoginTab) {
  loginTab.value = tab
  loginForm.smsCode = ''
  loginForm.password = ''
  loginSmsTip.value = ''
}

function validatePhone(phone: string, target: 'login' | 'register'): boolean {
  if (!phone) {
    if (target === 'login') loginPhoneError.value = '请输入手机号'
    else Message.warning('请输入手机号')
    return false
  }
  if (!/^1[3-9]\d{9}$/.test(phone)) {
    if (target === 'login') loginPhoneError.value = '手机号格式不正确'
    else Message.warning('手机号格式不正确')
    return false
  }
  if (target === 'login') loginPhoneError.value = ''
  return true
}

function startCountdown(kind: 'login' | 'register') {
  const countdown = kind === 'login' ? loginCountdown : registerCountdown
  clearCountdown(kind)
  countdown.value = 60
  const timer = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0) clearCountdown(kind)
  }, 1000)
  if (kind === 'login') loginTimer = timer
  else registerTimer = timer
}

function clearCountdown(kind: 'login' | 'register') {
  const timer = kind === 'login' ? loginTimer : registerTimer
  if (timer) clearInterval(timer)
  if (kind === 'login') {
    loginTimer = null
    loginCountdown.value = 0
  } else {
    registerTimer = null
    registerCountdown.value = 0
  }
}

function maskPhone(phone: string) {
  return `${phone.slice(0, 3)}****${phone.slice(7)}`
}

async function handleSendLoginCode() {
  if (!validatePhone(loginForm.phone, 'login')) return
  sendingLoginCode.value = true
  try {
    await sendSmsCode({ phone: loginForm.phone, type: 'login' })
    loginSmsTip.value = `验证码已发送至 ${maskPhone(loginForm.phone)}`
    startCountdown('login')
  } catch (e: any) {
    if (!e?.shown) Message.error(e?.message || '发送失败')
  } finally {
    sendingLoginCode.value = false
  }
}

async function handleSendRegisterCode() {
  if (!validatePhone(registerForm.phone, 'register')) return
  sendingRegisterCode.value = true
  try {
    await sendSmsCode({ phone: registerForm.phone, type: 'register' })
    registerSmsTip.value = `验证码已发送至 ${maskPhone(registerForm.phone)}`
    startCountdown('register')
  } catch (e: any) {
    if (!e?.shown) Message.error(e?.message || '发送失败')
  } finally {
    sendingRegisterCode.value = false
  }
}

async function handleLogin() {
  if (!validatePhone(loginForm.phone, 'login')) return
  if (loginTab.value === 'sms' && !/^\d{6}$/.test(loginForm.smsCode)) {
    Message.warning('请输入 6 位验证码')
    return
  }
  if (loginTab.value === 'password' && !loginForm.password) {
    Message.warning('请输入登录密码')
    return
  }
  submittingLogin.value = true
  try {
    await userStore.doLogin({
      phone: loginForm.phone,
      loginType: loginTab.value,
      smsCode: loginTab.value === 'sms' ? loginForm.smsCode : undefined,
      password: loginTab.value === 'password' ? loginForm.password : undefined,
    })
    Message.success('登录成功')
    router.push('/portal/dashboard')
  } catch (e: any) {
    if (!e?.shown) Message.error(e?.message || '登录失败')
  } finally {
    submittingLogin.value = false
  }
}

async function handleRegister() {
  if (!validatePhone(registerForm.phone, 'register')) return
  if (!/^\d{6}$/.test(registerForm.smsCode)) {
    Message.warning('请输入 6 位验证码')
    return
  }
  if (!registerAgree.value) {
    Message.warning('请阅读并同意相关协议')
    return
  }
  submittingRegister.value = true
  try {
    const result = await register({
      phone: registerForm.phone,
      areaCode: '+86',
      smsCode: registerForm.smsCode,
      realName: registerForm.phone,
      memberType: registerForm.memberType,
      entityType: 'personal',
      email: registerForm.email || undefined,
    })
    userStore.setLoginResult(result)
    Message.success('注册成功')
    router.push('/portal/dashboard')
  } catch (e: any) {
    if (!e?.shown) Message.error(e?.message || '注册失败，请稍后重试')
  } finally {
    submittingRegister.value = false
  }
}

async function handleLogout() {
  await userStore.doLogout()
  Message.success('已退出登录')
  router.push('/')
}

onBeforeUnmount(() => {
  clearCountdown('login')
  clearCountdown('register')
})
</script>
<style scoped src="./index.scss"></style>
