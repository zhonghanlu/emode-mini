import { requestGet, requestPost } from '@/utils/request'
import {
  GenTablePageListRes,
  GenTablePageListRep,
  GenColumnListRes,
  GenColumn,
  GenConfigReq,
  GenPreviewVo,
} from './gen.d'

// 数据库表分页
export const getGenTablePageApi = (params: GenTablePageListRes) =>
  requestGet<GenTablePageListRes, GenTablePageListRep>(
    '/sys-gen/table/page',
    params
  )

// 表字段列表
export const getGenColumnListApi = (params: GenColumnListRes) =>
  requestGet<GenColumnListRes, GenColumn[]>('/sys-gen/column/list', params)

// 预览生成代码
export const previewGenCodeApi = (params: GenConfigReq) =>
  requestPost<GenConfigReq, GenPreviewVo>('/sys-gen/preview', params)

// 下载生成代码
export const downloadGenCodeApi = (params: GenConfigReq) =>
  requestPost<GenConfigReq, Blob>('/sys-gen/download', params, {
    responseType: 'blob',
  })
