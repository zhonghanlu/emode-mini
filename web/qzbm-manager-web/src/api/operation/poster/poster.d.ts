import { AxiosPromise } from 'axios'
import { ResponseBase, RequestPage, ResponsePage } from '@/api/types.d'

/** 海报类型 */
export enum PosterTypeEnum {
  /** 线下首页推荐海报 */
  OFFLINE_RECOMMENDED = 'offline_recommended',
  /** 线下运营宣传 */
  OFFLINE_OPERATE = 'offline_operate',
  /** 小程序首页 */
  MINI_HOME_PAGE = 'mini_home_page',
  /** 小程序课程 */
  MINI_COURSE_PAGE = 'mini_course_page',
  /** 家校一体推广 */
  MINI_EDU_PAGE = 'mini_edu_page',
  /** 弹窗海报 */
  UP_WINDOW = 'up_window',
  /** 其他 */
  OTHER = 'other',
}

/** 海报状态 */
export enum PosterStatusEnum {
  /** 使用 */
  YES = 'yes',
  /** 未使用 */
  NO = 'no',
  /** 忽略 */
  IGNORE = 'ignore',
}

/** 海报 */
export declare interface Poster {
  /** 主键id */
  id: number
  /** 图片id */
  posterFileId: number
  /** 图片地址 */
  posterUrl: string
  /** 海报类型 （线下首页推荐海报）（线下运营宣传）（小程序首页）（小程序课程）（家校一体推广）:可用值:offline_recommended,offline_operate,mini_home_page,mini_course_page,mini_edu_page,other */
  posterType: PosterTypeEnum
  /** 海报状态、使用、未使用:可用值:yes,no,ignore */
  posterStatus: PosterStatusEnum
  /** 绘画人 */
  posterOptName: string
  /** 跳转地址 */
  jumpUrl?: string
}

/** 海报列表分页入参 */
export declare interface PosterPageListReq extends RequestPage {
  /** 海报类型（线下首页推荐海报）（线下运营宣传）（小程序首页）（小程序课程）（家校一体推广）:可用值:offline_recommended,offline_operate,mini_home_page,mini_course_page,mini_edu_page,other */
  posterType?: PosterTypeEnum
  /** 海报状态、使用、未使用:可用值:yes,no,ignore */
  posterStatus?: PosterStatusEnum
  /** 绘画人 */
  posterOptName?: string
}

/** 海报列表分页入参 */
export declare type PosterPageListRes = ResponsePage<Poster>

/** 海报列表分页 */
export declare const getPosterPageListApi: (
  params: PosterPageListReq
) => AxiosPromise<ResponseBase<PosterPageListRes, any>>

/** 海报新增入参 */
export declare type AddPosterReq = Omit<Poster, 'id'>

/** 海报新增 */
export declare const addPosterApi: (
  params: addPosterReq
) => AxiosPromise<ResponseBase<object, any>>

/** 海报修改入参 */
export declare type UpdatePosterReq = Poster

/** 海报修改 */
export declare const updatePosterApi: (
  params: UpdatePosterReq
) => AxiosPromise<ResponseBase<object, any>>

/** 删除海报入参 */
export declare type DeletePosterReq = Pick<Poster, 'id'>

/** 删除海报 */
export declare const deletePosterApi: (
  params: DeletePosterReq
) => AxiosPromise<ResponseBase<object, any>>

/** 海报详情入参 */
export declare type PosterDetailReq = Pick<Poster, 'id'>

/** 海报详情出参 */
export declare type PosterDetailRes = Poster

/** 海报详情 */
export declare const getPosterDetailApi: (
  params: PosterDetailReq
) => AxiosPromise<ResponseBase<Poster, any>>
