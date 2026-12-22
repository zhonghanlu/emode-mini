import { requestGet, requestPost } from '@/utils/request'
import {
  RepairPageListReq,
  RepairPageListRes,
  AddRepairReq,
  UpdateRepairReq,
  DeleteRepairReq,
  RepairDetailReq,
  RepairDetailRes,
  UploadFileReq,
  FinishRepairReq,
} from './repair.d'
import { dynamicPathParams } from '@/utils/apiPath'

// 补课分页
export const getRepairPageListApi = (params: RepairPageListReq) =>
  requestGet<RepairPageListReq, RepairPageListRes>(
    '/bm-repair-course/page',
    params
  )

// 新增补课
export const addRepairApi = (params: AddRepairReq) =>
  requestPost<AddRepairReq, object>('/bm-repair-course/add', params)

// 修改补课
export const updateRepairApi = (params: UpdateRepairReq) =>
  requestPost<UpdateRepairReq, object>('/bm-repair-course/update', params)

// 删除补课
export const deleteRepairApi = (params: DeleteRepairReq) =>
  requestPost<object, object, DeleteRepairReq>(
    '/bm-repair-course/del',
    {},
    {},
    params
  )

// 课程详情
export const getRepairDetailApi = (params: RepairDetailReq) => {
  const [path, newParams] = dynamicPathParams<RepairDetailReq>(
    '/bm-repair-course/detail/',
    ['id'],
    params
  )
  return requestGet<RepairDetailReq, RepairDetailRes>(path, newParams)
}

// 上传补课讲义与作业
export const uploadFileApi = (params: UploadFileReq) =>
  requestPost<UploadFileReq, object>('/bm-repair-course/upload-file', params)

// 补课结束
export const finishRepairApi = (params: FinishRepairReq) =>
  requestPost<FinishRepairReq, object>('/bm-repair-course/finish', params)
