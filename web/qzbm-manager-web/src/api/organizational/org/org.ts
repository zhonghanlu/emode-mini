import { requestGet, requestPost } from '@/utils/request'
import {
  OrgPageListReq,
  OrgPageListRes,
  AddOrgReq,
  UpdateOrgReq,
  DeleteOrgReq,
  OrgDetailReq,
  OrgDetailRes,
} from './org.d'
import { dynamicPathParams } from '@/utils/apiPath'

// 机构分页
export const getOrgPageListApi = (params: OrgPageListReq) =>
  requestGet<OrgPageListReq, OrgPageListRes>('/bm-org/page', params)

// 新增机构
export const addOrgApi = (params: AddOrgReq) =>
  requestPost<AddOrgReq, object>('/bm-org/add', params)

// 修改机构
export const updateOrgApi = (params: UpdateOrgReq) =>
  requestPost<UpdateOrgReq, object>('/bm-org/update', params)

// 删除机构
export const deleteOrgApi = (params: DeleteOrgReq) =>
  requestPost<object, object, DeleteOrgReq>('/bm-org/del', {}, {}, params)

// 机构详情
export const getOrgDetailApi = (params: OrgDetailReq) => {
  const [path, newParams] = dynamicPathParams<OrgDetailReq>(
    '/bm-org/detail/',
    ['id'],
    params
  )
  return requestGet<OrgDetailReq, OrgDetailRes>(path, newParams)
}
