import { AxiosPromise } from 'axios'
import { RequestPage, ResponsePage, YesOrNoOrIgnoreEnum } from '../../types'

/** 机构 */
export interface Org {
  /** 机构id */
  id: number
  /** 机构名称 */
  orgName: string
  /** 机构地址 */
  orgAddress: string
  /** 机构经度 */
  orgLongitude?: string
  /** 机构纬度 */
  orgLatitude?: string
  /** 机构描述 */
  orgDescribed?: string
  /** 机构状态 是否地图注册:可用值:yes,no,ignore */
  orgStatus?: YesOrNoOrIgnoreEnum
  /** 机构负责人A */
  orgHeadA?: string
  /** 机构负责人B */
  orgHeadB?: string
  /** 机构营业执照 */
  orgBusinessLicenseId?: number
  /** 机构营业执照Url */
  orgBusinessLicenseUrl?: string
}

/** 机构分页入参 */
export declare interface OrgPageListReq extends RequestPage {
  /** 机构名称 */
  orgName?: string
  /** 机构状态 是否地图注册:可用值:yes,no,ignore */
  orgStatus?: YesOrNoOrIgnoreEnum
}

/** 机构分页出参 */
export declare type OrgPageListRes = ResponsePage<Org>

/** 机构分页查询 */
export declare const getOrgPageListApi: (
  params: OrgPageListReq
) => AxiosPromise<ResponseBase<OrgPageListRes, any>>

/** 新增机构入参 */
export declare type AddOrgReq = Omit<Org, 'id' | 'orgBusinessLicenseUrl'>

/** 新增机构 */
export declare const addOrgApi: (
  params: AddOrgReq
) => AxiosPromise<ResponseBase<object, any>>

/** 修改机构入参 */
export declare type UpdateOrgReq = Omit<Org, 'orgBusinessLicenseUrl'>

/** 修改机构 */
export declare const updateOrgApi: (
  params: UpdateOrgReq
) => AxiosPromise<ResponseBase<object, any>>

/** 删除机构入参 */
export declare type DeleteOrgReq = Pick<Org, 'id'>

/** 删除机构 */
export declare const deleteOrgApi: (
  params: DeleteOrgReq
) => AxiosPromise<ResponseBase<object, any>>

/** 机构详情入参 */
export declare type OrgDetailReq = Pick<Org, 'id'>

/** 机构详情出参 */
export declare type OrgDetailRes = Org

/** 机构详情 */
export declare const getOrgDetailApi: (
  params: OrgDetailReq
) => AxiosPromise<ResponseBase<Org, any>>
