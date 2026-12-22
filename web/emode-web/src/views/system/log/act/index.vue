<template>
  <PageWithSearch @reset="handleReset" @search="handleSearch">
    <template #search>
      <a-form layout="inline">
        <a-form-item label="操作id">
          <a-input
            v-model:value="searchForm.requestId"
            placeholder="请输入操作id"
            allowClear
            @blur="handlRequestIdBlur"
          />
        </a-form-item>
        <a-form-item label="请求状态">
          <a-select
            v-model:value="searchForm.optStatus"
            placeholder="请选择请求状态"
            allowClear
            :options="statusOptions"
            @change="handleStatusChange"
          ></a-select>
        </a-form-item>
        <a-form-item label="用户账户名">
          <a-input
            v-model:value="searchForm.username"
            placeholder="请输入用户账户名"
            allowClear
            @blur="handleUsernameBlur"
          />
        </a-form-item>
        <a-form-item label="操作类型">
          <a-select
            v-model:value="searchForm.optMethod"
            placeholder="请选择操作类型"
            allowClear
            :options="optMethodOptions"
            @change="handleOptMethodChange"
          ></a-select>
        </a-form-item>
        <a-form-item label="操作时间">
          <a-range-picker
            v-model:value="searchForm.optTime"
            allowClear
            :show-time="{
              defaultValue: [
                dayjs('00:00:00', 'HH:mm:ss'),
                dayjs('23:59:59', 'HH:mm:ss'),
              ],
            }"
            :format="dateFormatter"
          />
        </a-form-item>
      </a-form>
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

    <DetailModal v-model:open="detailModalOpen" :dataInfo="curentRow" />
  </PageWithSearch>
</template>

<script setup lang="ts">
import { reactive, ref, toRaw, computed, onMounted, h } from 'vue'
import type {
  SelectProps,
  TableProps,
  TablePaginationConfig,
  PaginationProps,
} from 'ant-design-vue'
import { Button } from 'ant-design-vue'
import { FileTextOutlined } from '@ant-design/icons-vue'
import { usePagination } from 'vue-request'
import dayjs, { Dayjs } from 'dayjs'
import { PAGE_SIZE_DEFAULT } from '@/utils/constants'
import { yesOrNoList, optMethodList } from '@/utils/typeDataText'
import { getOptPageListApi } from '@/api/system/log/log'
import { OptPageListRes, OptItem } from '@/api/system/log/log.d'
import PageWithSearch from '@/components/PageWithSearch/index.vue'
import DetailModal from './Detail.vue'

type SearchFormType = Partial<Omit<OptPageListRes, 'pageNum' | 'pageSize'>> & {
  optTime: [Dayjs | undefined, Dayjs | undefined]
}

const searchFormInitData: SearchFormType = {
  requestId: '',
  username: '',
  optStatus: undefined,
  optMethod: undefined,
  // optTimeStart: '',
  // optTimeEnd: '',
  optTime: [undefined, undefined],
}

const searchForm = reactive<SearchFormType>({
  ...searchFormInitData,
})

const detailModalOpen = ref(false)

const curentRow = ref<OptItem | undefined>()

const dateFormatter = ref('YYYY-MM-DD HH:mm:ss')

const statusOptions = ref<SelectProps['options']>(
  yesOrNoList.map((item) => ({ label: item.value, value: item.value }))
)

const optMethodOptions = ref<SelectProps['options']>(
  optMethodList.map((item) => ({ label: item.value, value: item.value }))
)

const getUserPageList = async (params: OptPageListRes) => {
  const { data: res } = await getOptPageListApi(params)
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
} = usePagination(getUserPageList)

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

const getParams = (pageNum, pageSize): OptPageListRes => {
  let optTimeStart = ''
  let optTimeEnd = ''
  if (searchForm.optTime[0] && searchForm.optTime[1]) {
    optTimeStart = searchForm.optTime[0].format(dateFormatter.value)
    optTimeEnd = searchForm.optTime[1].format(dateFormatter.value)
  }
  const params: OptPageListRes = {
    pageSize,
    pageNum,
    optTimeStart,
    optTimeEnd,
    ...toRaw(searchForm),
  }
  return params
}

const columns = ref([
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
    title: '操作id',
    dataIndex: 'requestId',
    ellipsis: true,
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
    title: '用户账户名',
    dataIndex: 'username',
    ellipsis: true,
    customHeaderCell: () => {
      return {
        style: {
          minWidth: '110px',
          width: '110px',
          maxWidth: '110px',
        },
      }
    },
  },
  {
    title: '操作ip',
    dataIndex: 'optIp',
    ellipsis: true,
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
    title: '操作地址',
    dataIndex: 'optAddress',
    ellipsis: true,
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
    title: '浏览器类型',
    dataIndex: 'browser',
    ellipsis: true,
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
    title: '操作系统',
    dataIndex: 'systemOs',
    ellipsis: true,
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
    title: '操作类型',
    dataIndex: 'optMethod',
    ellipsis: true,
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
    title: '请求地址',
    dataIndex: 'optUrl',
    ellipsis: true,
    customHeaderCell: () => {
      return {
        style: {
          minWidth: '150px',
          width: '300px',
          maxWidth: '300px',
        },
      }
    },
  },
  {
    title: '请求体',
    dataIndex: 'optBody',
    ellipsis: true,
    customHeaderCell: () => {
      return {
        style: {
          minWidth: '150px',
          width: '300px',
          maxWidth: '300px',
        },
      }
    },
  },
  {
    title: '是否成功',
    dataIndex: 'optStatus',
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
    title: '操作时间',
    dataIndex: 'optTime',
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
    title: '操作',
    dataIndex: 'operation',
    customRender: ({ record }) => {
      return h(
        Button,
        {
          type: 'text',
          onClick: () => {
            curentRow.value = record
            detailModalOpen.value = true
          },
        },
        [h(FileTextOutlined), '详情']
      )
    },
    customHeaderCell: () => {
      return {
        style: {
          minWidth: '80px',
          width: '80px',
          maxWidth: '80px',
        },
      }
    },
  },
])

const handleSearch = () => getTableData(getParams(1, PAGE_SIZE_DEFAULT))

const handleReset = () => {
  Object.assign(searchForm, searchFormInitData)
  handleSearch()
}

const handlRequestIdBlur = () => handleSearch()

const handleUsernameBlur = () => handleSearch()

const handleStatusChange = () => handleSearch()

const handleOptMethodChange = () => handleSearch()

const handleTableChange: TableProps['onChange'] = (
  page: TablePaginationConfig
) => {
  const newPageNum = page?.current || 1
  const newPageSize = page.pageSize || PAGE_SIZE_DEFAULT
  getTableData(getParams(newPageNum, newPageSize))
}

onMounted(() => {
  handleReset()
})
</script>

<style lang="css" scoped></style>
