import { requestGet, requestPost } from '@/utils/request'
import { dynamicPathParams } from '@/utils/apiPath'
import {
  DemoItemPageListRes,
  DemoItemPageListRep,
  AddDemoItemRes,
  UpdateDemoItemRes,
  DeleteDemoItemRes,
  DemoItemDetailRes,
  DemoItem,
} from './demoItem.d'

// 分页查询
export const getDemoItemPageApi = (params: DemoItemPageListRes) =>
  requestGet<DemoItemPageListRes, DemoItemPageListRep>(
    '/example/demo-item/page',
    params
  )

// 新增
export const addDemoItemApi = (params: AddDemoItemRes) =>
  requestPost<AddDemoItemRes, object>('/example/demo-item/add', params)

// 修改
export const updateDemoItemApi = (params: UpdateDemoItemRes) =>
  requestPost<UpdateDemoItemRes, object>('/example/demo-item/update', params)

// 删除
export const deleteDemoItemApi = (params: DeleteDemoItemRes) =>
  requestPost<object, object, DeleteDemoItemRes>(
    '/example/demo-item/del',
    {},
    {},
    params
  )

// 详情
export const getDemoItemDetailApi = (params: DemoItemDetailRes) => {
  const [path, newParams] = dynamicPathParams<DemoItemDetailRes>(
    '/example/demo-item/detail/',
    ['id'],
    params
  )
  return requestGet<DemoItemDetailRes, DemoItem>(path, newParams)
}
