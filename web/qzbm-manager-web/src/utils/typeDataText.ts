import { UserTypeEnum, SexEnum } from '@/api/login/login.d'
import { MenuTypeEnum } from '@/api/system/permission/permission.d'
import { IntentionTimeEnum } from '@/utils/constants'
import {
  YesOrNoEnum,
  TrueOrFalseEnum,
  YesOrNoOrIgnoreEnum,
  EnableOrDisableEnum,
  ClassGradeTypeEnum,
} from '@/api/types.d'
import { OptTypeEnum, OptMethodEnum } from '@/api/system/log/log.d'
import { MessageStatusEnum, NoticeTypeEnum } from '@/api/system/notice/notice.d'
import { FileDeviceByEnum } from '@/api/system/file/file.d'
import {
  CourseTypeEnum,
  CourseStatusEnum,
  WeekOneEnum,
} from '@/api/course/up/up.d'
import { HandlerClassStatusEnum } from '@/api/course/handlerClass/handlerClass.d'
import {
  ClassGradeStatusEnum,
  StuTypeEnum as ClassGradeStuTypeEnum,
} from '@/api/course/classGrade/classGrade.d'
import { LackStatusEnum } from '@/api/course/lack/lack.d'
import { RepairStatusEnum } from '@/api/course/repair/repair.d'
import {
  ProductClassTypeEnum,
  ProductStatusEnum,
  ProductShowStatusEnum,
} from '@/api/sale/product/product.d'
import { OrderStatusEnum } from '@/api/sale/order/order.d'
import { TutorApplyStatusEnum } from '@/api/edu/tutorApply/tutorApply.d'
import {
  PosterTypeEnum,
  PosterStatusEnum,
} from '@/api/operation/poster/poster.d'
import { IdeaTypeEnum } from '@/api/operation/idea/idea.d'
import {
  ProblemTypeEnum,
  ProblemLevelEnum,
} from '@/api/student/question/question.d'
import { PaperTpTypeEnum } from '@/api/student/paper/paper.d'
import { ScheduleTypeEnum } from '@/api/course/schedule/schedule.d'
import { TradeStateEnum } from '@/api/operation/bill/bill.d'
import { SubmitTypeEnum } from '@/api/student/submit/submit.d'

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

/** YesOrNoEnum文本 */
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
  const label = text
  return {
    label,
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
    const label = text
    return {
      label,
      value: item,
      text,
    }
  })

/** YesOrNoEnum文本 */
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
  const label = text
  return {
    label,
    value: item,
    text,
  }
})

export const getYesOrNoList = (yesText: string = '是', noText: string = '否') =>
  Object.values(YesOrNoEnum).map((item) => {
    const text = getYesOrNoText(item, yesText, noText)
    const label = text
    return {
      label,
      value: item,
      text,
    }
  })

/** YesOrNoOrIgnoreEnum文本 */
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
    const label = text
    return {
      label,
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
    const label = text
    return {
      label,
      value: item,
      text,
    }
  })

/** 登入登出操作类型文本 */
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
  const label = text
  return {
    label,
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
  const label = text
  return {
    label,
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
    const label = text
    return {
      label,
      value: item,
      text,
    }
  }
)

/** 消息乐星文本 */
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
  const label = text
  return {
    label,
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
  const label = text
  return {
    label,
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
    const label = text
    return {
      label,
      value: item,
      text,
    }
  }
)

/** 启用禁用 */
export const getCourseTypeByText = (
  item: CourseTypeEnum | undefined
): string => {
  let text = ''
  switch (item) {
    case CourseTypeEnum.CPP:
      text = 'C++'
      break
    case CourseTypeEnum.PYTHON:
      text = 'Python'
      break
    case CourseTypeEnum.SCRATCH:
      text = 'Scratch'
      break
    case CourseTypeEnum.OTHER:
      text = '其他'
      break
    default:
      text = ''
      break
  }

  return text
}

