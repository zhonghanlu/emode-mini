<template>
  <a-modal
    v-model:open="isOpen"
    :title="scheduleId ? '修改课表' : '新增课表'"
    :maskClosable="false"
    width="90%"
    @ok="handleOk"
    @cancel="handleCancel"
  >
    <a-form
      ref="formRef"
      :model="formState"
      :rules="rules"
      :labelCol="FOMR_ITEM_LABEL_COL"
      :wrapperCol="FOMR_ITEM_WRAPPER_COL"
    >
      <a-row>
        <a-col :span="11">
          <a-form-item
            label="开始时间"
            name="curScheduleStarTime"
            validateFirst
          >
            <a-date-picker
              v-model:value="formState.curScheduleStarTime"
              class="w-100P"
              placeholder="请选择开始时间"
              valueFormat="YYYY-MM-DD 00:00:00"
              format="YYYY-MM-DD"
              :disabled="isPreview"
              @change="handleCurScheduleStarTimeChange"
            />
          </a-form-item>
        </a-col>
        <a-col :span="11">
          <a-form-item label="结束时间" name="curScheduleEndTime" validateFirst>
            <a-date-picker
              v-model:value="formState.curScheduleEndTime"
              class="w-100P"
              placeholder="请选择结束时间"
              valueFormat="YYYY-MM-DD 23:59:59"
              format="YYYY-MM-DD"
              :disabled="isPreview"
              @change="handleCurScheduleEndTimeChange"
            />
          </a-form-item>
        </a-col>
        <a-col :span="2">
          <a-button v-if="!isPreview" class="ml-16" @click="handkeSearch">
            <span>查询</span>
          </a-button>
        </a-col>
        <a-col :span="11">
          <a-form-item label="课表名称" name="curScheduleName">
            <a-input
              v-model:value="formState.curScheduleName"
              placeholder="请输入课表名称"
              allowClear
            />
          </a-form-item>
        </a-col>
        <a-col :span="11">
          <a-form-item label="课表类型" name="curScheduleType">
            <a-select
              v-model:value="formState.curScheduleType"
              placeholder="请选择课表类型"
              :options="scheduleTypeList"
              :disabled="isPreview"
            />
          </a-form-item>
        </a-col>
      </a-row>
      <a-form-item :labelCol="{ span: 0 }" :wrapperCol="{ span: 24 }">
        <div v-if="showTimeTable" class="status-legend">
          <span class="legend-item">
            <span class="legend-color wait_for_class"></span>
            等待上课
          </span>
          <span class="legend-item">
            <span class="legend-color class_has_started"></span>
            正在上课
          </span>
          <span class="legend-item">
            <span class="legend-color class_has_end"></span>
            已结束
          </span>
        </div>
        <TimeTable
          v-if="showTimeTable"
          :columns="columns"
          :data="dataSource"
          :showTools="true"
          :dragable="true"
          :begin-time="formState.curScheduleStarTime"
          :end-time="formState.curScheduleEndTime"
          @change="handleTimeTableChange"
          @item-delete="handleTimeTableItemDelete"
          @item-edit="handleTimeTableItemEdit"
        >
          <template #header="scope">
            <div>
              <span>{{ scope.data.title }}</span>
            </div>
            <div class="title-second">{{ scope.data.titleSecond }}</div>
          </template>
          <template #default="{ data: { item } }">
            <a-popover>
              <template #content>
                <div>
                  <a-form>
                    <a-form-item label="课程名称">
                      <span>{{ item?.courseName }}</span>
                    </a-form-item>
                    <a-form-item label="教室名称">
                      <span>{{ item?.classRoomName }}</span>
                    </a-form-item>
                    <a-form-item label="班级人数">
                      <span>{{ item?.classGradeNum }}</span>
                    </a-form-item>
                    <a-form-item label="授课老师">
                      <span>{{ item?.teaName }}</span>
                    </a-form-item>
                    <a-form-item label="班级名称">
                      <span>{{ item?.classGradeName }}</span>
                    </a-form-item>
                  </a-form>
                </div>
              </template>
              <div :class="item?.courseStatus">
                <template v-if="!item">
                  <span>无</span>
                </template>
                <template v-else>
                  <div>{{ item.courseName }}</div>
                  <div>{{ item.classRoomName }}</div>
                  <div>{{ item.classGradeNum }}</div>
                  <div>{{ item.teaName }}</div>
                  <div>{{ item.classGradeName }}</div>
                </template>
              </div>
            </a-popover>
          </template>
        </TimeTable>
      </a-form-item>
    </a-form>
    <CourseSelectModal
      v-model:open="courseSelectModalOpen"
      :selected="courseSelected"
      @emit-ok="handleCourseSelected"
    />
    <a-modal
      v-model:open="isInnerOpen"
      title="修改课表"
      :maskClosable="false"
      :width="500"
      @ok="handleInnerOk"
      @cancel="handleInnerCancel"
    >
      <a-form :model="editState">
        <a-form-item label="课程名称">
          <a-input
            v-model:value="editState.courseName"
            placeholder="请输入课程名称"
          ></a-input>
        </a-form-item>
        <a-form-item label="教室名称">
          <a-select
            v-model:value="editState.classRoomId"
            placeholder="请选择课程教室"
            show-search
            :filter-option="false"
            :not-found-content="classRoomState.loading ? undefined : null"
            :options="classRoomState.data"
            :fieldNames="{ label: 'roomName', value: 'id' }"
            @search="getClassRoomList"
            @change="
              (id, { roomName }) =>
                editState && (editState.classRoomName = roomName)
            "
          >
            <template v-if="classRoomState.loading" #notFoundContent>
              <a-spin size="small" />
            </template>
            >
          </a-select>
        </a-form-item>
        <a-form-item label="班级人数">
          <span>{{ editState.classPersonSize }}</span>
        </a-form-item>
        <a-form-item label="授课老师">
          <a-select
            v-model:value="editState.teaId"
            placeholder="请选择授课老师"
            show-search
            :filter-option="false"
            :not-found-content="teaState.loading ? undefined : null"
            :options="teaState.data"
            :fieldNames="{ label: 'teaName', value: 'id' }"
            @search="getTeaList"
            @change="
              (id, { teaName }) => editState && (editState.teaName = teaName)
            "
          >
            <template v-if="teaState.loading" #notFoundContent>
              <a-spin size="small" />
            </template>
          </a-select>
        </a-form-item>
        <a-form-item label="班级名称">
          <span>{{ editState.classGradeName }}</span>
        </a-form-item>
      </a-form>
    </a-modal>
  </a-modal>
