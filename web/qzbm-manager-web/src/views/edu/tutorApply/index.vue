<template>
  <PageWithSearch @reset="handleReset" @search="handleSearch">
    <template #search>
      <a-form layout="inline">
        <a-form-item label="申请人姓名">
          <a-input
            v-model:value="searchForm.applyName"
            placeholder="请输入申请人姓名"
            allowClear
            @blur="handleApplyNameBlur"
          />
        </a-form-item>
        <a-form-item label="申请科目">
          <a-select
            v-model:value="searchForm.applySubject"
            placeholder="请选择申请科目"
            allowClear
            :options="courseTypeList"
            @change="handleApplySubjectChange"
          ></a-select>
        </a-form-item>
        <a-form-item label="家教姓名">
          <a-input
            v-model:value="searchForm.applyTutorTeaName"
            placeholder="请输入家教姓名"
            allowClear
            @blur="handleApplyTutorTeaNameBlur"
          />
        </a-form-item>
        <a-form-item label="申请状态">
          <a-select
            v-model:value="searchForm.applyStatus"
            placeholder="请选择申请状态"
            allowClear
            :options="tutorApplyStatusList"
            @change="handleApplyStatusChange"
          ></a-select>
        </a-form-item>
        <a-form-item label="申请时间">
          <a-range-picker
            v-model:value="searchForm.applyTime"
            :placeholder="['开始时间', '结束时间']"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            allowClear
            @change="handleApplyTimeChange"
          ></a-range-picker>
        </a-form-item>
      </a-form>
    </template>

    <template #toobarLeft>
      <a-button
        v-hasPermi="[PermissionKeysEnum.EDU_TUTORAPPLY_ADD]"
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
      :apply-id="curentRow?.id"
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
  EditOutlined,
  DeleteOutlined,
  ExclamationCircleOutlined,
} from '@ant-design/icons-vue'
import { usePagination } from 'vue-request'
import { PAGE_SIZE_DEFAULT, PermissionKeysEnum } from '@/utils/constants'
import { hasPermi, hasPermiOr } from '@/utils/auth'
import {
  courseTypeList,
  getCourseTypeByText,
  tutorApplyStatusList,
  geTutorApplyStatusByText,
} from '@/utils/typeDataText'
import {
  getTutorApplyPageListApi,
  deleteTutorApplyApi,
} from '@/api/edu/tutorApply/tutorApply'
import {
  TutorApplyPageListReq,
  TutorApply,
} from '@/api/edu/tutorApply/tutorApply.d'
import { formatPrice } from '@/utils/util'
import PageWithSearch from '@/components/PageWithSearch/index.vue'
import AddOrUpdateModal from '@/views/edu/tutorApply/AddOrUpdate.vue'

type SearchFormType = Partial<
  Omit<TutorApplyPageListReq, 'pageNum' | 'pageSize'>
>

const searchFormInitData: SearchFormType = {
  applyName: '',
  applySubject: undefined,
  applyTime: '',
  applyTutorTeaName: '',
  applyStatus: undefined,
}

const addOrUpdateModalOpen = ref(false)

const curentRow = ref<TutorApply | undefined>(undefined)

const searchForm = reactive<SearchFormType>({
  ...searchFormInitData,
})

const getPageList = async (params: TutorApplyPageListReq) => {
  const { data: res } = await getTutorApplyPageListApi(params)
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

const getParams = (pageNum, pageSize): TutorApplyPageListReq => {
  const params: TutorApplyPageListReq = {
    pageSize,
    pageNum,
    ...toRaw(searchForm),
    applyTime: ((searchForm.applyTime || []) as string[]).join('--'),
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
    await deleteTutorApplyApi({ id: curentRow.value?.id as number })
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
      title: '申请人姓名',
      dataIndex: 'applyName',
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
      title: '申请科目',
      dataIndex: 'applySubject',
      customRender: ({ record }) => getCourseTypeByText(record.applySubject),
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
      title: '家教姓名',
      dataIndex: 'applyTutorTeaName',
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
      title: '消耗课时',
      dataIndex: 'expendClassHour',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '100px',
            width: '100px',
            maxWidth: '100px',
          },
        }
      },
      customRender: ({ record }) => formatPrice(record.expendClassHour),
    },
    {
      title: '申请状态',
      dataIndex: 'applyStatus',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '100px',
            width: '100px',
            maxWidth: '100px',
          },
        }
      },
      customRender: ({ record }) =>
        geTutorApplyStatusByText(record.applyStatus),
    },
    hasPermiOr([
      PermissionKeysEnum.EDU_TUTORAPPLY_EDIT,
      PermissionKeysEnum.EDU_TUTORAPPLY_REMOVE,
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
            return h('div', {}, [
              hasPermi(PermissionKeysEnum.EDU_TUTORAPPLY_EDIT)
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
              hasPermi(PermissionKeysEnum.EDU_TUTORAPPLY_REMOVE)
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

const handleApplyNameBlur = () => handleSearch()

const handleApplyTutorTeaNameBlur = () => handleSearch()

const handleApplySubjectChange = () => handleSearch()

const handleApplyStatusChange = () => handleSearch()

const handleApplyTimeChange = () => handleSearch()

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

onMounted(() => {
  handleReset()
})
</script>

<style lang="css" scoped></style>
