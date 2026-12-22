<template>
  <a-modal
    v-model:open="isOpen"
    title="教室详情信息"
    :footer="null"
    width="80%"
  >
    <a-form layout="inline">
      <a-form-item label="教室名称">{{ info?.roomName }}</a-form-item>
      <a-form-item label="教室状态">
        <span>{{ getEnableOrDisableByText(info?.roomStatus) }}</span>
      </a-form-item>
      <a-form-item label="教室容量">{{ info?.roomSize }}人</a-form-item>
    </a-form>
    <TimeTable :columns="columns" :data="dataSource">
      <!-- <template #default="scope">
        <span>{{ scope.data }}</span>
      </template> -->
      <template #header="scope">
        <div>
          <span>{{ scope.data.title }}</span>
          <span>
            {{ [0, 6].includes(scope.data.day as number) ? '长期' : '短期' }}
          </span>
        </div>
        <!-- <div class="title-second">{{ scope.data.titleSecond }}</div> -->
      </template>
    </TimeTable>
  </a-modal>
</template>

<script setup lang="ts">
import { ref, defineProps, withDefaults, defineEmits, watch } from 'vue'
import { getClassroomDetailApi } from '@/api/organizational/classroom/classroom'
import { Classroom } from '@/api/organizational/classroom/classroom.d'
import { getEnableOrDisableByText } from '@/utils/typeDataText'
import dayjs from 'dayjs'
import TimeTable from '@/components/TimeTable/index.vue'

interface PropsType {
  open: boolean
  classroomId?: number
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  classroomId: 0,
})

const emits = defineEmits<{
  (event: 'update:open', value: boolean)
}>()

const isOpen = ref(false)

const info = ref<Classroom | undefined>()

const columns = ref([
  {
    title: '',
    dataIndex: 'time',
    width: '80px',
  },
])

const defaultData = [
  {
    time: '上午第一节',
  },
  {
    time: '下午第一节',
    // '2025-03-15': 'python77班',
  },
  {
    time: '下午第二节',
    // '2025-03-10': 'python77班',
    // '2025-03-11': 'python77班',
    // '2025-03-12': 'python77班',
    // '2025-03-13': 'python77班',
    // '2025-03-14': '周五',
    // '2025-03-15': 'python77班',
    // '2025-03-16': 'python77班',
  },
]

const dataSource = ref<
  {
    time: string
    [key: string]: string
  }[]
>(JSON.parse(JSON.stringify(defaultData)))

const getWeekDate = () => {
  const weekNames = [
    'sunday',
    'monday',
    'tuesday',
    'wednesday',
    'thursday',
    'friday',
    'saturday',
  ]
  const maps = new Map<string, string>()
  let now = dayjs()
  const week = now.day()
  let count = week === 0 ? 7 : week
  while (count > 0) {
    maps.set(weekNames[now.day()], now.format('YYYY-MM-DD'))
    now = now.add(-1, 'day')
    count = count - 1
  }
  now = dayjs().add(1, 'day')
  count = week === 0 ? 0 : 7 - week
  while (count > 0) {
    maps.set(weekNames[now.day()], now.format('YYYY-MM-DD'))
    now = now.add(1, 'day')
    count = count - 1
  }

  return maps
}

const getClassroomInfo = async (classroomId: number) => {
  try {
    const res = await getClassroomDetailApi({
      id: classroomId,
    })
    info.value = res.data?.data
    const data = JSON.parse(JSON.stringify(defaultData))
    const weekMap = getWeekDate()
    const bmClassroomIntentionVoList =
      res.data?.data?.bmClassroomIntentionVoList || []
    bmClassroomIntentionVoList.forEach((item) => {
      let index = 0
      if (item.intentionCurTime.includes('up_one')) {
        index = 0
      } else if (item.intentionCurTime.includes('down_one')) {
        index = 1
      } else if (item.intentionCurTime.includes('down_two')) {
        index = 2
      }

      const [, week] = item.intentionCurTime.split('_')
      const date = weekMap.get(week)
      if (date) {
        data[index][date] = item.classGradeName
      }
    })

    dataSource.value = data
  } catch (error) {
    console.log(error)
  }
}

watch([() => props.open], () => {
  isOpen.value = props.open

  if (isOpen.value) {
    getClassroomInfo(props.classroomId)
  }
})

watch([() => isOpen.value], () => {
  emits('update:open', isOpen.value)
})
</script>

<style lang="scss" scoped></style>
