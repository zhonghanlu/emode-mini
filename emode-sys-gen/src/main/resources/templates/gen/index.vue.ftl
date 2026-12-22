<template>
  <PageWithSearch @reset="handleReset" @search="handleSearch">
    <template #search>
      <a-form layout="inline">
<#list searchColumns as col>
        <a-form-item label="${col.columnComment}">
          <a-input
            v-model:value="searchForm.${col.propertyName}"
            placeholder="请输入${col.columnComment}"
            allow-clear
          />
        </a-form-item>
</#list>
      </a-form>
    </template>

    <template #toobarLeft>
      <a-button
        v-hasPermi="['${permissionPrefix}:add']"
        type="primary"
        @click="handleAdd"
      >
        <PlusOutlined />
        <span>新增</span>
      </a-button>
    </template>

    <a-table
      :columns="columns"
      :row-key="(record) => record.${pkColumn.propertyName}"
      :data-source="tableData"
      :pagination="pagination"
      :loading="loading"
      :scroll="{ x: '100%' }"
      @change="handleTableChange"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.dataIndex === 'action'">
          <a-space>
            <a-button
              v-hasPermi="['${permissionPrefix}:edit']"
              type="link"
              size="small"
              @click="handleEdit(record)"
            >
              <EditOutlined />
              编辑
            </a-button>
            <a-button
              v-hasPermi="['${permissionPrefix}:remove']"
              type="link"
              danger
              size="small"
              @click="handleDelete(record)"
            >
              <DeleteOutlined />
              删除
            </a-button>
          </a-space>
        </template>
      </template>
    </a-table>

    <AddOrUpdateModal
      v-model:open="addOrUpdateModalOpen"
      :${businessId}="currentRow?.${pkColumn.propertyName}"
      @ok="handleRefresh"
    />
  </PageWithSearch>
</template>

<script setup lang="ts">
import { ref, reactive, toRaw, computed } from 'vue'
import type { TableProps, PaginationProps } from 'ant-design-vue'
import { Modal, message } from 'ant-design-vue'
import {
  PlusOutlined,
  EditOutlined,
  DeleteOutlined,
} from '@ant-design/icons-vue'
import { usePagination } from 'vue-request'
import { PAGE_SIZE_DEFAULT } from '@/utils/constants'
import {
  get${className}PageApi,
  delete${className}Api,
} from '${apiImport}'
import {
  ${className}PageListRes,
  ${className},
} from '${apiImport}.d'
import PageWithSearch from '@/components/PageWithSearch/index.vue'
import AddOrUpdateModal from './AddOrUpdate.vue'

type SearchFormType = Partial<Omit<${className}PageListRes, 'pageNum' | 'pageSize'>>

const searchFormInitData: SearchFormType = {
<#list searchColumns as col>
  ${col.propertyName}: undefined,
</#list>
}

const searchForm = reactive<SearchFormType>({ ...searchFormInitData })

const addOrUpdateModalOpen = ref(false)
const currentRow = ref<${className} | undefined>(undefined)

const getPageList = async (params: ${className}PageListRes) => {
  const { data: res } = await get${className}PageApi(params)
  return Promise.resolve(res.data)
}

const {
  data: dataSource,
  run: getTableData,
  loading,
  current: pageNum,
  pageSize,
  total,
} = usePagination(getPageList)

const pagination = computed<PaginationProps>(() => ({
  total: total.value,
  current: pageNum.value,
  pageSize: pageSize.value,
  showSizeChanger: true,
  showTotal: () => '共 ' + total.value + ' 条',
}))

const tableData = computed(() => dataSource.value?.records || [])

const getParams = (pageNum: number, pageSize: number): ${className}PageListRes => ({
  pageSize,
  pageNum,
  ...toRaw(searchForm),
})

const handleRefresh = () => {
  getTableData(
    getParams(
      pagination.value.current || 1,
      pagination.value.pageSize || PAGE_SIZE_DEFAULT
    )
  )
}

const handleSearch = () => {
  getTableData(getParams(1, pagination.value.pageSize || PAGE_SIZE_DEFAULT))
}

const handleReset = () => {
  Object.assign(searchForm, searchFormInitData)
  handleSearch()
}

const handleTableChange: TableProps['onChange'] = (pag) => {
  getTableData(getParams(pag.current || 1, pag.pageSize || PAGE_SIZE_DEFAULT))
}

const handleAdd = () => {
  currentRow.value = undefined
  addOrUpdateModalOpen.value = true
}

const handleEdit = (record: ${className}) => {
  currentRow.value = record
  addOrUpdateModalOpen.value = true
}

const handleDelete = async (record: ${className}) => {
  try {
    await new Promise((resolve, reject) => {
      Modal.confirm({
        title: '提示',
        content: '确认删除当前数据吗？',
        okType: 'danger',
        onOk: () => resolve('ok'),
        onCancel: () => reject(new Error('cancel')),
      })
    })
  } catch {
    return
  }
  await delete${className}Api({ id: record.${pkColumn.propertyName} as number })
  message.success('删除成功')
  handleRefresh()
}

const columns = ref([
  {
    title: '序号',
    customRender: ({ index }: any) => index + 1,
    width: 70,
  },
  { title: '${pkColumn.columnComment}', dataIndex: '${pkColumn.propertyName}' },
<#list columns as col>
  { title: '${col.columnComment}', dataIndex: '${col.propertyName}'<#if col.text || col.blob>, ellipsis: true</#if> },
</#list>
  { title: '创建时间', dataIndex: 'createTime' },
  { title: '操作', dataIndex: 'action', width: 180, fixed: 'right' },
])

handleRefresh()
</script>
