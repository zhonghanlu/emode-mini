import { AxiosPromise } from 'axios'
import {
  RequestPage,
  ResponsePage,
  ResponseBase,
  ClassGradeTypeEnum,
} from '@/api/types.d'
import { CourseTypeEnum } from '@/api/course/up/up.d'
import { IntentionTimeEnum } from '@/utils/constants'

/** 班级状态 */
export enum ClassGradeStatusEnum {
  /** 正常 */
  NORMAL = 'normal',
  /** 结束 */
  END = 'end',
}

/** 班级信息 */
export declare interface ClassGrade {
  /** 主键 ID */
  id: number
  /** 班级名称 */
  classGradeName: string
  /** 教师 ID */
  teaId: number
  /** 教师名称 */
  teaName: string
  /** 教室 ID */
  classroomId: number
  /** 教室名称 */
  classroomName: string
  /** 课程类型 */
  curType: CourseTypeEnum
  /** 课程归属类型 */
  classGradeType: ClassGradeTypeEnum
  /** 意向上课时间 */
  intentionCurTime: IntentionTimeEnum
  /** 班级状态:可用值:normal,end */
  classGradeStatus: ClassGradeStatusEnum
  /** 寒暑假特殊上课时间 */
  specialIntentionCurTime: IntentionTimeEnum[]
}

/** 班级分页入参 */
export declare interface ClassGradePageListReq extends RequestPage {
  /** 班级名称 */
  classGradeName?: string
  /** 教师名称 */
  teaName?: string
  /** 教室名称 */
  classroomName?: string
  /** 意向上课时间 */
  intentionCurTime?: IntentionTimeEnum
}
/** 班级分页出参 */
export declare type ClassGradePageListRes = ResponsePage<ClassGrade>
/** 班级分页 */
export declare const getClassGradePageListApi: (
  params: ClassGradePageListReq
) => AxiosPromise<ResponseBase<ClassGradePageListRes, any>>

/** 班级新增入参 */
export declare interface AddClassGradeReq {
  /** 班级名称 */
  classGradeName: string
  /** 教师 ID */
  teaId?: number
  /** 教师名称 */
  teaName?: string
  /** 教室 ID */
  classroomId?: number
  /** 教室名称 */
  classroomName?: string
  /** 课程类型 */
  curType?: CourseTypeEnum
  /** 课程归属类型 */
  classGradeType?: ClassGradeTypeEnum
}
/** 班级新增 */
export declare const addtClassGradeApi: (
  params: AddClassGradeReq
) => AxiosPromise<ResponseBase<object, any>>

/** 班级修改入参 */
export declare interface UpdateClassGradeReq extends AddClassGradeReq {
  /** 主键 ID */
  id: number
  /** 意向上课时间 */
  intentionCurTime?: IntentionTimeEnum
  /** 班级状态:可用值:normal,end */
  classGradeStatus?: ClassGradeStatusEnum
  /** 寒暑假特殊上课时间 */
  specialIntentionCurTime?: IntentionTimeEnum[]
}
/** 班级修改 */
export declare const updatetClassGradeApi: (
  params: UpdateClassGradeReq
) => AxiosPromise<ResponseBase<object, any>>

/** 班级删除入参 */
export declare type DeleteClassReq = Pick<UpdateClassGradeReq, 'id'>
/** 班级删除 */
export declare const deleteClassGradeApi: (
  params: DeleteClassReq
) => AxiosPromise<ResponseBase<object, any>>

/** 已分班但移出学生数据 学生信息 */
export declare interface ClassGradeAlreadyOutStuInfo {
  /** 学生 ID */
  stuId: number
  /** 学生姓名 */
  stuName: string
}
/** 已分班但移出学生数据出参 */
export declare type ClassGradeAlreadyOutStuRes = ClassGradeAlreadyOutStuInfo[]
/** 已分班但移出学生数据 */
export declare const getClassGradeAlreadyOutApi: () => AxiosPromise<
  ResponseBase<ClassGradeAlreadyOutStuRes, any>
>

/** 学生类型 */
export enum StuTypeEnum {
  /** 待分班数据 */
  HANDLE_CLASS = 'handleClass',
  /** 已分班移除学生 */
  ALREADY_OUT = 'alreadyOut',
}
/** 班级新增人员数据入参 */
export declare interface ClassGradeAddStuReq {
  /** 学生 ID */
  stuId: number
  /** 班级 ID */
  classGradeId: number
  /** 学生类型 */
  stuType: StuTypeEnum
}
/** 班级新增人员数据 */
export declare const classGradeAddStuApi: (
  params: ClassGradeAddStuReq
) => AxiosPromise<ResponseBase<object, any>>

/** 班级内学生信息详情入参 */
export declare interface ClassGradeDetailStuReq {
  /** 班级 ID */
  gradeId: number
}
/** 班级内学生信息详情 学生信息 */
export declare interface ClassGradeDetailStuInfo {
  /** 主键 ID */
  id: number
  /** 学生姓名 */
  stuName: string
  /** 课时类型:可用值:python,cpp,scratch */
  classHourType: CourseTypeEnum
  /** 课时默认 */
  classHour: number
}
/** 班级内学生信息详情出参 */
export declare type ClassGradeDetailStuRes = ClassGradeDetailStuInfo[]
/** 班级内学生信息详情 */
export declare const getClassGradeDetailStuApi: (
  params: ClassGradeDetailStuReq
) => AxiosPromise<ResponseBase<ClassGradeDetailStuRes, any>>

/** 将学生移除班级入参 */
export declare interface ClassGradeMoveOutStuReq {
  /** 学生 ID */
  stuId: number
  /** 班级 ID */
  classGradeId: number
}
/** 将学生移除班级 */
export declare const classGradeMoveOutStuApi: (
  params: ClassGradeMoveOutStuReq
) => AxiosPromise<ResponseBase<object, any>>

/** 相同类型移动学生数据入参 */
export declare interface ClassGradeMoveStuReq {
  /** 学生 ID */
  stuId: number
  /** 原班级 ID */
  fromClassGradeId: number
  /** 现班级 ID */
  toClassGradeId: number
}
/** 相同类型移动学生数据 */
export declare const classGradeMoveStuApi: (
  params: ClassGradeMoveStuReq
) => AxiosPromise<ResponseBase<object, any>>

/** 班级详情入参 */
export declare type ClassGradeDetailReq = Pick<UpdateClassGradeReq, 'id'>
/** 班级详情出参 */
export declare type ClassGradeDetailRes = ClassGrade
/** 班级详情 */
export declare const getClassGradeDetailApi: (
  params: ClassGradeDetailReq
) => AxiosPromise<ResponseBase<ClassGrade, any>>
