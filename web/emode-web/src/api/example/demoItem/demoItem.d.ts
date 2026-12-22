import { AxiosPromise } from 'axios'
import {
  ResponseBase,
  RequestPage,
  ResponsePage,
  YesOrNoEnum,
} from '@/api/types.d'

/** 分页查询入参 */
export declare interface DemoItemPageListRes extends RequestPage {
  /** 名称（模糊） */
  name?: string
  /** 编码（模糊） */
  code?: string
  /** 状态 */
  status?: YesOrNoEnum
}

/** CRUD 模板示例 */
export declare interface DemoItem {
  /** 主键id */
  id: number
  /** 名称 */
  name: string
  /** 编码 */
  code: string
  /** 状态 */
  status: YesOrNoEnum
  /** 排序 */
  sort?: number
  /** 备注 */
  remark?: string
  /** 创建时间 */
  createTime?: string
}

export declare type DemoItemPageListRep = ResponsePage<DemoItem>

export declare const getDemoItemPageApi: (
  params: DemoItemPageListRes
) => AxiosPromise<ResponseBase<DemoItemPageListRep, any>>

export declare type AddDemoItemRes = Omit<DemoItem, 'id' | 'createTime'>

export declare const addDemoItemApi: (
  params: AddDemoItemRes
) => AxiosPromise<ResponseBase<object, any>>

export declare type UpdateDemoItemRes = Omit<DemoItem, 'createTime'>

export declare const updateDemoItemApi: (
  params: UpdateDemoItemRes
) => AxiosPromise<ResponseBase<object, any>>

export declare type DeleteDemoItemRes = Pick<DemoItem, 'id'>

export declare const deleteDemoItemApi: (
  params: DeleteDemoItemRes
) => AxiosPromise<ResponseBase<object, any>>

export declare type DemoItemDetailRes = Pick<DemoItem, 'id'>

export declare const getDemoItemDetailApi: (
  params: DemoItemDetailRes
) => AxiosPromise<ResponseBase<DemoItem, any>>
