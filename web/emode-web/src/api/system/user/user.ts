import { requestGet, requestPost } from '@/utils/request'
import { dynamicPathParams } from '@/utils/apiPath'
import {
  UserDetailRes,
  UserDetailRep,
  UpdatePasswordRes,
  UpdateUserDetailRes,
  UserPageListRes,
  UserPageListRep,
  AddUserRes,
  EditUserRes,
  RelateUserRoleRes,
} from './user.d'

// 用户详情
export const getUserDetailApi = (params: UserDetailRes) => {
  const [path, newParams] = dynamicPathParams<UserDetailRes>(
    '/sys-user/user-detail-type/',
    ['id'],
    params
  )
  return requestGet<UserDetailRes, UserDetailRep>(path, newParams)
}

// 修改密码
export const updatePasswordApi = (params: UpdatePasswordRes) =>
  requestPost<UpdatePasswordRes, object>('/sys-user/update-password', params)

// 修改用户信息
export const updateUserDetailApi = (params: UpdateUserDetailRes) =>
  requestPost<UpdateUserDetailRes, object>('/sys-user/update', params)

// 用户分页
export const getUserPageListApi = (params: UserPageListRes) =>
  requestGet<UserPageListRes, UserPageListRep>('/sys-user/page', params)

// 用户新增
export const addUserApi = (params: AddUserRes) =>
  requestPost<AddUserRes, object>('/sys-user/add', params)

// 用户修改
export const editUserApi = (params: EditUserRes) =>
  requestPost<EditUserRes, object>('/sys-user/update', params)

// 用户角色关联
export const relateUserRoleApi = (params: RelateUserRoleRes) =>
  requestPost<RelateUserRoleRes, object>('/sys-user/user-role-relation', params)
