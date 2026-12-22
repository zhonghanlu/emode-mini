import { AxiosPromise } from 'axios'
import {
  RequestPage,
  ResponsePage,
  ResponseBase,
  YesOrNoEnum,
} from '@/api/types.d'
/** 课程类型 */
export enum CourseTypeEnum {
  PYTHON = 'python',
  CPP = 'cpp',
  SCRATCH = 'scratch',
  OTHER = 'other',
}

/** 课程状态 */
export enum CourseStatusEnum {
  /** 待上课 */
  WAIT_FOR_CLASS = 'wait_for_class',
  /** 已上课 */
  CLASS_HAS_STARTED = 'class_has_started',
  /** 已结束 */
  CLASS_HAS_END = 'class_has_end',
  /** 已过期 */
  CLASS_HAS_EXPIRE = 'class_has_expire',
}

/** 签到状态 */
export enum SignStatusEnum {
  /** 待签到 */
  WAIT_ARRIVED = 'wait_arrived',
  /** 已签到 */
  ARRIVED = 'arrived',
  /** 未签到 */
  NON_ARRIVED = 'non_arrived',
}

/** 学生签到信息 */
export declare interface CourseStuSign {
  /** 签到主键id */
  signId: number
  /** 学生id */
  stuId: number
  /** 学生姓名 */
  stuName: string
  /** 签到状态:可用值:wait_arrived,arrived,non_arrived */
  signStatus: SignStatusEnum
}

/** 课中图片信息 */
export declare interface CourseStuPicItem {
  /** 文件id */
  fileId: number
  /** 文件url */
  fileUrl: string
}

/** 学生课中信息 */
export declare interface CourseStuPic {
  /** 学生id */
  stuId: number
  /** 学生姓名 */
  stuName: string
  /** 课中图片列表 */
  picList: CourseStuPicItem[]
  /** 前端使用的图片URL列表（处理后） */
  picUrlList?: string[]
}

/** 课堂作业与讲义类型 */
export enum CourseNotesType {
  /** 讲义 */
  HANDOUTS = 'handouts',
  /** 作业 */
  TASK = 'task',
}

/** 课堂作业与讲义 */
export declare interface CourseNotes {
  /** 主键id */
  bcnId: number
  /** 文件类型：讲义；作业:可用值:handouts,task */
  fileType: CourseNotesType
  /** 文件Url */
  fileUrl: string
}

/** 周几 */
export enum WeekOneEnum {
  /** 周日 */
  SUNDAY = 0,
  /** 周一 */
  MONDAY = 1,
  /** 周二 */
  TUESDAY = 2,
  /** 周三 */
  WEDNESDAY = 3,
  /** 周四 */
  THURSDAY = 4,
  /** 周五 */
  FRIDAY = 5,
  /** 周六 */
  SATURDAY = 6,
}

/** 课程 */
export declare interface Course {
  /** 主键 ID */
  id: number
  /** 课程类型:可用值:python,cpp,scratch */
  courseType: CourseTypeEnum
  /** 课程名称 */
  courseName: string
  /** 周几 */
  weekOne: WeekOneEnum
  /** 课程开始时间 */
  courseStartTime: string
  /** 课程结束时间 */
  courseEndTime: string
  /** 班级人数 */
  classPersonSize: number
  /** 教室 id */
  classRoomId: number
  /** 教室名称 */
  classRoomName: string
  /** 教师 id */
  teaId: number
  /** 教师名称 */
  teaName: string
  /** 班级 id */
  classGradeId: number
  /** 班级名称 */
  classGradeName: string
  /** 课程状态 */
  courseStatus: CourseStatusEnum
  /** 学生签到信息 */
  bmCourseStuSignVoList: CourseStuSign[]
  /** 学生课中信息 */
  bmCourseStuPicVoList: CourseStuPic[]
  /** 课堂作业与讲义 */
  bmCourseNotesVoList: CourseNotes[]
  /** 已经分配作业id */
  distributeTpId: number
}

/** 课程分页查询入参 */
export declare interface CoursePageListReq extends RequestPage {
  /** 课程类型,可用值:python,cpp,scratch */
  courseType?: CourseTypeEnum
  /** 课程名称 */
  courseName?: string
  /** 周几 */
  weekOne?: WeekOneEnum
  /** 课程开始时间 */
  courseStartTime?: string
  /** 课程结束时间 */
  courseEndTime?: string
  /** 教室名称 */
  classRoomName?: string
  /** 教师名称 */
  teaName?: string
  /** 班级名称 */
  classGradeName?: string
  /** 课程状态 */
  courseStatus?: CourseStatusEnum
  /** 非课表课程 */
  scheduleFlag?: YesOrNoEnum
}
/** 课程分页查询出参 */
export declare type CoursePageListRes = ResponsePage<Course>
/** 课程分页查询 */
export declare const getCoursePageListApi: (
  params: CoursePageListReq
) => AxiosPromise<ResponseBase<CoursePageListRes, any>>

