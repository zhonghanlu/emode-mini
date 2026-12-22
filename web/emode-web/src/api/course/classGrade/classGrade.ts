import { requestGet, requestPost } from '@/utils/request'
import {
  ClassGradePageListReq,
  ClassGradePageListRes,
  AddClassGradeReq,
  UpdateClassGradeReq,
  DeleteClassReq,
  ClassGradeAlreadyOutStuRes,
  ClassGradeAddStuReq,
  ClassGradeDetailStuReq,
  ClassGradeDetailStuRes,
  ClassGradeMoveOutStuReq,
  ClassGradeMoveStuReq,
  ClassGradeDetailReq,
  ClassGradeDetailRes,
} from './classGrade.d'
import { dynamicPathParams } from '@/utils/apiPath'

// 班级分页
export const getClassGradePageListApi = (params: ClassGradePageListReq) =>
  requestGet<ClassGradePageListReq, ClassGradePageListRes>(
    '/bm-class-grade/page',
    params
  )

// 新增班级
export const addClassGradeApi = (params: AddClassGradeReq) =>
  requestPost<AddClassGradeReq, object>('/bm-class-grade/add', params)

// 修改班级
export const updatetClassGradeApi = (params: UpdateClassGradeReq) =>
  requestPost<UpdateClassGradeReq, object>('/bm-class-grade/update', params)

// 删除班级
export const deleteClassGradeApi = (params: DeleteClassReq) =>
  requestPost<object, object, DeleteClassReq>(
    '/bm-class-grade/del',
    {},
    {},
    params
  )

// 班级详情
export const getClassGradeDetailApi = (params: ClassGradeDetailReq) => {
  const [path, newParams] = dynamicPathParams<ClassGradeDetailReq>(
    '/bm-class-grade/detail/',
    ['id'],
    params
  )
  return requestGet<ClassGradeDetailReq, ClassGradeDetailRes>(path, newParams)
}

// 已分班但移出学生数据
export const getClassGradeAlreadyOutApi = () =>
  requestGet<object, ClassGradeAlreadyOutStuRes>(
    '/bm-class-grade/already-out',
    {}
  )

// 班级新增人员数据入参
export const classGradeAddStuApi = (params: ClassGradeAddStuReq) =>
  requestPost<ClassGradeAddStuReq, object>(
    '/bm-class-grade/classGrade-add-stu',
    params
  )

// 班级内学生信息详情
export const getClassGradeDetailStuApi = (params: ClassGradeDetailStuReq) => {
  const [path, newParams] = dynamicPathParams<ClassGradeDetailStuReq>(
    '/bm-class-grade/detail-stu/',
    ['gradeId'],
    params
  )
  return requestGet<ClassGradeDetailStuReq, ClassGradeDetailStuRes>(
    path,
    newParams
  )
}

// 将学生移除班级
export const classGradeMoveOutStuApi = (params: ClassGradeMoveOutStuReq) =>
  requestPost<ClassGradeMoveOutStuReq, object>(
    '/bm-class-grade/move-out',
    params
  )

// 相同类型移动学生数据
export const classGradeMoveStuApi = (params: ClassGradeMoveStuReq) =>
  requestPost<ClassGradeMoveStuReq, object>('/bm-class-grade/move-stu', params)
