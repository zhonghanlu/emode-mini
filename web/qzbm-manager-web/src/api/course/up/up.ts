import { requestGet, requestPost } from '@/utils/request'
import {
  CoursePageListReq,
  CoursePageListRes,
  AddCourseReq,
  UpdatedCourseReq,
  DeleteCourseReq,
  CourseDetailReq,
  CourseDetailRes,
  FinishCourseReq,
  StuClassNotesReq,
  StuClassPicReq,
  DeleteStuClassPicReq,
  StuSignInReq,
  CourseStuInfoReq,
  CourseStuInfoRes,
} from './up.d'
import { dynamicPathParams } from '@/utils/apiPath'

// 课程分页
export const getCoursePageListApi = (params: CoursePageListReq) =>
  requestGet<CoursePageListReq, CoursePageListRes>('/bm-course/page', params)

// 新增课程
export const addCourseApi = (params: AddCourseReq) =>
  requestPost<AddCourseReq, object>('/bm-course/add', params)

// 修改课程
export const updatedCourseApi = (params: UpdatedCourseReq) =>
  requestPost<UpdatedCourseReq, object>('/bm-course/update', params)

// 删除课程
export const deleteCourseApi = (params: DeleteCourseReq) =>
  requestPost<object, object, DeleteCourseReq>('/bm-course/del', {}, {}, params)

// 课程详情
export const getCourseDetailApi = (params: CourseDetailReq) => {
  const [path, newParams] = dynamicPathParams<CourseDetailReq>(
    '/bm-course/detail/',
    ['id'],
    params
  )
  return requestGet<CourseDetailReq, CourseDetailRes>(path, newParams)
}

// 课程结束
export const finishCourseApi = (params: FinishCourseReq) =>
  requestPost<FinishCourseReq, object>('/bm-course/finish', params)

// 课堂讲义与作业
export const stuClassNotesApi = (params: StuClassNotesReq) =>
  requestPost<StuClassNotesReq, object>('/bm-course/stu-class-notes', params)

// 学生课中图片
export const stuClassPicApi = (params: StuClassPicReq) =>
  requestPost<StuClassPicReq, object>('/bm-course/stu-class-pic', params)

// 删除学生课中图片
export const deleteStuClassPicApi = (params: DeleteStuClassPicReq) =>
  requestPost<DeleteStuClassPicReq, object>(
    '/bm-course/delete-stu-class-pic',
    params
  )

// 学生课程签到
export const stuSignInApi = (params: StuSignInReq) =>
  requestPost<StuSignInReq, object>('/bm-course/stu-sign-in', params)

// 课程对应学生信息
export const getCourseStuInfoApi = (params: CourseStuInfoReq) => {
  const [path, newParams] = dynamicPathParams<CourseStuInfoReq>(
    '/bm-course/stu-info/',
    ['id'],
    params
  )
  return requestGet<CourseStuInfoReq, CourseStuInfoRes>(path, newParams)
}
