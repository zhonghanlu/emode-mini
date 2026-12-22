import { AxiosPromise } from 'axios'
import { RequestPage, ResponsePage, ResponseBase } from '@/api/types.d'
import { CourseTypeEnum } from '@/api/course/up/up.d'
import { WeekOneEnum } from '@/api/course/up/up.d'

export enum RepairStatusEnum {
  YES = 'yes',
  NO = 'no',
  IGNORE = 'ignore',
}

/** 补课课堂作业与讲义 */
export declare interface RepairRelationFile {
  /** 关联主键 id */
  id: number
  /** 文件地址 */
  fileUrl: string
}

/** 补课信息 */
export declare interface Repair {
  /** 主键 id */
  id: number
  /** 补课名称 */
  repairName: string
  /** 课程类型:可用值:python,cpp,scratch */
  curType: CourseTypeEnum
  /** 周几 */
  weekOne: WeekOneEnum
  /** 补课开始时间 */
  repairStartTime: string
  /** 补课结束时间 */
  repairEndTime: string
  /** 补课状态:可用值:yes,no,ignore */
  repairStatus: RepairStatusEnum
  /** 补课课堂作业与讲义 */
  bmRepairRelationFileVoList: RepairRelationFile[]
}

/** 补课分页入参 */
export declare interface RepairPageListReq extends RequestPage {
  /** 课程类型:可用值:python,cpp,scratch */
  curType?: CourseTypeEnum
  /** 补课名称 */
  repairName?: string
  /** 周几 */
  weekOne?: WeekOneEnum
  /** 补课开始时间 */
  repairStartTime?: string
  /** 补课结束时间 */
  repairEndTime?: string
  /** 状态（未补课，已补课）:可用值:yes,no,ignore */
  repairStatus?: RepairStatusEnum
}

/** 补课分页查询出参 */
export declare type RepairPageListRes = ResponsePage<Repair>

/** 补课分页 */
export declare const getRepairPageListApi: (
  params: RepairPageListReq
) => AxiosPromise<ResponseBase<RepairPageListRes, any>>

/** 新增补课入参 */
export declare interface AddRepairReq {
  /** 课程类型:可用值:python,cpp,scratch */
  curType?: CourseTypeEnum
  /** 补课名称 */
  repairName?: string
  /** 周几 */
  weekOne?: WeekOneEnum
  /** 补课开始时间 */
  repairStartTime?: string
  /** 补课结束时间 */
  repairEndTime?: string
  /** 缺课 id list */
  lackCourseIdList?: number[]
}

/** 新增补课 */
export declare const addRepairApi: (
  params: AddRepairReq
) => AxiosPromise<ResponseBase<object, any>>

/** 修改补课入参 */
export declare interface UpdateRepairReq extends AddRepairReq {
  /** 主键 ID */
  id: number
  /** 状态（未补课，已补课）:可用值:yes,no,ignore */
  repairStatus?: RepairStatusEnum
}

/** 修改补课 */
export declare const updateRepairApi: (
  params: UpdateRepairReq
) => AxiosPromise<ResponseBase<object, any>>

/** 删除补课入参 */
export declare type DeleteRepairReq = Pick<UpdateRepairReq, 'id'>

/** 删除补课 */
export declare const deleteRepairApi: (
  params: DeleteRepairReq
) => AxiosPromise<ResponseBase<object, any>>

/** 补课详情入参 */
export declare type RepairDetailReq = Pick<UpdateRepairReq, 'id'>

/** 补课详情出参 */
export declare type RepairDetailRes = Repair

/** 补课详情 */
export declare const getRepairDetailApi: (
  params: RepairDetailReq
) => AxiosPromise<ResponseBase<Repair, any>>

/** 上传补课讲义与作业入参 */
export declare interface UploadFileReq {
  /** 补课 id */
  repairId: number
  /** 文件 id */
  fileIdList: number[]
}

/** 上传补课讲义与作业 */
export declare const uploadFileApi: (
  params: UploadFileReq
) => AxiosPromise<ResponseBase<object, any>>

/** 结束补课入参 */
export declare interface FinishRepairReq {
  /** 补课 id */
  repairId: number
}

/** 结束补课 */
export declare const finishRepairApi: (
  params: FinishRepairReq
) => AxiosPromise<ResponseBase<object, any>>
