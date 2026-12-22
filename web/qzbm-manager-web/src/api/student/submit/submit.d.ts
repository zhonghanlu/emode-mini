import { RequestPage, ResponsePage, CourseTypeEnum } from '@/api/types.d'
import { ProblemTypeEnum } from '@/api/question/question.d'

export enum SubmitTypeEnum {
  SIMPLE = 'simple',
  PAPER = 'paper',
}

export enum SubmitStatusEnum {
  STATUS_NOT_SUBMITTED = 'Not Submitted',
  STATUS_CANCELLED = 'Cancelled',
  STATUS_PRESENTATION_ERROR = 'Presentation Error',
  STATUS_COMPILE_ERROR = 'Compile Error',
  STATUS_WRONG_ANSWER = 'Wrong Answer',
  STATUS_ACCEPTED = 'Accepted',
  STATUS_TIME_LIMIT_EXCEEDED = 'Time Limit Exceeded',
  STATUS_MEMORY_LIMIT_EXCEEDED = 'Memory Limit Exceeded',
  STATUS_RUNTIME_ERROR = 'Runtime Error',
  STATUS_SYSTEM_ERROR = 'System Error',
  STATUS_PENDING = 'Pending',
  STATUS_COMPILING = 'Compiling',
  STATUS_JUDGING = 'Judging',
  STATUS_PARTIAL_ACCEPTED = 'Partial Accepted',
  STATUS_SUBMITTING = 'Submitting',
  STATUS_SUBMITTED_FAILED = 'Submitted Failed',
  STATUS_NULL = 'No Status',
}

/** 提交列表分页入参 */
export declare interface SubmitPageListReq extends RequestPage {
  /** 问题类型：单选：S_CHOICE；多选：M_CHOICE；判断：ESTIMATE；操作：OPERATION,可用值:s_choice,m_choice,estimate,operation */
  problemType?: ProblemTypeEnum
  /** 学生名称 */
  paperName?: string
  /** 提交类型,可用值:simple,paper */
  submitType?: SubmitTypeEnum
  /** 语言 */
  language?: CourseTypeEnum
  /** 提交状态,可用值:judge_compile_error,judge_compile_success,to_judge,judge_success,ac_success,ac_fail */
  submitStatus?: SubmitStatusEnum
}

/** 提交 */
export declare interface Submit {
  id: number
  stuName: string
  problemId: number
  language: CourseTypeEnum
  submitType: SubmitTypeEnum
  status: SubmitStatusEnum
  optTime: number
  optMemory: number
  score: number
  createTime: string
}

/** 提交列表分页出参 */
export declare type SubmitPageListRes = ResponsePage<Submit>

export declare interface SubmitDetailReq {
  /** 提交ID */
  submitId: number
  /** 题目ID */
  problemId: number
}
export declare interface SubmitPaperDetailReq {
  /** 提交ID */
  submitId?: number
  /** 试卷ID */
  paperId: number
  /** 关联ID */
  onlyRelationId: number
  /** 时间 */
  createTime: string
}
