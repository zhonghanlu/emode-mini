import { requestGet, requestPost } from '@/utils/request'
import {
  LackPageListReq,
  LackPageListRes,
  AddLackReq,
  UpdateLackReq,
  DeleteLackReq,
  LackDetailReq,
  LackDetailRes,
} from './lack.d'
import { dynamicPathParams } from '@/utils/apiPath'

// 缺课分页
export const getLackPageListApi = (params: LackPageListReq) =>
  requestGet<LackPageListReq, LackPageListRes>('/bm-lack-course/page', params)

// 新增缺课
export const addLackApi = (params: AddLackReq) =>
  requestPost<AddLackReq, object>('/bm-lack-course/add', params)

// 修改缺课
export const updateLackApi = (params: UpdateLackReq) =>
  requestPost<UpdateLackReq, object>('/bm-lack-course/update', params)

// 删除缺课
export const deleteLackApi = (params: DeleteLackReq) =>
  requestPost<object, object, DeleteLackReq>(
    '/bm-lack-course/del',
    {},
    {},
    params
  )

// 课程详情
export const getLackDetailApi = (params: LackDetailReq) => {
  const [path, newParams] = dynamicPathParams<LackDetailReq>(
    '/bm-lack-course/detail/',
    ['id'],
    params
  )
  return requestGet<LackDetailReq, LackDetailRes>(path, newParams)
}
