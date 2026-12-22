<template>
  <a-modal
    v-model:open="isOpen"
    title="选择课程"
    :maskClosable="false"
    :width="1000"
    @ok="handleOk"
    @cancel="handleCancel"
  >
    <PageWithSearch @reset="handleReset" @search="handleSearch">
      <template #search>
        <a-form layout="inline">
          <a-form-item label="课程名称">
            <a-input
              v-model:value="searchForm.courseName"
              placeholder="请输入课程名称"
              allowClear
              @blur="handleCourseNameBlur"
            />
          </a-form-item>
          <a-form-item label="课程类型">
            <a-select
              v-model:value="searchForm.courseType"
              placeholder="请选择课程类型"
              allowClear
              :options="courseTypeList"
              @change="handleCourseTypeChange"
            />
          </a-form-item>
          <a-form-item label="教师姓名">
            <a-input
              v-model:value="searchForm.teaName"
              placeholder="请输入教师姓名"
              allowClear
              @blur="handleTeaNameBlur"
            />
          </a-form-item>
          <a-form-item label="开始时间">
            <a-date-picker
              v-model:value="searchForm.courseStartTime"
              placeholder="请选择开始时间"
              format="YYYY-MM-DD HH:mm"
              valueFormat="YYYY-MM-DD HH:mm:00"
              :show-time="{ format: 'HH:mm' }"
              @change="handleCourseStartTimeChange"
            />
          </a-form-item>
          <a-form-item label="结束时间">
            <a-date-picker
              v-model:value="searchForm.courseEndTime"
              placeholder="请选择结束时间"
              format="YYYY-MM-DD HH:mm"
              valueFormat="YYYY-MM-DD HH:mm:59"
              :show-time="{ format: 'HH:mm' }"
              @change="handleCourseEndTimeChange"
            />
          </a-form-item>
          <a-form-item label="教室名称">
            <a-input
              v-model:value="searchForm.classRoomName"
              placeholder="请输入教室名称"
              allowClear
              @blur="handleClassRoomNameBlur"
            />
          </a-form-item>
          <a-form-item label="上课状态">
            <a-select
              v-model:value="searchForm.courseStatus"
              placeholder="请选择上课状态"
              allowClear
              :options="courseStatusList"
              @change="handleCourseStatusChange"
            />
          </a-form-item>
        </a-form>
      </template>

      <a-table
        :columns="columns"
        :row-key="(record) => record.id"
        :data-source="tableData"
        :pagination="pagination"
        :loading="loading"
        :scroll="{ x: '100%' }"
        :row-selection="rowSelection"
        @change="handleTableChange"
      ></a-table>
    </PageWithSearch>
  </a-modal>
</template>

<script lang="ts" setup>
import {
  ref,
  defineProps,
  withDefaults,
  defineEmits,
  toRaw,
  computed,
  reactive,
  watch,
} from 'vue'
import type {
  TableProps,
  TablePaginationConfig,
  PaginationProps,
} from 'ant-design-vue'
import { usePagination } from 'vue-request'
import { PAGE_SIZE_DEFAULT } from '@/utils/constants'
import {
  getWeekOneByText,
  getCourseTypeByText,
  getCourseStatusByText,
  courseTypeList,
  courseStatusList,
} from '@/utils/typeDataText'
import { getCoursePageListApi } from '@/api/course/up/up'
import { CoursePageListReq, Course } from '@/api/course/up/up.d'
import PageWithSearch from '@/components/PageWithSearch/index.vue'

type SearchFormType = Partial<Omit<CoursePageListReq, 'pageNum' | 'pageSize'>>

// const curentRow = ref<Course | undefined>(undefined)

const searchFormInitData: SearchFormType = {
  courseName: '',
  courseType: undefined,
  weekOne: undefined,
  classRoomName: '',
  teaName: '',
  classGradeName: '',
  courseStatus: undefined,
}

const searchForm = reactive<SearchFormType>({
  ...searchFormInitData,
})

const getPageList = async (params: CoursePageListReq) => {
  const { data: res } = await getCoursePageListApi(params)
  const { data } = res
  return Promise.resolve(data)
}

const {
  data: dataSource,
  run: getTableData,
  loading,
  current: pageNum,
  pageSize,
  total,
} = usePagination(getPageList)

const pagination = computed<PaginationProps>(() => {
  console.log(pageSize.value, 'pageSize.value')
  const result: PaginationProps = {
    total: total.value,
    current: pageNum.value,
    pageSize: pageSize.value,
    showSizeChanger: true,
    showTotal: () => `共 ${total.value} 条`,
  }
  return result
})

const tableData = computed(() => dataSource.value?.records || [])

const getParams = (pageNum, pageSize): CoursePageListReq => {
  const params: CoursePageListReq = {
    pageSize,
    pageNum,
    ...toRaw(searchForm),
  }
  return params
}

