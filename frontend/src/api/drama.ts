import request from '@/utils/request'
import type { DramaListResult, DramaCreateParams, DramaDetail, DramaSupplement, DramaCategoryTag } from '@/types'

/** 短剧列表 */
export function listDramas(params: {
  page?: number
  size?: number
  auditStatus?: string
  signStatus?: string
  keyword?: string
}) {
  return request.get<never, DramaListResult>('/portal/dramas', { params })
}

/** 新增短剧（直接提交审核） */
export function createDrama(data: DramaCreateParams) {
  return request.post<never, number>('/portal/dramas', data)
}

/** 保存草稿（新建或更新） */
export function saveDramaDraft(data: DramaCreateParams) {
  return request.post<never, number>('/portal/dramas/draft', data)
}

/** 获取短剧详情（编辑草稿用） */
export function getDrama(id: number) {
  return request.get<never, DramaDetail>(`/portal/dramas/${id}`)
}

/** 提交草稿审核 */
export function submitDraft(id: number, data: DramaCreateParams) {
  return request.post<never, number>(`/portal/dramas/${id}/submit`, data)
}

/** 删除草稿 */
export function deleteDrama(id: number) {
  return request.delete<never, void>(`/portal/dramas/${id}`)
}

/** 获取补充信息 */
export function getDramaSupplement(id: number) {
  return request.get<never, DramaSupplement | null>(`/portal/dramas/${id}/supplement`)
}

/** 保存补充信息 */
export function saveDramaSupplement(id: number, data: DramaSupplement) {
  return request.put<never, void>(`/portal/dramas/${id}/supplement`, data)
}

/** 短剧分类标签树 */
export function listDramaCategoryTags() {
  return request.get<never, DramaCategoryTag[]>('/portal/drama-category-tags')
}
