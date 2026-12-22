import { requestGet, requestPost } from '@/utils/request'
import {
  HandlerClassPageListReq,
  HandlerClassPageListRes,
  PlacementClassReq,
  PlacementClassRes,
  PlacementConfirmedClassReq,
  HandlerClassDetailReq,
  HandlerClassDetailRes,
} from './handlerClass.d'
import { dynamicPathParams } from '@/utils/apiPath'

// 教室分页
export const getHandlerClassPageListApi = (params: HandlerClassPageListReq) =>
  requestGet<HandlerClassPageListReq, HandlerClassPageListRes>(
    '/bm-handler-class/page',
    params
  )

// 一键分班
export const placementClassApi = (params: PlacementClassReq) =>
  requestPost<PlacementClassReq, PlacementClassRes>(
    '/bm-handler-class/placement-class',
    params
  )

// 确认分班
export const placementConfirmedClassApi = (
  params: PlacementConfirmedClassReq
) =>
  requestPost<PlacementConfirmedClassReq, object>(
    '/bm-handler-class/placement-confirmed-class',
    params
  )

// 待分班详情
export const getHandlerClassDetailApi = (params: HandlerClassDetailReq) => {
  const [path, newParams] = dynamicPathParams<HandlerClassDetailReq>(
    '/bm-handler-class/detail/',
    ['id'],
    params
  )
  return requestGet<HandlerClassDetailReq, HandlerClassDetailRes>(
    path,
    newParams
  )
}