</template>

<script lang="ts" setup>
import {
  ref,
  watch,
  defineProps,
  withDefaults,
  defineEmits,
  reactive,
  onMounted,
  toRaw,
  computed,
  h,
} from 'vue'
import { ExclamationCircleOutlined } from '@ant-design/icons-vue'
import { message, Modal } from 'ant-design-vue'
import {
  addCourseScheduleApi,
  updateCourseScheduleApi,
  getCourseScheduleDetailApi,
  previewCourseScheduleApi,
} from '@/api/course/schedule/schedule'
import {
  AddCourseScheduleReq,
  UpdateCourseScheduleReq,
  CourseRequest,
  ScheduleTypeEnum,
} from '@/api/course/schedule/schedule.d'
import { Course } from '@/api/course/up/up.d'
import { getTeacherPageListApi } from '@/api/organizational/teacher/teacher'
import { Teacher } from '@/api/organizational/teacher/teacher.d'
import { Classroom } from '@/api/organizational/classroom/classroom.d'
import { getClassroomPageListApi } from '@/api/organizational/classroom/classroom'
import { FOMR_ITEM_LABEL_COL, FOMR_ITEM_WRAPPER_COL } from '@/utils/constants'
import { scheduleTypeList } from '@/utils/typeDataText'
import { deepClone, debounce } from '@/utils/index'
import { messageError } from '@/utils/message'
import dayjs from 'dayjs'
import TimeTable from '@/components/TimeTable/index.vue'
import CourseSelectModal from '@/views/course/up/CourseSelect.vue'

enum EmitsEnum {
  UPDATE_OPEN = 'update:open',
  OK = 'ok',
}

interface EmitsType {
  (e: EmitsEnum.UPDATE_OPEN, open: boolean): void
  (e: EmitsEnum.OK): void
}

interface PropsType {
  open: boolean
  scheduleId?: number
  isPreview?: boolean
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  scheduleId: undefined,
  isPreview: false,
})

const emits = defineEmits<EmitsType>()

const courseSelected = ref<number[]>([])

const isOpen = ref(false)

const courseSelectModalOpen = ref(false)

const formRef = ref()

const isInnerOpen = ref(false)

const teaState = ref<{
  loading: boolean
  data: Teacher[]
}>({
  loading: false,
  data: [],
})

