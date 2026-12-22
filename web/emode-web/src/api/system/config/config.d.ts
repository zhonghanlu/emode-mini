import { AxiosPromise } from 'axios'
import {
  ResponseBase,
  RequestPage,
  ResponsePage,
  YesOrNoEnum,
} from '@/api/types.d'

/** 参数列表分页入参 */
export declare interface ConfigPageListRes extends RequestPage {
  /** 配置名称 */
  configName?: string
  /** 配置key */
  configKey?: string
  /** 状态 yes no */
  configStatus?: YesOrNoEnum
}

/** 参数配置 */
export declare interface Config {
  /** 主键id */
  id: number
  /** 配置名称 */
  configName: string
  /** 配置key */
  configKey: string
  /** 配置实际值 */
  configValue: string
  /** 状态 yes no */
  configStatus: YesOrNoEnum
}

/** 参数列表分页入参 */
export declare type ConfigPageListRep = ResponsePage<Config>

/** 参数列表分页 */
export declare const getConfigPageListApi: (
  params: ConfigPageListRes
) => AxiosPromise<ResponseBase<ConfigPageListRep, any>>

/** 参数新增入参 */
export declare type AddConfigRes = Omit<Config, 'id'>

/** 参数新增 */
export declare const addConfigApi: (
  params: addConfigRes
) => AxiosPromise<ResponseBase<object, any>>

/** 参数修改入参 */
export declare type UpdateConfigRes = Config

/** 参数修改 */
export declare const updateConfigApi: (
  params: UpdateConfigRes
) => AxiosPromise<ResponseBase<object, any>>

/** 删除参数入参 */
export declare type DeleteConfigRes = Pick<Config, 'id'>

/** 删除参数 */
export declare const deleteConfigApi: (
  params: DeleteConfigRes
) => AxiosPromise<ResponseBase<object, any>>

/** 参数详情入参 */
export declare type ConfigDetailRes = Pick<Config, 'id'>

/** 参数详情出参 */
export declare type ConfigDetailRep = Config

/** 参数详情 */
export declare const getConfigDetailApi: (
  params: ConfigDetailRes
) => AxiosPromise<ResponseBase<Config, any>>
