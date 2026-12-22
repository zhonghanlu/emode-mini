import { requestGet, requestPost } from '@/utils/request'
import {
  PosterPageListReq,
  PosterPageListRes,
  AddPosterReq,
  UpdatePosterReq,
  DeletePosterReq,
  PosterDetailReq,
  PosterDetailRes,
} from './poster.d'
import { dynamicPathParams } from '@/utils/apiPath'

// 海报列表分页
export const getPosterPageListApi = (params: PosterPageListReq) =>
  requestGet<PosterPageListReq, PosterPageListRes>('/bm-poster/page', params)

// 海报新增
export const addPosterApi = (params: AddPosterReq) =>
  requestPost<AddPosterReq, object>('/bm-poster/add', params)

// 海报修改
export const updatePosterApi = (params: UpdatePosterReq) =>
  requestPost<UpdatePosterReq, object>('/bm-poster/update', params)

// 删除海报
export const deletePosterApi = (params: DeletePosterReq) =>
  requestPost<object, object, DeletePosterReq>('/bm-poster/del', {}, {}, params)

// 海报详情
export const getPosterDetailApi = (params: PosterDetailReq) => {
  const [path, newParams] = dynamicPathParams<PosterDetailReq>(
    '/bm-poster/detail/',
    ['id'],
    params
  )
  return requestGet<PosterDetailReq, PosterDetailRes>(path, newParams)
}
