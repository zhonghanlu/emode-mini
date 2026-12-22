import { AxiosPromise } from 'axios'
import { RequestPage, ResponsePage, ResponseBase } from '@/api/types.d'
import { CourseStatusEnum, CourseTypeEnum } from '@/api/course/up/up.d'

/** 课表类型 */
export enum ScheduleTypeEnum {
  /** 普通课表 */
  DAILY = 'daily',
  /** 假期课表 */
  HOLIDAY = 'holiday',
}

/** 详细课程信息 */
export declare interface CourseRequest {
  id: number
  /** 课程类型 可用值:python,cpp,scratch */
  courseType: CourseTypeEnum

  /** 课程名称 */
  courseName: string

  /** 课程开始时间 */
  courseStartTime: string

  /** 课程结束时间 */
  courseEndTime: string

  /** 课程人数 */
  classPersonSize: number

  /** 教室 ID */
  classRoomId?: number

  /** 教室名称 */
  classRoomName: string

  /** 教师 ID */
  teaId: number

  /** 教师姓名 */
  teaName?: string

  /** 班级 ID */
  classGradeId: number

  /** 班级名称 */
  classGradeName?: string

  /** 班级人数 */
  classGradeNum?: number

  /** 课程状态 */
  courseStatus?: CourseStatusEnum
}

/** 课表信息 */
export declare interface CourseSchedule {
  /** 主键 ID */
  id: number
  /** 课表名称 */
  curScheduleName: string
  /** 课表开始时间 */
  curScheduleStarTime: string
  /** 课表结束时间 */
  curScheduleEndTime: string
  /** 课表详细信息系 */
  curScheduleMap?: { [key: string]: CourseRequest[] }
  /** 课表类型 */
  curScheduleType?: ScheduleTypeEnum
}

/** 课表分页入参 */
export declare interface CourseSchedulePageListReq extends RequestPage {
  /** 课表名称 */
  curScheduleName?: string
  /** 课表开始时间 */
  curScheduleStarTime?: string
  /** 课表结束时间 */
  curScheduleEndTime?: string
}

/** 课表分页查询出参 */
export declare type CourseSchedulePageListRes = ResponsePage<CourseSchedule>

/** 课表分页 */
export declare const getCourseSchedulePageListApi: (
  params: CourseSchedulePageListReq
) => AxiosPromise<ResponseBase<CourseSchedulePageListRes, any>>

/** 新增课表入参 */
export declare interface AddCourseScheduleReq {
  /** 课表名称 */
  curScheduleName: string
  /** 课表开始时间 */
  curScheduleStarTime: string
  /** 课表结束时间 */
  curScheduleEndTime: string
  /** 详细课程信息 */
  bmCourseRequestList?: CourseRequest[]
  /** 课表类型 */
  curScheduleType?: ScheduleTypeEnum
}

/** 新增课表 */
export declare const addCourseScheduleApi: (
  params: AddCourseScheduleReq
) => AxiosPromise<ResponseBase<object, any>>

/** 修改课表入参 */
export declare interface UpdateCourseScheduleReq extends AddCourseScheduleReq {
  /** 主键 ID */
  id: number
}

/** 修改课表 */
export declare const updateCourseScheduleApi: (
  params: UpdateCourseScheduleReq
) => AxiosPromise<ResponseBase<object, any>>

/** 删除课表入参 */
export declare type DeleteCourseScheduleReq = Pick<
  UpdateCourseScheduleReq,
  'id'
>

/** 删除课表 */
export declare const deleteCourseScheduleApi: (
  params: DeleteCourseScheduleReq
) => AxiosPromise<ResponseBase<object, any>>

/** 课表详情入参 */
export declare type CourseScheduleDetailReq = Pick<
  UpdateCourseScheduleReq,
  'id'
>

/** 课表详情出参 */
export declare type CourseScheduleDetailRes = CourseSchedule

/** 课表详情 */
export declare const getCourseScheduleDetailApi: (
  params: CourseScheduleDetailReq
) => AxiosPromise<ResponseBase<CourseSchedule, any>>

/** 预览课表信息入参 */
export declare interface PreviewCourseScheduleReq {
  /** 课表开始时间 */
  curScheduleStarTime: string
  /** 课表结束时间 */
  curScheduleEndTime: string
  /** 课表类型 普通课表、假期课表 */
  curScheduleType: ScheduleTypeEnum
}

/** 预览课表信息出参 */
export declare type PreviewCourseScheduleRes = CourseSchedule

/** 预览课表信息 */
export declare const previewCourseScheduleApi: (
  params: PreviewCourseScheduleReq
) => AxiosPromise<ResponseBase<PreviewCourseScheduleRes, any>>

/** 更新课程表入参 */
export declare interface CourseScheduleRefresh {
  courseScheduleId: number
}
