import { AxiosPromise } from 'axios'
import { ResponseBase, RequestPage, ResponsePage } from '@/api/types.d'
import { OrderStatusEnum } from '@/api/sale/order/order.d'
import { IntentionTimeEnum } from '@/utils/constants'

/** 补单 */
export declare interface PatchOrder {
  /** 主键id */
  id: number
  /** 补单时间 */
  patchCreateTime: string
  /** 补单总计价格 */
  patchPrice: number
  /** 补单优惠价格 */
  patchReducedPrice: number
  /** 补单实际价格 */
  patchActualPrice: number
  /** 补单商品名称 */
  patchProductName: string
  /** 补单核销人 */
  patchConsume: string
  /** 补单人手机号 */
  patchPhone: string
  /** 补单状态:可用值:to_paid,have_paid,expired_paid,error_paid,consume_paid */
  patchStatus: OrderStatusEnum
  /** 补单操作人id */
  patchHandlerId: number
  /** 补单操作人姓名 */
  patchHandlerName: string
}

/** 补单列表分页入参 */
export declare interface PatchOrderPageListReq extends RequestPage {
  /** 补单商品名称 */
  patchProductName?: string
  /** 补单核销人 */
  patchConsume?: string
  /** 补单人手机号 */
  patchPhone?: string
  /** 补单状态:可用值:to_paid,have_paid,expired_paid,error_paid,consume_paid */
  patchStatus?: OrderStatusEnum
  /** 补单操作人姓名 */
  patchHandlerName?: string
}

/** 补单列表分页入参 */
export declare type PatchOrderPageListRes = ResponsePage<PatchOrder>

/** 补单列表分页 */
export declare const getPatchOrderPageListApi: (
  params: PatchOrderPageListReq
) => AxiosPromise<ResponseBase<PatchOrderPageListRes, any>>

/** 补单新增入参 */
export declare interface AddPatchOrderReq {
  /** 补单商品 id */
  productId?: number
  /** 补单家长 id */
  patriarchId?: number
  /** 补单学生 id */
  studentId?: number
  /** 意向上课时间 */
  intentionCurTime: IntentionTimeEnum
}

/** 补单新增 */
export declare const addPatchOrderApi: (
  params: addPatchOrderReq
) => AxiosPromise<ResponseBase<object, any>>

/** 补单修改入参 */
export declare type UpdatePatchOrderReq = PatchOrder

/** 补单修改 */
export declare const updatePatchOrderApi: (
  params: UpdatePatchOrderReq
) => AxiosPromise<ResponseBase<object, any>>

/** 删除补单入参 */
export declare type DeletePatchOrderReq = Pick<PatchOrder, 'id'>

/** 删除补单 */
export declare const deletePatchOrderApi: (
  params: DeletePatchOrderReq
) => AxiosPromise<ResponseBase<object, any>>

/** 补单详情入参 */
export declare type PatchOrderDetailReq = Pick<PatchOrder, 'id'>

/** 补单详情出参 */
export declare type PatchOrderDetailRes = PatchOrder

/** 补单详情 */
export declare const getPatchOrderDetailApi: (
  params: PatchOrderDetailReq
) => AxiosPromise<ResponseBase<PatchOrder, any>>
