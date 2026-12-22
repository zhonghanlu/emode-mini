import { requestGet, requestPost } from '@/utils/request'
import { dynamicPathParams } from '@/utils/apiPath'
import {
  ${className}PageListRes,
  ${className}PageListRep,
  Add${className}Res,
  Update${className}Res,
  Delete${className}Res,
  ${className}DetailRes,
  ${className},
} from './${businessName}.d'

// 分页查询
export const get${className}PageApi = (params: ${className}PageListRes) =>
  requestGet<${className}PageListRes, ${className}PageListRep>(
    '${apiPath}/page',
    params
  )

// 新增
export const add${className}Api = (params: Add${className}Res) =>
  requestPost<Add${className}Res, object>('${apiPath}/add', params)

// 修改
export const update${className}Api = (params: Update${className}Res) =>
  requestPost<Update${className}Res, object>('${apiPath}/update', params)

// 删除
export const delete${className}Api = (params: Delete${className}Res) =>
  requestPost<object, object, Delete${className}Res>(
    '${apiPath}/del',
    {},
    {},
    params
  )

// 详情
export const get${className}DetailApi = (params: ${className}DetailRes) => {
  const [path, newParams] = dynamicPathParams<${className}DetailRes>(
    '${apiPath}/detail/',
    ['id'],
    params
  )
  return requestGet<${className}DetailRes, ${className}>(path, newParams)
}
