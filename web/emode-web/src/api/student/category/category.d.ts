import { AxiosPromise } from 'axios'
import { ResponseBase, RequestPage, ResponsePage } from '@/api/types.d'

/** 分类列表分页入参 */
export declare interface CategoryPageListReq extends RequestPage {
  /** 分类名称 */
  categoryName?: string
}

/** 分类分类 */
export declare interface Category {
  /** 主键id */
  id: number
  /** 父级id */
  parentId: number
  children?: Category[]
  /** 父级包含字段 */
  ancestors: string
  /** 分类名称 */
  categoryName: string
}

/** 分类列表分页入参 */
export declare type CategoryPageListRes = ResponsePage<Category>

/** 分类列表分页 */
export declare const getCategoryPageListApi: (
  params: CategoryPageListReq
) => AxiosPromise<ResponseBase<CategoryPageListRes, any>>

/** 分类新增入参 */
export declare interface AddCategoryReq {
  /** 分类名称 */
  categoryName: string
  /** 父级id */
  parentId: number
}

/** 分类新增 */
export declare const addCategoryApi: (
  params: addCategoryReq
) => AxiosPromise<ResponseBase<object, any>>

/** 分类修改入参 */
export declare interface UpdateCategoryReq extends AddCategoryReq {
  /** 主键id */
  id: number
}

/** 分类修改 */
export declare const updateCategoryApi: (
  params: UpdateCategoryReq
) => AxiosPromise<ResponseBase<object, any>>

/** 删除分类入参 */
export declare type DeleteCategoryReq = Pick<Category, 'id'>

/** 删除分类 */
export declare const deleteCategoryApi: (
  params: DeleteCategoryReq
) => AxiosPromise<ResponseBase<object, any>>

/** 分类详情入参 */
export declare type CategoryDetailReq = Pick<Category, 'id'>

/** 分类详情出参 */
export declare type CategoryDetailRes = Category

/** 分类详情 */
export declare const getCategoryDetailApi: (
  params: CategoryDetailReq
) => AxiosPromise<ResponseBase<Category, any>>

/** 分类树 */
export declare const getCategoryTreeApi: () => AxiosPromise<
  ResponseBase<Category, any>
>
