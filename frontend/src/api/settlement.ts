import axios from 'axios'
import request from '@/utils/request'
import { getToken } from '@/utils/auth'
import type {
  SettlementAttachmentGroup,
  SettlementAttachmentSaveParams,
  SettlementBillDetail,
  SettlementDataCenterDetailItem,
  SettlementDataCenterDetailPageResult,
  SettlementDataCenterPageResult,
  SettlementDataDetailItem,
  SettlementDataPageResult,
  SettlementListResult,
  SettlementWorkPeriodItem,
} from '@/types'

/** 结算列表 */
export function listSettlements() {
  return request.get<never, SettlementListResult>('/portal/settlements')
}


export function getSettlementCenterList(params?: { keyword?: string; year?: string; page?: number; pageSize?: number }) {
  return request.get<never, SettlementDataCenterPageResult>('/portal/settlements/center-list', { params })
}

export interface SettlementDataQuery {
  dateFrom?: string
  dateTo?: string
  page?: number
  pageSize?: number
}

/** 结算数据列表（后端分页） */
export function getSettlementData(params?: SettlementDataQuery) {
  return request.get<never, SettlementDataPageResult>(
    '/portal/settlements/data-center', { params })
}

/** 指定日期的结算数据明细 */
export function getSettlementDataDetail(statDate: string, includeHongguo = false) {
  return request.get<never, SettlementDataDetailItem[]>('/portal/settlements/data-center/detail', {
    params: { statDate, includeHongguo },
  })
}

export function getProducerSettlementDataCenter(params?: SettlementDataQuery & { keyword?: string }) {
  return request.get<never, SettlementDataCenterPageResult>(
    '/portal/settlements/data-center/producer',
    { params }
  )
}

export function getProducerSettlementDataCenterDetail(projectId: string, params?: Pick<SettlementDataQuery, 'dateFrom' | 'dateTo' | 'page' | 'pageSize'> & { contractId?: number }) {
  return request.get<never, SettlementDataCenterDetailPageResult>(
    '/portal/settlements/data-center/producer/detail',
    { params: { projectId, ...params } }
  )
}

export function getScriptwriterSettlementDataCenter(params?: SettlementDataQuery & { keyword?: string }) {
  return request.get<never, SettlementDataCenterPageResult>(
    '/portal/settlements/data-center/scriptwriter',
    { params }
  )
}

export function getScriptwriterSettlementDataCenterDetail(projectId: string, params?: Pick<SettlementDataQuery, 'dateFrom' | 'dateTo' | 'page' | 'pageSize'> & { contractId?: number }) {
  return request.get<never, SettlementDataCenterDetailPageResult>(
    '/portal/settlements/data-center/scriptwriter/detail',
    { params: { projectId, ...params } }
  )
}

/** 结算单详情 */
export function getSettlementBillDetail(settlementId: number) {
  return request.get<never, SettlementBillDetail>(`/portal/settlements/${settlementId}/detail`)
}

/** 结算确认（pending → processing） */
export function confirmSettlement(settlementId: number) {
  return request.put<never, void>(`/portal/settlements/${settlementId}/confirm`)
}

export function downloadSettlementBillExcel(settlementId: number) {
  const token = getToken()
  return axios.get(`${import.meta.env.VITE_API_BASE_URL || '/api'}/portal/settlements/${settlementId}/excel`, {
    responseType: 'blob',
    headers: token ? { Authorization: `Bearer ${token}` } : undefined,
  })
}


export function getSettlementWorkPeriods(projectId: string, contractId: number) {
  return request.get<never, SettlementWorkPeriodItem[]>('/portal/settlements/work-periods', {
    params: { projectId, contractId },
  })
}

export function getSettlementAttachments(settlementId: number) {
  return request.get<never, SettlementAttachmentGroup>(`/portal/settlements/${settlementId}/attachments`)
}

export function saveSettlementAttachments(settlementId: number, data: SettlementAttachmentSaveParams) {
  return request.post<never, void>(`/portal/settlements/${settlementId}/attachments`, data)
}
