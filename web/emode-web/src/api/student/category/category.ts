import { requestGet, requestPost } from '@/utils/request'
import {
  CategoryPageListReq,
  CategoryPageListRes,
  AddCategoryReq,
  UpdateCategoryReq,
  DeleteCategoryReq,
  CategoryDetailReq,
  CategoryDetailRes,
  Category,
} from './category.d'
import { dynamicPathParams } from '@/utils/apiPath'

// 分类列表分页
export const getCategoryPageListApi = (params: CategoryPageListReq) =>
  requestGet<CategoryPageListReq, CategoryPageListRes>(
    '/bm-oj-category/page',
    params
  )

// 分类新增
export const addCategoryApi = (params: AddCategoryReq) =>
  requestPost<AddCategoryReq, object>('/bm-oj-category/add', params)

// 分类修改
export const updateCategoryApi = (params: UpdateCategoryReq) =>
  requestPost<UpdateCategoryReq, object>('/bm-oj-category/update', params)

// 删除分类
export const deleteCategoryApi = (params: DeleteCategoryReq) => {
  const [path, newParams] = dynamicPathParams<DeleteCategoryReq>(
    '/bm-oj-category/del/',
    ['id'],
    params
  )
  return requestGet<DeleteCategoryReq, object>(path, newParams)
}

// 分类详情
export const getCategoryDetailApi = (params: CategoryDetailReq) => {
  const [path, newParams] = dynamicPathParams<CategoryDetailReq>(
    '/bm-oj-category/detail/',
    ['id'],
    params
  )
  return requestGet<CategoryDetailReq, CategoryDetailRes>(path, newParams)
}

// 分类树
export const getCategoryTreeApi = () =>
  requestGet<object, Category>('/bm-oj-category/tree', {})
