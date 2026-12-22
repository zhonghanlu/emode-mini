<template>
  <PageWithSearch @reset="handleReset" @search="handleSearch">
    <template #search>
      <a-form layout="inline">
        <a-form-item label="名称">
          <a-input
            v-model:value="searchForm.name"
            placeholder="请输入名称"
            allow-clear
          />
        </a-form-item>
        <a-form-item label="编码">
          <a-input
            v-model:value="searchForm.code"
            placeholder="请输入编码"
            allow-clear
          />
        </a-form-item>
        <a-form-item label="状态">
          <a-select
            v-model:value="searchForm.status"
            placeholder="请选择状态"
            allow-clear
            :options="statusOptions"
            style="width: 160px"
          />
        </a-form-item>
      </a-form>
    </template>

    <template #toobarLeft>
      <a-button
        v-hasPermi="[PermissionKeysEnum.EXAMPLE_DEMO_ADD]"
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
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.dataIndex === 'status'">
          <a-tag
            :color="record.status === YesOrNoEnum.YES ? 'green' : 'default'"
          >
            {{ getYesOrNoText(record.status, '启用', '禁用') }}
          </a-tag>
        </template>
        <template v-else-if="column.dataIndex === 'action'">
          <a-space>
            <a-button
              v-hasPermi="[PermissionKeysEnum.EXAMPLE_DEMO_EDIT]"
              type="link"
              size="small"
              @click="handleEdit(record)"
            >
              <EditOutlined />
              编辑
            </a-button>
            <a-button
              v-hasPermi="[PermissionKeysEnum.EXAMPLE_DEMO_REMOVE]"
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
      :demo-item-id="currentRow?.id"
      @ok="handleRefresh"
    />
  </PageWithSearch>
</template>

<script setup lang="ts">
import { ref, reactive, toRaw, computed } from 'vue'
import type { SelectProps, TableProps, PaginationProps } from 'ant-design-vue'
import { Modal, message } from 'ant-design-vue'
import {
  PlusOutlined,
  EditOutlined,
  DeleteOutlined,
} from '@ant-design/icons-vue'
import { usePagination } from 'vue-request'
import { PAGE_SIZE_DEFAULT, PermissionKeysEnum } from '@/utils/constants'
import { getYesOrNoList, getYesOrNoText } from '@/utils/typeDataText'
import { YesOrNoEnum } from '@/api/types.d'
import {
  getDemoItemPageApi,
  deleteDemoItemApi,
} from '@/api/example/demoItem/demoItem'
import {
  DemoItemPageListRes,
  DemoItem,
} from '@/api/example/demoItem/demoItem.d'
import PageWithSearch from '@/components/PageWithSearch/index.vue'
import AddOrUpdateModal from './AddOrUpdate.vue'

type SearchFormType = Partial<Omit<DemoItemPageListRes, 'pageNum' | 'pageSize'>>

const searchFormInitData: SearchFormType = {
  name: '',
  code: '',
  status: undefined,
}

const searchForm = reactive<SearchFormType>({ ...searchFormInitData })

const addOrUpdateModalOpen = ref(false)
const currentRow = ref<DemoItem | undefined>(undefined)

const statusOptions = ref<SelectProps['options']>(
  getYesOrNoList('启用', '禁用')
)

const getPageList = async (params: DemoItemPageListRes) => {
  const { data: res } = await getDemoItemPageApi(params)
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

const getParams = (pageNum: number, pageSize: number): DemoItemPageListRes => ({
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

const handleEdit = (record: DemoItem) => {
  currentRow.value = record
  addOrUpdateModalOpen.value = true
}

const handleDelete = async (record: DemoItem) => {
  try {
    await new Promise((resolve, reject) => {
      Modal.confirm({
        title: '提示',
        content: `确认删除「${record.name}」吗？`,
        okType: 'danger',
        onOk: () => resolve('ok'),
        onCancel: () => reject(new Error('cancel')),
      })
    })
  } catch {
    return
  }
  await deleteDemoItemApi({ id: record.id })
  message.success('删除成功')
  handleRefresh()
}

const columns = ref([
  {
    title: '序号',
    customRender: ({ index }: any) => `${index + 1}`,
    width: 70,
  },
  { title: '名称', dataIndex: 'name' },
  { title: '编码', dataIndex: 'code' },
  { title: '状态', dataIndex: 'status' },
  { title: '排序', dataIndex: 'sort' },
  { title: '备注', dataIndex: 'remark', ellipsis: true },
  { title: '创建时间', dataIndex: 'createTime' },
  { title: '操作', dataIndex: 'action', width: 180, fixed: 'right' },
])

// 初始加载
handleRefresh()
</script>
