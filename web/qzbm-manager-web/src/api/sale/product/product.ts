import { requestGet, requestPost } from '@/utils/request'
import {
  ProductPageListReq,
  ProductPageListRes,
  AddProductReq,
  UpdateProductReq,
  DeleteProductReq,
  ProductDetailReq,
  ProductDetailRes,
} from './product.d'
import { dynamicPathParams } from '@/utils/apiPath'

// 产品列表分页
export const getProductPageListApi = (params: ProductPageListReq) =>
  requestGet<ProductPageListReq, ProductPageListRes>('/bm-product/page', params)

// 产品新增
export const addProductApi = (params: AddProductReq) =>
  requestPost<AddProductReq, object>('/bm-product/add', params)

// 产品修改
export const updateProductApi = (params: UpdateProductReq) =>
  requestPost<UpdateProductReq, object>('/bm-product/update', params)

// 删除产品
export const deleteProductApi = (params: DeleteProductReq) =>
  requestPost<object, object, DeleteProductReq>(
    '/bm-product/del',
    {},
    {},
    params
  )

// 产品详情
export const getProductDetailApi = (params: ProductDetailReq) => {
  const [path, newParams] = dynamicPathParams<ProductDetailReq>(
    '/bm-product/detail/',
    ['id'],
    params
  )
  return requestGet<ProductDetailReq, ProductDetailRes>(path, newParams)
}
