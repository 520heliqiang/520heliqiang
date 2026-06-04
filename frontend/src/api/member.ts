import request from '@/utils/request'
import type { MemberProfile, UpdateProfileParams, MemberPayment, MemberEnterprise, UpdatePasswordParams } from '@/types'

/** 获取个人资料 */
export function getProfile() {
  return request.get<never, MemberProfile>('/portal/members/profile')
}

/** 更新个人资料 */
export function updateProfile(data: UpdateProfileParams) {
  return request.put<never, void>('/portal/members/profile', data)
}

/** 获取收款信息 */
export function getPayment(entityType: 'personal' | 'enterprise' = 'personal') {
  return request.get<never, MemberPayment | null>('/portal/members/payment', { params: { entityType } })
}

/** 保存收款信息 */
export function updatePayment(data: Partial<MemberPayment> & { entityType: string }) {
  return request.put<never, void>('/portal/members/payment', data)
}

/** 修改邮箱 */
export function updateEmail(email: string) {
  return request.put<never, void>('/portal/members/email', { email })
}

/** 更换手机号（需短信验证码） */
export function updatePhone(phone: string, smsCode: string) {
  return request.put<never, void>('/portal/members/phone', { phone, smsCode })
}

/** 是否已设置登录密码 */
export function getPasswordStatus() {
  return request.get<never, boolean>('/portal/members/password/status')
}

/** 设置/修改登录密码 */
export function updatePassword(data: UpdatePasswordParams) {
  return request.put<never, void>('/portal/members/password', data)
}

/** 获取企业信息 */
export function getEnterprise() {
  return request.get<never, MemberEnterprise | null>('/portal/members/enterprise')
}

/** 保存企业信息 */
export function updateEnterprise(data: Partial<MemberEnterprise>) {
  return request.put<never, void>('/portal/members/enterprise', data)
}
