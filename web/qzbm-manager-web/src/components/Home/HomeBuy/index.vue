<template>
  <div class="home-buy-container">
    <HomeBox @date-change="hanldeDateChange" @type-change="handleTypeChange">
      <div ref="ecahrtRef" class="chart-box"></div>
    </HomeBox>
  </div>
</template>

<script setup lang="ts">
import { nextTick, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import { getHomeBuyApi } from '@/api/home/home'
import { DayWeekMonthEnum, HomeBuyRes } from '@/api/home/home.d'
import { CourseTypeEnum } from '@/api/course/up/up.d'
import { getCourseTypeByText } from '@/utils/typeDataText'
import type { Dayjs } from 'dayjs'
import dayjs from 'dayjs'

import HomeBox from '@/components/Home/HomeBox/index.vue'

const ecahrtRef = ref()

let chartInstance: echarts.ECharts | undefined = undefined

const datetimeType = ref(DayWeekMonthEnum.DAY)

const datetime = ref([dayjs().add(dayjs().daysInMonth() * -1, 'day'), dayjs()])

const data = ref<HomeBuyRes>()

const setOption = () => {
  const dateValue = data.value || []
  const seriesTypes: CourseTypeEnum[] = []
  dateValue.forEach((item) => {
    if (!seriesTypes.includes(item.courseType)) {
      seriesTypes.push(item.courseType)
    }
  })

  const xDataList = dateValue
    .filter((item) => item.courseType == seriesTypes[0])
    .map((item) =>
      datetimeType.value === DayWeekMonthEnum.MONTH
        ? dayjs(item.xdata).format('YYYY-MM')
        : item.xdata
    )
  const series: {
    name: string
    type: string
    data: number[]
  }[] = []

  seriesTypes.forEach((courseType) => {
    series.push({
      name: getCourseTypeByText(courseType),
      type: 'line',
      data: dateValue
        .filter((item) => item.courseType === courseType)
        .map((item) => item.ydata),
    })
  })
  if (chartInstance) {
    chartInstance.setOption({
      title: {
        show: false,
      },
      tooltip: {
        trigger: 'axis',
      },
      legend: {
        show: true,
        left: 0,
      },
      grid: {
        left: '0',
        right: '16',
        bottom: '0',
        top: '48',
        containLabel: true,
      },
      dataZoom: [
        {
          show: true,
          realtime: true,
          start: 0,
          end: 100,
          // xAxisIndex: [0, 1],
        },
        {
          type: 'inside',
          realtime: true,
          start: 0,
          end: 100,
          // xAxisIndex: [0, 1],
        },
      ],
      xAxis: {
        type: 'category',
        boundaryGap: 64,
        data: xDataList,
      },
      yAxis: {
        type: 'value',
      },
      series,
    })
  }
}

const getData = async () => {
  try {
    const res = await getHomeBuyApi({
      startTime: datetime.value[0].format('YYYY-MM-DD 00:00:00'),
      endTime: datetime.value[1].format('YYYY-MM-DD 23:59:59'),
      dayWeekMonth: datetimeType.value,
    })
    data.value = res.data.data

    setOption()
  } catch (error) {
    console.log(error)
  }
}

const hanldeDateChange = (values: Dayjs[]) => {
  datetime.value = values

  getData()
}
const handleTypeChange = async (type: DayWeekMonthEnum) => {
  datetimeType.value = type

  getData()
}

onMounted(async () => {
  await nextTick()
  chartInstance = echarts.init(ecahrtRef.value)
  setOption()
  getData()
})
</script>

<style scoped lang="scss">
.chart-box {
  height: 240px;
}
</style>