const getTeaList = debounce(
  async (teaName: string) => {
    try {
      teaState.value.loading = true
      const res = await getTeacherPageListApi({
        pageNum: 1,
        pageSize: 1000,
        teaName,
      })
      teaState.value.data = res.data?.data?.records || []
    } catch (error) {
      console.log(error)
      teaState.value.data = []
    }
    teaState.value.loading = false
  },
  300,
  true
)

const classRoomState = ref<{
  loading: boolean
  data: Classroom[]
}>({
  loading: false,
  data: [],
})

const getClassRoomList = debounce(
  async (roomName: string) => {
    try {
      classRoomState.value.loading = true
      const res = await getClassroomPageListApi({
        pageNum: 1,
        pageSize: 1000,
        roomName,
      })
      classRoomState.value.data = res.data?.data?.records || []
    } catch (error) {
      console.log(error)
      classRoomState.value.data = []
    }
    classRoomState.value.loading = false
  },
  300,
  true
)

const formInitData: UpdateCourseScheduleReq = {
  id: 0,
  curScheduleName: '',
  curScheduleStarTime: '',
  curScheduleEndTime: '',
  bmCourseRequestList: [],
  curScheduleType: ScheduleTypeEnum.DAILY,
}

const formState = reactive<UpdateCourseScheduleReq>({
  ...formInitData,
})

const columns = ref([
  {
    title: '',
    dataIndex: 'time',
    width: '85px',
  },
])

const UP_FIRST_TIME = '10:00-12:00'
const DOWN_FIRST_TIME = '14:00-16:00'
const DOWN_FIRST_SECOND = '16:30-18:30'

const defaultDataScource = [
  {
    time: UP_FIRST_TIME,
  },
  {
    time: DOWN_FIRST_TIME,
  },
  {
    time: DOWN_FIRST_SECOND,
  },
]

const dataSource = ref(deepClone(defaultDataScource))

const showTimeTable = computed(() => {
  return (
    !!formState.curScheduleStarTime &&
    !!formState.curScheduleEndTime &&
    new Date(formState.curScheduleStarTime).valueOf() <
      new Date(formState.curScheduleEndTime).valueOf()
  )
})

const resetForm = () => {
  Object.assign(formState, formInitData)
  formRef.value?.clearValidate()
}

const setDataSource = (
  scheduleMap: { [key: string]: CourseRequest[] } | undefined
) => {
  const _dataSource = deepClone(defaultDataScource)
  if (scheduleMap) {
    for (const [, value] of Object.entries(scheduleMap)) {
      value?.forEach((item) => {
        const [keyStr, time] = item.courseStartTime.split(' ')
        if (time.includes('10:00')) {
          _dataSource[0][keyStr] = [...(_dataSource[0][keyStr] || []), item]
        } else if (time.includes('14:00')) {
          _dataSource[1][keyStr] = [...(_dataSource[1][keyStr] || []), item]
        } else if (time.includes('16:30') || time.includes('16:00')) {
          _dataSource[2][keyStr] = [...(_dataSource[2][keyStr] || []), item]
        }
      })
    }
  }
  dataSource.value = _dataSource
}

const getDetail = async (scheduleId: number) => {
  const { data: res } = await getCourseScheduleDetailApi({ id: scheduleId })
  const { data } = res
  formState.curScheduleName = data.curScheduleName || ''
  formState.curScheduleStarTime = data.curScheduleStarTime || ''
  formState.curScheduleEndTime = data.curScheduleEndTime || ''
  formState.curScheduleType = data?.curScheduleType || ScheduleTypeEnum.DAILY
  if (data.curScheduleMap) {
    setDataSource(data.curScheduleMap)
  }
}

const previewCourseSchedule = async (startTime: string, endTime: string) => {
  const { data: res } = await previewCourseScheduleApi({
    curScheduleStarTime: startTime,
    curScheduleEndTime: endTime,
    curScheduleType: formState.curScheduleType as ScheduleTypeEnum,
  })
  const { data } = res
  if (data.curScheduleMap) {
    setDataSource(data.curScheduleMap)
  }
}

const isInit = ref(false)

watch([() => props.open], async () => {
  isOpen.value = props.open
  isInit.value = true
  resetForm()
  if (props.open && props.scheduleId) {
    await getDetail(props.scheduleId)
    isInit.value = false
  }
})

watch(
  [() => formState.curScheduleStarTime, () => formState.curScheduleEndTime],
  () => {
    if (
      formState.curScheduleStarTime &&
      formState.curScheduleEndTime &&
      props.open &&
      !props.isPreview &&
      !isInit.value
    ) {
      previewCourseSchedule(
        formState.curScheduleStarTime,
        formState.curScheduleEndTime
      )
    }
  }
)

