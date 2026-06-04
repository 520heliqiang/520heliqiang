import request from '@/utils/request'
import type { ContractApplyParams, ContractListResult, ContractDetail } from '@/types'
import type { DramaListItem } from '@/types'

/** 获取可签约的短剧列表（已通过审核） */
export function listApprovedDramas() {
  return request.get<never, { total: number; records: DramaListItem[] }>('/portal/dramas', {
    params: { page: 1, size: 100, auditStatus: 'approved' }
  })
}

/** 发起签约申请 */
export function applyContract(data: ContractApplyParams) {
  return request.post<never, number>('/portal/contracts/apply', data)
}

/** 合同列表 */
export function listContracts(params?: {
  page?: number
  size?: number
  keyword?: string
  contractStatus?: string
}) {
  return request.get<never, ContractListResult>('/portal/contracts', { params })
}

/** 合同详情 */
export function getContractDetail(id: number) {
  return request.get<never, ContractDetail>(`/portal/contracts/${id}`)
}

/** 获取 e签宝 签署链接 */
export function getEsignUrl(id: number) {
  return request.get<never, { signUrl: string }>(`/portal/contracts/${id}/sign-url`)
}

export interface ContractConfirmBody {
  signingSubject?: string
  invoiceType?: string
  invoiceTaxRate?: number
  remarks?: string
}

/** 甲方提交信息确认（pending_confirm_a → pending_confirm_b） */
export function confirmContract(id: number, body?: ContractConfirmBody) {
  return request.put<never, void>(`/portal/contracts/${id}/confirm`, body)
}

/** 主动同步 e签宝 签署状态 */
export function syncSignStatus(id: number) {
  return request.post<never, {
    flowStatus: number
    esignStatusA: string
    esignStatusB: string
    contractStatus: string
  }>(`/portal/contracts/${id}/sync-sign-status`)
}
