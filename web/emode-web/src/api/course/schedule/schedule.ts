import { requestGet, requestPost } from '@/utils/request'
import {
  CourseSchedulePageListReq,
  CourseSchedulePageListRes,
  AddCourseScheduleReq,
  UpdateCourseScheduleReq,
  DeleteCourseScheduleReq,
  CourseScheduleDetailReq,
  CourseScheduleDetailRes,
  PreviewCourseScheduleReq,
  PreviewCourseScheduleRes,
  CourseScheduleRefresh,
} from './schedule.d'
import { dynamicPathParams } from '@/utils/apiPath'

// 课表分页
export const getCourseSchedulePageListApi = (
  params: CourseSchedulePageListReq
) =>
  requestGet<CourseSchedulePageListReq, CourseSchedulePageListRes>(
    '/bm-course-schedule/page',
    params
  )

// 新增课表
export const addCourseScheduleApi = (params: AddCourseScheduleReq) =>
  requestPost<AddCourseScheduleReq, object>(
    '/bm-course-schedule/confirmed-course-schedule',
    params
  )

// 修改课表
export const updateCourseScheduleApi = (params: UpdateCourseScheduleReq) =>
  requestPost<UpdateCourseScheduleReq, object>(
    '/bm-course-schedule/update',
    params
  )

// 删除课表
export const deleteCourseScheduleApi = (params: DeleteCourseScheduleReq) =>
  requestGet<object, object, DeleteCourseScheduleReq>(
    '/bm-course-schedule/del',
    params
  )

// 课程详情
export const getCourseScheduleDetailApi = (params: CourseScheduleDetailReq) => {
  const [path, newParams] = dynamicPathParams<CourseScheduleDetailReq>(
    '/bm-course-schedule/detail/',
    ['id'],
    params
  )
  return requestGet<CourseScheduleDetailReq, CourseScheduleDetailRes>(
    path,
    newParams
  )
}

// 预览课表信息
export const previewCourseScheduleApi = (params: PreviewCourseScheduleReq) =>
  requestPost<PreviewCourseScheduleReq, PreviewCourseScheduleRes>(
    '/bm-course-schedule/preview-course-schedule',
    params
  )

// 更新课程表
export const syncCourseScheduleRefreshApi = (params: CourseScheduleRefresh) => {
  const [path, newParams] = dynamicPathParams<CourseScheduleRefresh>(
    '/bm-course-schedule/refresh/',
    ['courseScheduleId'],
    params
  )
  return requestGet<CourseScheduleRefresh, object>(path, newParams)
}
