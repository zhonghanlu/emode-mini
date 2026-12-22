import { requestGet, requestPost } from '@/utils/request'
import {
  HomeworkPageListReq,
  HomeworkPageListRes,
  HomeworkPerformanceReq,
  HomeworkPerformanceRes,
  DistributeOjHomeworkReq,
} from './homework.d'
import { dynamicPathParams } from '@/utils/apiPath'

// 作业列表分页
export const getHomeworkPageListApi = (params: HomeworkPageListReq) =>
  requestGet<HomeworkPageListReq, HomeworkPageListRes>(
    '/bm-oj-homework-paper/page',
    params
  )

// 作业完成情况
export const getHomeworkPerformanceListApi = (
  params: HomeworkPerformanceReq
) => {
  const [path, newParams] = dynamicPathParams<HomeworkPerformanceReq>(
    '/bm-oj-homework-paper/homework-performance/',
    ['courseId', 'paperId'],
    params
  )
  return requestGet<HomeworkPerformanceReq, HomeworkPerformanceRes[]>(
    path,
    newParams
  )
}

// 课程分配OJ作业
export const distributeOjHomeworkApi = (params: DistributeOjHomeworkReq) =>
  requestPost<DistributeOjHomeworkReq, object>(
    '/bm-course/distribute-oj-homework',
    params
  )
