import { requestGet, requestPost } from '@/utils/request'
import {
  PaperPageListReq,
  PaperPageListRes,
  AddPaperReq,
  UpdatePaperReq,
  DeletePaperReq,
  PaperDetailReq,
  PaperDetailRes,
  AddQuestionReq,
  DeleteQuestionReq,
} from './paper.d'
import { dynamicPathParams } from '@/utils/apiPath'

// 试卷列表分页
export const getPaperPageListApi = (params: PaperPageListReq) =>
  requestGet<PaperPageListReq, PaperPageListRes>(
    '/bm-oj-test-paper/page',
    params
  )

// 试卷新增
export const addPaperApi = (params: AddPaperReq) =>
  requestPost<AddPaperReq, object>('/bm-oj-test-paper/add', params)

// 试卷修改
export const updatePaperApi = (params: UpdatePaperReq) =>
  requestPost<UpdatePaperReq, object>('/bm-oj-test-paper/update', params)

// 删除试卷
export const deletePaperApi = (params: DeletePaperReq) => {
  const [path, newParams] = dynamicPathParams<DeletePaperReq>(
    '/bm-oj-test-paper/del/',
    ['id'],
    params
  )
  return requestGet<DeletePaperReq, object>(path, newParams)
}

// 试卷详情
export const getPaperDetailApi = (params: PaperDetailReq) => {
  const [path, newParams] = dynamicPathParams<PaperDetailReq>(
    '/bm-oj-test-paper/detail/',
    ['id'],
    params
  )
  return requestGet<PaperDetailReq, PaperDetailRes>(path, newParams)
}

// 新增试卷问题
export const addQuestionApi = (params: AddQuestionReq) =>
  requestPost<AddQuestionReq, object>('/bm-oj-tp-item/add', params)

// 删除试卷问题
export const deleteQuestionApi = (params: DeleteQuestionReq) => {
  const [path, newParams] = dynamicPathParams<DeleteQuestionReq>(
    '/bm-oj-tp-item/del/',
    ['paperId', 'problemId'],
    params
  )
  return requestGet<DeleteQuestionReq, object>(path, newParams)
}
