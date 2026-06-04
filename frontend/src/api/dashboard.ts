import request from '@/utils/request'
import type { DashboardOverview } from '@/types'

/** 获取工作台概览数据 */
export function getDashboardOverview() {
  return request.get<never, DashboardOverview>('/portal/dashboard/overview')
}