const validateTime = () => {
  if (showTimeTable.value) {
    return Promise.resolve()
  }
  return Promise.reject('开始时间不能大于结束时间')
}

const rules = ref({
  curScheduleName: [
    { required: true, message: '课程名称不能为空', trigger: 'blur' },
  ],
  curScheduleType: [
    { required: true, message: '课表类型不能为空', trigger: 'change' },
  ],
  curScheduleStarTime: [
    { required: true, message: '开始时间不能为空', trigger: 'change' },
    {
      validator: validateTime,
      trigger: 'change',
    },
  ],
  curScheduleEndTime: [
    { required: true, message: '结束时间不能为空', trigger: 'change' },
    {
      validator: validateTime,
      trigger: 'change',
    },
  ],
})

const handleCancel = () => {
  emits(EmitsEnum.UPDATE_OPEN, isOpen.value)
}

const handleOk = async () => {
  const valid = await formRef.value.validate()
  if (!valid) {
    return
  }
  try {
    let tips = '新增成功'
    const params = Object.assign({}, toRaw(formState))
    const courseRequest: CourseRequest[] = []
    dataSource.value.forEach((item) => {
      const [startTime, enTime] = item.time.split('-')
      Object.keys(toRaw(item)).forEach((ikey) => {
        if (ikey !== 'time' && item[ikey]) {
          item[ikey].forEach((it) => {
            courseRequest.push({
              ...it,
              courseStartTime: `${ikey} ${startTime}:00`,
              courseEndTime: `${ikey} ${enTime}:00`,
            })
          })
        }
      })
    })
    params.bmCourseRequestList = courseRequest
    if (props.scheduleId) {
      tips = '修改成功'
      params.id = props.scheduleId
      await updateCourseScheduleApi(params as UpdateCourseScheduleReq)
    } else {
      await addCourseScheduleApi(params as AddCourseScheduleReq)
    }
    message.success(tips)
    isOpen.value = false
    emits(EmitsEnum.OK)
    handleCancel()
  } catch (error: any) {
    console.log(error)
  }
}

const inTimeRange = (date: string) => {
  const currentDayjs = dayjs(date)
  if (
    currentDayjs.diff(dayjs(formState.curScheduleStarTime)) < 0 ||
    currentDayjs.diff(dayjs(formState.curScheduleEndTime)) > 0
  ) {
    return false
  }
  return true
}

const handleTimeTableChange = (from: any, to: any) => {
  console.log('handleTimeTableChange', from, to)
  if (!inTimeRange(to.dataIndex)) {
    messageError('不在日期范围内')
    return
  }
  // const toData = dataSource.value[to.rowIndex][to.dataIndex]?.[to.itemIndex]
  const formDataArr = dataSource.value[from.rowIndex][from.dataIndex]
  const fromData = formDataArr[from.itemIndex]
  const formDataMore = formDataArr.filter(
    (item, index) => index != from.itemIndex
  )
  dataSource.value[from.rowIndex][from.dataIndex] = formDataMore.length
    ? formDataMore
    : undefined
  // dataSource.value[from.rowIndex][from.dataIndex][to.itemIndex] = toData
  if (dataSource.value[to.rowIndex][to.dataIndex]) {
    const toDataArr = dataSource.value[to.rowIndex][to.dataIndex]

    dataSource.value[to.rowIndex][to.dataIndex] = [...toDataArr, fromData]
  } else {
    dataSource.value[to.rowIndex][to.dataIndex] = [fromData]
  }

  console.log(dataSource.value)
}

interface ItemType {
  dataIndex: string
  row?: any
  rowIndex: number
  data: any
  item?: any
  itemIndex: number
}

const currentItem = ref<ItemType | null>(null)

const handleTimeTableItemClick = async (item: ItemType) => {
  if (!inTimeRange(item.dataIndex)) {
    messageError('不在日期范围内')
    return
  }
  const { dataIndex, rowIndex } = item
  const courseId = dataSource.value[rowIndex][dataIndex]?.id
  if (courseId) {
    courseSelected.value = [dataSource.value[rowIndex][dataIndex]?.id]
  } else {
    courseSelected.value = []
  }
  currentItem.value = item
  courseSelectModalOpen.value = true
}
console.log(handleTimeTableItemClick)

