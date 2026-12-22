import { AxiosPromise } from 'axios'
import {
  ResponseBase,
  RequestPage,
  ResponsePage,
  YesOrNoEnum,
} from '@/api/types.d'

/** 问题类型 */
export enum ProblemTypeEnum {
  S_CHOICE = 's_choice',
  M_CHOICE = 'm_choice',
  ESTIMATE = 'estimate',
  OPERATION = 'operation',
}

/** 问题等级 */
export enum ProblemLevelEnum {
  ONE = 1,
  TWO = 2,
  THREE = 3,
  FOUR = 4,
  FIVE = 5,
}

/** 题目列表分页入参 */
export declare interface QuestionPageListReq extends RequestPage {
  /** 题目状态:可用值:yes,no,ignore */
  problemStatus?: YesOrNoEnum
  /** 分类id */
  categoryId?: number
  /** 标签idList */
  labelIdList?: number[]
  /** 问题类型：单选：S_CHOICE；多选：M_CHOICE；判断：ESTIMATE；操作：OPERATION,可用值:s_choice,m_choice,estimate,operation */
  problemType?: ProblemTypeEnum
  /** 问题描述 */
  problemDescription?: string
  /** 问题编号 */
  problemNo?: number
}

export declare interface SimpleOption {
  optionId?: number
  problemOption: string
  problemOContent: string
  isEdit?: boolean
  isNew?: boolean
  isAnswer?: boolean
}

export declare interface SimpleAnswer {
  answerId: number
  answer: string
  answerVal: string
  answerOptionId: number
}

export declare interface SimpleQquestion {
  bmOjOptionDetailVoList: SimpleOption[]
  bmOjAnswerDetailVoList: SimpleAnswer[]
}

export declare interface OperationOption {
  operationId?: number
  memoryLimit: number
  timeLimit: number
  title: string
  input: string
  output: string
  exampleInput: string
  exampleOutput: string
}

export declare interface OperationCase {
  caseId?: number
  inputCase: string
  outputCase: string
  isEdit?: boolean
  isNew?: booleans
}

export default interface OperationQuestion {
  bmOjOperationVo: OperationOption
  bmOjCaseDetailVoList: OperationCase[]
}

/** 题目 */
export declare interface Question {
  /** 主键id */
  id: number
  /** 问题编号 */
  problemNo: number
  /** 问题类型：单选：S_CHOICE；多选：M_CHOICE；判断：ESTIMATE；操作：OPERATION,可用值:s_choice,m_choice,estimate,operation */
  problemType: ProblemTypeEnum
  /** 问题描述 */
  problemDescription?: string
  /** 问题分值 */
  problemScore: number
  /** 问题难易等级 */
  problemLevel: ProblemLevelEnum
  /** 多级 */
  problemCategory?: string
  /** 本级id */
  problemCategoryId: number
  /** 多级 连带父级 */
  problemCategoryAncestors?: string
  /** 提交量 */
  problemSubNum?: number
  /** 通过 */
  problemAcNum?: number
  /** 题目状态:可用值:yes,no,ignore */
  problemStatus?: YesOrNoEnum
  /** 标签列表 */
  bmOjLabelSimpleVoList?: {
    id: number
    labelName: string
  }[]
  labelList?: {
    id: number
    labelName: string
  }[]
  /** 非操作题 */
  simpleProblemVo?: SimpleQquestion
  /** 操作题 */
  operationProblemVo?: OperationQuestion
}

/** 题目列表分页入参 */
export declare type QuestionPageListRes = ResponsePage<Question>

/** 题目列表分页 */
export declare const getQuestionPageListApi: (
  params: QuestionPageListReq
) => AxiosPromise<ResponseBase<QuestionPageListRes, any>>

