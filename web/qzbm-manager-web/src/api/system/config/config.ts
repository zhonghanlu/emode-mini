import { requestGet, requestPost } from '@/utils/request'
import {
  ConfigPageListRes,
  ConfigPageListRep,
  AddConfigRes,
  UpdateConfigRes,
  DeleteConfigRes,
  ConfigDetailRes,
  ConfigDetailRep,
} from './config.d'
import { dynamicPathParams } from '@/utils/apiPath'

// 参数列表分页
export const getConfigPageListApi = (params: ConfigPageListRes) =>
  requestGet<ConfigPageListRes, ConfigPageListRep>('/sys-config/page', params)

// 参数新增
export const addConfigApi = (params: AddConfigRes) =>
  requestPost<AddConfigRes, object>('/sys-config/add', params)

// 参数修改
export const updateConfigApi = (params: UpdateConfigRes) =>
  requestPost<UpdateConfigRes, object>('/sys-config/update', params)

// 删除参数
export const deleteConfigApi = (params: DeleteConfigRes) =>
  requestPost<object, object, DeleteConfigRes>('sys-config/del', {}, {}, params)

// 参数详情
export const getConfigDetailApi = (params: ConfigDetailRes) => {
  const [path, newParams] = dynamicPathParams<ConfigDetailRes>(
    '/sys-config/detail/',
    ['id'],
    params
  )
  return requestGet<ConfigDetailRes, ConfigDetailRep>(path, newParams)
}
