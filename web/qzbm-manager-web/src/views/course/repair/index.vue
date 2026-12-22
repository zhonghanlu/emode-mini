<template>
  <PageWithSearch @reset="handleReset" @search="handleSearch">
    <template #search>
      <a-form layout="inline">
        <a-form-item label="补课名称">
          <a-input
            v-model:value="searchForm.repairName"
            placeholder="请输入补课名称"
            allowClear
            @blur="handleRepairNameBlur"
          />
        </a-form-item>
        <a-form-item label="课程类型">
          <a-select
            v-model:value="searchForm.curType"
            placeholder="请选择课程类型"
            allowClear
            :options="courseTypeList"
            @change="handleCurTypeChange"
          />
        </a-form-item>
        <a-form-item label="周几">
          <a-select
            v-model:value="searchForm.weekOne"
            placeholder="请选择周几"
            allowClear
            :options="weekOneList"
            @change="handleWeekOneChange"
          />
        </a-form-item>
        <a-form-item label="缺课状态">
          <a-select
            v-model:value="searchForm.repairStatus"
            placeholder="请选择缺课状态"
            allowClear
            :options="repairStatusList"
            @change="handleRepairStatussChange"
          />
        </a-form-item>
        <a-form-item label="开始时间">
          <a-date-picker
            v-model:value="searchForm.repairStartTime"
            placeholder="请选择开始时间"
            valueFormat="YYYY-MM-DD 00:00:00"
            :format="dateFormatter"
            @change="handleRepairStartTimeChange"
          />
        </a-form-item>
        <a-form-item label="结束时间">
          <a-date-picker
            v-model:value="searchForm.repairEndTime"
            placeholder="请选择结束时间"
            valueFormat="YYYY-MM-DD 23:59:59"
            :format="dateFormatter"
            @change="handleRepairEndTimeChange"
          />
        </a-form-item>
      </a-form>
    </template>

    <template #toobarLeft>
      <a-button
        v-hasPermi="[PermissionKeysEnum.COURSE_REPAIR_ADD]"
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
      :repairId="curentRow?.id"
      @ok="hanldeAddOrUpdateOk"
    />
    <RepairModal
      v-model:open="repairModalOpen"
      :repairId="curentRow?.id"
      @ok="hanldeRepairOk"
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
  EditOutlined,
  DeleteOutlined,
  ExclamationCircleOutlined,
  SwapOutlined,
} from '@ant-design/icons-vue'
import { usePagination } from 'vue-request'
import { PAGE_SIZE_DEFAULT, PermissionKeysEnum } from '@/utils/constants'
import { hasPermi, hasPermiOr } from '@/utils/auth'
import {
  courseTypeList,
  weekOneList,
  repairStatusList,
  getCourseTypeByText,
  getWeekOneByText,
  getRepairStatusByText,
} from '@/utils/typeDataText'
import {
  getRepairPageListApi,
  deleteRepairApi,
} from '@/api/course/repair/repair'
import { RepairPageListReq, Repair } from '@/api/course/repair/repair.d'
import PageWithSearch from '@/components/PageWithSearch/index.vue'
import AddOrUpdateModal from '@/views/course/repair/AddOrUpdate.vue'
import RepairModal from '@/views/course/repair/Repair.vue'

type SearchFormType = Partial<Omit<RepairPageListReq, 'pageNum' | 'pageSize'>>

const searchFormInitData: SearchFormType = {
  repairName: '',
  curType: undefined,
  weekOne: undefined,
  repairStartTime: '',
  repairEndTime: '',
  repairStatus: undefined,
}

const addOrUpdateModalOpen = ref(false)

const repairModalOpen = ref(false)

const dateFormatter = ref('YYYY-MM-DD')

const curentRow = ref<Repair | undefined>(undefined)

const searchForm = reactive<SearchFormType>({
  ...searchFormInitData,
})

const getPageList = async (params: RepairPageListReq) => {
  const { data: res } = await getRepairPageListApi(params)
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

const getParams = (pageNum, pageSize): RepairPageListReq => {
  const params: RepairPageListReq = {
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
    await deleteRepairApi({ id: curentRow.value?.id as number })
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
      title: '补课名称',
      dataIndex: 'repairName',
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
      dataIndex: 'curType',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '100px',
            width: '100px',
            maxWidth: '100px',
          },
        }
      },
      customRender: ({ record }) => getCourseTypeByText(record.curType),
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
      customRender: ({ record }) => getWeekOneByText(record.weekOne),
    },
    {
      title: '补课开始时间',
      dataIndex: 'repairStartTime',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '160px',
            width: '160px',
            maxWidth: '160px',
          },
        }
      },
    },
    {
      title: '补课结束时间',
      dataIndex: 'repairEndTime',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '160px',
            width: '160px',
            maxWidth: '160px',
          },
        }
      },
    },
    {
      title: '补课状态',
      dataIndex: 'repairStatus',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '100px',
            width: '100px',
            maxWidth: '100px',
          },
        }
      },
      customRender: ({ record }) => getRepairStatusByText(record.repairStatus),
    },
    hasPermiOr([
      PermissionKeysEnum.COURSE_REPAIR_EDIT,
      PermissionKeysEnum.COURSE_REPAIR_REMOVE,
      PermissionKeysEnum.COURSE_REPAIR_REPAIR,
    ])
      ? {
          title: '操作',
          dataIndex: 'operation',
          fixed: 'right',
          customHeaderCell: () => {
            return {
              style: {
                width: '160px',
                minWidth: '160px',
                maxWidth: '160px',
              },
            }
          },
          customRender: ({ record }) => {
            return h('div', { style: { textAlign: 'center' } }, [
              hasPermi(PermissionKeysEnum.COURSE_REPAIR_EDIT)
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
              hasPermi(PermissionKeysEnum.COURSE_REPAIR_REMOVE)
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
              hasPermi(PermissionKeysEnum.COURSE_REPAIR_REPAIR)
                ? h(
                    Button,
                    {
                      type: 'text',
                      onClick: () => {
                        curentRow.value = record
                        repairModalOpen.value = true
                      },
                    },
                    [h(SwapOutlined), '补课']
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

const handleRepairNameBlur = () => handleSearch()

const handleCurTypeChange = () => handleSearch()

const handleWeekOneChange = () => handleSearch()

const handleRepairStatussChange = () => handleSearch()

const handleRepairStartTimeChange = () => handleSearch()

const handleRepairEndTimeChange = () => handleSearch()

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

const hanldeRepairOk = () => handleRefresh()

const init = async () => {
  handleReset()
}

onMounted(() => {
  init()
})
</script>

<style lang="css" scoped></style>
