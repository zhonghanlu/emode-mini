import { requestGet, requestPost } from '@/utils/request'
import {
  TeacherPageListReq,
  TeacherPageListRes,
  AddTeacherReq,
  UpdateTeacherReq,
  DeleteTeacherReq,
  TeacherDetailReq,
  TeacherDetailRes,
} from './teacher.d'
import { dynamicPathParams } from '@/utils/apiPath'

// 教师分页
export const getTeacherPageListApi = (params: TeacherPageListReq) =>
  requestGet<TeacherPageListReq, TeacherPageListRes>('/bm-teacher/page', params)

// 新增教师
export const addTeacherApi = (params: AddTeacherReq) =>
  requestPost<AddTeacherReq, object>('/bm-teacher/add', params)

// 修改教师
export const updateTeacherApi = (params: UpdateTeacherReq) =>
  requestPost<UpdateTeacherReq, object>('/bm-teacher/update', params)

// 删除教师
export const deleteTeacherApi = (params: DeleteTeacherReq) =>
  requestPost<object, object, DeleteTeacherReq>(
    '/bm-teacher/del',
    {},
    {},
    params
  )

// 教师详情
export const getTeacherDetailApi = (params: TeacherDetailReq) => {
  const [path, newParams] = dynamicPathParams<TeacherDetailReq>(
    '/bm-teacher/detail/',
    ['id'],
    params
  )
  return requestGet<TeacherDetailReq, TeacherDetailRes>(path, newParams)
}

// 同步教师意向时间数据
export const syncTeacherApi = () =>
  requestPost<object, object>('/bm-teacher/sync-teacher', {})
