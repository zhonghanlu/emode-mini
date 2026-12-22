import type { AxiosRequestConfig, AxiosPromise } from 'axios'

import { ResponseBase } from '@/api/types.d'

/**
 * 自定义配置内容，会追加到axios的配置里面
 *
 * 注意：自定的属性必须以Custom结尾，用于和axios的配置区分开，不能重复
 */
export declare interface CustomRequestConfig {
  /** 是否使用完成的响应数据，默认值false: 不使用 */
  useWholeResponseCustom?: false
}

/** 带有定义配置内容的请求配置 */
export declare interface AxiosRequestConfigWidthCustom
  extends AxiosRequestConfig,
    CustomRequestConfig {}

/**
 * post请求
 * params: url 接口地址
 * params: data 接口参数
 * params: config 请求配置
 *
 * T：接口参数类型
 * R：响应数据类型
 * S：响应数据中的info（其他信息）数据类型
 */
export declare const requestPost: <T, R, S>(
  url: string,
  data: T,
  config?: CustomRequestConfig
) => AxiosPromise<ResponseBase<R, S>>

/**
 * get请求
 * params: url 接口地址
 * params: data 接口参数
 * params: config 请求配置
 *
 * T：接口参数类型
 * R：响应数据类型
 * S：响应数据中的info（其他信息）数据类型
 */
export declare const requestGet: <T, R, S>(
  url: string,
  params: T,
  config?: CustomRequestConfig
) => AxiosPromise<ResponseBase<R, S>>
