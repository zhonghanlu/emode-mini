/** 课程类型 */
export enum CourseTypeEnum {
  PYTHON = 'python',
  CPP = 'cpp',
  SCRATCH = 'scratch',
}

/** 课程状态 */
export enum CourseStatusEnum {
  WAIT_FOR_CLASS = 'wait_for_class',
  CLASS_HAS_STARTED = 'class_has_started',
  CLASS_HAS_END = 'class_has_end',
  CLASS_HAS_EXPIRE = 'class_has_expire',
}
