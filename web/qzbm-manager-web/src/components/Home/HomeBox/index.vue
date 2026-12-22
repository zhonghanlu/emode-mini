<template>
  <div class="home-box-container">
    <div class="search-box">
      <div class="mr-16">
        <a-select
          v-model:value="datetimeType"
          placeholder="请选择时间类型"
          :options="datetypeOptions"
          @change="handleDatetiemTypeChange"
        ></a-select>
      </div>
      <div>
        <a-range-picker
          v-model:value="datetime"
          :picker="datetimeType"
          @change="handleDatetiemChange"
        />
      </div>
    </div>
    <div>
      <slot></slot>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, defineEmits } from 'vue'
// import { message } from 'ant-design-vue'
import { DayWeekMonthEnum } from '@/api/home/home.d'
import type { Dayjs } from 'dayjs'
import dayjs from 'dayjs'
import { messageError } from '@/utils/message'

enum EmitsEnum {
  TYPE_CHANGE = 'typeChange',
  DATE_CHANGE = 'dateChange',
}

const emits = defineEmits<{
  (
    e: EmitsEnum.TYPE_CHANGE,
    datetype: DayWeekMonthEnum,
    values?: Dayjs[]
  ): void | Promise<void>
  (
    e: EmitsEnum.DATE_CHANGE,
    values: Dayjs[],
    datetype?: DayWeekMonthEnum
  ): void | Promise<void>
}>()

const datetypeOptions = ref([
  {
    value: DayWeekMonthEnum.DAY,
    label: '按日',
  },
  {
    value: DayWeekMonthEnum.MONTH,
    label: '按月',
  },
])

const datetimeType = ref(DayWeekMonthEnum.DAY)

const datetime = ref([dayjs().add(dayjs().daysInMonth() * -1, 'day'), dayjs()])

let beforeDatetime = datetime.value

const handleDatetiemTypeChange = () => {
  if (datetimeType.value === DayWeekMonthEnum.DAY) {
    datetime.value = [dayjs().add(dayjs().daysInMonth() * -1, 'day'), dayjs()]
  } else {
    datetime.value = [dayjs().add(-12, 'month'), dayjs()]
  }
  beforeDatetime = datetime.value
  emits(EmitsEnum.TYPE_CHANGE, datetimeType.value, datetime.value)
}

const handleDatetiemChange = () => {
  const [startTime, endTime] = datetime.value
  if (
    datetimeType.value === DayWeekMonthEnum.DAY &&
    endTime.diff(startTime, 'day') > 31
  ) {
    messageError('日期只能在一个月以内')
    datetime.value = beforeDatetime
    return
  } else if (endTime.diff(startTime, 'month') > 12) {
    messageError('日期只能在一年以内')
    datetime.value = beforeDatetime
    return
  }
  beforeDatetime = datetime.value
  emits(EmitsEnum.DATE_CHANGE, datetime.value, datetimeType.value)
}
</script>

<style scoped lang="scss">
.home-box-container {
  position: relative;
  padding: 16px;
  box-sizing: border-box;

  .search-box {
    position: absolute;
    top: 16px;
    right: 16px;
    display: flex;
    z-index: 10;
  }
}
</style>
