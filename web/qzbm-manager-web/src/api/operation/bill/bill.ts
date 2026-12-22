import { requestGet } from '@/utils/request'
import { BillReq, BillRes } from './bill.d'

// 总账数据展示
export const getBillPageListApi = (params: BillReq) =>
  requestGet<BillReq, BillRes>('/bm-bill/display', params)
