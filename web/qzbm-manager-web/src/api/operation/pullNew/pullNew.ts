import { requestGet, requestPost } from '@/utils/request'
import {
  PullNewPageListReq,
  PullNewPageListRes,
  AddPullNewReq,
  UpdatePullNewReq,
  DeletePullNewReq,
  PullNewDetailReq,
  PullNewDetailRes,
} from './pullNew.d'
import { dynamicPathParams } from '@/utils/apiPath'

// 拉新列表分页
export const getPullNewPageListApi = (params: PullNewPageListReq) =>
  requestGet<PullNewPageListReq, PullNewPageListRes>(
    '/bm-pull-new/page',
    params
  )

// 拉新新增
export const addPullNewApi = (params: AddPullNewReq) =>
  requestPost<AddPullNewReq, object>('/bm-pull-new/add', params)

// 拉新修改
export const updatePullNewApi = (params: UpdatePullNewReq) =>
  requestPost<UpdatePullNewReq, object>('/bm-pull-new/update', params)

// 删除拉新
export const deletePullNewApi = (params: DeletePullNewReq) =>
  requestPost<object, object, DeletePullNewReq>(
    '/bm-pull-new/del',
    {},
    {},
    params
  )

// 拉新详情
export const getPullNewDetailApi = (params: PullNewDetailReq) => {
  const [path, newParams] = dynamicPathParams<PullNewDetailReq>(
    '/bm-pull-new/detail/',
    ['id'],
    params
  )
  return requestGet<PullNewDetailReq, PullNewDetailRes>(path, newParams)
}
