import { AxiosPromise } from 'axios'
import { ResponseBase, RequestPage } from '@/api/types.d'
import { OrderStatusEnum } from '../../sale/order/order.d'

export enum TradeStateEnum {
  /** 支付成功 */
  SUCCESS = 'SUCCESS',
  /** 转入退款 */
  REFUND = 'REFUND',
  /** 已撤销 */
  REVOKED = 'REVOKED',
}

export declare interface BillReq extends RequestPage {
  startTime?: string
  endTime?: string
}

export declare interface OrderBill {
  /*系统交易号 */
  id: string

  /*微信订单号 */
  payNo: string

  /*交易时间 */
  orderCreateTime: string

  /*订单总金额 */
  orderPrice: number

  /*实际支付金额 */
  orderActualPrice: number

  /*订单商品 */
  orderProductName: string

  /*订单状态:可用值:to_paid,have_paid,expired_paid,error_paid,consume_paid,refund_apply,refunded,refund_fail */
  orderStatus: OrderStatusEnum

  /*订单手机号 */
  orderPhone: string
}

export declare interface WxBill {
  /*交易时间 */
  tradeTime: string

  /*微信订单号 */
  transactionId: string

  /*商户订单号 */
  outTradeNo: string

  /*交易状态 */
  tradeState: TradeStateEnum

  /*商品名称 */
  productName: string

  /*订单金额 */
  totalAmount: string

  /*退款金额 */
  refundAmount: string
}

export declare interface BillRes {
  /*订单账单 */
  bmOrderBillVoList: OrderBill[]

  /*微信账单 */
  bmWxBillVoList: WxBill[]
}

export declare const getBillApi: () => AxiosPromise<ResponseBase<BillRes, any>>
