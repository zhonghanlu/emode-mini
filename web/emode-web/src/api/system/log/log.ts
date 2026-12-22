import { requestGet } from '@/utils/request'
import {
  LoginPageListRes,
  LoginPageListRep,
  OptPageListRes,
  OptPageListRep,
} from './log.d'

// 登入登出日志分页
export const getLoginPageListApi = (params: LoginPageListRes) =>
  requestGet<LoginPageListRes, LoginPageListRep>('/sys-log/login-page', params)

// 用户操作日志分页
export const getOptPageListApi = (params: OptPageListRes) =>
  requestGet<OptPageListRes, OptPageListRep>('/sys-log/opt-page', params)
