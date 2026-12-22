import { requestGet } from '@/utils/request'
import {
  HomeCount,
  HomeBuyReq,
  HomeBuyRes,
  HomeProportion,
  HomeCourseWorkRes,
} from './home.d'

/** 首页-数量统计 */
export const getHomeCountApi = () =>
  requestGet<object, HomeCount>('/bm-home/count', {})

/** 首页-购买折线图 */
export const getHomeBuyApi = (params: HomeBuyReq) =>
  requestGet<HomeBuyReq, HomeBuyRes>('/bm-home/buy', params)

/** 首页-学生占比饼图 */
export const getHomeProportionApi = () =>
  requestGet<object, HomeProportion[]>('/bm-home/proportion', {})

/** 首页-最近课程-最近作业 */
export const getHomeCourseWorkApi = () =>
  requestGet<object, HomeCourseWorkRes>('/bm-home/course-work', {})
