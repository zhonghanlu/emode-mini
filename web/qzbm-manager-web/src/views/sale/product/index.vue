<template>
  <PageWithSearch @reset="handleReset" @search="handleSearch">
    <template #search>
      <a-form layout="inline">
        <a-form-item label="商品名称">
          <a-input
            v-model:value="searchForm.productName"
            placeholder="请输入商品名称"
            allowClear
            @blur="handleOrderProductNameBlur"
          />
        </a-form-item>
        <a-form-item label="课程课时">
          <a-input-number
            v-model:value="searchForm.productHour"
            class="w-200-i"
            placeholder="请输入课程课时"
            allowClear
            @blur="handleProductHourBlur"
          />
        </a-form-item>
        <a-form-item label="课程授课区间">
          <a-input
            v-model:value="searchForm.classTime"
            placeholder="请输入课程授课区间"
            allowClear
            @blur="handleClassTimeBlur"
          />
        </a-form-item>
        <a-form-item label="商品课程类型">
          <a-select
            v-model:value="searchForm.productType"
            placeholder="请选择商品课程类型"
            allowClear
            :options="classGradeTypeList"
            @change="handleProductTypeChange"
          ></a-select>
        </a-form-item>
        <a-form-item label="课程语言类型">
          <a-select
            v-model:value="searchForm.courseType"
            placeholder="请选择课程语言类型"
            allowClear
            :options="courseTypeList"
            @change="handleCourseTypeChange"
          ></a-select>
        </a-form-item>
        <a-form-item label="授课类型">
          <a-select
            v-model:value="searchForm.classType"
            placeholder="请选择授课类型"
            allowClear
            :options="productClassTypeList"
            @change="handleClassTypeChange"
          ></a-select>
        </a-form-item>
        <a-form-item label="上下架状态">
          <a-select
            v-model:value="searchForm.showStatus"
            placeholder="请选择上下架状态"
            allowClear
            :options="productShowStatusList"
            @change="handleShowStatusChange"
          ></a-select>
        </a-form-item>
      </a-form>
    </template>

    <template #toobarLeft>
      <a-button
        v-hasPermi="[PermissionKeysEnum.SALE_PRODUCT_ADD]"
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
      :product-id="curentRow?.id"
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
import { Button, Modal, message, Image, Tooltip } from 'ant-design-vue'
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
import { formatPrice } from '@/utils/util'
import {
  classGradeTypeList,
  getClassGradeTypeByText,
  courseTypeList,
  getCourseTypeByText,
  productClassTypeList,
  getProductClassTypeByText,
  productShowStatusList,
  getProductShowStatusByText,
  getProductStatusByText,
} from '@/utils/typeDataText'
import {
  getProductPageListApi,
  deleteProductApi,
} from '@/api/sale/product/product'
import { ProductPageListReq, Product } from '@/api/sale/product/product.d'
import PageWithSearch from '@/components/PageWithSearch/index.vue'
import AddOrUpdateModal from '@/views/sale/product/AddOrUpdate.vue'

type SearchFormType = Partial<Omit<ProductPageListReq, 'pageNum' | 'pageSize'>>

const searchFormInitData: SearchFormType = {
  productName: '',
  productHour: undefined,
  classTime: '',
  courseType: undefined,
  productType: undefined,
  classType: undefined,
  showStatus: undefined,
}

const addOrUpdateModalOpen = ref(false)

const curentRow = ref<Product | undefined>(undefined)

const searchForm = reactive<SearchFormType>({
  ...searchFormInitData,
})