/** 新增课程入参 */
export declare interface AddCourseReq {
  /** 课程类型:可用值:python,cpp,scratch */
  courseType?: CourseTypeEnum
  /** 课程名称 */
  courseName: string
  /** 课程开始时间 */
  courseStartTime: string
  /** 课程结束时间 */
  courseEndTime: string
  /** 班级人数 */
  classPersonSize: number
  /** 教室 id */
  classRoomId?: number
  /** 教室名称 */
  classRoomName?: string
  /** 教师 id */
  teaId?: number
  /** 教师名称 */
  teaName?: string
  /** 班级 id */
  classGradeId?: number
  /** 班级名称 */
  classGradeName?: string
  /** 周几 */
  weekOne?: WeekOneEnum
}
/** 新增课程 */
export declare const addCourseApi: (
  params: AddCourseReq
) => AxiosPromise<ResponseBase<object, any>>

/** 修改课程入参 */
export declare interface UpdatedCourseReq extends AddCourseReq {
  /** 主键 ID */
  id: number
  /** 课程状态 */
  courseStatus?: CourseStatusEnum
}
/** 修改课程 */
export declare const updatedCourseApi: (
  params: UpdatedCourseReq
) => AxiosPromise<ResponseBase<object, any>>

/** 删除课程入参 */
export declare type DeleteCourseReq = Pick<UpdatedCourseReq, 'id'>
/** 删除课程 */
export declare const deleteCourseApi: (
  params: DeleteCourseReq
) => AxiosPromise<ResponseBase<object, any>>

/** 课程详情入参 */
export declare type CourseDetailReq = Pick<UpdatedCourseReq, 'id'>
/** 课程详情出参 */
export declare type CourseDetailRes = Course
/** 课程详情 */
export declare const getCourseDetailApi: (
  params: CourseDetailReq
) => AxiosPromise<ResponseBase<Course, any>>

/** 课程结束入参 */
export declare interface FinishCourseReq {
  /** 课程 ID */
  courseId: number
}
/** 课程结束 */
export declare const finishCourseApi: (
  params: FinishCourseReq
) => AxiosPromise<ResponseBase<object, any>>

/** 课堂讲义与作业入参 */
export declare interface StuClassNotesReq {
  /** 课程 ID */
  courseId: number
  /** 讲义 ID */
  handoutsIdList?: number[]
  /** 作业 ID */
  taskIdList?: number[]
}
/** 课堂讲义与作业 */
export declare const stuClassNotesApi: (
  params: StuClassNotesReq
) => AxiosPromise<ResponseBase<object, any>>

/** 学生状态图片信息 */
export declare interface StuClassPicInfo {
  /** 学生 ID */
  stuId: number
  /** 图片信息 */
  picIdList: number[]
}

/** 学生课中图片入参 */
export declare interface StuClassPicReq {
  /** 课程 ID */
  courseId: number
  /** 学生 ID */
  stuId: number
  /** 课中状态信息 图片id */
  picId: number
}
/** 学生课中图片 */
export declare const stuClassPicApi: (
  params: StuClassPicReq
) => AxiosPromise<ResponseBase<object, any>>

/** 删除学生课中图片入参 */
export declare type DeleteStuClassPicReq = StuClassPicReq
/** 删除学生课中图片 */
export declare const deleteStuClassPicApi: (
  params: DeleteStuClassPicReq
) => AxiosPromise<ResponseBase<object, any>>

/** 学生签到信息 */
export declare interface StuSignStatusInfo {
  /** 学生 ID */
  stuId: number
  /** 学生签到状态 */
  signStatus: SignStatusEnum
}
/** 学生课程签到入参 */
export declare interface StuSignInReq {
  /** 课程 ID */
  courseId: number
  /** 学生签到信息 */
  stuSignStatusInfoList: StuSignStatusInfo[]
}
/** 学生课程签到 */
export declare const stuSignInApi: (
  params: StuSignInReq
) => AxiosPromise<ResponseBase<object, any>>

/** 课程对应学生信息入参 */
export declare type CourseStuInfoReq = Pick<UpdatedCourseReq, 'id'>
/** 课程对应学生信息 */
export declare interface CourseStuInfo {
  /** 学生 ID */
  stuId: number
  /** 学生姓名 */
  stuName: string
}
/** 课程对应学生信息出参 */
export declare type CourseStuInfoRes = CourseStuInfo[]
/** 课程对应学生信息 */
export declare const getCourseStuInfoApi: (
  params: CourseStuInfoReq
) => AxiosPromise<ResponseBase<CourseStuInfo[], any>>
