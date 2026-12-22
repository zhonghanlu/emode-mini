import { requestGet, requestPost } from '@/utils/request'
import {
  LabelPageListReq,
  LabelPageListRes,
  AddLabelReq,
  UpdateLabelReq,
  DeleteLabelReq,
  LabelDetailReq,
  LabelDetailRes,
} from './label.d'
import { dynamicPathParams } from '@/utils/apiPath'

// 标签列表分页
export const getLabelPageListApi = (params: LabelPageListReq) =>
  requestGet<LabelPageListReq, LabelPageListRes>('/bm-oj-label/page', params)

// 标签新增
export const addLabelApi = (params: AddLabelReq) =>
  requestPost<AddLabelReq, object>('/bm-oj-label/add', params)

// 标签修改
export const updateLabelApi = (params: UpdateLabelReq) =>
  requestPost<UpdateLabelReq, object>('/bm-oj-label/update', params)

// 删除标签
export const deleteLabelApi = (params: DeleteLabelReq) => {
  const [path, newParams] = dynamicPathParams<DeleteLabelReq>(
    '/bm-oj-label/del/',
    ['id'],
    params
  )
  return requestGet<DeleteLabelReq, object>(path, newParams)
}

// 标签详情
export const getLabelDetailApi = (params: LabelDetailReq) => {
  const [path, newParams] = dynamicPathParams<LabelDetailReq>(
    '/bm-oj-label/detail/',
    ['id'],
    params
  )
  return requestGet<LabelDetailReq, LabelDetailRes>(path, newParams)
}
