<template>
  <PageWithSearch @reset="handleReset" @search="handleSearch">
    <template #search>
      <a-form layout="inline">
        <a-form-item label="表名">
          <a-input
            v-model:value="searchForm.tableName"
            placeholder="请输入表名"
            allow-clear
          />
        </a-form-item>
        <a-form-item label="表注释">
          <a-input
            v-model:value="searchForm.tableComment"
            placeholder="请输入表注释"
            allow-clear
          />
        </a-form-item>
      </a-form>
    </template>

    <a-table
      :columns="columns"
      row-key="tableName"
      :data-source="tableData"
      :pagination="pagination"
      :loading="loading"
      :scroll="{ x: '100%' }"
      @change="handleTableChange"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.dataIndex === 'action'">
          <a-button
            v-hasPermi="[PermissionKeysEnum.SYSTEM_GEN_QUERY]"
            type="link"
            size="small"
            @click="handleGenerate(record)"
          >
            <CodeOutlined />
            生成代码
          </a-button>
        </template>
      </template>
    </a-table>

    <GenConfigModal
      v-model:open="genModalOpen"
      :table="currentRow"
      @ok="handleGenOk"
    />
  </PageWithSearch>
</template>

<script setup lang="ts">
import { ref, reactive, toRaw, computed } from 'vue'
import type { TableProps, PaginationProps } from 'ant-design-vue'
import { CodeOutlined } from '@ant-design/icons-vue'
import { usePagination } from 'vue-request'
import { PAGE_SIZE_DEFAULT, PermissionKeysEnum } from '@/utils/constants'
import { getGenTablePageApi } from '@/api/system/gen/gen'
import { GenTablePageListRes, GenTable } from '@/api/system/gen/gen.d'
import PageWithSearch from '@/components/PageWithSearch/index.vue'
import GenConfigModal from './GenConfigModal.vue'

type SearchFormType = Partial<Omit<GenTablePageListRes, 'pageNum' | 'pageSize'>>

const searchFormInitData: SearchFormType = {
  tableName: '',
  tableComment: '',
}

const searchForm = reactive<SearchFormType>({ ...searchFormInitData })

const genModalOpen = ref(false)
const currentRow = ref<GenTable | undefined>(undefined)

const getPageList = async (params: GenTablePageListRes) => {
  const { data: res } = await getGenTablePageApi(params)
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
  showTotal: () => `共 ${total.value} 条`,
}))

const tableData = computed(() => dataSource.value?.records || [])

const getParams = (pageNum: number, pageSize: number): GenTablePageListRes => ({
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

const handleGenerate = (record: GenTable) => {
  currentRow.value = record
  genModalOpen.value = true
}

const handleGenOk = () => {
  handleRefresh()
}

const columns = ref([
  { title: '表名', dataIndex: 'tableName', width: 200 },
  { title: '表注释', dataIndex: 'tableComment', ellipsis: true },
  { title: '存储引擎', dataIndex: 'engine', width: 100 },
  { title: '创建时间', dataIndex: 'createTime', width: 180 },
  { title: '操作', dataIndex: 'action', width: 140, fixed: 'right' },
])

handleRefresh()
</script>
