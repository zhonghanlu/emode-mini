export const PAGE_SIZE_DEFAULT = 10

export const VUE_REQUEST_OPTIONS_DEFAULT = {
  manual: true,
  pagination: {
    currentKey: 'pageNum',
    pageSizeKey: 'pageSize',
    totalKey: 'total',
    totalPageKey: 'pages',
  },
  debounceInterval: 300,
}

/** 备案号 */
export const COPYRIGHT = {
  year: '2025',
  author: '启智编梦',
  content: '苏ICP备2025163811号-2',
}

/** 表单两列的标签宽度 */
export const FOMR_ITEM_LABEL_COL = { span: 6 }
/** 表单两列的内容宽度 */
export const FOMR_ITEM_WRAPPER_COL = { span: 18 }
/** 表单单列的标签宽度 */
export const FOMR_ITEM_LABEL_COL_LARGE = { span: 3 }
/** 表单单列的内容宽度 */
export const FOMR_ITEM_WRAPPER_COL_LARGE = { span: 21 }

/** 意向时间 */
export enum IntentionTimeEnum {
  SHORT_MONDAY_UP_ONE = 'short_monday_up_one',
  SHORT_MONDAY_DOWN_ONE = 'short_monday_down_one',
  SHORT_MONDAY_DOWN_TWO = 'short_monday_down_two',
  SHORT_TUESDAY_UP_ONE = 'short_tuesday_up_one',
  SHORT_TUESDAY_DOWN_ONE = 'short_tuesday_down_one',
  SHORT_TUESDAY_DOWN_TWO = 'short_tuesday_down_two',
  SHORT_WEDNESDAY_UP_ONE = 'short_wednesday_up_one',
  SHORT_WEDNESDAY_DOWN_ONE = 'short_wednesday_down_one',
  SHORT_WEDNESDAY_DOWN_TWO = 'short_wednesday_down_two',
  SHORT_THURSDAY_UP_ONE = 'short_thursday_up_one',
  SHORT_THURSDAY_DOWN_ONE = 'short_thursday_down_one',
  SHORT_THURSDAY_DOWN_TWO = 'short_thursday_down_two',
  SHORT_FRIDAY_UP_ONE = 'short_friday_up_one',
  SHORT_FRIDAY_DOWN_ONE = 'short_friday_down_one',
  SHORT_FRIDAY_DOWN_TWO = 'short_friday_down_two',
  LONG_SATURDAY_UP_ONE = 'long_saturday_up_one',
  LONG_SATURDAY_DOWN_ONE = 'long_saturday_down_one',
  LONG_SATURDAY_DOWN_TWO = 'long_saturday_down_two',
  LONG_SUNDAY_UP_ONE = 'long_sunday_up_one',
  LONG_SUNDAY_DOWN_ONE = 'long_sunday_down_one',
  LONG_SUNDAY_DOWN_TWO = 'long_sunday_down_two',
}

export enum PermissionKeysEnum {
  /** 首页 */
  INDEX_LIST = 'index:list',

  /** 用户新增 */
  SYSTEM_USER_ADD = 'system:user:add',
  /** 用户修改 */
  SYSTEM_USER_EDIT = 'system:user:edit',

  /** 角色新增 */
  SYSTEM_ROLE_ADD = 'system:role:add',
  /** 角色修改 */
  SYSTEM_ROLE_EDIT = 'system:role:edit',
  /** 角色删除 */
  SYSTEM_ROLE_REMOVE = 'system:role:remove',

  /** 权限新增 */
  SYSTEM_AUTH_ADD = 'system:auth:add',
  /** 权限修改 */
  SYSTEM_AUTH_EDIT = 'system:auth:edit',
  /** 权限删除 */
  SYSTEM_AUTH_REMOVE = 'system:auth:remove',

  /** 配置新增 */
  SYSTEM_CONFIG_ADD = 'system:config:add',
  /** 配置修改 */
  SYSTEM_CONFIG_EDIT = 'system:config:edit',
  /** 配置删除 */
  SYSTEM_CONFIG_REMOVE = 'system:config:remove',

  /** 文件新增 */
  SYSTEM_FILE_ADD = 'system:file:add',
  /** 文件查看 */
  SYSTEM_FILE_DETAIL = 'system:file:detail',
  /** 文件删除 */
  SYSTEM_FILE_REMOVE = 'system:file:remove',