export const courseTypeList = Object.values(CourseTypeEnum).map((item) => {
  const text = getCourseTypeByText(item)
  const label = text
  return {
    label,
    value: item,
    text,
  }
})

/** 班级类型 */
export const getClassGradeTypeByText = (
  item: ClassGradeTypeEnum | undefined
): string => {
  let text = ''
  switch (item) {
    case ClassGradeTypeEnum.TRY:
      text = '短期'
      break
    case ClassGradeTypeEnum.LONG:
      text = '长期'
      break
    default:
      text = ''
      break
  }

  return text
}

export const classGradeTypeList = Object.values(ClassGradeTypeEnum).map(
  (item) => {
    const text = getClassGradeTypeByText(item)
    const label = text
    return {
      label,
      value: item,
      text,
    }
  }
)

/** 意向时间 */
export const getIntentionTimeByText = (
  item: IntentionTimeEnum | undefined
): string => {
  if (!item) {
    return ''
  }
  // short_monday_up_one
  const [productionType, week, timeType, times] = item.split('_')
  let productionTypeText = ''
  switch (productionType) {
    case 'short':
      productionTypeText = '短期'
      break
    case 'long':
      productionTypeText = '长期'
      break
    default:
      productionTypeText = ''
      break
  }
  let weekText = ''
  switch (week) {
    case 'monday':
      weekText = '周一'
      break
    case 'tuesday':
      weekText = '周二'
      break
    case 'wednesday':
      weekText = '周三'
      break
    case 'thursday':
      weekText = '周四'
      break
    case 'friday':
      weekText = '周五'
      break
    case 'saturday':
      weekText = '周六'
      break
    case 'sunday':
      weekText = '周日'
      break
    default:
      weekText = ''
      break
  }
  let timeTypeText = ''
  switch (timeType) {
    case 'up':
      timeTypeText = '上午'
      break
    case 'down':
      timeTypeText = '下午'
      break
    default:
      timeTypeText = ''
      break
  }
  let timesText = ''
  switch (times) {
    case 'one':
      timesText = '第一节'
      break
    case 'two':
      timesText = '第二节'
      break
    default:
      timesText = ''
      break
  }

  return `${weekText}${productionTypeText}${timeTypeText}${timesText}`
}

/** 意向时间 */
export const getIntentionTimeByTextArray = (
  item: IntentionTimeEnum | undefined
): string[] => {
  if (!item) {
    return ['', '', '', '']
  }
  // short_monday_up_one
  const [productionType, week, timeType, times] = item.split('_')
  let productionTypeText = ''
  switch (productionType) {
    case 'short':
      productionTypeText = '短期'
      break
    case 'long':
      productionTypeText = '长期'
      break
    default:
      productionTypeText = ''
      break
  }
  let weekText = ''
  switch (week) {
    case 'monday':
      weekText = '周一'
      break
    case 'tuesday':
      weekText = '周二'
      break
    case 'wednesday':
      weekText = '周三'
      break
    case 'thursday':
      weekText = '周四'
      break
    case 'friday':
      weekText = '周五'
      break
    case 'saturday':
      weekText = '周六'
      break
    case 'sunday':
      weekText = '周日'
      break
    default:
      weekText = ''
      break
  }
  let timeTypeText = ''
  switch (timeType) {
    case 'up':
      timeTypeText = '上午'
      break
    case 'down':
      timeTypeText = '下午'
      break
    default:
      timeTypeText = ''
      break
  }
  let timesText = ''
  switch (times) {
    case 'one':
      timesText = '第一节'
      break
    case 'two':
      timesText = '第二节'
      break
    default:
      timesText = ''
      break
  }

  return [weekText, productionTypeText, timeTypeText, timesText]
}

export const intentionTimeList = Object.values(IntentionTimeEnum).map(
  (item) => {
    const text = getIntentionTimeByText(item)
    const label = text
    return {
      label,
      value: item,
      text,
    }
  }
)

