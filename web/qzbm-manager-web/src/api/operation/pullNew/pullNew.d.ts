import { AxiosPromise } from 'axios'
import { ResponseBase, RequestPage, ResponsePage } from '@/api/types.d'

/** 拉新 */
export declare interface PullNew {
  /** 主键id */
  id: number
  /** 拉新人id */
  sourcePatriarchId: number
  /** 拉新人姓名 */
  sourcePatriarchName: string
  /** 邀请码 */
  invitationCode: string
  /** 被拉新人id */
  newPatriarchId: number
  /** 被拉新人姓名 */
  newPatriarchName: string
  /** 奖励 */
  reward: string
  /** 原因 */
  reason: string
}

/** 拉新列表分页入参 */
export declare interface PullNewPageListReq extends RequestPage {
  /** 拉新人姓名 */
  sourcePatriarchName?: string
  /** 邀请码 */
  invitationCode?: string
  /** 被拉新人姓名 */
  newPatriarchName?: string
}

/** 拉新列表分页入参 */
export declare type PullNewPageListRes = ResponsePage<PullNew>

/** 拉新列表分页 */
export declare const getPullNewPageListApi: (
  params: PullNewPageListReq
) => AxiosPromise<ResponseBase<PullNewPageListRes, any>>

/** 拉新新增入参 */
export declare type AddPullNewReq = Omit<PullNew, 'id'>

/** 拉新新增 */
export declare const addPullNewApi: (
  params: addPullNewReq
) => AxiosPromise<ResponseBase<object, any>>

/** 拉新修改入参 */
export declare type UpdatePullNewReq = PullNew

/** 拉新修改 */
export declare const updatePullNewApi: (
  params: UpdatePullNewReq
) => AxiosPromise<ResponseBase<object, any>>

/** 删除拉新入参 */
export declare type DeletePullNewReq = Pick<PullNew, 'id'>

/** 删除拉新 */
export declare const deletePullNewApi: (
  params: DeletePullNewReq
) => AxiosPromise<ResponseBase<object, any>>

/** 拉新详情入参 */
export declare type PullNewDetailReq = Pick<PullNew, 'id'>

/** 拉新详情出参 */
export declare type PullNewDetailRes = PullNew

/** 拉新详情 */
export declare const getPullNewDetailApi: (
  params: PullNewDetailReq
) => AxiosPromise<ResponseBase<PullNew, any>>