  /** 站内信发送 */
  SYSTEM_NOTICE_ADD = 'system:notice:add',
  /** 站内信查看 */
  SYSTEM_NOTICE_DETAIL = 'system:notice:detail',

  /** 教室新增 */
  ORG_CLASSROOM_ADD = 'org:classroom:add',
  /** 教室修改 */
  ORG_CLASSROOM_EDIT = 'org:classroom:edit',
  /** 教室删除 */
  ORG_CLASSROOM_REMOVE = 'org:classroom:remove',
  /** 教室详情 */
  ORG_CLASSROOM_DETAIL = 'org:classroom:detail',
  /** 同步教室意向时间 */
  ORG_CLASSROOM_SYNC_INTENTION = 'org:classroom:syncIntention',

  /** 校区新增 */
  ORG_ORG_ADD = 'org:org:add',
  /**校区修改 */
  ORG_ORG_EDIT = 'org:org:edit',
  /** 校区删除 */
  ORG_ORG_REMOVE = 'org:org:remove',

  /** 教师新增 */
  ORG_TEACHER_ADD = 'org:teacher:add',
  /** 教师修改 */
  ORG_TEACHER_EDIT = 'org:teacher:edit',
  /** 教师删除 */
  ORG_TEACHER_REMOVE = 'org:teacher:remove',
  /** 教师详情 */
  ORG_TEACHER_DETAIL = 'org:teacher:detail',
  /** 同步教师意向时间 */
  ORG_TEACHER_SYNC_INTENTION = 'org:teacher:syncIntention',

  /** 家长新增 */
  ORG_PATRIARCH_ADD = 'org:patriarch:add',
  /** 家长修改 */
  ORG_PATRIARCH_EDIT = 'org:patriarch:edit',
  /** 家长删除 */
  ORG_PATRIARCH_REMOVE = 'org:patriarch:remove',
  /** 家长孩子信息 */
  ORG_PATRIARCH_CHILDREN = 'org:patriarch:children',

  /** 学生新增 */
  ORG_STU_ADD = 'org:stu:add',
  /** 学生修改 */
  ORG_STU_EDIT = 'org:stu:edit',
  /** 学生删除 */
  ORG_STU_REMOVE = 'org:stu:remove',
  /** 学生家长信息 */
  ORG_STU_PATRIARCH = 'org:stu:patriarch',
  /** 课时转换 */
  ORG_STU_CONVERT = 'org:stu:convert',

  /** 一键分班 */
  COURSE_HANDLER_CLASS_PLACEMENT = 'course:handlerClass:placement',
  /** 分班详情 */
  COURSE_HANDLER_CLASS_DETAIL = 'course:handlerClass:detail',

  /** 课程新增 */
  COURSE_UP_ADD = 'course:up:add',
  /** 课程修改 */
  COURSE_UP_EDIT = 'course:up:edit',
  /** 课程删除 */
  COURSE_UP_REMOVE = 'course:up:remove',
  /** 上课 */
  COURSE_UP_UP = 'course:up:up',

  /** 课表新增 */
  COURSE_SCHEDULE_ADD = 'course:schedule:add',
  /** 课表修改 */
  COURSE_SCHEDULE_EDIT = 'course:schedule:edit',
  /** 课表删除 */
  COURSE_SCHEDULE_REMOVE = 'course:schedule:remove',
  /** 课表预览 */
  COURSE_SCHEDULE_PREVIEW = 'course:schedule:preview',
  /** 刷新课表 */
  COURSE_SCHEDULE_REFRESH = 'course:schedule:refresh',

  /** 缺课新增 */
  COURSE_LACK_ADD = 'course:lack:add',
  /** 缺课修改 */
  COURSE_LACK_EDIT = 'course:lack:edit',
  /** 缺课删除 */
  COURSE_LACK_REMOVE = 'course:lack:remove',

  /** 补课新增 */
  COURSE_REPAIR_ADD = 'course:repair:add',
  /** 补课修改 */
  COURSE_REPAIR_EDIT = 'course:repair:edit',
  /** 补课删除 */
  COURSE_REPAIR_REMOVE = 'course:repair:remove',
  /** 补课 */
  COURSE_REPAIR_REPAIR = 'course:repair:repair',

  /** 产品新增 */
  SALE_PRODUCT_ADD = 'sale:product:add',
  /** 产品修改 */
  SALE_PRODUCT_EDIT = 'sale:product:edit',
  /** 产品删除 */
  SALE_PRODUCT_REMOVE = 'sale:product:remove',

