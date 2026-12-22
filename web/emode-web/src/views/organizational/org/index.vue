<template>
  <PageWithSearch @reset="handleReset" @search="handleSearch">
    <template #search>
      <a-form layout="inline">
        <a-form-item label="机构名称">
          <a-input
            v-model:value="searchForm.orgName"
            placeholder="请输入机构名称"
            allowClear
            @blur="handleOrgNameBlur"
          />
        </a-form-item>
        <a-form-item label="机构注册状态">
          <a-select
            v-model:value="searchForm.orgStatus"
            placeholder="请选择机构注册状态"
            allowClear
            :options="yesOrNoOrIgnoreList"
            @blur="handleOrgStatuChange"
          />
        </a-form-item>
      </a-form>
    </template>

    <template #toobarLeft>
      <a-button
        v-hasPermi="[PermissionKeysEnum.ORG_ORG_ADD]"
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
      :orgId="curentRow?.id"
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
import { Button, Modal, message, Tooltip } from 'ant-design-vue'
import {
  PlusOutlined,
  EditOutlined,
  DeleteOutlined,
  ExclamationCircleOutlined,
} from '@ant-design/icons-vue'
import { usePagination } from 'vue-request'
import { PAGE_SIZE_DEFAULT, PermissionKeysEnum } from '@/utils/constants'
import { hasPermi, hasPermiOr } from '@/utils/auth'
import { filePrefix } from '@/utils/file'
import {
  yesOrNoOrIgnoreList,
  getYesOrNoOrIgnoreText,
} from '@/utils/typeDataText'
import { getOrgPageListApi, deleteOrgApi } from '@/api/organizational/org/org'
import { OrgPageListReq, Org } from '@/api/organizational/org/org.d'

import PageWithSearch from '@/components/PageWithSearch/index.vue'
import AddOrUpdateModal from '@/views/organizational/org/AddOrUpdate.vue'

type SearchFormType = Partial<Pick<OrgPageListReq, 'orgName' | 'orgStatus'>>

const searchFormInitData: SearchFormType = {
  orgName: '',
  orgStatus: undefined,
}

const addOrUpdateModalOpen = ref(false)

const curentRow = ref<Org | undefined>(undefined)

const searchForm = reactive<SearchFormType>({
  ...searchFormInitData,
})

const getPageList = async (params: OrgPageListReq) => {
  const { data: res } = await getOrgPageListApi(params)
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

const getParams = (pageNum, pageSize): OrgPageListReq => {
  const params: OrgPageListReq = {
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
    await deleteOrgApi({ id: curentRow.value?.id as number })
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
      title: '机构名称',
      dataIndex: 'orgName',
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
      title: '机构地址',
      dataIndex: 'orgAddress',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '120px',
            width: '120px',
            maxWidth: '120px',
          },
        }
      },
      customRender({ record }) {
        return h(
          Tooltip,
          {
            title: record.orgAddress,
          },
          [
            h(
              'div',
              {
                class: 'ellipsis-text-2',
              },
              record.orgAddress
            ),
          ]
        )
      },
    },
    {
      title: '机构经度',
      dataIndex: 'orgLatitude',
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
      title: '机构纬度',
      dataIndex: 'orgLongitude',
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
      title: '机构描述',
      dataIndex: 'orgDescribed',
      // ellipsis: true,
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '120px',
            width: '120px',
            maxWidth: '120px',
          },
        }
      },
      customRender({ record }) {
        return h(
          Tooltip,
          {
            title: record.orgDescribed,
          },
          [
            h(
              'div',
              {
                class: 'ellipsis-text-2',
              },
              record.orgDescribed
            ),
          ]
        )
      },
    },
    {
      title: '机构注册状态',
      dataIndex: 'orgStatus',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '120px',
            width: '120px',
            maxWidth: '120px',
          },
        }
      },
      customRender({ record }) {
        return getYesOrNoOrIgnoreText(record.orgStatus)
      },
    },
    {
      title: '负责人A',
      dataIndex: 'orgHeadA',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '90px',
            width: '90px',
            maxWidth: '90px',
          },
        }
      },
    },
    {
      title: '负责人B',
      dataIndex: 'orgHeadB',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '90px',
            width: '90px',
            maxWidth: '90px',
          },
        }
      },
    },
    {
      title: '营业执照',
      dataIndex: 'orgBusinessLicenseUrl',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '160px',
            width: '160px',
            maxWidth: '160px',
          },
        }
      },
      customRender({ record }) {
        return h('img', {
          src: filePrefix + record.orgBusinessLicenseUrl,
          style: { width: '70px', height: '50px', objectFit: 'contain' },
        })
      },
    },
    hasPermiOr([
      PermissionKeysEnum.ORG_ORG_EDIT,
      PermissionKeysEnum.ORG_ORG_REMOVE,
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
              hasPermi(PermissionKeysEnum.ORG_ORG_EDIT)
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
              hasPermi(PermissionKeysEnum.ORG_ORG_REMOVE)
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

const handleOrgNameBlur = () => handleSearch()

const handleOrgStatuChange = () => handleSearch()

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
