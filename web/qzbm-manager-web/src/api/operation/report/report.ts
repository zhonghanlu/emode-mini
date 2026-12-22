import { requestGet } from '@/utils/request'
import { ReportClassHourPageReq, ReportClassHourPageRes } from './report.d'

// 课时报告分页查询
export const getClassroomPageListApi = (params: ReportClassHourPageReq) =>
  requestGet<ReportClassHourPageReq, ReportClassHourPageRes>(
    '/bm-report/class-hour-page',
    params
  )
