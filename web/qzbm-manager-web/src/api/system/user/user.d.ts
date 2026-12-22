import { AxiosPromise } from 'axios'
import { ResponseBase, RequestPage, ResponsePage } from '@/api/types.d'
import { UserDetail, SexEnum, UserTypeEnum } from '@/api/login/login.d'

/** 用户详情入参 */
export declare interface UserDetailRes {
  /** 主键 */
  id?: number
}

/** 用户详情出参 */
export declare type UserDetailRep = UserDetail

/** 获取用户信息 */
export declare const getUserDetailApi: (
  params: UserDetailRes
) => AxiosPromise<ResponseBase<UserDetailRep>>

/** 修改密码入参 */
export declare interface UpdatePasswordRes {
  /** 用户表主键 */
  id: number
  /** 旧密码 */
  oldPassword: string
  /** 新密码 */
  newPassword: string
  /** 确认新密码 */
  verifyPassword: string
}
/** 修改用户密码 */
export declare const updatePasswordApi: (
  params: UpdatePasswordRes
) => AxiosPromise<ResponseBase<object>>

export declare interface User {
  /** 用户表主键 */
  id: number
  /** 用户名 */
  username?: string
  /** 昵称 */
  nickname?: string
  /** 性别 */
  sex?: SexEnum
  /** 头像 */
  avatarId?: number
  /** 头像地址 */
  avatarUrl?: string
  /** 手机号 */
  phone?: string
  /** 用户类型 */
  userType?: UserTypeEnum
  /** 角色id集合 */
  roleList?: number[]
}

/** 修改用户信息入参 */
export declare type UpdateUserDetailRes = User

/** 修改用户信息 */
export declare const updateUserDetailApi: (
  params: UpdateUserDetailRes
) => AxiosPromise<ResponseBase<object, any>>

/** 用户分页入参 */
export declare interface UserPageListRes extends RequestPage {
  /** 用户名 */
  username?: string
  /** 用户类型 */
  userType?: UserTypeEnum
}

/** 用户分页出参 */
export declare type UserPageListRep = ResponsePage<User>

/** 用户分页 */
export declare const getUserPageListApi: (
  params: UserPageListRes
) => AxiosPromise<ResponseBase<UserPageListRep, any>>

/** 用户新增入参 */
export declare type AddUserRes = omit<User, 'id'>

/** 用户新增 */
export declare const addUserApi: (
  params: AddUserRes
) => AxiosPromise<ResponseBase<object, any>>

/** 用户修改入参 */
export declare type EditUserRes = User

/** 用户修改 */
export declare const editUserApi: (
  params: EditUserRes
) => AxiosPromise<ResponseBase<object, any>>

/** 用户角色关联入参 */
export declare interface RelateUserRoleRes {
  /** 用户id */
  id: number
  /** 角色id集合 */
  roleIdList: number[]
}

/** 用户角色关联 */
export declare const relateUserRoleApi: (
  params: RelateUserRoleRes
) => AxiosPromise<ResponseBase<object, any>>
