import { AxiosPromise } from 'axios'
import { ResponseBase, RequestPage, ResponsePage } from '@/api/types.d'
import { CourseTypeEnum } from '@/api/course/up/up.d'

/** 家教老师 */
export declare interface TutorTeacher {
  /** 主键 id */
  id: number
  /** 教师 id */
  teaId: number
  /** 家教老师名称 */
  teaName: string
  /** 授课范围 python 、 c++等 */
  giveClassType: CourseTypeEnum[] | string[] | string
  /** 空闲时间 */
  leisureTime: string
  /** 教师详细介绍 */
  tutorDetail: string
}

/** 家教老师列表分页入参 */
export declare interface TutorTeacherPageListReq extends RequestPage {
  /** 家教老师名称 */
  teaName?: string
  /** 授课范围 python 、 c++等 */
  giveClassType?: CourseTypeEnum
}

/** 家教老师列表分页入参 */
export declare type TutorTeacherPageListRes = ResponsePage<TutorTeacher>

/** 家教老师列表分页 */
export declare const getTutorTeacherPageListApi: (
  params: TutorTeacherPageListReq
) => AxiosPromise<ResponseBase<TutorTeacherPageListRes, any>>

/** 家教老师新增入参 */
export declare type AddTutorTeacherReq = Omit<TutorTeacher, 'id'>

/** 家教老师新增 */
export declare const addTutorTeacherApi: (
  params: addTutorTeacherReq
) => AxiosPromise<ResponseBase<object, any>>

/** 家教老师修改入参 */
export declare type UpdateTutorTeacherReq = TutorTeacher

/** 家教老师修改 */
export declare const updateTutorTeacherApi: (
  params: UpdateTutorTeacherReq
) => AxiosPromise<ResponseBase<object, any>>

/** 删除家教老师入参 */
export declare type DeleteTutorTeacherReq = Pick<TutorTeacher, 'id'>

/** 删除家教老师 */
export declare const deleteTutorTeacherApi: (
  params: DeleteTutorTeacherReq
) => AxiosPromise<ResponseBase<object, any>>

/** 家教老师详情入参 */
export declare type TutorTeacherDetailReq = Pick<TutorTeacher, 'id'>

/** 家教老师详情出参 */
export declare type TutorTeacherDetailRes = TutorTeacher

/** 家教老师详情 */
export declare const getTutorTeacherDetailApi: (
  params: TutorTeacherDetailReq
) => AxiosPromise<ResponseBase<TutorTeacher, any>>
