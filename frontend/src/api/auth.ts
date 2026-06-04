import request from '@/utils/request'
import type { LoginResult, SmsCodeParams, RegisterParams, LoginParams } from '@/types'

/** 发送短信验证码 */
export function sendSmsCode(data: SmsCodeParams) {
  return request.post<never, { code?: string; tip?: string } | string>('/auth/sms/send', data)
}

/** 注册 */
export function register(data: RegisterParams) {
  return request.post<never, LoginResult>('/auth/register', data)
}

/** 登录（手机号 + 短信验证码） */
export function login(data: LoginParams) {
  return request.post<never, LoginResult>('/auth/login', data)
}

/** 退出登录 */
export function logout() {
  return request.post<never, null>('/auth/logout')
}

/** 获取当前登录用户信息（需携带 Token） */
export function getUserInfo() {
  return request.get<never, LoginResult>('/auth/me')
}
