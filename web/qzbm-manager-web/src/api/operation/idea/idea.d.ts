import { AxiosPromise } from 'axios'
import { ResponseBase, RequestPage, ResponsePage } from '@/api/types.d'

/** 意见箱类型 */
export enum IdeaTypeEnum {
  /** 系统 */
  SYSTEM = 'system',
  /** 课程 */
  COURSE = 'course',
  /** 老师 */
  TEACHER = 'teacher',
  /** 其他 */
  OTHER = 'other',
}

/** 意见箱 */
export declare interface Idea {
  /** 主键id */
  id: number
  /** 意见类型:可用值:system,course,teacher,other */
  ideaType: IdeaTypeEnum
  /** 意见内容 */
  ideaContent: string
}

/** 意见箱列表分页入参 */
export declare interface IdeaPageListReq extends RequestPage {
  /** 意见类型:可用值:system,course,teacher,other */
  ideaType?: IdeaTypeEnum
}

/** 意见箱列表分页入参 */
export declare type IdeaPageListRes = ResponsePage<Idea>

/** 意见箱列表分页 */
export declare const getIdeaPageListApi: (
  params: IdeaPageListReq
) => AxiosPromise<ResponseBase<IdeaPageListRes, any>>

/** 意见箱新增入参 */
export declare type AddIdeaReq = Omit<Idea, 'id'>

/** 意见箱新增 */
export declare const addIdeaApi: (
  params: addIdeaReq
) => AxiosPromise<ResponseBase<object, any>>

/** 意见箱修改入参 */
export declare type UpdateIdeaReq = Idea

/** 意见箱修改 */
export declare const updateIdeaApi: (
  params: UpdateIdeaReq
) => AxiosPromise<ResponseBase<object, any>>

/** 删除意见箱入参 */
export declare type DeleteIdeaReq = Pick<Idea, 'id'>

/** 删除意见箱 */
export declare const deleteIdeaApi: (
  params: DeleteIdeaReq
) => AxiosPromise<ResponseBase<object, any>>

/** 意见箱详情入参 */
export declare type IdeaDetailReq = Pick<Idea, 'id'>

/** 意见箱详情出参 */
export declare type IdeaDetailRes = Idea

/** 意见箱详情 */
export declare const getIdeaDetailApi: (
  params: IdeaDetailReq
) => AxiosPromise<ResponseBase<Idea, any>>
