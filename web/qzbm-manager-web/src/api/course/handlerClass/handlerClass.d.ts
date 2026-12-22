import { AxiosPromise } from 'axios'
import { RequestPage, ResponsePage } from '@/api/types.d'
import { ClassGradeTypeEnum } from '@/api/types.d'
import { CourseTypeEnum } from '@/api/course/up/up.d'
import { IntentionTimeEnum } from '@/utils/constants'

/** 分班状态 */
export enum HandlerClassStatusEnum {
  // 分班状态：、,可用值:to_handler_class,to_confirmed,handler_class_ed
  /** 待分班 */
  TO_HANDLER_CLASS = 'to_handler_class',
  /** 待确认 */
  TO_CONFIRMED = 'to_confirmed',
  /** 已分班 */
  HANDLER_CLASS_ED = 'handler_class_ed',
}

/** 待分班 */
export declare interface HandlerClass {
  /** 主键ID  */
  id: number
  /** 学生ID */
  stuId: number
  /** 学生姓名 */
  stuName: string
  /** 意向上课时间 */
  intentionCurTime: IntentionTimeEnum
  /** 核销时间 */
  consumeTime: string
  /** 课程类型 */
  curType: CourseTypeEnum
  /** 课程归属类型 */
  productType: ClassGradeTypeEnum
  /** 分班状态 */
  handlerClassStatus: HandlerClassStatusEnum
}

/** 待分班分页入参 */
export declare interface HandlerClassPageListReq extends RequestPage {
  /** 学生姓名 */
  stuName?: string
  /** 意向上课时间 */
  intentionCurTime?: IntentionTimeEnum
  /** 核销时间 */
  consumeTime?: string
  /** 课程类型 */
  curType?: CourseTypeEnum
  /** 课程归属类型 */
  productType?: ClassGradeTypeEnum
  /** 分班状态 */
  handlerClassStatus?: HandlerClassStatusEnum
}
/** 待分班分页出参 */
export declare type HandlerClassPageListRes = ResponsePage<HandlerClass>
/** 待分班分页 */
export declare const getHandlerClassPageListApi: (
  params: HandlerClassPageListReq
) => AxiosPromise<ResponseBase<HandlerClassPageListRes, any>>

/** 一键分班入参 */
export declare interface PlacementClassReq {
  /** 待分班数据IDs */
  handlerIdList: number[]
  /** 课程类型:可用值:python,cpp,scratch */
  curType: CourseTypeEnum
  /** 课程归属类型 长期 短期:可用值:try,long */
  productType: ClassGradeTypeEnum
}
/** 学生信息 */
export declare interface StuInfo {
  /** 待分班ID */
  handlerId: number
  /** 学生ID */
  stuId: number
  /** 学生姓名 */
  stuName: string
}
/** 预分班数据 */
export declare interface PreHandlerClass {
  /** 班级名称 */
  classGradeName: string
  /** 班级容量大小 */
  roomSize: number
  /** 意向时间 */
  intentionCurTime: IntentionTimeEnum
  /** 教师ID */
  teacherId: number
  /** 教师名称 */
  teacherName: string
  /** 教室ID */
  classroomId: number
  /** 教室名称 */
  classroomName: string
  /** 课程类型:可用值:python,cpp,scratch */
  curType: CourseTypeEnum
  /** 课程归属类型 长期 短期:可用值:try,long */
  productType: ClassGradeTypeEnum
  /** 学生信息 */
  stuInfoList: StuInfo[]
}
/** 失败分班数据 */
export declare interface FailHandlerClass extends StuInfo {
  /** 意向时间 */
  intentionCurTime: IntentionTimeEnum
  /** 课程类型:可用值:python,cpp,scratch */
  curType: CourseTypeEnum
  /** 课程归属类型 长期 短期:可用值:try,long */
  productType: ClassGradeTypeEnum
  /** 未能分班原因 */
  errorReason: string
}
/** 一键分班出参 */
export declare interface PlacementClassRes {
  /** 预分班数据 */
  bmPreHandlerClassVoList: PreHandlerClass[]
  /** 失败分班数据 */
  bmFailHandlerClassVoList: FailHandlerClass[]
}
/** 一键分班 */
export declare const placementClassApi: (
  params: PlacementClassReq
) => AxiosPromise<ResponseBase<PlacementClassRes, any>>

/** 确认分班入参 */
export declare interface PlacementConfirmedClassReq {
  bmPlacementConfirmedClassRequests: {
    /** 班级名称 */
    classGradeName: string
    /** 意向时间 */
    intentionCurTime: IntentionTimeEnum
    /** 教师ID */
    teacherId: number
    /** 教师名称 */
    teacherName: string
    /** 教室ID */
    classroomId: number
    /** 教室名称 */
    classroomName: string
    /** 课程类型:可用值:python,cpp,scratch */
    curType: CourseTypeEnum
    /** 课程归属类型 长期 短期:可用值:try,long */
    productType: ClassGradeTypeEnum
    /** 学生信息 */
    stuInfoList: StuInfo[]
  }[]
}
/** 确认分班 */
export declare const placementConfirmedClassApi: (
  params: PlacementConfirmedClassReq
) => AxiosPromise<ResponseBase<object, any>>

/** 待分班详情入参 */
export declare interface HandlerClassDetailReq {
  id: number
}

/** 待分班详情出参 */
export declare interface HandlerClassDetailRes {
  /** 主键 id */
  id: number
  /** 学生 id */
  stuId: number
  /** 学生姓名 */
  stuName: string
  /** 意向上课时间:可用值:short_monday_up_one,short_monday_down_one,short_monday_down_two,short_tuesday_up_one,short_tuesday_down_one,short_tuesday_down_two,short_wednesday_up_one,short_wednesday_down_one,short_wednesday_down_two,short_thursday_up_one,short_thursday_down_one,short_thursday_down_two,short_friday_up_one,short_friday_down_one,short_friday_down_two,long_saturday_up_one,long_saturday_down_one,long_saturday_down_two,long_sunday_up_one,long_sunday_down_one,long_sunday_down_two */
  intentionCurTime: IntentionTimeEnum
  /** 核销时间 */
  consumeTime: string
  /** 课程类型:可用值:python,cpp,scratch */
  curType: CourseTypeEnum
  /** 课程归属类型 长期 短期:可用值:try,long */
  productType: ClassGradeTypeEnum
  /** 分班状态：待分班、已分班:可用值:to_handler_class,to_confirmed,handler_class_ed */
  handlerClassStatus: HandlerClassStatusEnum
}

/** 待分班详情 */
export declare const getHandlerClassDetailApi: (
  params: HandlerClassDetailReq
) => AxiosPromise<ResponseBase<HandlerClassDetailRes, any>>
