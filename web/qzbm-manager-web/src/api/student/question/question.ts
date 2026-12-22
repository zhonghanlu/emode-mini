import { requestGet, requestPost } from '@/utils/request'
import {
  QuestionPageListReq,
  QuestionPageListRes,
  AddQuestionReq,
  UpdateQuestionReq,
  DeleteQuestionReq,
  QuestionDetailReq,
  QuestionDetailRes,
  AddOptionReq,
  UpdateOptionReq,
  DeleteOptionReq,
  AddAnswerReq,
  UpdateAnswerReq,
  DeleteAnswerReq,
  AddCaseReq,
  UpdateCaseReq,
  DeleteCaseReq,
  UpdateQuestionStatusReq,
  ExplainReq,
  ExplainItem,
  AddExplainReq,
  UpdateExplainReq,
  DeleteExplainReq,
} from './question.d'
import { dynamicPathParams } from '@/utils/apiPath'

// 题目列表分页
export const getQuestionPageListApi = (params: QuestionPageListReq) =>
  requestGet<QuestionPageListReq, QuestionPageListRes>(
    '/bm-oj-problem/page',
    params
  )

// 题目新增
export const addQuestionApi = (params: AddQuestionReq) =>
  requestPost<AddQuestionReq, object>('/bm-oj-problem/add', params)

// 题目修改
export const updateQuestionApi = (params: UpdateQuestionReq) =>
  requestPost<UpdateQuestionReq, object>('/bm-oj-problem/update', params)

// 删除题目
export const deleteQuestionApi = (params: DeleteQuestionReq) => {
  const [path, newParams] = dynamicPathParams<DeleteQuestionReq>(
    '/bm-oj-problem/del/',
    ['id'],
    params
  )
  return requestGet<DeleteQuestionReq, object>(path, newParams)
}

// 题目详情
export const getQuestionDetailApi = (params: QuestionDetailReq) => {
  const [path, newParams] = dynamicPathParams<QuestionDetailReq>(
    '/bm-oj-problem/detail/',
    ['id'],
    params
  )
  return requestGet<QuestionDetailReq, QuestionDetailRes>(path, newParams)
}

// 题目状态
export const updateQuestionStatusApi = (params: UpdateQuestionStatusReq) => {
  const [path, newParams] = dynamicPathParams<UpdateQuestionStatusReq>(
    '/bm-oj-problem/update-status/',
    ['id', 'status'],
    params
  )
  return requestGet<QuestionDetailReq, QuestionDetailRes>(path, newParams)
}

// 新增选项
export const addOptionApi = (params: AddOptionReq) =>
  requestPost<AddOptionReq, object>('/bm-oj-p-option/add', params)

// 修改选项
export const updateOptionApi = (params: UpdateOptionReq) =>
  requestPost<UpdateOptionReq, object>('/bm-oj-p-option/update', params)

// 删除选项
export const deleteOptionApi = (params: DeleteOptionReq) => {
  const [path, newParams] = dynamicPathParams<DeleteOptionReq>(
    '/bm-oj-p-option/del/',
    ['id'],
    params
  )
  return requestGet<DeleteOptionReq, object>(path, newParams)
}

// 新增答案
export const addAnswerApi = (params: AddAnswerReq) =>
  requestPost<AddAnswerReq, object>('/bm-oj-answer/add', params)

// 修改答案
export const updateAnswerApi = (params: UpdateAnswerReq) =>
  requestPost<UpdateAnswerReq, object>('/bm-oj-answer/update', params)

// 删除答案
export const deleteAnswerApi = (params: DeleteAnswerReq) => {
  const [path, newParams] = dynamicPathParams<DeleteAnswerReq>(
    '/bm-oj-answer/del/',
    ['id'],
    params
  )
  return requestGet<DeleteAnswerReq, object>(path, newParams)
}

// 新增测试用例
export const addCaseApi = (params: AddCaseReq) =>
  requestPost<AddCaseReq, object>('/bm-oj-case/add', params)

// 修改测试用例
export const updateCaseApi = (params: UpdateCaseReq) =>
  requestPost<UpdateCaseReq, object>('/bm-oj-case/update', params)

// 删除测试用例
export const deleteCaseApi = (params: DeleteCaseReq) => {
  const [path, newParams] = dynamicPathParams<DeleteCaseReq>(
    '/bm-oj-case/del/',
    ['id'],
    params
  )
  return requestGet<DeleteCaseReq, object>(path, newParams)
}

// 获取题解
export const getExplainApi = (params: ExplainReq) => {
  const [path, newParams] = dynamicPathParams<ExplainReq>(
    '/bm-oj-problem/problem-explain/',
    ['id'],
    params
  )
  return requestGet<ExplainReq, ExplainItem[]>(path, newParams)
}
// 新增题解
export const addExplainApi = (params: AddExplainReq) =>
  requestPost<AddExplainReq, object>('/bm-oj-problem-explain/add', params)

// 修改题解
export const updateExplainApi = (params: UpdateExplainReq) =>
  requestPost<UpdateExplainReq, object>('/bm-oj-problem-explain/update', params)

// 删除题解
export const deleteExplainApi = (params: DeleteExplainReq) => {
  const [path, newParams] = dynamicPathParams<DeleteExplainReq>(
    '/bm-oj-problem-explain/del/',
    ['id'],
    params
  )
  return requestGet<DeleteExplainReq, object>(path, newParams)
}
