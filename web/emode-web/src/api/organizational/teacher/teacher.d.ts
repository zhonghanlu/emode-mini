import { AxiosPromise } from 'axios'
import { RequestPage, ResponsePage, ResponseBase } from '@/api/types.d'
import { SexEnum } from '@/api/login/login.d'

/** 意向时间信息 */
export interface TeacherIntention {
  /** 主键ID */
  id: number
  /** 类型 */
  intentionCurTime: string
  /** 班级ID */
  classGradeId: string
  /** 班级名称 */
  classGradeName: string
}

/** 教师信息 */
export interface Teacher {
  /** 教师主键ID */
  id: number
  /** 教师姓名 */
  teaName: string
  /** 教师头像 */
  teaAvatarId?: number
  /** 教师头像URL */
  teaAvatarUrl?: string
  /** 性别:可用值:male,female,unknown */
  sex?: SexEnum
  /** 教师手机号 */
  teaPhone: string
  /** 教师邮箱 */
  teaEmail?: string
  /** 归属机构id */
  teaOrgId?: number
  /** 归属机构名称 */
  teaOrgName?: string
  /** 教师课程 */
  bmTeacherIntentionVoList?: TeacherIntention[]
}

/** 教师分页入参 */
export declare interface TeacherPageListReq extends RequestPage {
  /** 教师姓名 */
  teaName?: string
  /** 教师手机号 */
  teaPhone?: string
}

/** 教师分页出参 */
export declare type TeacherPageListRes = ResponsePage<Teacher>

/** 教师分页 */
export declare const getTeacherPageListApi: (
  params: TeacherPageListReq
) => AxiosPromise<ResponseBase<TeacherPageListRes, any>>

/** 新增教师入参 */
export declare type AddTeacherReq = Omit<
  Teacher,
  'id' | 'bmTeacherIntentionVoList'
>

/** 新增教师*/
export declare const addRoleApi: (
  params: AddTeacherReq
) => AxiosPromise<ResponseBase<object, any>>

/** 修改教师入参 */
export declare interface UpdateTeacherReq extends AddTeacherReq {
  /** 主键id */
  id: number
}

/** 修改教师 */
export declare const updateTeacherApi: (
  params: UpdateTeacherReq
) => AxiosPromise<ResponseBase<object, any>>

/** 删除教师入参 */
export declare type DeleteTeacherReq = Pick<Teacher, 'id'>

/** 删除教师 */
export declare const deleteTeacherApi: (
  params: DeleteTeacherReq
) => AxiosPromise<ResponseBase<object, any>>

/** 教师详情入参 */
export declare type TeacherDetailReq = Pick<Teacher, 'id'>

/** 教师详情出参 */
export declare type TeacherDetailRes = Teacher

/** 教师详情 */
export declare const getConfigDetailApi: (
  params: TeacherDetailReq
) => AxiosPromise<ResponseBase<Teacher, any>>

/** 同步教师意向时间数据 */
export declare const syncTeacherApi: () => AxiosPromise<
  ResponseBase<object, any>
>
