import { AxiosPromise } from 'axios'
import { ResponseBase, RequestPage, ResponsePage } from '@/api/types.d'

/** 菜单类型 */
export enum MenuTypeEnum {
  /** 按钮 */
  Button = 'Button',
  /** 菜单 */
  Menu = 'Menu',
  /** 目录 */
  Directory = 'Directory',
}

/** 权限 */
export declare interface Permission {
  /** 主键id */
  id: number
  /** 父级id */
  parentId: number
  /** 子菜单 */
  children?: Permission[]
  /** 菜单名称 */
  menuName: string
  /** 菜单path */
  menuPath: string
  /** 菜单menu */
  menuUrl: string
  /** 授权(多个用逗号分隔，如：sys:user:list,sys:user:save) */
  permissions: string
  /** 类型：目录、按钮、菜单,可用值:Button,Menu,Directory */
  menuType: MenuTypeEnum
  /** 图标 */
  icon: string
  /** 排序 */
  sort: number
}

/** 权限分页入参 */
export declare interface PermissionPageListRes extends RequestPage {
  /** 菜单名 */
  menuName?: string
  /** 菜单path */
  menuPath?: string
  /** 菜单url */
  menuUrl?: string
  /** 授权(多个用逗号分隔，如：sys:user:list,sys:user:save) */
  permissions?: string
  /** 类型：目录、按钮、菜单,可用值:Button,Menu,Directory */
  menuType?: MenuTypeEnum
}

/** 权限分页出参 */
export declare type PermissionPageListRep = ResponsePage<Permission>

/** 权限分页 */
export declare const getPermissionPageListApi: (
  params: PermissionPageListRes
) => AxiosPromise<ResponseBase<PermissionPageListRep, any>>

/** 全部权限出参 */
export declare type PermissionAllRep = Permission[]

/** 全部权限 */
export declare const getPermissionAllApi: () => AxiosPromise<
  ResponseBase<PermissionAllRep, any>
>

/** 新增权限入参 */
export declare type AddPermissionRes = Omit<Permission, 'id'>

/** 新增权限 */
export declare const addPermissionApi: (
  params: AddPermissionRes
) => AxiosPromise<ResponseBase<object, any>>

/** 修改权限入参 */
export declare type UpdatePermissionRes = Permission

/** 修改权限 */
export declare const updatePermissionApi: (
  params: EditPermissionRes
) => AxiosPromise<ResponseBase<object, any>>

/** 删除权限入参 */
export declare type DeletePermissionRes = Pick<Permission, 'id'>

/** 权限详情入参 */
export declare interface PermissionDetailRes {
  /** 主键 */
  id?: number
}

/** 权限详情出参 */
export declare type PermissionDetailRep = Permission

/** 权限详情 */
export declare const getPermissionDetailApi: (
  params: PermissionDetailRes
) => AxiosPromise<ResponseBase<PermissionDetailRep, any>>