/** 分班状态 */
export const getHandlerClassStatusByText = (
  item: HandlerClassStatusEnum | undefined
): string => {
  let text = ''
  switch (item) {
    case HandlerClassStatusEnum.HANDLER_CLASS_ED:
      text = '已分班'
      break
    case HandlerClassStatusEnum.TO_CONFIRMED:
      text = '确认分班'
      break
    case HandlerClassStatusEnum.TO_HANDLER_CLASS:
      text = '待分班'
      break
    default:
      text = ''
      break
  }

  return text
}

export const handlerClassStatusList = Object.values(HandlerClassStatusEnum).map(
  (item) => {
    const text = getHandlerClassStatusByText(item)
    const label = text
    return {
      label,
      value: item,
      text,
    }
  }
)

/** 班级状态 */
export const getClassGradeStatusByText = (
  item: ClassGradeStatusEnum | undefined
): string => {
  let text = ''
  switch (item) {
    case ClassGradeStatusEnum.NORMAL:
      text = '正常'
      break
    case ClassGradeStatusEnum.END:
      text = '结束'
      break
    default:
      text = ''
      break
  }

  return text
}

export const classGradeStatusList = Object.values(ClassGradeStatusEnum).map(
  (item) => {
    const text = getClassGradeStatusByText(item)
    const label = text
    return {
      label,
      value: item,
      text,
    }
  }
)

/** 班级管理的学生类型 */
export const getClassGradeStuTypeByText = (
  item: ClassGradeStuTypeEnum | undefined
): string => {
  let text = ''
  switch (item) {
    case ClassGradeStuTypeEnum.HANDLE_CLASS:
      text = '待分班'
      break
    case ClassGradeStuTypeEnum.ALREADY_OUT:
      text = '已分班移除学生'
      break
    default:
      text = ''
      break
  }

  return text
}

export const classGradeStuTypeList = Object.values(ClassGradeStuTypeEnum).map(
  (item) => {
    const text = getClassGradeStuTypeByText(item)
    const label = text
    return {
      label,
      value: item,
      text,
    }
  }
)

/** 课程状态 */
export const getCourseStatusByText = (
  item: CourseStatusEnum | undefined
): string => {
  let text = ''
  switch (item) {
    case CourseStatusEnum.CLASS_HAS_END:
      text = '已结束'
      break
    case CourseStatusEnum.CLASS_HAS_EXPIRE:
      text = '已过期'
      break
    case CourseStatusEnum.CLASS_HAS_STARTED:
      text = '已上课'
      break
    case CourseStatusEnum.WAIT_FOR_CLASS:
      text = '待上课'
      break
    default:
      text = ''
      break
  }

  return text
}

export const courseStatusList = Object.values(CourseStatusEnum).map((item) => {
  const text = getCourseStatusByText(item)
  const label = text
  return {
    label,
    value: item,
    text,
  }
})

/** 周几 */
export const getWeekOneByText = (item: WeekOneEnum | undefined): string => {
  let text = ''
  switch (item) {
    case WeekOneEnum.SUNDAY:
      text = '周日'
      break
    case WeekOneEnum.MONDAY:
      text = '周一'
      break
    case WeekOneEnum.TUESDAY:
      text = '周二'
      break
    case WeekOneEnum.WEDNESDAY:
      text = '周三'
      break
    case WeekOneEnum.THURSDAY:
      text = '周四'
      break
    case WeekOneEnum.FRIDAY:
      text = '周五'
      break
    case WeekOneEnum.SATURDAY:
      text = '周六'
      break
    default:
      text = ''
      break
  }

  return text
}

export const weekOneList = Object.values(WeekOneEnum)
  .filter((item) => typeof item === 'number')
  .map((item) => {
    const text = getWeekOneByText(item as WeekOneEnum)
    const label = text
    return {
      label,
      value: item,
      text,
    }
  })

