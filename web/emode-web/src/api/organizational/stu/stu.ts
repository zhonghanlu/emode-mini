import { requestGet, requestPost } from '@/utils/request'
import {
  StuPageListReq,
  StuPageListRes,
  AddStuReq,
  UpdateStuReq,
  DeleteStuReq,
  StuDetailReq,
  StuDetailRes,
  StuPatriarchInfoReq,
  StuPatriarchInfoRes,
  SchoolOrGradeReq,
  SchoolOrGradeRes,
  StuHourConvertReq,
  StuClassTypeHourReq,
  StuClassTypeHourRes,
} from './stu.d'
import { dynamicPathParams } from '@/utils/apiPath'

// 学生分页
export const getStuPageListApi = (params: StuPageListReq) =>
  requestGet<StuPageListReq, StuPageListRes>('/bm-student/page', params)

// 新增学生
export const addStuApi = (params: AddStuReq) =>
  requestPost<AddStuReq, object>('/bm-student/add', params)

// 修改学生
export const updateStuApi = (params: UpdateStuReq) =>
  requestPost<UpdateStuReq, object>('/bm-student/update', params)

// 删除学生
export const deleteStuApi = (params: DeleteStuReq) =>
  requestPost<object, object, DeleteStuReq>('/bm-student/del', {}, {}, params)

// 学生详情
export const getStuDetailApi = (params: StuDetailReq) => {
  const [path, newParams] = dynamicPathParams<StuDetailReq>(
    '/bm-student/detail/',
    ['id'],
    params
  )
  return requestGet<StuDetailReq, StuDetailRes>(path, newParams)
}

// 学生家长详情
export const getStuPatriarchInfoApi = (params: StuPatriarchInfoReq) => {
  const [path, newParams] = dynamicPathParams<StuPatriarchInfoReq>(
    '/bm-student/patriarch-info/',
    ['id'],
    params
  )
  return requestGet<StuPatriarchInfoReq, StuPatriarchInfoRes>(path, newParams)
}

// 学校 OR 年级 列表
export const getSchoolOrGradeApi = (params: SchoolOrGradeReq) =>
  requestGet<SchoolOrGradeReq, SchoolOrGradeRes>(
    '/bm-student/school-or-grade',
    params
  )

// 学生课时全量转换
export const stuHourConvertApi = (params: StuHourConvertReq) =>
  requestPost<StuHourConvertReq, object>('/bm-student/stu-hour-convert', params)

/** 获取学生所有课程类型与对应课时 */
export const getStuClassTypeHourApi = (params: StuClassTypeHourReq) => {
  const [path, newParams] = dynamicPathParams<StuClassTypeHourReq>(
    '/bm-student/stu-class-type-hour/',
    // '/bm-student/stu—class-type-hour/',
    ['id'],
    params
  )
  return requestGet<StuClassTypeHourReq, StuClassTypeHourRes>(path, newParams)
}
