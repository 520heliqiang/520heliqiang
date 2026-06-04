import request from '@/utils/request'
import type { NotificationItem, NotificationPageResult } from '@/types'

export interface NotificationQuery {
  page?: number
  size?: number
  notifyType?: string
  isRead?: string
}

/** 消息分页列表 */
export function listNotifications(params?: NotificationQuery) {
  return request.get<never, NotificationPageResult>('/portal/notifications', { params })
}

/** 最近消息 */
export function listRecentNotifications(limit = 5) {
  return request.get<never, NotificationItem[]>('/portal/notifications/recent', {
    params: { limit },
  })
}

/** 未读消息数 */
export function getUnreadNotificationCount() {
  return request.get<never, number>('/portal/notifications/unread-count')
}

/** 标记单条消息已读 */
export function markNotificationRead(id: number) {
  return request.put<never, void>(`/portal/notifications/${id}/read`)
}

/** 全部标记已读 */
export function markAllNotificationsRead(notifyType?: string) {
  return request.put<never, void>('/portal/notifications/read-all', null, {
    params: { notifyType },
  })
}