/** 缺课状态 */
export const getLackStatusByText = (
  item: LackStatusEnum | undefined
): string => {
  let text = ''
  switch (item) {
    case LackStatusEnum.YES:
      text = '已补课'
      break
    case LackStatusEnum.NO:
      text = '未补课'
      break
    case LackStatusEnum.IGNORE:
      text = '忽略'
      break
    default:
      text = ''
      break
  }

  return text
}

export const lackStatusList = Object.values(LackStatusEnum).map((item) => {
  const text = getLackStatusByText(item)
  const label = text
  return {
    label,
    value: item,
    text,
  }
})

/** 补课状态 */
export const getRepairStatusByText = (
  item: RepairStatusEnum | undefined
): string => {
  let text = ''
  switch (item) {
    case RepairStatusEnum.YES:
      text = '已补课'
      break
    case RepairStatusEnum.NO:
      text = '未补课'
      break
    case RepairStatusEnum.IGNORE:
      text = '忽略'
      break
    default:
      text = ''
      break
  }

  return text
}

export const repairStatusList = Object.values(RepairStatusEnum).map((item) => {
  const text = getRepairStatusByText(item)
  const label = text
  return {
    label,
    value: item,
    text,
  }
})

/** 产品授课类型 */
export const getProductClassTypeByText = (
  item: ProductClassTypeEnum | undefined
): string => {
  let text = ''
  switch (item) {
    case ProductClassTypeEnum.OFFLINE:
      text = '线下'
      break
    case ProductClassTypeEnum.ONLINE:
      text = '线上'
      break
    default:
      text = ''
      break
  }

  return text
}

export const productClassTypeList = Object.values(ProductClassTypeEnum).map(
  (item) => {
    const text = getProductClassTypeByText(item)
    const label = text
    return {
      label,
      value: item,
      text,
    }
  }
)

/** 产品课程状态 */
export const getProductStatusByText = (
  item: ProductStatusEnum | undefined
): string => {
  let text = ''
  switch (item) {
    case ProductStatusEnum.START:
      text = '开始'
      break
    case ProductStatusEnum.STOP:
      text = '结束'
      break
    default:
      text = ''
      break
  }

  return text
}

export const productStatusList = Object.values(ProductStatusEnum).map(
  (item) => {
    const text = getProductStatusByText(item)
    const label = text
    return {
      label,
      value: item,
      text,
    }
  }
)

/** 产品课程状态 */
export const getProductShowStatusByText = (
  item: ProductShowStatusEnum | undefined
): string => {
  let text = ''
  switch (item) {
    case ProductShowStatusEnum.DELINT:
      text = '下架'
      break
    case ProductShowStatusEnum.LISTING:
      text = '上架'
      break
    default:
      text = ''
      break
  }

  return text
}

export const productShowStatusList = Object.values(ProductShowStatusEnum).map(
  (item) => {
    const text = getProductShowStatusByText(item)
    const label = text
    return {
      label,
      value: item,
      text,
    }
  }
)

/** 订单状态 */
export const getOrderStatusByText = (
  item: OrderStatusEnum | undefined
): string => {
  let text = ''
  switch (item) {
    case OrderStatusEnum.CONSUME_PAID:
      text = '核销支付'
      break
    case OrderStatusEnum.ERROR_PAID:
      text = '支付失败'
      break
    case OrderStatusEnum.EXPIRED_PAID:
      text = '支付过期'
      break
    case OrderStatusEnum.HAVE_PAID:
      text = '已支付'
      break
    case OrderStatusEnum.TO_PAID:
      text = '待支付'
      break
    case OrderStatusEnum.REFUNDED:
      text = '退款成功'
      break
    case OrderStatusEnum.REFUND_APPLY:
      text = '退款申请中'
      break
    case OrderStatusEnum.REFUND_FAIL:
      text = '退款失败'
      break
    default:
      text = ''
      break
  }

  return text
}

export const orderStatusList = Object.values(OrderStatusEnum).map((item) => {
  const text = getOrderStatusByText(item)
  const label = text
  return {
    label,
    value: item,
    text,
  }
})

