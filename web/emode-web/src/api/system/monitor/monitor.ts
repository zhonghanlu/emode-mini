import { requestGet, requestPost } from '@/utils/request'
import {
  OnlineUserKickoutReq,
  OnlineUserPageListRes,
  OnlineUserPageListRep,
  ServerMonitor,
} from './monitor.d'

// 服务器监控信息
export const getServerMonitorApi = () =>
  requestGet<object, ServerMonitor>('/sys-monitor/server', {})

// 在线用户分页
export const getOnlineUserPageListApi = (params: OnlineUserPageListRes) =>
  requestGet<OnlineUserPageListRes, OnlineUserPageListRep>(
    '/sys-monitor/online/page',
    params
  )

// 强制下线在线用户
export const kickoutOnlineUserApi = (params: OnlineUserKickoutReq) =>
  requestPost<OnlineUserKickoutReq, object>(
    '/sys-monitor/online/kickout',
    params
  )
