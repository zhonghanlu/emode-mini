import { requestGet, requestPost } from '@/utils/request'
import {
  IdeaPageListReq,
  IdeaPageListRes,
  AddIdeaReq,
  UpdateIdeaReq,
  DeleteIdeaReq,
  IdeaDetailReq,
  IdeaDetailRes,
} from './idea.d'
import { dynamicPathParams } from '@/utils/apiPath'

// 意见箱列表分页
export const getIdeaPageListApi = (params: IdeaPageListReq) =>
  requestGet<IdeaPageListReq, IdeaPageListRes>('/bm-idea/page', params)

// 意见箱新增
export const addIdeaApi = (params: AddIdeaReq) =>
  requestPost<AddIdeaReq, object>('/bm-idea/add', params)

// 意见箱修改
export const updateIdeaApi = (params: UpdateIdeaReq) =>
  requestPost<UpdateIdeaReq, object>('/bm-idea/update', params)

// 删除意见箱
export const deleteIdeaApi = (params: DeleteIdeaReq) =>
  requestPost<object, object, DeleteIdeaReq>('/bm-idea/del', {}, {}, params)

// 意见箱详情
export const getIdeaDetailApi = (params: IdeaDetailReq) => {
  const [path, newParams] = dynamicPathParams<IdeaDetailReq>(
    '/bm-idea/detail/',
    ['id'],
    params
  )
  return requestGet<IdeaDetailReq, IdeaDetailRes>(path, newParams)
}
