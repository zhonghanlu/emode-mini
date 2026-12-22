import { requestGet, requestPost } from '@/utils/request'
import {
  OrderPageListReq,
  OrderPageListRes,
  AddOrderReq,
  UpdateOrderReq,
  DeleteOrderReq,
  OrderDetailReq,
  OrderDetailRes,
  SimpleRefundReq,
} from './order.d'
import { dynamicPathParams } from '@/utils/apiPath'

// 订单列表分页
export const getOrderPageListApi = (params: OrderPageListReq) =>
  requestGet<OrderPageListReq, OrderPageListRes>('/bm-order/page', params)

// 订单新增
export const addOrderApi = (params: AddOrderReq) =>
  requestPost<AddOrderReq, object>('/bm-order/add', params)

// 订单修改
export const updateOrderApi = (params: UpdateOrderReq) =>
  requestPost<UpdateOrderReq, object>('/bm-order/update', params)

// 删除订单
export const deleteOrderApi = (params: DeleteOrderReq) =>
  requestPost<object, object, DeleteOrderReq>('/bm-order/del', {}, {}, params)

// 订单详情
export const getOrderDetailApi = (params: OrderDetailReq) => {
  const [path, newParams] = dynamicPathParams<OrderDetailReq>(
    '/bm-order/detail/',
    ['id'],
    params
  )
  return requestGet<OrderDetailReq, OrderDetailRes>(path, newParams)
}

// 订单退款
export const simpleRefundOrderApi = (params: SimpleRefundReq) =>
  requestPost<SimpleRefundReq, object>('/bm-order/simple-refund', params)