const columns = ref(
  [
    {
      title: '序号',
      customRender: ({ index }) => `${index + 1}`,
      customHeaderCell: () => {
        return {
          style: {
            width: '80px',
            minWidth: '80px',
            maxWidth: '80px',
          },
        }
      },
    },
    {
      title: '课程名称',
      dataIndex: 'courseName',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '120px',
            width: '120px',
          },
        }
      },
    },
    {
      title: '课程类型',
      dataIndex: 'courseType',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '100px',
            width: '100px',
            maxWidth: '100px',
          },
        }
      },
      customRender: ({ record }) => getCourseTypeByText(record?.courseType),
    },
    {
      title: '周几',
      dataIndex: 'weekOne',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '80px',
            width: '80px',
            maxWidth: '80px',
          },
        }
      },
      customRender: ({ record }) => getWeekOneByText(record?.weekOne),
    },
    {
      title: '课程开始时间',
      dataIndex: 'courseStartTime',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '140px',
            width: '140px',
            maxWidth: '140px',
          },
        }
      },
    },
    {
      title: '课程结束时间',
      dataIndex: 'courseEndTime',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '140px',
            width: '140px',
            maxWidth: '140px',
          },
        }
      },
    },
    {
      title: '班级人数',
      dataIndex: 'classPersonSize',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '100px',
            width: '100px',
            maxWidth: '100px',
          },
        }
      },
    },
    {
      title: '教室名称',
      dataIndex: 'classRoomName',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '120px',
            width: '120px',
            maxWidth: '120px',
          },
        }
      },
    },
    {
      title: '教师名称',
      dataIndex: 'teaName',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '120px',
            width: '120px',
            maxWidth: '120px',
          },
        }
      },
    },
    {
      title: '班级名称',
      dataIndex: 'classGradeName',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '120px',
            width: '120px',
            maxWidth: '120px',
          },
        }
      },
    },
    {
      title: '授课状态',
      dataIndex: 'courseStatus',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '120px',
            width: '120px',
            maxWidth: '120px',
          },
        }
      },
      customRender: ({ record }) => getCourseStatusByText(record?.courseStatus),
    },
  ].filter((item) => Boolean(item))
)

const selectedRowKeys = ref<number[]>([])

const onSelectChange = (keys: number[]) => {
  if (keys.length > 1) {
    selectedRowKeys.value = keys.filter(
      (item) => !selectedRowKeys.value.includes(item)
    )
  } else if (keys.length === 1) {
    selectedRowKeys.value = keys
  }
}

const rowSelection = computed(() => {
  return {
    selectedRowKeys,
    onChange: onSelectChange,
    hideDefaultSelections: true,
    hideSelectAll: true,
  }
})

const handleSearch = () => getTableData(getParams(1, PAGE_SIZE_DEFAULT))

const handleReset = () => {
  Object.assign(searchForm, searchFormInitData)
  handleSearch()
}

const handleCourseNameBlur = () => handleSearch()

const handleTeaNameBlur = () => handleSearch()

const handleClassRoomNameBlur = () => handleSearch()

const handleCourseTypeChange = () => handleSearch()

const handleCourseStatusChange = () => handleSearch()

const handleCourseStartTimeChange = () => handleSearch()

const handleCourseEndTimeChange = () => handleSearch()

const handleTableChange: TableProps['onChange'] = (
  page: TablePaginationConfig
) => {
  const newPageNum = page?.current || 1
  const newPageSize = page.pageSize || PAGE_SIZE_DEFAULT
  getTableData(getParams(newPageNum, newPageSize))
}

enum EmitsEnum {
  UPDATE_OPEN = 'update:open',
  OK = 'emitOk',
}

interface EmitsType {
  (e: EmitsEnum.UPDATE_OPEN, open: boolean): void
  (e: EmitsEnum.OK, data?: Course): void
}

interface PropsType {
  open: boolean
  selected?: number[]
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  selected: () => [],
})

watch(
  [() => props.selected],
  () => {
    selectedRowKeys.value = props.selected
  },
  {
    immediate: true,
    deep: true,
  }
)

const emits = defineEmits<EmitsType>()

const isOpen = ref(false)

watch([() => props.open], async () => {
  isOpen.value = props.open

  if (isOpen.value) {
    handleReset()
  }
})

const handleCancel = () => {
  emits(EmitsEnum.UPDATE_OPEN, isOpen.value)
}

const handleOk = async () => {
  console.log(
    'handleOk',
    tableData.value.find((item) => item.id === selectedRowKeys.value?.[0])
  )
  emits(
    EmitsEnum.OK,
    tableData.value.find((item) => item.id === selectedRowKeys.value?.[0])
  )
}
</script>

<style lang="scss" scoped></style>
