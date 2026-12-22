import { requestGet, requestPost } from '@/utils/request'
import { dynamicPathParams } from '@/utils/apiPath'
import {
  NoticePageListRes,
  NoticePageListRep,
  SendNoticeRes,
  NoticeDetailRes,
  NoticeDetailRep,
} from './notice.d'

// 分页查询
export const getNoticePageListApi = (params: NoticePageListRes) =>
  requestGet<NoticePageListRes, NoticePageListRep>('/sys-notice/page', params)

// 站内信发送
export const sendNoticeApi = (params: SendNoticeRes) =>
  requestPost<SendNoticeRes, object>('/sys-notice/send', params)

// 站内信详情
export const getNoticeDetailApi = (params: NoticeDetailRes) => {
  const [path, newParams] = dynamicPathParams<NoticeDetailRes>(
    '/sys-notice/detail/',
    ['id'],
    params
  )
  return requestGet<NoticeDetailRes, NoticeDetailRep>(path, newParams)
}
