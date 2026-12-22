import { RequestPage, ResponsePage } from '@/api/types.d'
import { CourseTypeEnum } from '../../course/up/up.d'

/** 课时报告分页查询入参 */
export declare interface ReportClassHourPageReq extends RequestPage {
  /** 课程类型,可用值:python,cpp,scratch,other */
  courseType?: CourseTypeEnum
  /** 老师id */
  teacherId?: number
  /** 开始时间 */
  startTime: string
  /** 结束时间 */
  endTime: string
}

export declare interface ReportClassHourTotal {
  /** 总课时数 */
  classHourCountSum: number

  /** 消耗课时数 */
  classHourCountConsume: number

  /** 未消耗课时数 */
  classHourCountUnexpensed: number
}

export declare interface ReportClassHour {
  /** 学生id */
  stuId: number

  /** 学生名称 */
  stuName: string

  /** 课时数 */
  classHour: number

  /** 课时类型:可用值:python,cpp,scratch,other */
  courseType: CourseTypeEnum

  /** 课时处理方 */
  classHourHandler: string
}

/** 课时报告分页查询出参 */
export declare interface ReportClassHourPageRes extends ReportClassHourTotal {
  page: ResponsePage<ReportClassHour>
}
