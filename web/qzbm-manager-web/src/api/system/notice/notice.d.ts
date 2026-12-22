import { AxiosPromise } from 'axios'
import { ResponseBase, RequestPage, ResponsePage } from '@/api/types.d'

/** 消息的类型 */
export enum NoticeTypeEnum {
  /** 本地 */
  LOCAL = 'local',
  /** 短信 */
  MSG = 'msg',
  /** 邮箱 */
  EMAIL = 'email',
}

/** 消息状态 */
export enum MessageStatusEnum {
  /** 广播 */
  BROADCAST = 'broadcast',
  /** 独立 */
  ALONE = 'alone',
}

/** 参数列表分页入参 */
export declare interface NoticePageListRes extends RequestPage {
  /** 消息标头 */
  title?: string
  /** 消息的类型,可用值:local,msg,email */
  noticeType?: NoticeTypeEnum
  /** 消息状态,可用值:broadcast,alone */
  messageStatus?: MessageStatusEnum
}

/** 参数配置 */
export declare interface Notice {
  /** 主键id */
  id: number
  /** 消息标题 */
  title: string
  /** 消息内容 */
  content: string
  /** 接收人 */
  receiveNameList: string[]
  /** 发送人 */
  sendName: string
  /** 消息的类型,可用值:local,msg,email */
  noticeType: NoticeTypeEnum
  /** 发送时间 */
  sendTime: string
  /** 消息状态,可用值:broadcast,alone */
  messageStatus: MessageStatusEnum
}

/** 参数列表分页入参 */
export declare type NoticePageListRep = ResponsePage<Notice>

/** 分页查询 */
export declare const getNoticePageListApi: (
  params: NoticePageListRes
) => AxiosPromise<ResponseBase<NoticePageListRep, any>>

export declare interface SysSendRequest {
  userId: number
  phone: string
  email: string
}

/** 站内信发送入参 */
export declare type SendNoticeRes = Omit<
  Notice,
  'id' | 'seandName' | 'sendTime'
> & {
  sysSendRequestList: SysSendRequest[]
}

/** 站内信发送 */
export declare const sendNoticeApi: (
  params: SendNoticeRes
) => AxiosPromise<ResponseBase<object, any>>

/** 站内信详情入参 */
export declare interface NoticeDetailRes {
  /** 主键 */
  id?: number
}

/** 站内信详情出参 */
export declare type NoticeDetailRep = Notice

/** 站内信详情 */
export declare const getNoticeDetailApi: (
  params: NoticeDetailRes
) => AxiosPromise<ResponseBase<NoticeDetailRep, any>>
