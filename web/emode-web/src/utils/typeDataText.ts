import { UserTypeEnum, SexEnum } from '@/api/login/login.d'
import { MenuTypeEnum } from '@/api/system/permission/permission.d'
import {
  YesOrNoEnum,
  TrueOrFalseEnum,
  YesOrNoOrIgnoreEnum,
  EnableOrDisableEnum,
} from '@/api/types.d'
import { OptTypeEnum, OptMethodEnum } from '@/api/system/log/log.d'
import { MessageStatusEnum, NoticeTypeEnum } from '@/api/system/notice/notice.d'
import { FileDeviceByEnum } from '@/api/system/file/file.d'

/** 获取用户类型文本 */
export const getUserTypeText = (userType: UserTypeEnum | undefined): string => {
  let userTypeText = ''
  switch (userType) {
    case UserTypeEnum.MINI:
      userTypeText = '小程序'
      break
    case UserTypeEnum.MANAGER:
      userTypeText = '管理端'
      break
    case UserTypeEnum.PC:
      userTypeText = 'PC'
      break
    default:
      userTypeText = ''
      break
  }

  return userTypeText
}

export const userTypeList = Object.values(UserTypeEnum).map((item) => {
  const text = getUserTypeText(item)
  const label = text
  return {
    label,
    value: item,
    text,
  }
})

/** 获取性别文本 */
export const getSexText = (sex: SexEnum | undefined): string => {
  let sexText = ''
  switch (sex) {
    case SexEnum.MALE:
      sexText = '男'
      break
    case SexEnum.FEMALE:
      sexText = '女'
      break
    case SexEnum.UNKNOWN:
      sexText = '未知'
      break
    default:
      sexText = ''
      break
  }

  return sexText
}

export const sexList = Object.values(SexEnum).map((item) => {
  const text = getSexText(item)
  return {
    label: text,
    value: item,
    text,
  }
})

/** 菜单类型文本 */
export const getMenuTypeText = (menuType: MenuTypeEnum | undefined): string => {
  let text = ''
  switch (menuType) {
    case MenuTypeEnum.Button:
      text = '按钮'
      break
    case MenuTypeEnum.Menu:
      text = '菜单'
      break
    case MenuTypeEnum.Directory:
      text = '目录'
      break
    default:
      text = ''
      break
  }

  return text
}

export const menuTypeList = Object.values(MenuTypeEnum).map((item) => {
  const text = getMenuTypeText(item)
  const label = text
  return {
    label,
    value: item,
    text,
  }
})

/** TrueOrFalseEnum 文本 */
export const getTrueOrFalseText = (
  item: TrueOrFalseEnum | undefined,
  trueText: string = '是',
  falseText: string = '否'
): string => {
  let text = ''
  switch (item) {
    case TrueOrFalseEnum.TRUE:
      text = trueText
      break
    case TrueOrFalseEnum.FALSE:
      text = falseText
      break
    default:
      text = ''
      break
  }

  return text
}

export const trueOrFalseList = Object.values(TrueOrFalseEnum).map((item) => {
  const text = getTrueOrFalseText(item as TrueOrFalseEnum)
  return {
    label: text,
    value: item,
    text,
  }
})

export const getTrueOrFalseList = (
  trueText: string = '是',
  falseText: string = '否'
) =>
  Object.values(TrueOrFalseEnum).map((item) => {
    const text = getTrueOrFalseText(
      item as TrueOrFalseEnum,
      trueText,
      falseText
    )
    return {
      label: text,
      value: item,
      text,
    }
  })

/** YesOrNoEnum 文本 */
export const getYesOrNoText = (
  item: YesOrNoEnum | undefined,
  yesText: string = '是',
  noText: string = '否'
): string => {
  let text = ''
  switch (item) {
    case YesOrNoEnum.YES:
      text = yesText
      break
    case YesOrNoEnum.NO:
      text = noText
      break
    default:
      text = ''
      break
  }

  return text
}

export const yesOrNoList = Object.values(YesOrNoEnum).map((item) => {
  const text = getYesOrNoText(item)
  return {
    label: text,
    value: item,
    text,
  }
})

export const getYesOrNoList = (yesText: string = '是', noText: string = '否') =>
  Object.values(YesOrNoEnum).map((item) => {
    const text = getYesOrNoText(item, yesText, noText)
    return {
      label: text,
      value: item,
      text,
    }
  })