/** 家教申请状态 */
export const geTutorApplyStatusByText = (
  item: TutorApplyStatusEnum | undefined
): string => {
  let text = ''
  switch (item) {
    case TutorApplyStatusEnum.APPLY_ING:
      text = '已申请'
      break
    case TutorApplyStatusEnum.ACCEPT:
      text = '已接受'
      break
    case TutorApplyStatusEnum.TO_ING:
      text = '正在前往'
      break
    case TutorApplyStatusEnum.GIVE_CLASS_ING:
      text = '在授课'
      break
    case TutorApplyStatusEnum.APPLY_END:
      text = '已结束'
      break
    default:
      text = ''
      break
  }

  return text
}

export const tutorApplyStatusList = Object.values(TutorApplyStatusEnum).map(
  (item) => {
    const text = geTutorApplyStatusByText(item)
    const label = text
    return {
      label,
      value: item,
      text,
    }
  }
)

/** 海报类型 */
export const getPosterTypeByText = (
  item: PosterTypeEnum | undefined
): string => {
  let text = ''
  switch (item) {
    case PosterTypeEnum.MINI_COURSE_PAGE:
      text = '小程序课程'
      break
    case PosterTypeEnum.MINI_EDU_PAGE:
      text = '家校一体推广'
      break
    case PosterTypeEnum.MINI_HOME_PAGE:
      text = '小程序首页'
      break
    case PosterTypeEnum.OFFLINE_OPERATE:
      text = '线下运营宣传'
      break
    case PosterTypeEnum.OFFLINE_RECOMMENDED:
      text = '线下首页推荐海报'
      break
    case PosterTypeEnum.UP_WINDOW:
      text = '弹窗海报'
      break
    case PosterTypeEnum.OTHER:
      text = '其他'
      break
    default:
      text = ''
      break
  }

  return text
}

export const posterTypeList = Object.values(PosterTypeEnum).map((item) => {
  const text = getPosterTypeByText(item)
  const label = text
  return {
    label,
    value: item,
    text,
  }
})

/** 海报状态 */
export const getPosterStatusByText = (
  item: PosterStatusEnum | undefined
): string => {
  let text = ''
  switch (item) {
    case PosterStatusEnum.YES:
      text = '使用'
      break
    case PosterStatusEnum.NO:
      text = '未使用'
      break
    case PosterStatusEnum.IGNORE:
      text = '忽略'
      break
    default:
      text = ''
      break
  }

  return text
}

export const posterStatusList = Object.values(PosterStatusEnum).map((item) => {
  const text = getPosterStatusByText(item)
  const label = text
  return {
    label,
    value: item,
    text,
  }
})

/** 意见箱类型 */
export const getIdeaTypeByText = (item: IdeaTypeEnum | undefined): string => {
  let text = ''
  switch (item) {
    case IdeaTypeEnum.COURSE:
      text = '课程'
      break
    case IdeaTypeEnum.SYSTEM:
      text = '系统'
      break
    case IdeaTypeEnum.TEACHER:
      text = '老师'
      break
    case IdeaTypeEnum.OTHER:
      text = '其他'
      break
    default:
      text = ''
      break
  }

  return text
}

export const ideaTypeList = Object.values(IdeaTypeEnum).map((item) => {
  const text = getIdeaTypeByText(item)
  const label = text
  return {
    label,
    value: item,
    text,
  }
})

/** 问题类型 */
export const getProblemTypeByText = (
  item: ProblemTypeEnum | undefined
): string => {
  let text = ''
  switch (item) {
    case ProblemTypeEnum.S_CHOICE:
      text = '单选'
      break
    case ProblemTypeEnum.M_CHOICE:
      text = '多选'
      break
    case ProblemTypeEnum.ESTIMATE:
      text = '判断'
      break
    case ProblemTypeEnum.OPERATION:
      text = '操作'
      break
    default:
      text = ''
      break
  }

  return text
}

