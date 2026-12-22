export declare interface ResponseBase<T, R = any> {
  /** 响应码 */
  code: number
  /** 响应消息 */
  msg: string
  /** 数据 */
  data: T
  /** 其他信息 */
  info?: R
  /** 全局唯一操作id */
  requestId: string
}

/** 请求分页参数 */
export declare interface RequestPage {
  /** 分页大小 */
  pageSize: number
  /** 当前页数 */
  pageNum: number
}

/** 响应分页参数 */
export declare interface ResponsePage<T> {
  /** 分页大小 */
  size: number
  /** 当前页数 */
  current: number
  /** 总页数 */
  pages: number
  /** 数据 */
  records: T[]
  /** 总数量 */
  total: number
}

export enum TrueOrFalseEnum {
  TRUE = true,
  FALSE = false,
}

export enum YesOrNoEnum {
  YES = 'yes',
  NO = 'no',
}

export enum YesOrNoOrIgnoreEnum {
  YES = 'yes',
  NO = 'no',
  IGNORE = 'ignore',
}

export enum EnableOrDisableEnum {
  /** 启用 */
  ENABLE = 'enable',
  /** 禁用 */
  DISABLE = 'disable',
}

/** 课程归属类型 可用值:try,long */
export enum ClassGradeTypeEnum {
  /** 短期 */
  TRY = 'try',
  /** 长期 */
  LONG = 'long',
}

/** 查询学校或者年级 */
export enum SchoolOrGradeEnum {
  /** 学校 */
  SCHOOL = 'school',
  /** 年级 */
  GRADE = 'grade',
}