/** YesOrNoOrIgnoreEnum 文本 */
export const getYesOrNoOrIgnoreText = (
  item: YesOrNoOrIgnoreEnum | undefined,
  yesText: string = '是',
  noText: string = '否',
  ignoreText: string = '忽略'
): string => {
  let text = ''
  switch (item) {
    case YesOrNoOrIgnoreEnum.YES:
      text = yesText
      break
    case YesOrNoOrIgnoreEnum.NO:
      text = noText
      break
    case YesOrNoOrIgnoreEnum.IGNORE:
      text = ignoreText
      break
    default:
      text = ''
      break
  }

  return text
}

export const yesOrNoOrIgnoreList = Object.values(YesOrNoOrIgnoreEnum).map(
  (item) => {
    const text = getYesOrNoOrIgnoreText(item)
    return {
      label: text,
      value: item,
      text,
    }
  }
)

export const getYesOrNoOrIgnoreList = (
  yesText: string = '是',
  noText: string = '否',
  ignoreText: string = '忽略'
) =>
  Object.values(YesOrNoOrIgnoreEnum).map((item) => {
    const text = getYesOrNoOrIgnoreText(item, yesText, noText, ignoreText)
    return {
      label: text,
      value: item,
      text,
    }
  })

/** 登录登出操作类型文本 */
export const getOptTypeText = (item: OptTypeEnum | undefined): string => {
  let text = ''
  switch (item) {
    case OptTypeEnum.LOGIN:
      text = '登录'
      break
    case OptTypeEnum.LOGOUT:
      text = '退出'
      break
    default:
      text = ''
      break
  }

  return text
}

export const optTypeist = Object.values(OptTypeEnum).map((item) => {
  const text = getOptTypeText(item)
  return {
    label: text,
    value: item,
    text,
  }
})

/** 操作方法类型文本 */
export const getOptMethodText = (item: OptMethodEnum | undefined): string => {
  let text = ''
  switch (item) {
    case OptMethodEnum.GET:
      text = 'GET'
      break
    case OptMethodEnum.POST:
      text = 'POST'
      break
    default:
      text = ''
      break
  }

  return text
}

export const optMethodList = Object.values(OptMethodEnum).map((item) => {
  const text = getOptMethodText(item)
  return {
    label: text,
    value: item,
    text,
  }
})

/** 消息状态文本 */
export const getMessageStatusText = (
  item: MessageStatusEnum | undefined
): string => {
  let text = ''
  switch (item) {
    case MessageStatusEnum.ALONE:
      text = '独立'
      break
    case MessageStatusEnum.BROADCAST:
      text = '广播'
      break
    default:
      text = ''
      break
  }

  return text
}

export const messageStatusList = Object.values(MessageStatusEnum).map(
  (item) => {
    const text = getMessageStatusText(item)
    return {
      label: text,
      value: item,
      text,
    }
  }
)

/** 消息类型文本 */
export const getNoticeTypeText = (item: NoticeTypeEnum | undefined): string => {
  let text = ''
  switch (item) {
    case NoticeTypeEnum.LOCAL:
      text = '本地'
      break
    case NoticeTypeEnum.MSG:
      text = '短信'
      break
    case NoticeTypeEnum.EMAIL:
      text = '邮箱'
      break
    default:
      text = ''
      break
  }

  return text
}

export const noticeTypeList = Object.values(NoticeTypeEnum).map((item) => {
  const text = getNoticeTypeText(item)
  return {
    label: text,
    value: item,
    text,
  }
})

/** 存储端文本 */
export const getFileDeviceByText = (
  item: FileDeviceByEnum | undefined
): string => {
  let text = ''
  switch (item) {
    case FileDeviceByEnum.PC:
      text = 'PC端'
      break
    case FileDeviceByEnum.MINI_APP:
      text = '小程序'
      break
    case FileDeviceByEnum.OTHER:
      text = '其他'
      break
    default:
      text = ''
      break
  }

  return text
}

export const fileDeviceByList = Object.values(FileDeviceByEnum).map((item) => {
  const text = getFileDeviceByText(item)
  return {
    label: text,
    value: item,
    text,
  }
})

/** 启用禁用 */
export const getEnableOrDisableByText = (
  item: EnableOrDisableEnum | undefined
): string => {
  let text = ''
  switch (item) {
    case EnableOrDisableEnum.ENABLE:
      text = '启用'
      break
    case EnableOrDisableEnum.DISABLE:
      text = '禁用'
      break
    default:
      text = ''
      break
  }

  return text
}

export const enableOrDisableByList = Object.values(EnableOrDisableEnum).map(
  (item) => {
    const text = getEnableOrDisableByText(item)
    return {
      label: text,
      value: item,
      text,
    }
  }
)
