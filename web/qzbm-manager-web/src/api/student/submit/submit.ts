import { requestGet } from '@/utils/request'
import {
  SubmitDetailReq,
  SubmitPageListReq,
  SubmitPageListRes,
  SubmitPaperDetailReq,
} from './submit.d'
import { dynamicPathParams } from '@/utils/apiPath'

// 题目提交列表分页
export const getSubmitPageListApi = (params: SubmitPageListReq) =>
  requestGet<SubmitPageListReq, SubmitPageListRes>(
    '/bm-oj-submit-history/page',
    params
  )
// 试卷提交列表分页
export const getSubmitPagerPageListApi = (params: SubmitPageListReq) =>
  requestGet<SubmitPageListReq, SubmitPageListRes>(
    '/bm-oj-submit-history/paper-page',
    params
  )

// 题目提交记录详情
export const getSubmitDetail = (params: SubmitDetailReq) => {
  const [path, newParams] = dynamicPathParams<SubmitDetailReq>(
    '/bm-oj-submit-history/detail/',
    ['submitId', 'problemId'],
    params
  )
  return requestGet<SubmitDetailReq, object>(path, newParams)
}

// 试卷提交记录详情
export const getSubmitPaperDetail = (params: SubmitPaperDetailReq) => {
  return requestGet<SubmitPaperDetailReq, object>(
    '/bm-oj-submit-history/paper-detail',
    params
  )
}