/** 题目新增入参 */
export declare interface AddQuestionReq {
  /** 问题类型：单选：S_CHOICE；多选：M_CHOICE；判断：ESTIMATE；操作：OPERATION,可用值:s_choice,m_choice,estimate,operation */
  problemType: ProblemTypeEnum
  /** 问题描述 */
  problemDescription?: string
  /** 问题分值 */
  problemScore: number
  /** 问题难易等级 */
  problemLevel: ProblemLevelEnum
  /** 本级id */
  problemCategoryId: number
  /** 标签列表 */
  problemLabelIdList: number[]
  /** 非操作题 */
  bmOjOptionRequestList?: SimpleOption[]
  /** 非操作题答案 */
  answerList?: number[]
  /**  */
  bmOjOperationRequest?: OperationOption
  bmOjCaseRequestList?: OperationCase[]
}

/** 题目新增 */
export declare const addQuestionApi: (
  params: addQuestionReq
) => AxiosPromise<ResponseBase<object, any>>

/** 题目修改入参 */
export declare interface UpdateQuestionReq extends AddQuestionReq {
  id: number
}

/** 题目修改 */
export declare const updateQuestionApi: (
  params: UpdateQuestionReq
) => AxiosPromise<ResponseBase<object, any>>

/** 删除题目入参 */
export declare type DeleteQuestionReq = Pick<Question, 'id'>

/** 删除题目 */
export declare const deleteQuestionApi: (
  params: DeleteQuestionReq
) => AxiosPromise<ResponseBase<object, any>>

/** 题目详情入参 */
export declare type QuestionDetailReq = Pick<Question, 'id'>

/** 题目详情出参 */
export declare type QuestionDetailRes = Question

/** 题目详情 */
export declare const getQuestionDetailApi: (
  params: QuestionDetailReq
) => AxiosPromise<ResponseBase<Question, any>>

/** 修改题目状态入参 */
export declare interface UpdateQuestionStatusReq {
  id: number
  status: YesOrNoEnum
}
/** 修改题目状态 */
export declare const updateQuestionStatusApi: (
  params: UpdateQuestionStatusReq
) => AxiosPromise<ResponseBase<Question, any>>

/** 新增选项 */
export declare interface AddOptionReq extends SimpleOption {
  problemId: number
}

/** 修改选项 */
export declare interface UpdateOptionReq extends addOptionReq {
  id: number
}

/** 删除选项 */
export declare interface DeleteOptionReq {
  id: number
}

/** 新增答案 */
export declare interface AddAnswerReq extends SimpleAnswer {
  problemId: number
}

/** 修改答案 */
export declare interface UpdateAnswerReq extends addAnswerReq {
  id: number
}

/** 删除答案 */
export declare interface DeleteAnswerReq {
  id: number
}

/** 新增测试用例 */
export declare interface AddCaseReq extends OperationCase {
  problemId: number
}

/** 修改测试用例 */
export declare interface UpdateCaseReq extends addCaseReq {
  id: number
}

/** 删除测试用例 */
export declare interface DeleteCaseReq {
  id: number
}

/** 获取题解入参 */
export declare interface ExplainReq {
  id: number
}
/** 获取题解出参 */
export declare interface ExplainItem {
  id: number
  /** 题解人 */
  explainUsername: string
  /** 题解主体 */
  explainContent: string
}
/** 新增题解入参 */
export declare interface AddExplainReq {
  /** 题解题目id */
  explainProblemId: number
  /** 题解主体 */
  explainContent: string
}
/** 修改题解入参 */
export declare interface UpdateExplainReq {
  id: number
  /** 题解主体 */
  explainContent: string
}
/** 删除题解入参 */
export declare interface DeleteExplainReq {
  id: number
}

/** 获取题解 */
export declare const getExplainApi: (
  params: ExplainReq
) => AxiosPromise<ResponseBase<ExplainItem[], any>>
/** 新增题解 */
export declare const addExplainApi: (
  params: AddExplainReq
) => AxiosPromise<ResponseBase<object, any>>
/** 修改题解 */
export declare const updateExplainApi: (
  params: UpdateExplainReq
) => AxiosPromise<ResponseBase<object, any>>
/** 删除题解 */
export declare const deleteExplainApi: (
  params: DeleteExplainReq
) => AxiosPromise<ResponseBase<object, any>>
