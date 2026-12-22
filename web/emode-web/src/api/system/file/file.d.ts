import { AxiosPromise } from 'axios'
import { ResponseBase, RequestPage, ResponsePage } from '@/api/types.d'

/** 上传文件入参 */
export declare interface UploadFileFormData extends FormData {
  file: File
}

/** 上传文件 */
export declare const uploadSingleMfBusinessApi: (
  file: File
) => AxiosPromise<ResponseBase<number, any>>

/** 文件存储端 */
export enum FileDeviceByEnum {
  /** PC端 */
  PC = 'pc',
  /** 小程序 */
  MINI_APP = 'mini_app',
  /** 其他 */
  OTHER = 'other',
}

/** 业务文件列表入参 */
export declare interface FilePageListRes extends RequestPage {
  /** 文件名 */
  fileName?: string
  /** 文件存储路径 */
  fileUrl?: string
  /** 文件存储类型 */
  fileType?: string
  /** 文件存储端,可用值:pc,mini_app,other */
  fileDeviceBy?: FileDeviceByEnum
  /** 存储桶名称 */
  bucketName?: string
}

/** 文件信息 */
export declare interface FileItem {
  /** 主键id */
  id: number
  /** 文件名 */
  fileName: string
  /** 文件存储路径 */
  fileUrl: string
  /** 文件存储类型 */
  fileType: string
  /** 文件存储端,可用值:pc,mini_app,other */
  fileDeviceBy: FileDeviceByEnum
  /** 存储桶名称 */
  bucketName: string
}

/** 业务文件列表出参 */
export declare type FilePageListRep = ResponsePage<FileItem>

/** 业务文件列表 */
export declare const getFilePageListApi: (
  params: FilePageListRes
) => AxiosPromise<ResponseBase<FilePageListRep, any>>

/** 删除文件入参 */
export declare type deleteFileRes = Pick<FileItem, 'id'>

/** 删除文件 */
export declare const deleteFileApi: (
  params: deleteFileRes
) => AxiosPromise<ResponseBase<object, any>>
