import { AxiosPromise } from 'axios'
import { RequestPage, ResponsePage, ResponseBase } from '@/api/types.d'
import { CourseTypeEnum } from '@/api/course/up/up.d'
import { WeekOneEnum } from '@/api/course/up/up.d'

export enum LackStatusEnum {
  YES = 'yes',
  NO = 'no',
  IGNORE = 'ignore',
}

/** 缺课信息 */
export declare interface Lack {
  /** 主键 ID */
  id: number
  /** 班级 ID */
  classGradeId: number
  /** 班级名称 */
  classGradeName: string
  /** 课程类型:可用值:python,cpp,scratch */
  curType: CourseTypeEnum
  /** 课程名称 */
  curName: string
  /** 课程 id */
  curId: number
  /** 周几 */
  weekOne: WeekOneEnum
  /** 缺课开始时间 */
  lackStartTime: string
  /** 缺课结束时间 */
  lackEndTime: string
  /** 学生姓名 id */
  stuId: number
  /** 学生姓名 */
  stuName: string
  /** 状态（未补课，已补课）:可用值:yes,no,ignore */
  lackStatus: LackStatusEnum
}

/** 缺课分页入参 */
export declare interface LackPageListReq extends RequestPage {
  /** 课程类型:可用值:python,cpp,scratch */
  curType?: CourseTypeEnum
  /** 课程名称 */
  curName?: string
  /** 周几 */
  weekOne?: WeekOneEnum
  /** 缺课开始时间 */
  lackStartTime?: string
  /** 缺课结束时间 */
  lackEndTime?: string
  /** 学生姓名 */
  stuName?: string
  /** 状态（未补课，已补课）:可用值:yes,no,ignore */
  lackStatus?: LackStatusEnum
}

/** 缺课分页查询出参 */
export declare type LackPageListRes = ResponsePage<Lack>

/** 缺课分页 */
export declare const getLackPageListApi: (
  params: LackPageListReq
) => AxiosPromise<ResponseBase<LackPageListRes, any>>

/** 新增缺课入参 */
export declare interface AddLackReq {
  /** 班级 ID */
  classGradeId?: number
  /** 班级名称 */
  classGradeName: string
  /** 课程类型:可用值:python,cpp,scratch */
  curType?: CourseTypeEnum
  /** 课程名称 */
  curName: string
  /** 课程 id */
  curId?: number
  /** 周几 */
  weekOne?: WeekOneEnum
  /** 缺课开始时间 */
  lackStartTime: string
  /** 缺课结束时间 */
  lackEndTime: string
  /** 学生姓名 id */
  stuId?: number
  /** 学生姓名 */
  stuName: string
  /** 状态（未补课，已补课）:可用值:yes,no,ignore */
  lackStatus?: LackStatusEnum
}

/** 新增缺课 */
export declare const addLackApi: (
  params: AddLackReq
) => AxiosPromise<ResponseBase<object, any>>

/** 修改缺课入参 */
export declare interface UpdateLackReq extends AddLackReq {
  /** 主键 ID */
  id: number
}

/** 修改缺课 */
export declare const updateLackApi: (
  params: UpdateLackReq
) => AxiosPromise<ResponseBase<object, any>>

/** 删除缺课入参 */
export declare type DeleteLackReq = Pick<UpdateLackReq, 'id'>

/** 删除缺课 */
export declare const deleteLackApi: (
  params: DeleteLackReq
) => AxiosPromise<ResponseBase<object, any>>

/** 缺课详情入参 */
export declare type LackDetailReq = Pick<UpdateLackReq, 'id'>

/** 缺课详情出参 */
export declare type LackDetailRes = Lack

/** 缺课详情 */
export declare const getLackDetailApi: (
  params: LackDetailReq
) => AxiosPromise<ResponseBase<Lack, any>>
