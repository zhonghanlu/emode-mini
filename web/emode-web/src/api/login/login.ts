import { requestPost, requestGet } from '@/utils/request'
import {
  AuthLoginReq,
  AuthLoginRes,
  CaptchaImageRes,
  UserDetailBaseRes,
  UserDetailMenuRep,
} from '@/api/login/login.d'

// 登录方法
export const loginApi = (params: AuthLoginReq) =>
  requestPost<AuthLoginReq, AuthLoginRes>('/sys-auth/login', params)

// 退出登录
export const logoutApi = () =>
  requestPost<object, object>('/sys-auth/logout', {})

// 获取验证码是否开启
export const getCaptchaEnableApi = () =>
  requestGet<object, boolean>('/sys-auth/captcha-enable', {})

// 生成验证码
export const getCaptchaImageApi = () =>
  requestGet<object, CaptchaImageRes>('/sys-captcha/captcha-image', {})

// 获取用户基本信息
export const getUserDetailBaseApi = () =>
  requestGet<object, UserDetailBaseRes>('/sys-auth/user-detail-base', {})

// 获取用户基本路由信息
export const getUserDetailMenuApi = () =>
  requestGet<object, UserDetailMenuRep>('/sys-auth/user-detail-router', {})
