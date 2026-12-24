import { AxiosPromise } from 'axios'
import { ResponseBase, YesOrNoEnum } from '@/api/types.d'

/** 用户类型 */
export enum UserTypeEnum {
  /** 小程序 */
  MINI = 'mini',
  /** 管理端 */
  MANAGER = 'manager',
  /** 电脑端 */
  PC = 'pc',
}

/** 设备类型 */
export enum DeviceByEnum {
  /** 小程序 */
  MINI_APP = 'mini_app',
  /** 电脑端 */
  PC = 'pc',
  /** 其他 */
  OTHER = 'other',
}

/** 登录入参 */
export declare interface AuthLoginReq {
  /** 账户名 */
  username: string
  /** 密码 */
  password: string
  /** 验证码uuid，验证码若关闭，可不传 */
  uuid: string
  /** 验证码 */
  code: string
  /** 用户类型小程序:mini,管理端：manager，电脑端：pc */
  userType?: UserTypeEnum
  /** 设备类型，pc,mini_app,other */
  deviceBy?: DeviceByEnum
}

/** 登录出参 */
export declare interface AuthLoginRes {
  /** token */
  token: string
  /** 是否需要修改初始密码 */
  passwordChangeRequired?: YesOrNoEnum
}

/** 登录方法 */
export declare const loginApi: (
  params: AuthLoginReq
) => AxiosPromise<ResponseBase<AuthLoginRes, any>>

/** 退出登录 */
export declare const logoutApi: () => AxiosPromise<ResponseBase<object, any>>

/** 获取验证码是否开启 */
export declare const getCaptchaEnableApi: () => AxiosPromise<
  ResponseBase<boolean, any>
>

/** 生成验证码出参 */
export declare interface CaptchaImageRes {
  /** 验证码唯一uuid */
  uuid: string
  /** 验证码 */
  base64: string
  /** 验证码是否开启 */
  captchaOnOff: boolean
}

/** 生成验证码 */
export declare const getCaptchaImageApi: () => AxiosPromise<
  ResponseBase<CaptchaImageRes, any>
>

/** 性别 */
export enum SexEnum {
  /** 男 */
  MALE = 'male',
  /** 女 */
  FEMALE = 'female',
  /** 其他 */
  UNKNOWN = 'unknown',
}

/** 用户基本信息 */
export declare interface UserDetail {
  /** 用户表主键 */
  id: number
  /** 用户名 */
  username: string
  /** 昵称 */
  nickname: string
  /** 性别 */
  sex: SexEnum
  /** 头像 */
  avatarUrl: string
  /** 手机号 */
  phone: string
  /** 用户类型 */
  userType: UserTypeEnum
  /** 角色权限 */
  roleList: string[]
  /** 菜单权限 */
  permissionList: string[]
  /** 是否需要修改初始密码 */
  passwordChangeRequired?: YesOrNoEnum
}

/** 用户基本信息出参 */
export declare type UserDetailBaseRes = UserDetail

/** 获取用户基本信息 */
export declare const getUserDetailBaseApi: () => AxiosPromise<
  ResponseBase<UserDetailBaseRes, any>
>

/** 菜单类型 */
export enum MenuTypeEnum {
  /** 按钮 */
  Button = 'Button',
  /** 菜单 */
  Menu = 'Menu',
  /** 目录 */
  Directory = 'Directory',
}

/** 菜单信息 */
export declare interface MenuInfo {
  /** 主键id */
  id: number
  /** 父级id */
  parentId: number
  /** 子路由 */
  children: MenuInfo[]
  /** 菜单名 */
  menuName: string
  /** 授权(多个用逗号分隔，如：sys:user:list,sys:user:save) */
  permissions: string[]
  /** 按钮类型：按钮、菜单:可用值:Button,Menu,Directory */
  menuType: MenuTypeEnum
  /** 图标 */
  icon: string
  /** 排序 */
  sort: number
  /** 菜单地址 */
  menuUrl?: string
}

/** 获取用户基本路由信息出参 */
export declare type UserDetailMenuRep = MenuInfo[]
