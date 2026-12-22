<template>
  <PageWithSearch @reset="handleReset" @search="handleSearch">
    <template #search>
      <a-form layout="inline">
        <a-form-item label="商品名称">
          <a-input
            v-model:value="searchForm.patchProductName"
            placeholder="请输入商品名称"
            allowClear
            @blur="handlePatchProductNameBlur"
          />
        </a-form-item>
        <a-form-item label="核销人">
          <a-input
            v-model:value="searchForm.patchConsume"
            placeholder="请输入核销人"
            allowClear
            @blur="handlePatchConsumeBlur"
          />
        </a-form-item>
        <a-form-item label="核销人手机号">
          <a-input
            v-model:value="searchForm.patchPhone"
            placeholder="请输入核销人手机号"
            allowClear
            @blur="handleOrderPhoneBlur"
          />
        </a-form-item>
        <a-form-item label="操作人姓名">
          <a-input
            v-model:value="searchForm.patchHandlerName"
            placeholder="请输入操作人姓名"
            allowClear
            @blur="handlePatchHandlerNameBlur"
          />
        </a-form-item>
        <a-form-item label="补单状态">
          <a-select
            v-model:value="searchForm.patchStatus"
            placeholder="请选择补单状态"
            allowClear
            :options="orderStatusList"
            @change="handleOrderStatusChange"
          ></a-select>
        </a-form-item>
      </a-form>
    </template>

    <template #toobarLeft>
      <a-button
        v-hasPermi="[PermissionKeysEnum.SALE_PATCH_ADD]"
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

    <AddModal v-model:open="addModalOpen" @ok="hanldeAddOk" />
    <UpdateModal
      v-model:open="updateModalOpen"
      :patch-id="curentRow?.id"
      @ok="hanldeUpdateOk"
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
import { orderStatusList, getOrderStatusByText } from '@/utils/typeDataText'
import {
  getPatchOrderPageListApi,
  deletePatchOrderApi,
} from '@/api/sale/patchOrder/patchOrder'
import {
  PatchOrderPageListReq,
  PatchOrder,
} from '@/api/sale/patchOrder/patchOrder.d'
import PageWithSearch from '@/components/PageWithSearch/index.vue'
import AddModal from '@/views/sale/patchOrder/Add.vue'
import UpdateModal from '@/views/sale/patchOrder/Update.vue'
import { formatDate, formatPrice } from '@/utils/util'

type SearchFormType = Partial<
  Omit<PatchOrderPageListReq, 'pageNum' | 'pageSize'>
>

const searchFormInitData: SearchFormType = {
  patchProductName: '',
  patchConsume: '',
  patchPhone: '',
  patchHandlerName: '',
  patchStatus: undefined,
}

const addModalOpen = ref(false)

const updateModalOpen = ref(false)

const curentRow = ref<PatchOrder | undefined>(undefined)

const searchForm = reactive<SearchFormType>({
  ...searchFormInitData,
})

const getPageList = async (params: PatchOrderPageListReq) => {
  const { data: res } = await getPatchOrderPageListApi(params)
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

const getParams = (pageNum, pageSize): PatchOrderPageListReq => {
  const params: PatchOrderPageListReq = {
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
    await deletePatchOrderApi({ id: curentRow.value?.id as number })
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
      title: '商品名称',
      dataIndex: 'patchProductName',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '90px',
            width: '90px',
          },
        }
      },
    },
    {
      title: '总金额',
      dataIndex: 'patchPrice',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '90px',
            width: '90px',
            maxWidth: '90px',
          },
        }
      },
      customRender: ({ record }) => {
        return formatPrice(record.patchPrice)
      },
    },
    {
      title: '优惠价格',
      dataIndex: 'patchReducedPrice',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '90px',
            width: '90px',
            maxWidth: '90px',
          },
        }
      },
      customRender: ({ record }) => {
        return formatPrice(record.patchReducedPrice)
      },
    },
    {
      title: '实际支付价格',
      dataIndex: 'patchActualPrice',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '90px',
            width: '90px',
            maxWidth: '90px',
          },
        }
      },
      customRender: ({ record }) => {
        return formatPrice(record.patchActualPrice)
      },
    },
    {
      title: '核销人',
      dataIndex: 'patchConsume',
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
      title: '补单人手机号',
      dataIndex: 'patchPhone',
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
      title: '操作人姓名',
      dataIndex: 'patchHandlerName',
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
      title: '状态',
      dataIndex: 'patchStatus',
      customRender: ({ record }) => getOrderStatusByText(record.patchStatus),
      customHeaderCell: () => {
        return {
          style: {
            width: '90px',
            minWidth: '90px',
            maxWidth: '90px',
          },
        }
      },
    },
    {
      title: '补单时间',
      dataIndex: 'patchCreateTime',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '90px',
            width: '90px',
            maxWidth: '90px',
          },
        }
      },
      customRender: ({ record }) => {
        return formatDate(record.patchCreateTime)
      },
    },
    hasPermiOr([
      PermissionKeysEnum.SALE_PATCH_EDIT,
      PermissionKeysEnum.SALE_PATCH_REMOVE,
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
              hasPermi(PermissionKeysEnum.SALE_PATCH_EDIT)
                ? h(
                    Button,
                    {
                      type: 'text',
                      onClick: () => {
                        curentRow.value = record
                        updateModalOpen.value = true
                      },
                    },
                    [h(EditOutlined), '修改']
                  )
                : '',
              hasPermi(PermissionKeysEnum.SALE_PATCH_REMOVE)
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

const handlePatchProductNameBlur = () => handleSearch()

const handlePatchConsumeBlur = () => handleSearch()

const handleOrderPhoneBlur = () => handleSearch()

const handlePatchHandlerNameBlur = () => handleSearch()

const handleOrderStatusChange = () => handleSearch()

const handleTableChange: TableProps['onChange'] = (
  page: TablePaginationConfig
) => {
  const newPageNum = page?.current || 1
  const newPageSize = page.pageSize || PAGE_SIZE_DEFAULT
  getTableData(getParams(newPageNum, newPageSize))
}

const handleAdd = () => {
  curentRow.value = undefined
  addModalOpen.value = true
}

const hanldeAddOk = () => handleSearch()

const hanldeUpdateOk = () => handleRefresh()

onMounted(() => {
  handleReset()
})
</script>

<style lang="css" scoped></style>
