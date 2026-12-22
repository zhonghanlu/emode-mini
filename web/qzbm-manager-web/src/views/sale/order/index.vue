<template>
  <PageWithSearch @reset="handleReset" @search="handleSearch">
    <template #search>
      <a-form layout="inline">
        <a-form-item label="商品名称">
          <a-input
            v-model:value="searchForm.orderProductName"
            placeholder="请输入商品名称"
            allowClear
            @blur="handleOrderProductNameBlur"
          />
        </a-form-item>
        <a-form-item label="核销人">
          <a-input
            v-model:value="searchForm.orderConsumed"
            placeholder="请输入核销人"
            allowClear
            @blur="handleOrderConsumedBlur"
          />
        </a-form-item>
        <a-form-item label="核销人手机号">
          <a-input
            v-model:value="searchForm.orderPhone"
            placeholder="请输入核销人手机号"
            allowClear
            @blur="handleOrderPhoneBlur"
          />
        </a-form-item>
        <a-form-item label="学生姓名">
          <a-input
            v-model:value="searchForm.orderConsumedName"
            placeholder="请输入学生姓名"
            allowClear
            @blur="handleOrderConsumedNameBlur"
          />
        </a-form-item>
        <a-form-item label="订单状态">
          <a-select
            v-model:value="searchForm.orderStatus"
            placeholder="请选择订单状态"
            allowClear
            :options="orderStatusList"
            @change="handleOrderStatusChange"
          ></a-select>
        </a-form-item>
      </a-form>
    </template>

    <template #toobarLeft>
      <a-button
        v-hasPermi="[PermissionKeysEnum.SALE_ORDER_ADD]"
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
      :order-id="curentRow?.id"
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
  RollbackOutlined,
} from '@ant-design/icons-vue'
import { usePagination } from 'vue-request'
import { PAGE_SIZE_DEFAULT, PermissionKeysEnum } from '@/utils/constants'
import { hasPermi, hasPermiOr } from '@/utils/auth'
import { formatDate, formatPrice } from '@/utils/util'
import { orderStatusList, getOrderStatusByText } from '@/utils/typeDataText'
import {
  getOrderPageListApi,
  deleteOrderApi,
  simpleRefundOrderApi,
} from '@/api/sale/order/order'
import {
  OrderPageListReq,
  Order,
  OrderStatusEnum,
} from '@/api/sale/order/order.d'
import PageWithSearch from '@/components/PageWithSearch/index.vue'
import AddOrUpdateModal from '@/views/sale/order/AddOrUpdate.vue'

type SearchFormType = Partial<Omit<OrderPageListReq, 'pageNum' | 'pageSize'>>

const searchFormInitData: SearchFormType = {
  orderProductName: '',
  orderConsumed: '',
  orderPhone: '',
  orderConsumedName: '',
  orderStatus: undefined,
}

const addOrUpdateModalOpen = ref(false)

const curentRow = ref<Order | undefined>(undefined)

const searchForm = reactive<SearchFormType>({
  ...searchFormInitData,
})

const getPageList = async (params: OrderPageListReq) => {
  const { data: res } = await getOrderPageListApi(params)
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

const getParams = (pageNum, pageSize): OrderPageListReq => {
  const params: OrderPageListReq = {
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
    await deleteOrderApi({ id: curentRow.value?.id as number })
    message.success('删除成功')
    handleRefresh()
  } catch (error: any) {
    console.log(error)
  }
}

const handleRefunded = async () => {
  await new Promise((resolve, reject) => {
    Modal.confirm({
      title: '提示',
      icon: h(ExclamationCircleOutlined),
      content: '确认退款吗？',
      okType: 'danger',
      onOk: () => resolve('ok'),
      onCancel: () => reject(new Error('取消')),
    })
  })
  try {
    await simpleRefundOrderApi({
      id: curentRow.value?.id as number,
      payNo: curentRow.value?.payNo as string,
      refundPrice: curentRow.value?.orderActualPrice as number,
    })
    message.success('退款成功')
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
      dataIndex: 'orderProductName',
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
      title: '总金额',
      dataIndex: 'orderPrice',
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
        return formatPrice(record.orderPrice)
      },
    },
    {
      title: '优惠价格',
      dataIndex: 'orderReducedPrice',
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
        return formatPrice(record.orderReducedPrice)
      },
    },
    {
      title: '实际支付价格',
      dataIndex: 'orderActualPrice',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '120px',
            width: '120px',
            maxWidth: '120px',
          },
        }
      },
      customRender: ({ record }) => {
        return formatPrice(record.orderActualPrice)
      },
    },
    {
      title: '核销人',
      dataIndex: 'orderConsume',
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
      title: '订单人手机号',
      dataIndex: 'orderPhone',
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
      title: '被核销人',
      dataIndex: 'orderConsumedName',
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
      title: '订单创建时间',
      dataIndex: 'orderCreateTime',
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
        return formatDate(record.orderCreateTime)
      },
    },
    {
      title: '订单支付时间',
      dataIndex: 'payTime',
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
        return formatDate(record.payTime)
      },
    },
    {
      title: '状态',
      dataIndex: 'orderStatus',
      customRender: ({ record }) => getOrderStatusByText(record.orderStatus),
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
    hasPermiOr([
      PermissionKeysEnum.SALE_ORDER_EDIT,
      PermissionKeysEnum.SALE_ORDER_REMOVE,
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
              hasPermi(PermissionKeysEnum.SALE_ORDER_EDIT)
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
              hasPermi(PermissionKeysEnum.SALE_ORDER_REMOVE)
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
              hasPermi(PermissionKeysEnum.SALE_ORDER_REFUNDED) &&
              ![
                OrderStatusEnum.REFUNDED,
                OrderStatusEnum.REFUND_APPLY,
                OrderStatusEnum.REFUND_FAIL,
              ].includes(record.orderStatus)
                ? h(
                    Button,
                    {
                      type: 'text',
                      onClick: () => {
                        curentRow.value = record
                        handleRefunded()
                      },
                    },
                    [h(RollbackOutlined), '退款']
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

const handleOrderProductNameBlur = () => handleSearch()

const handleOrderConsumedBlur = () => handleSearch()

const handleOrderPhoneBlur = () => handleSearch()

const handleOrderConsumedNameBlur = () => handleSearch()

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
  addOrUpdateModalOpen.value = true
}

const hanldeAddOrUpdateOk = () =>
  curentRow.value ? handleRefresh() : handleSearch()

onMounted(() => {
  handleReset()
})
</script>

<style lang="css" scoped></style>
