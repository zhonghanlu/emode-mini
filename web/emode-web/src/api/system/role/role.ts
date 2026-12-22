import { requestGet, requestPost } from '@/utils/request'
import {
  RolePageListRes,
  RolePageListRep,
  AddRoleRes,
  UpdateRoleRes,
  DeleteRoleRes,
  RoleDetailRes,
  RoleDetailRep,
  RoleAllRep,
} from './role.d'
import { dynamicPathParams } from '~/src/utils/apiPath'

// 权限分页
export const getRolePageListApi = (params: RolePageListRes) =>
  requestGet<RolePageListRes, RolePageListRep>('/sys-role/page', params)

// 新增角色
export const addRoleApi = (params: AddRoleRes) =>
  requestPost<AddRoleRes, object>('/sys-role/add', params)

// 修改角色
export const updateRoleApi = (params: UpdateRoleRes) =>
  requestPost<UpdateRoleRes, object>('/sys-role/update', params)

// 删除角色
export const deleteRoleApi = (params: DeleteRoleRes) =>
  requestPost<object, object, DeleteRoleRes>('/sys-role/del', {}, {}, params)

// 角色详情
export const getRoleDetailApi = (params: RoleDetailRes) => {
  const [path, newParams] = dynamicPathParams<RoleDetailRes>(
    '/sys-role/detail/',
    ['id'],
    params
  )
  return requestGet<RoleDetailRes, RoleDetailRep>(path, newParams)
}

// 全部角色
export const getRoleAllApi = () =>
  requestGet<object, RoleAllRep>('/sys-role/all', {})
