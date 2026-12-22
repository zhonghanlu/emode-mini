import axios from 'axios'
import type { AxiosInstance, AxiosRequestConfig, AxiosPromise } from 'axios'
import { Modal } from 'ant-design-vue'
import { getToken, removeToken } from '@/utils/auth'
import errorCode from '@/utils/errorCode'
import { ResponseBase } from '@/api/types.d'
import { AxiosRequestConfigWidthCustom } from '@/utils/request.d'
import { messageError } from '@/utils/message'

axios.defaults.headers['Content-Type'] = 'application/json;charset=utf-8'

// 是否显示重新登录
export const isRelogin = { show: false }

// 创建axios实例
const axiosInstance: AxiosInstance = axios.create({
  // axios中请求配置有baseURL选项，表示请求URL公共部分
  baseURL: import.meta.env.VITE_APP_BASE_API,
  // 超时
  timeout: 10000,
})

// request拦截器
axiosInstance.interceptors.request.use(
  (_config: AxiosRequestConfig) => {
    const config = _config as AxiosRequestConfigWidthCustom

    if (!config.headers) {
      config.headers = {}
    }
    const token = getToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}` // 让每个请求携带自定义token 请根据实际情况自行修改
    }

    return config
  },
  (error) => {
    console.log(error)
    Promise.reject(error)
  }
)

// 响应拦截器
axiosInstance.interceptors.response.use(
  (res) => {
    console.log('axiosInstance.interceptors.response')
    console.log(res)
    // 未设置状态码则默认成功状态
    const code = res.data.code
    // 获取错误信息
    const msg = errorCode[code] || res.data.msg || errorCode.default
    // 二进制数据则直接返回
    if (
      res.request.responseType === 'blob' ||
      res.request.responseType === 'arraybuffer'
    ) {
      return res.data
    }
    if (code === 401 || code === 403) {
      // message.error(msg)
      if (!isRelogin.show) {
        isRelogin.show = true
        Modal.error({
          content: '登录状态已过期，您可以继续留在该页面，或者重新登录',
          title: '系统提示',
          okText: '重新登录',
          cancelText: '取消',
          onOk() {
            removeToken()
            window.location.href = '/index'
          },
        })
      }
      return Promise.reject(
        new Error('无效的会话，或者会话已过期，请重新登录。')
      )
    }
    if (code === 500) {
      messageError(msg, 5 * 1000)
      return Promise.reject(res.data)
    }
    if (code === 601) {
      messageError(msg, 5 * 1000)
      return Promise.reject(res.data)
    }
    if (code !== 200) {
      messageError(msg, 5 * 1000)
      return Promise.reject(res)
    }
    return res
  },
  (error) => {
    console.log(`err: ${error}`)
    let { message: errorMessage } = error
    if (errorMessage === 'Network Error') {
      errorMessage = '后端接口连接异常'
    } else if (errorMessage.includes('timeout')) {
      errorMessage = '系统接口请求超时'
    } else if (errorMessage.includes('Request failed with status code')) {
      errorMessage = `系统接口${errorMessage.substr(errorMessage.length - 3)}异常`
    }
    messageError(errorMessage, 5 * 1000)
    return Promise.reject(error)
  }
)

// export default service

export const requestPost = <T, R, S = AxiosRequestConfigWidthCustom, U = any>(
  url: string,
  data: T,
  config: AxiosRequestConfigWidthCustom = {},
  params: U = {} as U
): AxiosPromise<ResponseBase<R>> =>
  axiosInstance<any, ResponseBase<R, S>, any>({
    url,
    method: 'POST',
    data,
    params,
    ...((config || {}) as AxiosRequestConfig),
  })

export const requestGet = <T, R, S = AxiosRequestConfigWidthCustom>(
  url: string,
  params: T,
  config: AxiosRequestConfigWidthCustom = {}
): AxiosPromise<ResponseBase<R>> =>
  axiosInstance<any, ResponseBase<R, S>, any>({
    url,
    method: 'GET',
    params,
    ...((config || {}) as AxiosRequestConfig),
  })
