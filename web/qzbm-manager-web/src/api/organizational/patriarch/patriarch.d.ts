import { AxiosPromise } from 'axios'
import {
  RequestPage,
  ResponsePage,
  ResponseBase,
  ClassGradeTypeEnum,
} from '@/api/types.d'
import { CourseTypeEnum } from '@/api/course/up/up.d'

/** 家长信息 */
export interface Patriarch {
  /** 家长主键ID */
  id: number
  /** 家长姓名 */
  patName: string
  /** 家长头像 */
  patAvatarId?: number
  /** 家长头像URL */
  patAvatarUrl?: string
  /** 家长手机号 */
  patPhone: string
  /** 家长微信 */
  patWx?: string
  /** 家长地址 */
  patAddress?: string
}

/** 家长分页入参 */
export declare interface PatriarchPageListReq extends RequestPage {
  /** 家长姓名 */
  patName?: string
  /** 家长手机号 */
  patPhone?: string
}

/** 家长分页出参 */
export declare type PatriarchPageListRes = ResponsePage<Patriarch>

/** 家长分页 */
export declare const getPatriarchPageListApi: (
  params: PatriarchPageListReq
) => AxiosPromise<ResponseBase<PatriarchPageListRes, any>>

/** 新增家长入参 */
export declare type AddPatriarchReq = Omit<Patriarch, 'id'>

/** 新增家长*/
export declare const addRoleApi: (
  params: AddPatriarchReq
) => AxiosPromise<ResponseBase<object, any>>

/** 修改家长入参 */
export declare interface UpdatePatriarchReq extends AddPatriarchReq {
  /** 主键id */
  id: number
}

/** 修改家长 */
export declare const updatePatriarchApi: (
  params: UpdatePatriarchReq
) => AxiosPromise<ResponseBase<object, any>>

/** 删除家长入参 */
export declare type DeletePatriarchReq = Pick<Patriarch, 'id'>

/** 删除家长 */
export declare const deletePatriarchApi: (
  params: DeletePatriarchReq
) => AxiosPromise<ResponseBase<object, any>>

/** 家长详情入参 */
export declare type PatriarchDetailReq = Pick<Patriarch, 'id'>

/** 家长详情出参 */
export declare type PatriarchDetailRes = Patriarch

/** 家长详情 */
export declare const getPatriarchDetailApi: (
  params: PatriarchDetailReq
) => AxiosPromise<ResponseBase<Patriarch, any>>

/** 家长关联的孩子信息入参 */
export declare type PatriarchChildrenDetailReq = Pick<Patriarch, 'id'>

export declare interface StuClassHour {
  /** 主键ID */
  id: number
  /** 课时类型 可用值:python,cpp,scratch */
  classHourType: CourseTypeEnum
  /** 课时 */
  classHour: number
}

export declare interface ClassGrade {
  /** 主键ID */
  id: number
  /** 班级名称 */
  classGradeName: string
  /** 课程类型 可用值:python,cpp,scratch */
  curType: string
  /** 课程归属类型 可用值:try,long */
  classGradeType: ClassGradeTypeEnum
}

export declare interface StuInfo {
  /** 学生ID */
  stuId: number
  /** 学生姓名 */
  stuName: string
  /** 班级信息 */
  bmClassGradeVoList: ClassGrade[]
  /** 课时信息 */
  bmStuClassHourVoList: StuClassHour[]
}

/** 家长关联的孩子信息出参 */
export declare interface PatriarchChildrenDetailRes {
  /** 家长主键ID */
  id: number
  /** 家长姓名 */
  patName: string
  /** 关联学生信息 */
  stuInfoList: StuInfo[]
}

/** 家长关联的孩子信息 */
export declare const getPatriarchChildrenDetailApi: (
  params: PatriarchDetailReq
) => AxiosPromise<ResponseBase<PatriarchChildrenDetailRes, any>>

/** 家长信息下拉入参 */
export declare type PatriarchInfoPullReq = Pick<Patriarch, 'patName'>

/** 家长信息下拉出参 */
export declare type PatriarchInfoPullRes = Pick<
  Patriarch,
  'id' | 'patName' | 'patAvatarUrl' | 'patPhone'
>
