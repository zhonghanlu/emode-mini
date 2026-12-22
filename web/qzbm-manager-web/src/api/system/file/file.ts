import { requestGet, requestPost } from '@/utils/request'
import {
  UploadFileFormData,
  FilePageListRes,
  FilePageListRep,
  deleteFileRes,
} from './file.d'
import { dynamicPathParams } from '@/utils/apiPath'

// 单业务文件上传-同名覆盖
export const uploadSingleMfBusinessApi = (file: File) => {
  const uploadFileFormData = new FormData() as UploadFileFormData
  uploadFileFormData.append('file', file)
  return requestPost<UploadFileFormData, number>(
    '/sys-file/upload-single-mf-business',
    uploadFileFormData,
    { headers: { 'Content-Type': 'multipart/form-data' } }
  )
}

// 业务文件列表
export const getFilePageListApi = (params: FilePageListRes) =>
  requestGet<FilePageListRes, FilePageListRep>('/sys-file/page', params)

// 角色详情
export const deleteFileApi = (params: deleteFileRes) => {
  const [path, newParams] = dynamicPathParams<deleteFileRes>(
    '/sys-file/del/',
    ['id'],
    params
  )
  return requestGet<deleteFileRes, object>(path, newParams)
}
