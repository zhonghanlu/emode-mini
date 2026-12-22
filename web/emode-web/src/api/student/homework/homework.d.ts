import { AxiosPromise } from 'axios'
import { ResponseBase, RequestPage, ResponsePage } from '@/api/types.d'
import { ProblemTypeEnum } from '@/api/question/question.d'

/** 作业列表分页入参 */
export declare interface HomeworkPageListReq extends RequestPage {
  /** 课程名称 */
  courseName?: string
  /** 试卷名称 */
  paperName?: string
}

/** 作业作业 */
export declare interface Homework {
  /** 课程id */
  courseId: number

  /** 课程名称 */
  courseName: string

  /** 作业id */
  paperId: number

  /** 作业名称 */
  testPaperName: string
}

/** 作业列表分页入参 */
export declare type HomeworkPageListRes = ResponsePage<Homework>

/** 作业列表分页 */
export declare const getHomeworkPageListApi: (
  params: HomeworkPageListReq
) => AxiosPromise<ResponseBase<HomeworkPageListRes, any>>

/** 作业完成情况入参 */
export declare interface HomeworkPerformanceReq {
  /** 课程ID */
  courseId: number
  /** 作业ID（试卷ID） */
  paperId: number
}

export declare interface OptFinish {
  /** 题目编号 */
  problemNo: number

  /** 完成时间(s) */
  optTime: number

  /** 问题类型：单选：S_CHOICE；多选：M_CHOICE；判断：ESTIMATE；操作：OPERATION:可用值:s_choice,m_choice,estimate,operation */
  problemType: ProblemTypeEnum

  /** 提交状态 */
  status: string

  /** 得分 */
  singleScore: number

  /** 单题排名 */
  singleRanking: number
}

/** 作业完成情况出参 */
export declare interface HomeworkPerformanceRes {
  /** 排名 */
  ranking: number

  /** 学生id */
  studentId: number

  /** 学生名称 */
  studentName: string

  /** 已解决 */
  solve: number

  /** 总分 */
  totalScore: string

  /** 编程题总耗时(s) */
  optTotalTime: number

  /** 题目完成情况 */
  bmOjOptFinishVoList: OptFinish[]
}

/** 作业完成情况 */
export declare const getHomeworkPerformanceListApi: (
  params: HomeworkPerformanceReq
) => AxiosPromise<ResponseBase<HomeworkPerformanceRes[], any>>

/** 课程分配OJ作业入参 */
export declare interface DistributeOjHomeworkReq {
  /** 课程id */
  courseId: number

  /** 试卷id */
  paperId: number
}
