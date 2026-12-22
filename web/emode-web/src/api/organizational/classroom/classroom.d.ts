import { AxiosPromise } from 'axios'
import { RequestPage, ResponsePage, EnableOrDisableEnum } from '@/api/types.d'
import { CourseTypeEnum, CourseStatusEnum } from '@/api/course/course.d'
import { IntentionTimeEnum } from '@/utils/constants'

/** 课程信息 */
export interface CourseForClassroom {
  /** 课程主键ID */
  id: number
  /** 课程类型 */
  courseType: CourseTypeEnum
  /** 课程名称 */
  courseName: string
  /** 课程开始时间 */
  courseStartTime: string
  /** 课程结束时间 */
  courseEndTime: string
  /** 老师名称 */
  teaName: string
  /** 班级名称 */
  classGradeName: string
  /** 课程状态 */
  courseStatus: CourseStatusEnum
}

export interface ClassroomIntention {
  id: number
  intentionCurTime: IntentionTimeEnum
  classGradeId: number
  classGradeName: string
}

/** 教室信息 */
export interface Classroom {
  /** 教室主键ID */
  id: number
  /** 教室名称 */
  roomName: string
  /** 教室状态 可用值:enable,disable */
  roomStatus: EnableOrDisableEnum
  /** 教室空间（最大容纳人数） */
  roomSize: number
  /** 教室课程 */
  bmCourseForClassroomVoList: CourseForClassroom[]
  /** 意向时间 */
  bmClassroomIntentionVoList: ClassroomIntention[]
}

/** 教室分页入参 */
export declare interface ClassroomPageListReq extends RequestPage {
  /** 教室名称 */
  roomName?: string
  /** 教室状态 */
  roomStatus?: EnableOrDisableEnum
  /** 教室空间（最大容纳人数） */
  roomSize?: number
}

/** 教室分页出参 */
export declare type ClassroomPageListRes = ResponsePage<Classroom>

/** 教室分页 */
export declare const getClassroomPageListApi: (
  params: ClassroomPageListReq
) => AxiosPromise<ResponseBase<ClassroomPageListRes, any>>

/** 新增教室入参 */
export declare interface AddClassroomReq {
  /** 教室名称 */
  roomName?: string
  /** 教室状态 */
  roomStatus?: EnableOrDisableEnum
  /** 教室空间（最大容纳人数） */
  roomSize?: number
}

/** 新增教室*/
export declare const addRoleApi: (
  params: AddClassroomReq
) => AxiosPromise<ResponseBase<object, any>>

/** 修改教室入参 */
export declare interface UpdateClassroomReq extends AddClassroomReq {
  /** 主键id */
  id: number
}

/** 修改教室 */
export declare const updateClassroomApi: (
  params: UpdateClassroomReq
) => AxiosPromise<ResponseBase<object, any>>

/** 删除教室入参 */
export declare type DeleteClassroomReq = Pick<Classroom, 'id'>

/** 删除教室 */
export declare const deleteClassroomApi: (
  params: DeleteClassroomReq
) => AxiosPromise<ResponseBase<object, any>>

/** 教室详情入参 */
export declare type ClassroomDetailReq = Pick<Classroom, 'id'>

/** 教室详情出参 */
export declare type ClassroomDetailRes = Classroom

/** 教室详情 */
export declare const getConfigDetailApi: (
  params: ClassroomDetailReq
) => AxiosPromise<ResponseBase<Classroom, any>>

/** 同步教室意向时间数据 */
export declare const syncClassroomApi: () => AxiosPromise<
  ResponseBase<object, any>
>
