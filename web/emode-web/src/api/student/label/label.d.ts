import { AxiosPromise } from 'axios'
import { ResponseBase, RequestPage, ResponsePage } from '@/api/types.d'

/** 标签列表分页入参 */
export declare interface LabelPageListReq extends RequestPage {
  /** 标签名称 */
  labelName?: string
  /** 分类id */
  categoryId?: number
}

/** 标签标签 */
export declare interface Label {
  /** 主键id */
  id: number
  /** 分类id */
  categoryId: number
  /** 分类名称 */
  categoryName: string
  /** 标签名称 */
  labelName: string
}

/** 标签列表分页入参 */
export declare type LabelPageListRes = ResponsePage<Label>

/** 标签列表分页 */
export declare const getLabelPageListApi: (
  params: LabelPageListReq
) => AxiosPromise<ResponseBase<LabelPageListRes, any>>

/** 标签新增入参 */
export declare interface AddLabelReq {
  /** 分类id */
  categoryId: number
  /** 分类名称 */
  categoryName: string
  /** 标签名称 */
  labelName: string
}

/** 标签新增 */
export declare const addLabelApi: (
  params: addLabelReq
) => AxiosPromise<ResponseBase<object, any>>

/** 标签修改入参 */
export declare interface UpdateLabelReq extends AddLabelReq {
  /** 主键id */
  id: number
}

/** 标签修改 */
export declare const updateLabelApi: (
  params: UpdateLabelReq
) => AxiosPromise<ResponseBase<object, any>>

/** 删除标签入参 */
export declare type DeleteLabelReq = Pick<Label, 'id'>

/** 删除标签 */
export declare const deleteLabelApi: (
  params: DeleteLabelReq
) => AxiosPromise<ResponseBase<object, any>>

/** 标签详情入参 */
export declare type LabelDetailReq = Pick<Label, 'id'>

/** 标签详情出参 */
export declare type LabelDetailRes = Label

/** 标签详情 */
export declare const getLabelDetailApi: (
  params: LabelDetailReq
) => AxiosPromise<ResponseBase<Label, any>>

/** 标签树 */
export declare const getLabelTreeApi: () => AxiosPromise<
  ResponseBase<Label, any>
>
