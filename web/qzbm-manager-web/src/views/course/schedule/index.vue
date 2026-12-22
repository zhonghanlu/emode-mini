<template>
  <PageWithSearch @reset="handleReset" @search="handleSearch">
    <template #search>
      <a-form layout="inline">
        <a-form-item label="课表名称">
          <a-input
            v-model:value="searchForm.curScheduleName"
            placeholder="请输入课表名称"
            allowClear
            @blur="handleCourseScheduleNameBlur"
          />
        </a-form-item>
        <a-form-item label="开始时间">
          <a-date-picker
            v-model:value="searchForm.curScheduleStarTime"
            placeholder="请选择开始时间"
            valueFormat="YYYY-MM-DD 00:00:00"
            :format="dateFormatter"
            @change="handleCourseScheduleStartTimeChange"
          />
        </a-form-item>
        <a-form-item label="结束时间">
          <a-date-picker
            v-model:value="searchForm.curScheduleEndTime"
            placeholder="请选择结束时间"
            valueFormat="YYYY-MM-DD 23:59:59"
            :format="dateFormatter"
            @change="handleCourseScheduleEndTimeChange"
          />
        </a-form-item>
      </a-form>
    </template>

    <template #toobarLeft>
      <a-button
        v-hasPermi="[PermissionKeysEnum.COURSE_SCHEDULE_ADD]"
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
      :schedule-id="curentRow?.id"
      :is-preview="isPreview"
      @ok="hanldeAddOrUpdateOk"
    />
  </PageWithSearch>
</template>

<script setup lang="ts">
import { reactive, ref, toRaw, computed, onMounted, h } from 'vue'
import type {
  TableProps,
  TablePaginationConfig,
  PaginationProps,
} from 'ant-design-vue'
import { Button, Modal, message } from 'ant-design-vue'
import {
  PlusOutlined,
  // EditOutlined,
  DeleteOutlined,
  ExclamationCircleOutlined,
  SwapOutlined,
  SyncOutlined,
} from '@ant-design/icons-vue'
import { usePagination } from 'vue-request'
import { PAGE_SIZE_DEFAULT, PermissionKeysEnum } from '@/utils/constants'
import { hasPermi, hasPermiOr } from '@/utils/auth'
import {
  getCourseSchedulePageListApi,
  deleteCourseScheduleApi,
  syncCourseScheduleRefreshApi,
} from '@/api/course/schedule/schedule'
import {
  CourseSchedulePageListReq,
  CourseSchedule,
} from '@/api/course/schedule/schedule.d'
import PageWithSearch from '@/components/PageWithSearch/index.vue'
import AddOrUpdateModal from '@/views/course/schedule/AddOrUpdate.vue'
import { getScheduleTypeText } from '@/utils/typeDataText'

type SearchFormType = Partial<
  Omit<CourseSchedulePageListReq, 'pageNum' | 'pageSize'>
>

const searchFormInitData: SearchFormType = {
  curScheduleName: '',
  curScheduleEndTime: '',
  curScheduleStarTime: '',
}

const addOrUpdateModalOpen = ref(false)

const isPreview = ref(false)

const dateFormatter = ref('YYYY-MM-DD')

const curentRow = ref<CourseSchedule | undefined>(undefined)

const searchForm = reactive<SearchFormType>({
  ...searchFormInitData,
})

const getPageList = async (params: CourseSchedulePageListReq) => {
  const { data: res } = await getCourseSchedulePageListApi(params)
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

const getParams = (pageNum, pageSize): CourseSchedulePageListReq => {
  const params: CourseSchedulePageListReq = {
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
      content: h('div', {
        innerHTML:
          '<span style="color: red">会将课表关联数据全部清除，高危操作！！！</span>' +
          '<p style="color: green">非必要，请修改课表</p>',
        style: { color: 'red' },
      }),
      okType: 'danger',
      onOk: () => resolve('ok'),
      onCancel: () => reject(new Error('取消')),
    })
  })
  try {
    await deleteCourseScheduleApi({ id: curentRow.value?.id as number })
    message.success('删除成功')
    handleRefresh()
  } catch (error: any) {
    console.log(error)
  }
}

const handleScheduleRefresh = async () => {
  await new Promise((resolve, reject) => {
    Modal.confirm({
      title: '提示',
      icon: h(ExclamationCircleOutlined),
      content: '确认同步当前数据吗？',
      okType: 'danger',
      onOk: () => resolve('ok'),
      onCancel: () => reject(new Error('取消')),
    })
  })
  try {
    await syncCourseScheduleRefreshApi({
      courseScheduleId: curentRow.value?.id as number,
    })
    message.success('同步成功')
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
      title: '课表名称',
      dataIndex: 'curScheduleName',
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
      title: '课表类型',
      dataIndex: 'curScheduleType',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '120px',
            width: '120px',
          },
        }
      },
      customRender: ({ record }) => getScheduleTypeText(record.curScheduleType),
    },
    {
      title: '课表开始时间',
      dataIndex: 'curScheduleStarTime',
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
      title: '课表结束时间',
      dataIndex: 'curScheduleEndTime',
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
    hasPermiOr([
      PermissionKeysEnum.COURSE_SCHEDULE_EDIT,
      PermissionKeysEnum.COURSE_SCHEDULE_REMOVE,
      PermissionKeysEnum.COURSE_SCHEDULE_PREVIEW,
    ])
      ? {
          title: '操作',
          dataIndex: 'operation',
          fixed: 'right',
          customHeaderCell: () => {
            return {
              style: {
                width: '200px',
                minWidth: '200px',
                maxWidth: '200px',
              },
            }
          },
          customRender: ({ record }) => {
            return h('div', { style: { textAlign: 'center' } }, [
              // hasPermi(PermissionKeysEnum.COURSE_SCHEDULE_EDIT)
              //   ? h(
              //       Button,
              //       {
              //         type: 'text',
              //         onClick: () => {
              //           curentRow.value = record
              //           addOrUpdateModalOpen.value = true
              //           isPreview.value = true
              //         },
              //       },
              //       [h(EditOutlined), '修改']
              //     )
              //   : '',
              hasPermi(PermissionKeysEnum.COURSE_SCHEDULE_PREVIEW)
                ? h(
                    Button,
                    {
                      type: 'text',
                      onClick: () => {
                        curentRow.value = record
                        addOrUpdateModalOpen.value = true
                        isPreview.value = true
                      },
                    },
                    [h(SwapOutlined), '预览']
                  )
                : '',
              hasPermi(PermissionKeysEnum.COURSE_SCHEDULE_REFRESH)
                ? h(
                    Button,
                    {
                      type: 'text',
                      onClick: () => {
                        curentRow.value = record
                        handleScheduleRefresh()
                      },
                    },
                    [h(SyncOutlined), '同步新增班级']
                  )
                : '',
              hasPermi(PermissionKeysEnum.COURSE_SCHEDULE_REMOVE)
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

const handleCourseScheduleNameBlur = () => handleSearch()

const handleCourseScheduleStartTimeChange = () => handleSearch()

const handleCourseScheduleEndTimeChange = () => handleSearch()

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
  isPreview.value = false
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
