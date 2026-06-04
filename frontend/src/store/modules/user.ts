import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getToken, setToken, removeToken } from '@/utils/auth'
import { login, logout, getUserInfo } from '@/api/auth'
import type { LoginParams, LoginResult } from '@/types'

export const useUserStore = defineStore('user', () => {
  const token = ref<string>(getToken())
  const userInfo = ref<LoginResult | null>(null)

  /** 登录 */
  async function doLogin(params: LoginParams) {
    const result = await login(params)
    token.value = result.token
    userInfo.value = result
    setToken(result.token)
  }

  /** 获取用户信息（已登录后刷新） */
  async function fetchUserInfo() {
    const info = await getUserInfo()
    userInfo.value = info
    return info
  }

  /** 注册成功后直接写入 token 和用户信息 */
  function setLoginResult(result: LoginResult) {
    token.value = result.token
    userInfo.value = result
    setToken(result.token)
  }

  /** 退出登录 */
  async function doLogout() {
    try {
      if (token.value) {
        await logout()
      }
    } finally {
      token.value = ''
      userInfo.value = null
      removeToken()
    }
  }

  return {
    token,
    userInfo,
    doLogin,
    fetchUserInfo,
    setLoginResult,
    doLogout
  }
})
