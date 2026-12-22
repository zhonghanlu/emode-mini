import { AxiosPromise } from 'axios'
import { ResponseBase, RequestPage, ResponsePage } from '@/api/types.d'
import { CourseTypeEnum } from '@/api/course/up/up.d'

/** 申请状态 */
export enum TutorApplyStatusEnum {
  APPLY_ING = 'apply_ing',
  ACCEPT = 'accept',
  TO_ING = 'to_ing',
  GIVE_CLASS_ING = 'give_class_ing',
  APPLY_END = 'apply_end',
}

/** 家教申请 */
export declare interface TutorApply {
  /** 主键 id */
  id: number
  /** 申请人 id */
  applyStuId: number
  /** 申请人姓名 */
  applyName: string
  /** 申请科目:可用值:python,cpp,scratch */
  applySubject: CourseTypeEnum
  /** 申请时间 */
  applyTime: string | string[]
  /** 申请家教申请 id */
  applyTutorId: number
  /** 申请家教申请姓名 */
  applyTutorTeaName: string
  /** 消耗课时 */
  expendClassHour: number
  /** 申请地址 */
  applyAddress: string
  /** 申请状态,可用值:apply_ing,accept,to_ing,give_class_ing,apply_end*/
  applyStatus: TutorApplyStatusEnum
  applyEndTime: ''
  applyStartTime: ''
}

/** 家教申请列表分页入参 */
export declare interface TutorApplyPageListReq extends RequestPage {
  /** 申请人姓名 */
  applyName?: string
  /** 申请科目:可用值:python,cpp,scratch */
  applySubject?: CourseTypeEnum
  /** 申请时间 */
  applyTime?: string | string[]
  /** 申请家教申请姓名 */
  applyTutorTeaName?: string
  /** 申请状态,可用值:apply_ing,accept,to_ing,give_class_ing,apply_end*/
  applyStatus?: TutorApplyStatusEnum
}

/** 家教申请列表分页入参 */
export declare type TutorApplyPageListRes = ResponsePage<TutorApply>

/** 家教申请列表分页 */
export declare const getTutorApplyPageListApi: (
  params: TutorApplyPageListReq
) => AxiosPromise<ResponseBase<TutorApplyPageListRes, any>>

/** 家教申请新增入参 */
export declare type AddTutorApplyReq = Omit<TutorApply, 'id' | 'applyStatus'>

/** 家教申请新增 */
export declare const addTutorApplyApi: (
  params: addTutorApplyReq
) => AxiosPromise<ResponseBase<object, any>>

/** 家教申请修改入参 */
export declare type UpdateTutorApplyReq = TutorApply

/** 家教申请修改 */
export declare const updateTutorApplyApi: (
  params: UpdateTutorApplyReq
) => AxiosPromise<ResponseBase<object, any>>

/** 删除家教申请入参 */
export declare type DeleteTutorApplyReq = Pick<TutorApply, 'id'>

/** 删除家教申请 */
export declare const deleteTutorApplyApi: (
  params: DeleteTutorApplyReq
) => AxiosPromise<ResponseBase<object, any>>

/** 家教申请详情入参 */
export declare type TutorApplyDetailReq = Pick<TutorApply, 'id'>

/** 家教申请详情出参 */
export declare type TutorApplyDetailRes = TutorApply

/** 家教申请详情 */
export declare const getTutorApplyDetailApi: (
  params: TutorApplyDetailReq
) => AxiosPromise<ResponseBase<TutorApply, any>>
