import { AxiosPromise } from 'axios'
import {
  ResponseBase,
  RequestPage,
  ResponsePage,
} from '@/api/types.d'

/** 分页查询入参 */
export declare interface ${className}PageListRes extends RequestPage {
<#list queryColumns as col>
  /** ${col.columnComment} */
  ${col.propertyName}?: ${col.tsType}
</#list>
}

/** ${functionName} */
export declare interface ${className} {
  /** ${pkColumn.columnComment} */
  ${pkColumn.propertyName}: ${pkColumn.tsType}
<#list columns as col>
  /** ${col.columnComment} */
  ${col.propertyName}<#if col.nullable>?</#if>: ${col.tsType}
</#list>
  /** 创建时间 */
  createTime?: string
}

export declare type ${className}PageListRep = ResponsePage<${className}>

export declare const get${className}PageApi: (
  params: ${className}PageListRes
) => AxiosPromise<ResponseBase<${className}PageListRep, any>>

export declare type Add${className}Res = Omit<
  ${className},
  '${pkColumn.propertyName}' | 'createTime'
>

export declare const add${className}Api: (
  params: Add${className}Res
) => AxiosPromise<ResponseBase<object, any>>

export declare type Update${className}Res = Omit<${className}, 'createTime'>

export declare const update${className}Api: (
  params: Update${className}Res
) => AxiosPromise<ResponseBase<object, any>>

export declare interface Delete${className}Res {
  id: number
}

export declare const delete${className}Api: (
  params: Delete${className}Res
) => AxiosPromise<ResponseBase<object, any>>

export declare interface ${className}DetailRes {
  id: number
}

export declare const get${className}DetailApi: (
  params: ${className}DetailRes
) => AxiosPromise<ResponseBase<${className}, any>>
