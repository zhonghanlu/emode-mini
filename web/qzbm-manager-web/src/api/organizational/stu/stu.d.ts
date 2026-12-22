import { AxiosPromise } from 'axios'
import {
  RequestPage,
  ResponsePage,
  ResponseBase,
  SchoolOrGradeEnum,
  TrueOrFalseEnum,
  YesOrNoEnum,
} from '@/api/types.d'
import {
  StuClassHour,
  Patriarch,
} from '@/api/organizational/patriarch/patriarch.d'
import { SexEnum } from '@/api/login/login.d'
import { CourseTypeEnum } from '@/api/course/up/up.d'

/** 学生信息 */
export interface Stu {
  /** 学生主键ID */
  id: number
  /** 学生姓名 */
  stuName: string
  /** 学生头像 */
  stuAvatarId?: number
  /** 学生头像URL */
  stuAvatarUrl?: string
  /** 学生性别 */
  stuSex: SexEnum
  /**学生出生日期 */
  stuBirth: string
  /** 学生当前学校ID */
  stuCurSchoolId?: number
  /** 学生当前学校 */
  stuCurSchool: string
  /** 学生当前年级ID */
  stuCurGradeId?: number
  /** 学生当前年级 */
  stuCurGrade: string
  /** 学生课时相关数据 */
  bmStuClassHourDataVoList?: StuClassHour[]
  /** 学生家长ID */
  patriarchId?: number
  /** 是否开通oj账户 */
  ojFlag?: TrueOrFalseEnum
  /** 出勤率 */
  attendRate?: number
}

/** 学生分页入参 */
export declare interface StuPageListReq extends RequestPage {
  /** 学生姓名 */
  stuName?: string
  /** 学生性别 */
  stuSex?: SexEnum
  /** 学生当前学校ID */
  stuCurSchoolId?: number
  /** 学生当前年级ID */
  stuCurGradeId?: number
  /** 否开通OJ */
  ojFlag?: YesOrNoEnum
  patriarchId?: number
}

/** 学生分页出参 */
export declare type StuPageListRes = ResponsePage<Stu>

/** 学生分页 */
export declare const getStuPageListApi: (
  params: StuPageListReq
) => AxiosPromise<ResponseBase<StuPageListRes, any>>

/** 新增学生入参 */
export declare type AddStuReq = Omit<Stu, 'id'>

/** 新增学生*/
export declare const addRoleApi: (
  params: AddStuReq
) => AxiosPromise<ResponseBase<object, any>>

/** 修改学生入参 */
export declare interface UpdateStuReq extends AddStuReq {
  /** 主键id */
  id: number
}

/** 修改学生 */
export declare const updateStuApi: (
  params: UpdateStuReq
) => AxiosPromise<ResponseBase<object, any>>

/** 删除学生入参 */
export declare type DeleteStuReq = Pick<Stu, 'id'>

/** 删除学生 */
export declare const deleteStuApi: (
  params: DeleteStuReq
) => AxiosPromise<ResponseBase<object, any>>

/** 学生详情入参 */
export declare type StuDetailReq = Pick<Stu, 'id'>

/** 学生详情出参 */
export declare type StuDetailRes = Stu

/** 学生详情 */
export declare const getStuDetailApi: (
  params: StuDetailReq
) => AxiosPromise<ResponseBase<Stu, any>>

/** 学生家长信息入参 */
export declare type StuPatriarchInfoReq = Pick<Stu, 'id'>
/** 学生家长信息出参 */
export declare interface StuPatriarchInfoRes {
  /** 学生主键ID */
  id: number
  /** 学生姓名 */
  stuName: string
  /** 家长信息 */
  bmPatriarchVo: Patriarch
}
/** 学生家长信息 */
export declare const getStuPatriarchInfoApi: (
  params: StuPatriarchInfoReq
) => AxiosPromise<ResponseBase<StuPatriarchInfoRes, any>>

export declare interface SchoolOrGrade {
  id: number
  /** 类型school 学校 grade 年级 */
  type: SchoolOrGradeEnum
  /** key 值 */
  constantKey: string
  /** 计算值 */
  constantValue: number
}
/** 学校 OR 年级 列表入参 */
export declare interface SchoolOrGradeReq {
  /** 类型school 学校 grade 年级 */
  type: SchoolOrGradeEnum
}
/** 学校 OR 年级 列表出参 */
export declare type SchoolOrGradeRes = SchoolOrGrade[]
/**  学校 OR 年级 列表 */
export declare const getSchoolOrGradeApi: (
  params: SchoolOrGradeReq
) => AxiosPromise<ResponseBase<SchoolOrGradeRes, any>>

/** 学生课时全量转换入参 */
export interface StuHourConvertReq {
  /** 学生ID */
  stuId: number
  /** 待转的课程类型:可用值:python,cpp,scratch */
  fromCourseType: CourseTypeEnum
  /** 需要转成的课程类型:可用值:python,cpp,scratch */
  toCourseType: CourseTypeEnum
}
/** 学生课时全量转换 */
export declare const stuHourConvertApi: (
  params: StuHourConvertReq
) => AxiosPromise<ResponseBase<object, any>>

/** 学生转课时记录 */
export declare interface ClassHourConvert {
  /** 主键ID */
  id: number
  /** from课时 */
  fromClassHour: number
  /** from类型 */
  fromCurType: CourseTypeEnum
  /** to课时 */
  toClassHour: number
  /** to类型 */
  toCurType: CourseTypeEnum
  /** 操作时间 */
  modifyTime: string
  /** 操作人姓名 */
  modifyName: string
}
/** 获取学生所有课程类型与对应课时入参 */
export declare type StuClassTypeHourReq = Pick<Stu, 'id'>
/** 获取学生所有课程类型与对应课时出参 */
export declare interface StuClassTypeHourRes {
  /** 学生主键ID */
  id: number
  /** 学生姓名 */
  stuName: string
  /** 学生对应课时信息 */
  bmStuClassHourVoList: StuClassHour[]
  /** 学生转换课时记录 */
  bmClassHourConvertVoList: ClassHourConvert[]
}
/** 获取学生所有课程类型与对应课时 */
export declare const getStuClassTypeHourApi: (
  params: StuClassTypeHourReq
) => AxiosPromise<ResponseBase<StuClassTypeHourRes, any>>