  /** 订单新增 */
  SALE_ORDER_ADD = 'sale:order:add',
  /** 订单修改 */
  SALE_ORDER_EDIT = 'sale:order:edit',
  /** 订单删除 */
  SALE_ORDER_REMOVE = 'sale:order:remove',
  /** 订单退款 */
  SALE_ORDER_REFUNDED = 'sale:order:refunded',

  /** 订单新增 */
  SALE_PATCH_ADD = 'sale:patch:add',
  /** 订单修改 */
  SALE_PATCH_EDIT = 'sale:patch:edit',
  /** 订单删除 */
  SALE_PATCH_REMOVE = 'sale:patch:remove',

  /** 家教老师新增 */
  EDU_TUTORTEACHER_ADD = 'edu:tutorteacher:add',
  /** 家教老师修改 */
  EDU_TUTORTEACHER_EDIT = 'edu:tutorteacher:edit',
  /** 家教老师删除 */
  EDU_TUTORTEACHER_REMOVE = 'edu:tutorteacher:remove',

  /** 家教申请新增 */
  EDU_TUTORAPPLY_ADD = 'edu:tutorapply:add',
  /** 家教申请修改 */
  EDU_TUTORAPPLY_EDIT = 'edu:tutorapply:edit',
  /** 家教申请删除 */
  EDU_TUTORAPPLY_REMOVE = 'edu:tutorapply:remove',

  /** 海报新增 */
  OPERATION_POSTER_ADD = 'operation:poster:add',
  /** 海报修改 */
  OPERATION_POSTER_EDIT = 'operation:poster:edit',
  /** 海报删除 */
  OPERATION_POSTER_REMOVE = 'operation:poster:remove',

  /** 拉新新增 */
  OPERATION_PULLNEW_ADD = 'operation:pullnew:add',
  /** 拉新修改 */
  OPERATION_PULLNEW_EDIT = 'operation:pullnew:edit',
  /** 拉新删除 */
  OPERATION_PULLNEW_REMOVE = 'operation:pullnew:remove',

  /** 意见箱新增 */
  OPERATION_IDEA_ADD = 'operation:idea:add',
  /** 意见箱修改 */
  OPERATION_IDEA_EDIT = 'operation:idea:edit',
  /** 意见箱删除 */
  OPERATION_IDEA_REMOVE = 'operation:idea:remove',

  /** 分类新增 */
  BMOJ_CATEGORY_ADD = 'bmoj:category:add',
  /** 分类修改 */
  BMOJ_CATEGORY_EDIT = 'bmoj:category:edit',
  /** 分类删除 */
  BMOJ_CATEGORY_REMOVE = 'bmoj:category:remove',

  /** 标签新增 */
  BMOJ_LABEL_ADD = 'bmoj:label:add',
  /** 标签修改 */
  BMOJ_LABEL_EDIT = 'bmoj:label:edit',
  /** 标签删除 */
  BMOJ_LABEL_REMOVE = 'bmoj:label:remove',

  /** 题目新增 */
  BMOJ_QUESTION_ADD = 'bmoj:question:add',
  /** 题目修改 */
  BMOJ_QUESTION_EDIT = 'bmoj:question:edit',
  /** 题目删除 */
  BMOJ_QUESTION_REMOVE = 'bmoj:question:remove',
  /** 题目答案 */
  BMOJ_QUESTION_ANSWER = 'bmoj:question:answer',
  /** 题目题解 */
  BMOJ_QUESTION_EXPLAIN = 'bmoj:question:explain',
  /** 题解新增 */
  BMOJ_QUESTION_EXPLAIN_ADD = 'bmoj:question:explain:add',
  /** 题解修改 */
  BMOJ_QUESTION_EXPLAIN_EDIT = 'bmoj:question:explain:edit',
  /** 题解删除 */
  BMOJ_QUESTION_EXPLAIN_REMOVE = 'bmoj:question:explain:remove',

  /** 试卷新增 */
  BMOJ_PAPER_ADD = 'bmoj:paper:add',
  /** 试卷修改 */
  BMOJ_PAPER_EDIT = 'bmoj:paper:edit',
  /** 试卷删除 */
  BMOJ_PAPER_REMOVE = 'bmoj:paper:remove',
  /** 试卷详情 */
  BMOJ_PAPER_DETAIL = 'bmoj:paper:detail',
}
