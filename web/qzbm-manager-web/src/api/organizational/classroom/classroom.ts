import { requestGet, requestPost } from '@/utils/request'
import {
  ClassroomPageListReq,
  ClassroomPageListRes,
  AddClassroomReq,
  UpdateClassroomReq,
  DeleteClassroomReq,
  ClassroomDetailReq,
  ClassroomDetailRes,
} from './classroom.d'
import { dynamicPathParams } from '@/utils/apiPath'

// 教室分页
export const getClassroomPageListApi = (params: ClassroomPageListReq) =>
  requestGet<ClassroomPageListReq, ClassroomPageListRes>(
    '/bm-classroom/page',
    params
  )

// 新增教室
export const addClassroomApi = (params: AddClassroomReq) =>
  requestPost<AddClassroomReq, object>('/bm-classroom/add', params)

// 修改教室
export const updateClassroomApi = (params: UpdateClassroomReq) =>
  requestPost<UpdateClassroomReq, object>('/bm-classroom/update', params)

// 删除教室
export const deleteClassroomApi = (params: DeleteClassroomReq) =>
  requestPost<object, object, DeleteClassroomReq>(
    '/bm-classroom/del',
    {},
    {},
    params
  )

// 教室详情
export const getClassroomDetailApi = (params: ClassroomDetailReq) => {
  const [path, newParams] = dynamicPathParams<ClassroomDetailReq>(
    '/bm-classroom/detail/',
    ['id'],
    params
  )
  return requestGet<ClassroomDetailReq, ClassroomDetailRes>(path, newParams)
}

// 同步教室意向时间数据
export const syncClassroomApi = () =>
  requestPost<object, object>('/bm-classroom/sync-classroom', {})
