import request from '@/utils/request'
import type {
  DramaCategoryTag,
  ScriptSubmissionDetail,
  ScriptSubmissionListResult,
  ScriptSubmissionSaveParams,
} from '@/types'

export function listScriptSubmissions(params: {
  page?: number
  size?: number
  status?: string
  keyword?: string
}) {
  return request.get<never, ScriptSubmissionListResult>('/portal/submissions', { params })
}

export function getScriptSubmission(id: number) {
  return request.get<never, ScriptSubmissionDetail>(`/portal/submissions/${id}`)
}

export function saveScriptSubmissionDraft(data: ScriptSubmissionSaveParams) {
  return request.post<never, number>('/portal/submissions/draft', data)
}

export function submitScriptSubmission(data: ScriptSubmissionSaveParams) {
  return request.post<never, number>('/portal/submissions', data)
}

export function deleteScriptSubmission(id: number) {
  return request.delete<never, void>(`/portal/submissions/${id}`)
}

export function listDramaCategoryTags() {
  return request.get<never, DramaCategoryTag[]>('/portal/drama-category-tags')
}
