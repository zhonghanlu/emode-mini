import { CourseTypeEnum, WeekOneEnum } from '@/api/course/up/up.d'
// day或者month day：按天统计，仅支持时间范围，month：按月统计，仅支持年范围,可用值:day,week,month
export enum DayWeekMonthEnum {
  DAY = 'day',
  WEEK = 'week',
  MONTH = 'month',
}

export declare interface HomeCount {
  /** 课时总量 */
  classHour: number

  /** 课时消耗 */
  classHourConsume: number

  /** 成交额 */
  dealAmount: number

  /** 学生数量 */
  studentCount: number

  /** 作业数量 */
  workCount: number
}

export declare interface HomeBuyReq {
  /** 开始时间 */
  startTime: string
  /** 结束时间 */
  endTime: string
  /** day或者month day：按天统计，仅支持时间范围，month：按月统计，仅支持年范围,可用值:day,week,month */
  dayWeekMonth: DayWeekMonth
}

export declare interface HomeBuy {
  /** 课程类型:可用值:python,cpp,scratch,other */
  courseType: CourseTypeEnum

  /** x名称 */
  xdata: string

  /** y数据 */
  ydata: number
}

export declare type HomeBuyRes = HomeBuy[]

export declare interface HomeProportion {
  /** 课程类型:可用值:python,cpp,scratch,other */
  courseType: CourseTypeEnum

  /** 学生数量 */
  studentCount: number

  /** 学生占比 */
  proportion: string
}

export declare interface HomeCourse {
  /** 主键 id */
  id: number

  /** 课程类型:可用值:python,cpp,scratch,other */
  courseType: CourseTypeEnum

  /** 课程名称 */
  courseName: string

  /** 周几 */
  weekOne: WeekOneEnum

  /** 课程开始时间 */
  courseStartTime: string

  /** 课程结束时间 */
  courseEndTime: string

  /** 教室名称 */
  classRoomName: string

  /** 班级名称 */
  classGradeName: string
}

export declare interface HomeWork {
  /** 分配的课程ID */
  courseId: number

  /** 分配时间 */
  createTime: string

  /** 分配试卷图片 */
  picUrl: string
  picUrlFull?: string

  /** 分配试卷名称 */
  testPaperName: string
  paperId: number
}

export declare interface HomeCourseWorkRes {
  /** 最近课程列表-默认展示十条 */
  courseVoList: HomeCourse[]

  /** 作业列表-默认展示十条 */
  ojHomeworkVoList: HomeWork[]
}