export const problemTypeList = Object.values(ProblemTypeEnum).map((item) => {
  const text = getProblemTypeByText(item)
  const label = text
  return {
    label,
    value: item,
    text,
  }
})

/** 问题等级 */
export const getProblemLevelByText = (
  item: ProblemLevelEnum | undefined
): string => {
  let text = ''
  switch (item) {
    case ProblemLevelEnum.ONE:
      text = '1'
      break
    case ProblemLevelEnum.TWO:
      text = '2'
      break
    case ProblemLevelEnum.THREE:
      text = '3'
      break
    case ProblemLevelEnum.FOUR:
      text = '4'
      break
    case ProblemLevelEnum.FIVE:
      text = '5'
      break
    default:
      text = ''
      break
  }

  return text
}

export const problemLevelList = Object.values(ProblemLevelEnum)
  .filter((item) => typeof item === 'number')
  .map((item) => {
    const text = getProblemLevelByText(item as ProblemLevelEnum)
    const label = text
    return {
      label,
      value: item,
      text,
    }
  })

/** 问题类型 */
export const getPaperTpTypeByText = (
  item: PaperTpTypeEnum | undefined
): string => {
  let text = ''
  switch (item) {
    case PaperTpTypeEnum.SYSTEM_REVIEW:
      text = '系统判定'
      break
    case PaperTpTypeEnum.OTHER_REVIEW:
      text = '他人判定'
      break
    default:
      text = ''
      break
  }

  return text
}

export const paperTpTypeList = Object.values(PaperTpTypeEnum).map((item) => {
  const text = getPaperTpTypeByText(item)
  const label = text
  return {
    label,
    value: item,
    text,
  }
})

/** 获取课表类型 */
export const getScheduleTypeText = (
  scheduleType: ScheduleTypeEnum | undefined
): string => {
  let text = ''
  switch (scheduleType) {
    case ScheduleTypeEnum.DAILY:
      text = '普通课表'
      break
    case ScheduleTypeEnum.HOLIDAY:
      text = '假期课表'
      break
    default:
      text = ''
      break
  }

  return text
}

export const scheduleTypeList = Object.values(ScheduleTypeEnum).map((item) => {
  const text = getScheduleTypeText(item)
  const label = text
  return {
    label,
    value: item,
    text,
  }
})

/** 获取交易状态文本 */
export const getTradeStateText = (
  scheduleType: TradeStateEnum | undefined
): string => {
  let text = ''
  switch (scheduleType) {
    case TradeStateEnum.SUCCESS:
      text = '支付成功'
      break
    case TradeStateEnum.REFUND:
      text = '转入退款'
      break
    case TradeStateEnum.REVOKED:
      text = '已撤销'
      break
    default:
      text = ''
      break
  }

  return text
}

export const tradeStateumList = Object.values(TradeStateEnum).map((item) => {
  const text = getTradeStateText(item)
  const label = text
  return {
    label,
    value: item,
    text,
  }
})

/** 试卷类型 */
export const getPaperTpTypeEnumByText = (
  item: PaperTpTypeEnum | undefined
): string => {
  let text = ''
  switch (item) {
    case PaperTpTypeEnum.SYSTEM_REVIEW:
      text = '系统判定'
      break
    case PaperTpTypeEnum.OTHER_REVIEW:
      text = '他人判定'
      break
    default:
      text = ''
      break
  }

  return text
}

/** 提交类型 */
export const getSubmitTypeByText = (
  item: SubmitTypeEnum | undefined
): string => {
  let text = ''
  switch (item) {
    case SubmitTypeEnum.SIMPLE:
      text = '题目'
      break
    case SubmitTypeEnum.PAPER:
      text = '试卷'
      break
    default:
      text = ''
      break
  }

  return text
}

export const submitTypeList = Object.values(SubmitTypeEnum).map((item) => {
  const text = getSubmitTypeByText(item)
  const label = text
  return {
    label,
    value: item,
    text,
  }
})
