import { requestGet, requestPost } from '@/utils/request'
import {
  TutorApplyPageListReq,
  TutorApplyPageListRes,
  AddTutorApplyReq,
  UpdateTutorApplyReq,
  DeleteTutorApplyReq,
  TutorApplyDetailReq,
  TutorApplyDetailRes,
} from './tutorApply.d'
import { dynamicPathParams } from '@/utils/apiPath'

// 家教申请列表分页
export const getTutorApplyPageListApi = (params: TutorApplyPageListReq) =>
  requestGet<TutorApplyPageListReq, TutorApplyPageListRes>(
    '/bm-tutor-apply/page',
    params
  )

// 家教申请新增
export const addTutorApplyApi = (params: AddTutorApplyReq) =>
  requestPost<AddTutorApplyReq, object>('/bm-tutor-apply/add', params)

// 家教申请修改
export const updateTutorApplyApi = (params: UpdateTutorApplyReq) =>
  requestPost<UpdateTutorApplyReq, object>('/bm-tutor-apply/update', params)

// 删除家教申请
export const deleteTutorApplyApi = (params: DeleteTutorApplyReq) =>
  requestPost<object, object, DeleteTutorApplyReq>(
    '/bm-tutor-apply/del',
    {},
    {},
    params
  )

// 家教申请详情
export const getTutorApplyDetailApi = (params: TutorApplyDetailReq) => {
  const [path, newParams] = dynamicPathParams<TutorApplyDetailReq>(
    '/bm-tutor-apply/detail/',
    ['id'],
    params
  )
  return requestGet<TutorApplyDetailReq, TutorApplyDetailRes>(path, newParams)
}
