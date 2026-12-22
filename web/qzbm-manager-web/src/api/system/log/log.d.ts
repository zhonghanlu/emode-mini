import { AxiosPromise } from 'axios'
import {
  ResponseBase,
  RequestPage,
  ResponsePage,
  YesOrNoEnum,
} from '@/api/types.d'

export enum OptTypeEnum {
  LOGIN = 'login',
  LOGOUT = 'logout',
}
/** 登入登出日志分页入参 */
export declare interface LoginPageListRes extends RequestPage {
  /** 用户账户名 */
  username?: string
  /** 操作是否成功,可用值:yes,no */
  status?: YesOrNoEnum
  /** 操作类型，登入，登出,可用值:login,logout */
  optType?: OptTypeEnum
  /** 操作时间开始 */
  optTimeStart?: string
  /** 操作时间结束 */
  optTimeEnd?: string
}

/** 登入登出日志 */
export declare interface LoginItem {
  /** 主键id */
  id: number
  /** 用户账户名 */
  username: string
  /** 操作ip */
  optIp: string
  /** 操作地址 */
  optAddress: string
  /** 浏览器类型 */
  browser: string
  /** 操作系统 */
  systemOs: string
  /** 操作是否成功,可用值:yes,no */
  status: YesOrNoEnum
  /** 操作类型，登入，登出,可用值:login,logout */
  optType: OptTypeEnum
  /** 操作结果消息 */
  optMsg: string
  /** 操作时间 */
  optTime: string
}

/** 登入登出日志分页出参 */
export declare type LoginPageListRep = ResponsePage<LoginItem>

/** 登入登出日志分页入参 */
export declare const getLoginPageListApi: (
  params: LoginPageListRes
) => AxiosPromise<ResponseBase<LoginPageListRep, any>>

export enum OptMethodEnum {
  GET = 'GET',
  POST = 'POST',
}

/** 用户操作日志分页入参 */
export declare interface OptPageListRes extends RequestPage {
  /** 操作唯一id */
  requestId?: string
  /** 用户账户名 */
  username?: string
  /** 操作是否成功,可用值:yes,no */
  optStatus?: YesOrNoEnum
  /** 操作方法类型,可用值:GET,POST */
  optMethod?: OptMethodEnum
  /** 操作时间开始 */
  optTimeStart?: string
  /** 操作时间结束 */
  optTimeEnd?: string
}

/** 用户操作日志 */
export declare interface OptItem {
  /** 主键id */
  id: number
  /** 操作唯一id */
  requestId: string
  /** 用户账户名 */
  username: string
  /** 操作ip */
  optIp: string
  /** 操作地址 */
  optAddress: string
  /** 浏览器类型 */
  browser: string
  /** 操作系统 */
  systemOs: string
  /** 操作是否成功,可用值:yes,no */
  optStatus: YesOrNoEnum
  /** 操作方法类型,可用值:GET,POST */
  optMethod: OptMethodEnum
  /** 操作结果消息 */
  optMsg: string
  /** 操作时间 */
  optTime: string
  /** 请求地址 */
  optUrl: string
  /** 请求参数 */
  optBody?: string
}

/** 用户操作日志分页出参 */
export declare type OptPageListRep = ResponsePage<OptItem>

/** 用户操作日志分页 */
export declare const getOptPageListApi: (
  params: OptPageListRes
) => AxiosPromise<ResponseBase<OptPageListRep, any>>
