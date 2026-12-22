import { AxiosPromise } from 'axios'
import { ResponseBase, RequestPage, ResponsePage } from '@/api/types.d'

/** 数据库表分页入参 */
export declare interface GenTablePageListRes extends RequestPage {
  /** 表名（模糊） */
  tableName?: string
  /** 表注释（模糊） */
  tableComment?: string
}

/** 数据库表 */
export declare interface GenTable {
  /** 表名 */
  tableName: string
  /** 表注释 */
  tableComment?: string
  /** 存储引擎 */
  engine?: string
  /** 创建时间 */
  createTime?: string
  /** 更新时间 */
  updateTime?: string
}

export declare type GenTablePageListRep = ResponsePage<GenTable>

export declare const getGenTablePageApi: (
  params: GenTablePageListRes
) => AxiosPromise<ResponseBase<GenTablePageListRep, any>>

/** 表字段查询入参 */
export declare interface GenColumnListRes {
  tableName: string
}

/** 数据库表字段 */
export declare interface GenColumn {
  /** 字段名 */
  columnName: string
  /** 字段注释 */
  columnComment?: string
  /** 字段类型 */
  columnType?: string
  /** 数据类型 */
  dataType?: string
  /** 主键标识 */
  columnKey?: string
  /** 是否允许为空 */
  isNullable?: string
  /** 默认值 */
  columnDefault?: string
  /** 额外信息 */
  extra?: string
  /** 字段顺序 */
  ordinalPosition?: number
  /** 字符最大长度 */
  characterMaximumLength?: number
  /** 数值精度 */
  numericPrecision?: number
  /** 数值小数位 */
  numericScale?: number
}

export declare const getGenColumnListApi: (
  params: GenColumnListRes
) => AxiosPromise<ResponseBase<GenColumn[], any>>

/** 代码生成配置 */
export declare interface GenConfigReq {
  /** 表名 */
  tableName: string
  /** 模块名 */
  moduleName: string
  /** 业务名（小驼峰） */
  businessName: string
  /** 类名（大驼峰） */
  className?: string
  /** 领域层基础包名 */
  packageName?: string
  /** 权限前缀 */
  permissionPrefix?: string
  /** 接口路径 */
  apiPath?: string
  /** 作者 */
  author?: string
  /** 功能名称 */
  functionName?: string
}

/** 生成代码文件 */
export declare interface GenPreviewVo {
  /** 文件路径 */
  filePath: string
  /** 文件名称 */
  fileName: string
  /** 文件类型 */
  fileType: string
  /** 文件内容 */
  content: string
}

export declare const previewGenCodeApi: (
  params: GenConfigReq
) => AxiosPromise<ResponseBase<GenPreviewVo[], any>>

export declare const downloadGenCodeApi: (
  params: GenConfigReq
) => AxiosPromise<ResponseBase<Blob, any>>
