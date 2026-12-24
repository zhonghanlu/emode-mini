import { AxiosPromise } from 'axios'
import { ResponseBase, RequestPage, ResponsePage } from '@/api/types.d'
import { UserTypeEnum } from '@/api/login/login.d'

/** 在线用户分页入参 */
export declare interface OnlineUserPageListRes extends RequestPage {
  /** 用户名（模糊匹配） */
  username?: string
  /** 用户类型 */
  userType?: UserTypeEnum
}

/** 在线用户 */
export declare interface OnlineUserItem {
  /** 会话 token 标识 */
  tokenId: string
  /** 用户id */
  userId: number
  /** 用户名 */
  username: string
  /** 用户类型 */
  userType: UserTypeEnum
  /** 登录时间 */
  loginTime: string
  /** 令牌剩余有效期（秒） */
  timeoutSeconds: number
}

/** 在线用户分页出参 */
export declare type OnlineUserPageListRep = ResponsePage<OnlineUserItem>

/** 服务器监控信息 */
export declare interface ServerMonitor {
  /** 主机名 */
  hostName: string
  /** 主机IP */
  hostIp: string
  /** 操作系统名称 */
  osName: string
  /** 操作系统架构 */
  osArch: string
  /** 操作系统版本 */
  osVersion: string
  /** Java 版本 */
  javaVersion: string
  /** Java 厂商 */
  javaVendor: string
  /** JVM 名称 */
  jvmName: string
  /** CPU 核心数 */
  cpuCount: number
  /** 系统 CPU 使用率（百分比） */
  systemCpuUsage: number
  /** 进程 CPU 使用率（百分比） */
  processCpuUsage: number
  /** JVM 已分配内存（字节） */
  jvmTotalMemory: number
  /** JVM 已使用内存（字节） */
  jvmUsedMemory: number
  /** JVM 空闲内存（字节） */
  jvmFreeMemory: number
  /** JVM 最大可用内存（字节） */
  jvmMaxMemory: number
  /** 活跃线程数 */
  liveThreadCount: number
  /** JVM 启动时间 */
  jvmStartTime: string
  /** JVM 运行时长（毫秒） */
  jvmUptime: number
  /** 磁盘总空间（字节） */
  diskTotal: number
  /** 磁盘可用空间（字节） */
  diskUsable: number
  /** Redis 连接状态 */
  redisConnected: boolean
}

/** 服务器监控信息出参 */
export declare const getServerMonitorApi: () => AxiosPromise<
  ResponseBase<ServerMonitor, any>
>

/** 在线用户分页 */
export declare const getOnlineUserPageListApi: (
  params: OnlineUserPageListRes
) => AxiosPromise<ResponseBase<OnlineUserPageListRep, any>>

/** 强制下线在线用户入参 */
export declare interface OnlineUserKickoutReq {
  /** 会话 token 标识 */
  tokenId: string
}

/** 强制下线在线用户 */
export declare const kickoutOnlineUserApi: (
  params: OnlineUserKickoutReq
) => AxiosPromise<ResponseBase<object, any>>
