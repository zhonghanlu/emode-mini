import { AxiosPromise } from 'axios'
import { ResponseBase, RequestPage, ResponsePage } from '@/api/types.d'
import { Permission } from '@/api/system/permission/permission.d'

/** 角色分页入参 */
export declare interface RolePageListRes extends RequestPage {
  /** 角色名 */
  roleName?: string
  /** 角色码值 */
  roleCode?: string
}
/** 角色 */
export declare interface Role {
  /** 主键id */
  id: number
  /** 角色名 */
  roleName?: string
  /** 角色码值 */
  roleCode?: string
  /** 权限集合 */
  authPermissionVoList?: Permission[]
}

/** 角色分页出参 */
export declare type RolePageListRep = ResponsePage<Role>

/** 角色分页 */
export declare const getRolePageListApi: (
  params: RolePageListRes
) => AxiosPromise<ResponseBase<RolePageListRep, any>>

/** 新增角色入参 */
export declare interface AddRoleRes {
  /** 角色名 */
  roleName?: string
  /** 角色码值 */
  roleCode?: string
  /** 权限集合 */
  authPermissionIdList?: number[]
}

/** 新增角色*/
export declare const addRoleApi: (
  params: AddRoleRes
) => AxiosPromise<ResponseBase<object, any>>

/** 修改角色入参 */
export declare interface UpdateRoleRes extends AddRoleRes {
  /** 主键id */
  id: number
}

/** 修改角色 */
export declare const updateRoleApi: (
  params: UpdateRoleRes
) => AxiosPromise<ResponseBase<object, any>>

/** 删除角色入参 */
export declare type DeleteRoleRes = Pick<Role, 'id'>

/** 删除角色 */
export declare const deleteRoleApi: (
  params: DeleteRoleRes
) => AxiosPromise<ResponseBase<object, any>>

/** 角色详情入参 */
export declare type RoleDetailRes = Pick<Role, 'id'>

/** 角色详情出参 */
export declare type RoleDetailRep = Role

/** 角色详情 */
export declare const getRoleDetailApi: (
  params: RoleDetailRes
) => AxiosPromise<ResponseBase<Role, any>>

/** 全部角色出参 */
export declare type RoleAllRep = Role[]
