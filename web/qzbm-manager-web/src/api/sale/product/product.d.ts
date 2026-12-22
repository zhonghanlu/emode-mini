import { AxiosPromise } from 'axios'
import {
  ResponseBase,
  RequestPage,
  ResponsePage,
  ClassGradeTypeEnum,
} from '@/api/types.d'
import { CourseTypeEnum } from '@/api/course/up/up.d'

/** 授课类型 */
export enum ProductClassTypeEnum {
  /** 线上 */
  ONLINE = 'online',
  /** 线下 */
  OFFLINE = 'offline',
}

/** 商品状态 */
export enum ProductStatusEnum {
  /** 开始 */
  START = 'start',
  /** 结束 */
  STOP = 'stop',
}

/** 上下架状态 */
export enum ProductShowStatusEnum {
  /** 上架 */
  LISTING = 'listing',
  /** 下架 */
  DELINT = 'delint',
}

/** 产品 */
export declare interface Product {
  /** 主键id */
  id: number
  /** 商品首页展示图片 */
  productUrl: string
  /** 商品首页展示图片id */
  productUrlId: number
  /** 商品名称 */
  productName: string
  /** 课程课时 */
  productHour: number
  /** 商品价格 */
  productPrice: number
  /** 优惠后价格 */
  productReducedPrice: number
  /** 推荐年龄 */
  recommendAge: string
  /** 课程详细介绍，默认写死 */
  courseDetail: string
  /** 商品课程类型 体验 长期:可用值:try,long */
  productType: ClassGradeTypeEnum
  /** 课程语言类型:可用值:python,cpp,scratch */
  courseType: CourseTypeEnum
  /** 授课类型，线上、线下....:可用值:online,offline */
  classType: ProductClassTypeEnum
  /** 课程状态:可用值:start,stop */
  status: ProductStatusEnum
  /** 课程授课区间（周末、暑假） */
  classTime: string
  /** 上下架状态:可用值:listing,delint */
  showStatus: ProductShowStatusEnum
  /** 课程描述 */
  description: string
}

/** 产品列表分页入参 */
export declare interface ProductPageListReq extends RequestPage {
  /** 商品名称 */
  productName?: string
  /** 课程课时 */
  productHour?: number
  /** 商品课程类型 体验 长期:可用值:try,long */
  productType?: ClassGradeTypeEnum
  /** 课程语言类型:可用值:python,cpp,scratch */
  courseType?: CourseTypeEnum
  /** 授课类型，线上、线下....:可用值:online,offline */
  classType?: ProductClassTypeEnum
  /** 课程授课区间（周末、暑假） */
  classTime?: string
  /** 上下架状态:可用值:listing,delint */
  showStatus?: ProductShowStatusEnum
}

/** 产品列表分页入参 */
export declare type ProductPageListRes = ResponsePage<Product>

/** 产品列表分页 */
export declare const getProductPageListApi: (
  params: ProductPageListReq
) => AxiosPromise<ResponseBase<ProductPageListRes, any>>

/** 产品新增入参 */
export declare type AddProductReq = Omit<Product, 'id'>

/** 产品新增 */
export declare const addProductApi: (
  params: addProductReq
) => AxiosPromise<ResponseBase<object, any>>

/** 产品修改入参 */
export declare type UpdateProductReq = Product

/** 产品修改 */
export declare const updateProductApi: (
  params: UpdateProductReq
) => AxiosPromise<ResponseBase<object, any>>

/** 删除产品入参 */
export declare type DeleteProductReq = Pick<Product, 'id'>

/** 删除产品 */
export declare const deleteProductApi: (
  params: DeleteProductReq
) => AxiosPromise<ResponseBase<object, any>>

/** 产品详情入参 */
export declare type ProductDetailReq = Pick<Product, 'id'>

/** 产品详情出参 */
export declare type ProductDetailRes = Product

/** 产品详情 */
export declare const getProductDetailApi: (
  params: ProductDetailReq
) => AxiosPromise<ResponseBase<Product, any>>
