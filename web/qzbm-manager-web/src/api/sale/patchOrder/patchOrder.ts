import { requestGet, requestPost } from '@/utils/request'
import {
  PatchOrderPageListReq,
  PatchOrderPageListRes,
  AddPatchOrderReq,
  UpdatePatchOrderReq,
  DeletePatchOrderReq,
  PatchOrderDetailReq,
  PatchOrderDetailRes,
} from './patchOrder.d'
import { dynamicPathParams } from '@/utils/apiPath'

// 补单列表分页
export const getPatchOrderPageListApi = (params: PatchOrderPageListReq) =>
  requestGet<PatchOrderPageListReq, PatchOrderPageListRes>(
    '/bm-patch-order/page',
    params
  )

// 补单新增
export const addPatchOrderApi = (params: AddPatchOrderReq) =>
  requestPost<AddPatchOrderReq, object>('/bm-patch-order/add', params)

// 补单修改
export const updatePatchOrderApi = (params: UpdatePatchOrderReq) =>
  requestPost<UpdatePatchOrderReq, object>('/bm-patch-order/update', params)

// 删除补单
export const deletePatchOrderApi = (params: DeletePatchOrderReq) =>
  requestPost<object, object, DeletePatchOrderReq>(
    '/bm-patch-order/del',
    {},
    {},
    params
  )

// 补单详情
export const getPatchOrderDetailApi = (params: PatchOrderDetailReq) => {
  const [path, newParams] = dynamicPathParams<PatchOrderDetailReq>(
    '/bm-patch-order/detail/',
    ['id'],
    params
  )
  return requestGet<PatchOrderDetailReq, PatchOrderDetailRes>(path, newParams)
}
