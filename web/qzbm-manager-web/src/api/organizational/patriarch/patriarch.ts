import { requestGet, requestPost } from '@/utils/request'
import {
  PatriarchPageListReq,
  PatriarchPageListRes,
  AddPatriarchReq,
  UpdatePatriarchReq,
  DeletePatriarchReq,
  PatriarchDetailReq,
  PatriarchDetailRes,
  PatriarchChildrenDetailReq,
  PatriarchChildrenDetailRes,
  PatriarchInfoPullReq,
  PatriarchInfoPullRes,
} from './patriarch.d'
import { dynamicPathParams } from '@/utils/apiPath'

// 家长分页
export const getPatriarchPageListApi = (params: PatriarchPageListReq) =>
  requestGet<PatriarchPageListReq, PatriarchPageListRes>(
    '/bm-patriarch/page',
    params
  )

// 新增家长
export const addPatriarchApi = (params: AddPatriarchReq) =>
  requestPost<AddPatriarchReq, object>('/bm-patriarch/add', params)

// 修改家长
export const updatePatriarchApi = (params: UpdatePatriarchReq) =>
  requestPost<UpdatePatriarchReq, object>('/bm-patriarch/update', params)

// 删除家长
export const deletePatriarchApi = (params: DeletePatriarchReq) =>
  requestPost<object, object, DeletePatriarchReq>(
    '/bm-patriarch/del',
    {},
    {},
    params
  )

// 家长详情
export const getPatriarchDetailApi = (params: PatriarchDetailReq) => {
  const [path, newParams] = dynamicPathParams<PatriarchDetailReq>(
    '/bm-patriarch/detail/',
    ['id'],
    params
  )
  return requestGet<PatriarchDetailReq, PatriarchDetailRes>(path, newParams)
}

// 家长关联的孩子信息
export const getPatriarchChildrenDetailApi = (params: PatriarchDetailReq) => {
  const [path, newParams] = dynamicPathParams<PatriarchDetailReq>(
    '/bm-patriarch/detail-relation-stu/',
    ['id'],
    params
  )
  return requestGet<PatriarchChildrenDetailReq, PatriarchChildrenDetailRes>(
    path,
    newParams
  )
}

// 家长信息下拉
export const getPatriarchInfoPullApi = (params: PatriarchInfoPullReq) => {
  return requestGet<PatriarchInfoPullReq, PatriarchInfoPullRes>(
    '/bm-patriarch/info-pull',
    params
  )
}
