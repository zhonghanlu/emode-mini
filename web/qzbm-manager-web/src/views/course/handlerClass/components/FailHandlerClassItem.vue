<template>
  <li class="fail-handler-class-item">
    <a-form>
      <a-form-item class="mb-0-i" label="学生姓名">
        <span>{{ item?.stuName }}</span>
      </a-form-item>
      <a-form-item class="mb-0-i" label="意向时间">
        <span>{{ getIntentionTimeByText(item?.intentionCurTime) }}</span>
      </a-form-item>
      <a-form-item class="mb-0-i" label="课程类型">
        <span>{{ getCourseTypeByText(item?.curType) }}</span>
      </a-form-item>
      <a-form-item class="mb-0-i" label="课程时效类型">
        <span>{{ getClassGradeTypeByText(item?.productType) }}</span>
      </a-form-item>
      <a-form-item class="mb-0-i" label="失败原因">
        <span>{{ item?.errorReason }}</span>
      </a-form-item>
    </a-form>
  </li>
</template>

<script setup lang="ts">
import { defineProps, withDefaults } from 'vue'
import { FailHandlerClass } from '@/api/course/handlerClass/handlerClass.d'
import {
  getIntentionTimeByText,
  getCourseTypeByText,
  getClassGradeTypeByText,
} from '@/utils/typeDataText'

interface PropsType {
  item?: FailHandlerClass
}

withDefaults(defineProps<PropsType>(), {
  item: undefined,
})
</script>

<style lang="scss" scoped>
.fail-handler-class-item {
  flex-shrink: 0;
}
</style>
