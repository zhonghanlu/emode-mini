import { AxiosPromise } from 'axios'
import { ResponseBase, RequestPage, ResponsePage } from '@/api/types.d'
import { ProblemTypeEnum } from '@/api/student/question/question.d'

/** 试卷评定类型 */
export enum PaperTpTypeEnum {
  /** 系统评定 */
  SYSTEM_REVIEW = 'system_review',
  /** 他评 */
  OTHER_REVIEW = 'other_review',
}

export declare interface OptionDetail {
  optionId: number
  problemOption: string
  problemOContent: string
}

export declare interface SimpleProblemPaper {
  problemId: number
  problemDescription: string
  bmOjOptionDetailVoList: OptionDetail[]
}

export declare interface Operation {
  operationId?: number
  memoryLimit: number
  timeLimit: number
  title: string
  input: string
  output: string
  exampleInput: string
  exampleOutput: string
}

export declare interface OperationProblemPaper {
  problemId: number
  problemDescription: string
  bmOjOperationVo: Operation
}

export declare interface PaperTpItemDetail {
  problemType: ProblemTypeEnum
  simpleProblemPaperVoList: SimpleProblemPaper[]
  operationProblemPaperVoList: OperationProblemPaper[]
}

/** 试卷列表分页入参 */
export declare interface PaperPageListReq extends RequestPage {
  /** 试卷id */
  tpId?: number
  /** 试卷类型id */
  tpCategoryId?: number
  /** 系统评定、他评:可用值:system_review,other_review */
  tpType?: PaperTpTypeEnum
  /** 试卷名称 */
  testPaperName?: string
}

/** 试卷 */
export declare interface PagePaper {
  /** 主键id */
  id: number
  /** 试卷名称 */
  testPaperName?: string
  /** 试卷图片ID */
  picId: number
  /** 试卷图片URL */
  picUrl?: string
  /** 试卷类型id */
  tpCategoryId: number
  /** 试卷类型 */
  tpCategoryName: string
  /** 试卷分数 */
  tpScore: number
  /** 系统评定、他评:可用值:system_review,other_review */
  tpType: PaperTpTypeEnum
  /** 试卷标签 */
  tpLabelName: string
}

/** 试卷 */
export declare interface Paper {
  /** 主键id */
  id: number
  /** 试卷名称 */
  testPaperName?: string
  /** 试卷图片ID */
  picId: number
  /** 试卷图片URL */
  picUrl?: string
  /** 试卷类型id */
  tpCategoryId: number
  /** 试卷类型 */
  tpCategoryName: string
  /** 试卷分数 */
  tpScore: number
  /** 系统评定、他评:可用值:system_review,other_review */
  tpType: PaperTpTypeEnum
  /** 试卷标签 */
  tpLabelName: string
  labelIdList: number[]
  tpLabelList: { labelId: number; labelName: string }[]
  bmOjTpItemDetailVoList: PaperTpItemDetail[]
  operationProblemPaperVoList: OperationProblemPaper[]
}

/** 试卷列表分页入参 */
export declare type PaperPageListRes = ResponsePage<PagePaper>

/** 试卷列表分页 */
export declare const getPaperPageListApi: (
  params: PaperPageListReq
) => AxiosPromise<ResponseBase<PaperPageListRes, any>>

/** 试卷新增入参 */
export declare interface AddPaperReq {
  /** 试卷名称 */
  testPaperName?: string
  /** 试卷图片ID */
  picId: number
  /** 试卷图片URL */
  picUrl?: string
  fullPicUrl?: string
  /** 试卷类型id */
  tpCategoryId: number
  /** 试卷类型 */
  tpCategoryName: string
  /** 试卷分数 */
  tpScore: number
  /** 系统评定、他评:可用值:system_review,other_review */
  tpType: PaperTpTypeEnum
  /** 问题列表 */
  problemIdList?: number[]
  /** 试卷标签id列表 */
  labelIdList: number[]
}

/** 试卷新增 */
export declare const addPaperApi: (
  params: addPaperReq
) => AxiosPromise<ResponseBase<object, any>>

/** 试卷修改入参 */
export declare interface UpdatePaperReq extends AddPaperReq {
  id: number
}

/** 试卷修改 */
export declare const updatePaperApi: (
  params: UpdatePaperReq
) => AxiosPromise<ResponseBase<object, any>>

/** 删除试卷入参 */
export declare type DeletePaperReq = Pick<Paper, 'id'>

/** 删除试卷 */
export declare const deletePaperApi: (
  params: DeletePaperReq
) => AxiosPromise<ResponseBase<object, any>>

/** 试卷详情入参 */
export declare type PaperDetailReq = Pick<Paper, 'id'>

/** 试卷详情出参 */
export declare type PaperDetailRes = Paper

/** 试卷详情 */
export declare const getPaperDetailApi: (
  params: PaperDetailReq
) => AxiosPromise<ResponseBase<Paper, any>>

/** 新增试卷问题入参 */
export declare interface AddQuestionReq {
  /** 试卷ID */
  paperId: number
  /** 题目ID */
  problemId: number
}

/** 新增试卷问题 */
export declare const addQuestionApi: (
  params: AddQuestionReq
) => AxiosPromise<ResponseBase<object, any>>

/** 删除试卷问题入参 */
export declare interface DeleteQuestionReq {
  /** 试卷ID */
  paperId: number
  /** 题目ID */
  problemId: number
}

/** 删除试卷问题 */
export declare const deleteQuestionApi: (
  params: DeleteQuestionReq
) => AxiosPromise<ResponseBase<object, any>>
