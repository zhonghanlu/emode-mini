import { AxiosPromise } from 'axios'
import { ResponseBase, RequestPage, ResponsePage } from '@/api/types.d'

/** 订单状态 */
export enum OrderStatusEnum {
  /** 待支付 */
  TO_PAID = 'to_paid',
  /** 已支付 */
  HAVE_PAID = 'have_paid',
  /** 支付过期 */
  EXPIRED_PAID = 'expired_paid',
  /** 支付失败 */
  ERROR_PAID = 'error_paid',
  /** 核销支付 */
  CONSUME_PAID = 'consume_paid',
  /** 退款申请中 */
  REFUND_APPLY = 'refund_apply',
  /** 退款成功 */
  REFUNDED = 'refunded',
  /** 退款失败 */
  REFUND_FAIL = 'refund_fail',
}

/** 订单 */
export declare interface Order {
  /** 主键id */
  id: number
  /** 订单创建时间 */
  orderCreateTime: string
  /** 订单总金额 */
  orderPrice: number
  /** 订单优惠价格 */
  orderReducedPrice: number
  /** 订单实际支付价格 */
  orderActualPrice: number
  /** 订单商品名称 */
  orderProductName: string
  /** 订单核销人 */
  orderConsume: string
  /** 订单状态:可用值:to_paid,have_paid,expired_paid,error_paid,consume_paid */
  orderStatus: OrderStatusEnum
  /** 订单人手机号 */
  orderPhone: string
  /** 被核销人（此处指学生） */
  orderConsumedId: number
  /** 学生姓名 */
  orderConsumedName: string
  /** 支付号 */
  payNo: string
}

/** 订单列表分页入参 */
export declare interface OrderPageListReq extends RequestPage {
  /** 订单商品名称 */
  orderProductName?: string
  /** 订单核销人 */
  orderConsumed?: string
  /** 订单人手机号 */
  orderPhone?: string
  /** 学生姓名 */
  orderConsumedName?: string
  /** 订单状态 */
  orderStatus?: OrderStatusEnum
}

/** 订单列表分页入参 */
export declare type OrderPageListRes = ResponsePage<Order>

/** 订单列表分页 */
export declare const getOrderPageListApi: (
  params: OrderPageListReq
) => AxiosPromise<ResponseBase<OrderPageListRes, any>>

/** 订单新增入参 */
export declare type AddOrderReq = Omit<Order, 'id'>

/** 订单新增 */
export declare const addOrderApi: (
  params: addOrderReq
) => AxiosPromise<ResponseBase<object, any>>

/** 订单修改入参 */
export declare type UpdateOrderReq = Order

/** 订单修改 */
export declare const updateOrderApi: (
  params: UpdateOrderReq
) => AxiosPromise<ResponseBase<object, any>>

/** 删除订单入参 */
export declare type DeleteOrderReq = Pick<Order, 'id'>

/** 删除订单 */
export declare const deleteOrderApi: (
  params: DeleteOrderReq
) => AxiosPromise<ResponseBase<object, any>>

/** 订单详情入参 */
export declare type OrderDetailReq = Pick<Order, 'id'>

/** 订单详情出参 */
export declare type OrderDetailRes = Order

/** 订单详情 */
export declare const getOrderDetailApi: (
  params: OrderDetailReq
) => AxiosPromise<ResponseBase<Order, any>>

export declare interface SimpleRefundReq {
  /** 订单id */
  id: number
  /** 支付号 */
  payNo: string
  /** 退款金额 */
  refundPrice: number
}

export declare const simpleRefundOrderApi: (
  params: SimpleRefundReq
) => AxiosPromise<ResponseBase<object, any>>