const handleTimeTableItemDelete = async (item: any): Promise<void> => {
  await new Promise((resolve, reject) => {
    Modal.confirm({
      title: '提示',
      icon: h(ExclamationCircleOutlined),
      content: '确认删除当前数据吗？',
      okType: 'danger',
      onOk: () => resolve('ok'),
      onCancel: () => reject(new Error('取消')),
    })
  })
  const { rowIndex, dataIndex, itemIndex } = item
  const newData = dataSource.value[rowIndex][dataIndex].filter(
    (item, index) => index != itemIndex
  )
  dataSource.value[rowIndex][dataIndex] = newData
}

const editState = reactive<any>({
  courseName: '',
  classRoomId: undefined,
  classRoomName: '',
  classPersonSize: 0,
  teaId: 0,
  teaName: '',
  classGradeName: '',
})
const currentCourseItem = ref<ItemType | null>(null)

const handleTimeTableItemEdit = async (item: any): Promise<void> => {
  console.log(item)
  currentCourseItem.value = item
  editState.courseName = item.item.courseName || ''
  editState.classRoomId = item.item.classRoomId || undefined
  editState.classRoomName = item.item.classRoomName || ''
  editState.classPersonSize = item.item.classPersonSize || 0
  editState.teaId = item.item.teaId || undefined
  editState.teaName = item.item.teaName || ''
  editState.classGradeName = item.item.classGradeName || ''

  getTeaList(editState.teaName)
  getClassRoomList(editState.classRoomName)

  isInnerOpen.value = true
}

const handleInnerCancel = () => {
  isInnerOpen.value = false
}

const handleInnerOk = () => {
  if (currentCourseItem.value) {
    const { rowIndex, dataIndex, itemIndex } = currentCourseItem.value
    dataSource.value[rowIndex][dataIndex][itemIndex] = {
      ...currentCourseItem.value?.item,
      ...editState,
    }
  }
  handleInnerCancel()
}

const handleCourseSelected = (item?: Course) => {
  console.log(item, 'handleCourseSelected')
  courseSelectModalOpen.value = false
  if (currentItem.value) {
    const { rowIndex, dataIndex } = currentItem.value
    dataSource.value[rowIndex][dataIndex] = item
  }
}

const handleDataSourceByTimeChange = () => {
  if (!showTimeTable.value) {
    dataSource.value = deepClone(defaultDataScource)
  } else {
    let dayjsStart = dayjs(formState.curScheduleStarTime)
    const dayjsEnd = dayjs(formState.curScheduleEndTime)
    while (dayjsEnd.diff(dayjsStart, 'day') >= 0) {
      const currentKey = dayjsStart.format('YYYY-MM-DD')
      dataSource.value = dataSource.value.map((item) => {
        if (!Object.hasOwn(item, currentKey)) {
          delete item[currentKey]
        }
        return item
      })
      dayjsStart = dayjsStart.add(1, 'day')
    }
  }
}

const handleCurScheduleStarTimeChange = () => {
  formRef.value.validateFields('curScheduleEndTime')
  handleDataSourceByTimeChange()
}

const handleCurScheduleEndTimeChange = () => {
  formRef.value.validateFields('curScheduleStarTime')
  handleDataSourceByTimeChange()
}

const handkeSearch = () => {
  formRef.value.validateFields('curScheduleEndTime')
  formRef.value.validateFields('curScheduleStarTime')
  handleDataSourceByTimeChange()
  previewCourseSchedule(
    formState.curScheduleStarTime,
    formState.curScheduleEndTime
  )
}

onMounted(() => {
  resetForm()
})
</script>

<style lang="scss" scoped>
.status-legend {
  display: flex;
  margin-bottom: 16px;
  gap: 24px;
}

.legend-item {
  display: flex;
  align-items: center;
  font-size: 12px;
}

.legend-color {
  margin-right: 6px;
  border-radius: 2px;
  width: 12px;
  height: 12px;
}

/* 复用现有的状态样式 */
.legend-color.wait_for_class {
  background-color: #52c41a;
}

.legend-color.class_has_started {
  background-color: #fa8c16;
}

.legend-color.class_has_end {
  background-color: #8c8c8c;
}

.wait_for_class {
  border-radius: 4px;
  padding: 4px 8px;
  background-color: #52c41a; /* 更明亮的绿色 */
  color: white;
}

.class_has_started {
  border-radius: 4px;
  padding: 4px 8px;
  background-color: #fa8c16; /* 更明亮的橙色 */
  color: white;
}

.class_has_end {
  border-radius: 4px;
  padding: 4px 8px;
  background-color: #8c8c8c; /* 更柔和的灰色 */
  color: white;
}
</style>
