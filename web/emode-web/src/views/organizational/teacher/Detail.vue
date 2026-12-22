<template>
  <a-modal
    v-model:open="isOpen"
    title="教师详情信息"
    :footer="null"
    width="80%"
  >
    <a-form layout="inline">
      <a-form-item label="教师名称">{{ info?.teaName }}</a-form-item>
      <a-form-item label="手机号码">{{ info?.teaPhone }}</a-form-item>
      <a-form-item label="邮箱">{{ info?.teaEmail }}</a-form-item>
      <a-form-item label="性别">{{ getSexText(info?.sex) }}</a-form-item>
      <a-form-item label="归属机构">{{ info?.teaOrgName }}</a-form-item>
    </a-form>
    <TimeTable
      :columns="columns"
      :time-columns="timeColumns"
      :data="dataSource"
    >
      <!-- <template #default="scope">
        <span>{{ scope.data }}</span>
      </template> -->
      <template #header="scope">
        <div>
          <span>{{ scope.data.title }}</span>
          <!-- <span>
            {{ [0, 6].includes(scope.data.day as number) ? '长期' : '短期' }}
          </span> -->
        </div>
        <div class="title-second">{{ scope.data.titleSecond }}</div>
      </template>
    </TimeTable>
  </a-modal>
</template>

<script setup lang="ts">
import {
  ref,
  defineProps,
  withDefaults,
  defineEmits,
  watch,
  computed,
} from 'vue'
import { getSexText } from '@/utils/typeDataText'
import { handleIntentionCurTime } from '@/utils/util'
import { getTeacherDetailApi } from '@/api/organizational/teacher/teacher'
import { Teacher } from '@/api/organizational/teacher/teacher.d'
import TimeTable from '@/components/TimeTable/index.vue'

interface PropsType {
  open: boolean
  teacherId?: number
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  teacherId: undefined,
})

const emits = defineEmits<{
  (event: 'update:open', value: boolean)
}>()

const isOpen = ref(false)

const info = ref<Teacher | null>(null)

const columns = ref([
  {
    title: '',
    dataIndex: 'time',
    width: '80px',
  },
])

const timeColumns = ref([
  {
    title: '周一短期',
    dataIndex: 'short_monday',
  },
  {
    title: '周二短期',
    dataIndex: 'short_tuesday',
  },
  {
    title: '周三短期',
    dataIndex: 'short_wednesday',
  },
  {
    title: '周四短期',
    dataIndex: 'short_thursday',
  },
  {
    title: '周五短期',
    dataIndex: 'short_friday',
  },
  {
    title: '周六长期',
    dataIndex: 'long_saturday',
  },
  {
    title: '周日长期',
    dataIndex: 'long_sunday',
  },
])

interface DataType {
  time: string
  short_monday: string
  short_tuesday: string
  short_wednesday: string
  short_thursday: string
  short_friday: string
  long_saturday: string
  long_sunday: string
}

const defaultDataItem: DataType = {
  time: '',
  short_monday: '',
  short_tuesday: '',
  short_wednesday: '',
  short_thursday: '',
  short_friday: '',
  long_saturday: '',
  long_sunday: '',
}

const dataSource = computed(() => {
  const result: DataType[] = [
    { ...defaultDataItem, time: '上午一节' },
    { ...defaultDataItem, time: '下午一节' },
    { ...defaultDataItem, time: '下午二节' },
  ]
  ;(info.value?.bmTeacherIntentionVoList || []).forEach((item) => {
    const [dataProp, dataIndexStr] = handleIntentionCurTime(
      item.intentionCurTime
    )
    let index = -1

    if (dataIndexStr === 'up_one') {
      index = 0
    } else if (dataIndexStr === 'down_one') {
      index = 1
    } else if (dataIndexStr === 'down_two') {
      index = 2
    }
    if (index !== -1) {
      result[index][dataProp] = item.classGradeName
    }
  })
  console.log(result, '-reuslt')
  return result
})

const getTeacherInfo = async (id: number) => {
  try {
    const res = await getTeacherDetailApi({ id })
    info.value = res.data?.data
  } catch (error) {
    console.log(error)
    info.value = null
  }
}

watch([() => props.open], () => {
  isOpen.value = props.open

  if (isOpen.value && props.teacherId) {
    getTeacherInfo(props.teacherId)
  }
})

watch([() => isOpen.value], () => {
  emits('update:open', isOpen.value)
})
</script>

<style lang="scss" scoped></style>