const getPageList = async (params: ProductPageListReq) => {
  const { data: res } = await getProductPageListApi(params)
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

const getParams = (pageNum, pageSize): ProductPageListReq => {
  const params: ProductPageListReq = {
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
    await deleteProductApi({ id: curentRow.value?.id as number })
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
      title: '商品ID',
      dataIndex: 'id',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '120px',
            width: '120px',
          },
        }
      },
      customRender({ record }) {
        return h(
          Tooltip,
          {
            title: record.id,
          },
          [
            h(
              'div',
              {
                class: 'ellipsis-text',
              },
              record.id
            ),
          ]
        )
      },
    },
    {
      title: '商品名称',
      dataIndex: 'productName',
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
      title: '商品图片',
      dataIndex: 'productUrl',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '120px',
            width: '120px',
            maxWidht: '120px',
          },
        }
      },
      customRender: ({ record }) =>
        record.productUrl
          ? h(Image, {
              width: 40,
              src: `${filePrefix}${record.productUrl}`,
            })
          : '',
    },
    {
      title: '商品价格',
      dataIndex: 'productPrice',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '120px',
            width: '120px',
            maxWidht: '120px',
          },
        }
      },
      customRender: ({ record }) => {
        return formatPrice(record.productPrice)
      },
    },
    {
      title: '优惠后价格',
      dataIndex: 'productReducedPrice',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '120px',
            width: '120px',
            maxWidht: '120px',
          },
        }
      },
      customRender: ({ record }) => {
        return formatPrice(record.productReducedPrice)
      },
    },
    {
      title: '推荐年龄',
      dataIndex: 'recommendAge',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '120px',
            width: '120px',
            maxWidht: '120px',
          },
        }
      },
    },
    {
      title: '课程课时',
      dataIndex: 'productHour',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '120px',
            width: '120px',
            maxWidht: '120px',
          },
        }
      },
      customRender: ({ record }) => {
        return formatPrice(record.productHour)
      },
    },
    {
      title: '商品课程类型',
      dataIndex: 'productType',
      customRender: ({ record }) => getClassGradeTypeByText(record.productType),
      customHeaderCell: () => {
        return {
          style: {
            width: '120px',
            minWidth: '120px',
            maxWidth: '120px',
          },
        }
      },
    },
    {
      title: '课程语言类型',
      dataIndex: 'courseType',
      customRender: ({ record }) => getCourseTypeByText(record.courseType),
      customHeaderCell: () => {
        return {
          style: {
            width: '120px',
            minWidth: '120px',
            maxWidth: '120px',
          },
        }
      },
    },
    {
      title: '授课类型',
      dataIndex: 'classType',
      customRender: ({ record }) => getProductClassTypeByText(record.classType),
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
      title: '上下架状态',
      dataIndex: 'showStatus',
      customRender: ({ record }) =>
        getProductShowStatusByText(record.showStatus),
      customHeaderCell: () => {
        return {
          style: {
            width: '100px',
            minWidth: '100px',
            maxWidth: '100px',
          },
        }
      },
    },
    {
      title: '课程状态',
      dataIndex: 'status',
      customRender: ({ record }) => getProductStatusByText(record.status),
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
      title: '课程描述',
      dataIndex: 'description',
      customRender({ record }) {
        return h(
          Tooltip,
          {
            title: record.description,
          },
          [
            h(
              'div',
              {
                class: 'ellipsis-text',
              },
              record.description
            ),
          ]
        )
      },
      customHeaderCell: () => {
        return {
          style: {
            width: '120px',
            minWidth: '120px',
            maxWidth: '120px',
          },
        }
      },
    },
    hasPermiOr([
      PermissionKeysEnum.SALE_PRODUCT_EDIT,
      PermissionKeysEnum.SALE_PRODUCT_REMOVE,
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
              hasPermi(PermissionKeysEnum.SALE_PRODUCT_EDIT)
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
              hasPermi(PermissionKeysEnum.SALE_PRODUCT_REMOVE)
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

const handleOrderProductNameBlur = () => handleSearch()

const handleProductHourBlur = () => handleSearch()

const handleClassTimeBlur = () => handleSearch()

const handleProductTypeChange = () => handleSearch()

const handleCourseTypeChange = () => handleSearch()

const handleClassTypeChange = () => handleSearch()

const handleShowStatusChange = () => handleSearch()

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
