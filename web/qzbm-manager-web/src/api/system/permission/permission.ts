import { requestGet, requestPost } from '@/utils/request'
import { dynamicPathParams } from '@/utils/apiPath'
import {
  PermissionPageListRes,
  PermissionPageListRep,
  PermissionAllRep,
  AddPermissionRes,
  UpdatePermissionRes,
  DeletePermissionRes,
  PermissionDetailRes,
  PermissionDetailRep,
} from './permission.d'
import { AxiosRequestConfigWidthCustom } from '@/utils/request.d'

// 权限分页
export const getPermissionPageListApi = (params: PermissionPageListRes) =>
  requestGet<PermissionPageListRes, PermissionPageListRep>(
    '/sys-permission/page',
    params
  )

// 全部权限
export const getPermissionAllApi = () =>
  requestGet<object, PermissionAllRep>('/sys-permission/all', {})

// 新增权限
export const addPermissionApi = (params: AddPermissionRes) =>
  requestPost<AddPermissionRes, object>('/sys-permission/add', params)

// 修改权限
export const updatePermissionApi = (params: UpdatePermissionRes) =>
  requestPost<UpdatePermissionRes, object>('/sys-permission/update', params)

// 删除权限
export const deletePermissionApi = (params: DeletePermissionRes) =>
  requestPost<
    object,
    object,
    AxiosRequestConfigWidthCustom,
    DeletePermissionRes
  >('/sys-permission/del', {}, {}, params)

// 权限详情
export const getPermissionDetailApi = (params: PermissionDetailRes) => {
  const [path, newParams] = dynamicPathParams<PermissionDetailRes>(
    '/sys-permission/detail/',
    ['id'],
    params
  )
  return requestGet<PermissionDetailRes, PermissionDetailRep>(path, newParams)
}
