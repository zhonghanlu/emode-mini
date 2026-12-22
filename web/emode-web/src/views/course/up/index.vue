<template>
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
        <a-form-item label="上课状态">
          <a-select
            v-model:value="searchForm.courseStatus"
            placeholder="请选择上课状态"
            allowClear
            :options="courseStatusList"
            @change="handleCourseStatusChange"
          />
        </a-form-item>
        <a-form-item label="非课表课程">
          <a-checkbox
            v-model:checked="scheduleFlagComputed"
            @change="handleScheduleFlagChange"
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
        <a-form-item label="教师姓名">
          <a-input
            v-model:value="searchForm.teaName"
            placeholder="请输入教师姓名"
            allowClear
            @blur="handleTeaNameBlur"
          />
        </a-form-item>
      </a-form>
    </template>

    <template #toobarLeft>
      <a-button
        v-hasPermi="[PermissionKeysEnum.COURSE_UP_ADD]"
        type="primary"
        @click="handleAdd"
      >
        <PlusOutlined />
        <span>新增</span>
      </a-button>
    </template>

    <a-table
      :columns="columns"
      :row-key="(record) => record.id"
      :data-source="tableData"
      :pagination="pagination"
      :loading="loading"
      :scroll="{ x: '100%' }"
      @change="handleTableChange"
    ></a-table>

    <AddOrUpdateModal
      v-model:open="addOrUpdateModalOpen"
      :courseId="curentRow?.id"
      @ok="hanldeAddOrUpdateOk"
    />

    <UpModal
      v-model:open="upModalOpen"
      :courseId="curentRow?.id"
      @ok="hanldeAddOrUpdateOk"
    />
  </PageWithSearch>
</template>

<script setup lang="ts">
import { computed, h, onMounted, reactive, ref, toRaw } from 'vue'
import type {
  PaginationProps,
  TablePaginationConfig,
  TableProps,
} from 'ant-design-vue'
import { Button, message, Modal } from 'ant-design-vue'
import {
  DeleteOutlined,
  EditOutlined,
  ExclamationCircleOutlined,
  PlusOutlined,
  SwapOutlined,
} from '@ant-design/icons-vue'
import { usePagination } from 'vue-request'
import { PAGE_SIZE_DEFAULT, PermissionKeysEnum } from '@/utils/constants'
import { hasPermi, hasPermiOr } from '@/utils/auth'
import {
  courseStatusList,
  courseTypeList,
  getCourseStatusByText,
  getCourseTypeByText,
  getWeekOneByText,
} from '@/utils/typeDataText'
import { deleteCourseApi, getCoursePageListApi } from '@/api/course/up/up'
import { Course, CoursePageListReq } from '@/api/course/up/up.d'
import PageWithSearch from '@/components/PageWithSearch/index.vue'
import AddOrUpdateModal from '@/views/course/up/AddOrUpdate.vue'
import UpModal from '@/views/course/up/Up.vue'
import { YesOrNoEnum } from '@/api/types.d'

type SearchFormType = Partial<Omit<CoursePageListReq, 'pageNum' | 'pageSize'>>

const searchFormInitData: SearchFormType = {
  courseName: '',
  courseType: undefined,
  weekOne: undefined,
  classRoomName: '',
  teaName: '',
  classGradeName: '',
  courseStatus: undefined,
}

const addOrUpdateModalOpen = ref(false)

const upModalOpen = ref(false)

const curentRow = ref<Course | undefined>(undefined)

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

const handleRefresh = () => {
  getTableData(
    getParams(
      pagination.value.current || 1,
      pagination.value.pageSize || PAGE_SIZE_DEFAULT
    )
  )
}

const handleDelete = async () => {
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
  try {
    await deleteCourseApi({ id: curentRow.value?.id as number })
    message.success('删除成功')
    handleRefresh()
  } catch (error: any) {
    console.log(error)
  }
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
      customRender: ({ record }) =>
        getWeekOneByText(record?.weekOne === 7 ? 0 : record?.weekOne),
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
    hasPermiOr([
      PermissionKeysEnum.COURSE_UP_EDIT,
      PermissionKeysEnum.COURSE_UP_REMOVE,
      PermissionKeysEnum.COURSE_UP_UP,
    ])
      ? {
          title: '操作',
          dataIndex: 'operation',
          fixed: 'right',
          customHeaderCell: () => {
            return {
              style: {
                width: '245px',
                minWidth: '245px',
                maxWidth: '245px',
              },
            }
          },
          customRender: ({ record }) => {
            return h('div', { style: { textAlign: 'center' } }, [
              hasPermi(PermissionKeysEnum.COURSE_UP_EDIT)
                ? h(
                    Button,
                    {
                      type: 'text',
                      onClick: () => {
                        curentRow.value = record
                        addOrUpdateModalOpen.value = true
                      },
                    },
                    [h(EditOutlined), '修改']
                  )
                : '',
              hasPermi(PermissionKeysEnum.COURSE_UP_REMOVE)
                ? h(
                    Button,
                    {
                      type: 'text',
                      onClick: () => {
                        curentRow.value = record
                        handleDelete()
                      },
                    },
                    [h(DeleteOutlined), '删除']
                  )
                : '',
              hasPermi(PermissionKeysEnum.COURSE_UP_UP)
                ? h(
                    Button,
                    {
                      type: 'text',
                      onClick: () => {
                        curentRow.value = record
                        upModalOpen.value = true
                      },
                    },
                    [h(SwapOutlined), '上课']
                  )
                : '',
            ])
          },
        }
      : undefined,
  ].filter((item) => Boolean(item))
)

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

const handleScheduleFlagChange = () => handleSearch()

// 添加计算属性来处理值的转换
const scheduleFlagComputed = computed({
  get: () => searchForm.scheduleFlag === YesOrNoEnum.YES,
  set: (value: boolean) => {
    searchForm.scheduleFlag = value ? YesOrNoEnum.YES : YesOrNoEnum.NO
  },
})

const handleCourseStartTimeChange = () => handleSearch()

const handleCourseEndTimeChange = () => handleSearch()

const handleTableChange: TableProps['onChange'] = (
  page: TablePaginationConfig
) => {
  const newPageNum = page?.current || 1
  const newPageSize = page.pageSize || PAGE_SIZE_DEFAULT
  getTableData(getParams(newPageNum, newPageSize))
}

const handleAdd = () => {
  curentRow.value = undefined
  addOrUpdateModalOpen.value = true
}

const hanldeAddOrUpdateOk = () =>
  curentRow.value ? handleRefresh() : handleSearch()

const init = async () => {
  handleReset()
}

onMounted(() => {
  init()
})
</script>

<style lang="css" scoped></style>
