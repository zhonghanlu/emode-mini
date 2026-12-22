import { requestGet, requestPost } from '@/utils/request'
import {
  TutorTeacherPageListReq,
  TutorTeacherPageListRes,
  AddTutorTeacherReq,
  UpdateTutorTeacherReq,
  DeleteTutorTeacherReq,
  TutorTeacherDetailReq,
  TutorTeacherDetailRes,
} from './tutorTeacher.d'
import { dynamicPathParams } from '@/utils/apiPath'

// 家教老师列表分页
export const getTutorTeacherPageListApi = (params: TutorTeacherPageListReq) =>
  requestGet<TutorTeacherPageListReq, TutorTeacherPageListRes>(
    '/bm-tutor-teacher/page',
    params
  )

// 家教老师新增
export const addTutorTeacherApi = (params: AddTutorTeacherReq) =>
  requestPost<AddTutorTeacherReq, object>('/bm-tutor-teacher/add', params)

// 家教老师修改
export const updateTutorTeacherApi = (params: UpdateTutorTeacherReq) =>
  requestPost<UpdateTutorTeacherReq, object>('/bm-tutor-teacher/update', params)

// 删除家教老师
export const deleteTutorTeacherApi = (params: DeleteTutorTeacherReq) =>
  requestPost<object, object, DeleteTutorTeacherReq>(
    '/bm-tutor-teacher/del',
    {},
    {},
    params
  )

// 家教老师详情
export const getTutorTeacherDetailApi = (params: TutorTeacherDetailReq) => {
  const [path, newParams] = dynamicPathParams<TutorTeacherDetailReq>(
    '/bm-tutor-teacher/detail/',
    ['id'],
    params
  )
  return requestGet<TutorTeacherDetailReq, TutorTeacherDetailRes>(
    path,
    newParams
  )
}
