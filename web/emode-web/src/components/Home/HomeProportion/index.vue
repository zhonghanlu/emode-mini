<template>
  <div class="home-proportion">
    <div ref="ecahrtRef" class="chart-box"></div>
  </div>
</template>

<script setup lang="ts">
import { nextTick, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import { getHomeProportionApi } from '@/api/home/home'
import { HomeProportion } from '@/api/home/home.d'
import { getCourseTypeByText } from '@/utils/typeDataText'

const ecahrtRef = ref()

let chartInstance: echarts.ECharts | undefined = undefined

const data = ref<HomeProportion[]>()

const setOption = () => {
  const dataValue = data.value || []
  if (chartInstance) {
    chartInstance.setOption({
      title: {
        show: false,
      },
      legend: {
        show: true,
        left: 'center',
        bottom: 8,
      },
      grid: {
        top: 0,
        bottom: 0,
        containLabel: true,
      },
      series: [
        {
          type: 'pie',
          center: ['50%', '44%'],
          radius: ['50%', '80%'],
          avoidLabelOverlap: false,
          itemStyle: {
            borderRadius: 10,
            borderColor: '#fff',
            borderWidth: 2,
          },
          label: {
            show: false,
            position: 'center',
          },
          emphasis: {
            label: {
              show: true,
              fontSize: 20,
              fontWeight: 'bold',
              formatter: '{b}: \n 数量：{c} \n 占比：{d}%',
            },
          },
          labelLine: {
            show: false,
          },
          data: dataValue.map((item) => {
            return {
              value: item.studentCount,
              name: getCourseTypeByText(item.courseType),
            }
          }),
        },
      ],
    })
  }
}

const getData = async () => {
  try {
    const res = await getHomeProportionApi()
    data.value = res.data.data

    setOption()
  } catch (error) {
    console.log(error)
  }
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
  height: 272px;
}
</style>
