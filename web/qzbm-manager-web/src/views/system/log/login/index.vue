<template>
  <PageWithSearch @reset="handleReset" @search="handleSearch">
    <template #search>
      <a-form layout="inline">
        <a-form-item label="用户账户名">
          <a-input
            v-model:value="searchForm.username"
            placeholder="请输入用户账户名"
            allowClear
            @blur="handleUsernameBlur"
          />
        </a-form-item>
        <a-form-item label="请求状态">
          <a-select
            v-model:value="searchForm.status"
            placeholder="请选择请求状态"
            allowClear
            :options="statusOptions"
            @change="handleStatusChange"
          ></a-select>
        </a-form-item>
        <a-form-item label="操作类型">
          <a-select
            v-model:value="searchForm.optType"
            placeholder="请选择操作类型"
            allowClear
            :options="optTypeOptions"
            @change="handleOptTypeChange"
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
  </PageWithSearch>
</template>

<script setup lang="ts">
import { reactive, ref, toRaw, computed, onMounted } from 'vue'
import type {
  SelectProps,
  TableProps,
  TablePaginationConfig,
  PaginationProps,
} from 'ant-design-vue'
import { usePagination } from 'vue-request'
import dayjs, { Dayjs } from 'dayjs'
import { PAGE_SIZE_DEFAULT } from '@/utils/constants'
import { yesOrNoList, optTypeist } from '@/utils/typeDataText'
import { getLoginPageListApi } from '@/api/system/log/log'
import { LoginPageListRes } from '@/api/system/log/log.d'
import PageWithSearch from '@/components/PageWithSearch/index.vue'

type SearchFormType = Partial<
  Omit<LoginPageListRes, 'pageNum' | 'pageSize'>
> & { optTime: [Dayjs | undefined, Dayjs | undefined] }

const searchFormInitData: SearchFormType = {
  username: '',
  status: undefined,
  optType: undefined,
  // optTimeStart: '',
  // optTimeEnd: '',
  optTime: [undefined, undefined],
}

const searchForm = reactive<SearchFormType>({
  ...searchFormInitData,
})

const dateFormatter = ref('YYYY-MM-DD HH:mm:ss')

const statusOptions = ref<SelectProps['options']>(
  yesOrNoList.map((item) => ({ label: item.value, value: item.value }))
)

const optTypeOptions = ref<SelectProps['options']>(
  optTypeist.map((item) => ({ label: item.value, value: item.value }))
)

const getUserPageList = async (params: LoginPageListRes) => {
  const { data: res } = await getLoginPageListApi(params)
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

const getParams = (pageNum, pageSize): LoginPageListRes => {
  let optTimeStart = ''
  let optTimeEnd = ''
  if (searchForm.optTime[0] && searchForm.optTime[1]) {
    optTimeStart = searchForm.optTime[0].format(dateFormatter.value)
    optTimeEnd = searchForm.optTime[1].format(dateFormatter.value)
  }
  const params: LoginPageListRes = {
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
    title: '用户账户名',
    dataIndex: 'username',
    customHeaderCell: () => {
      return {
        style: {
          minWidth: '110px',
        },
      }
    },
  },
  {
    title: '操作ip',
    dataIndex: 'optIp',
    customHeaderCell: () => {
      return {
        style: {
          minWidth: '140px',
        },
      }
    },
  },
  {
    title: '操作地址',
    dataIndex: 'optAddress',
    customHeaderCell: () => {
      return {
        style: {
          minWidth: '140px',
        },
      }
    },
  },
  {
    title: '浏览器类型',
    dataIndex: 'browser',
    customHeaderCell: () => {
      return {
        style: {
          minWidth: '120px',
        },
      }
    },
  },
  {
    title: '操作系统',
    dataIndex: 'systemOs',
    customHeaderCell: () => {
      return {
        style: {
          minWidth: '120px',
        },
      }
    },
  },
  {
    title: '是否成功',
    dataIndex: 'status',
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
    title: '操作类型',
    dataIndex: 'optType',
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
    title: '结果消息',
    dataIndex: 'optMsg',
    customHeaderCell: () => {
      return {
        style: {
          minWidth: '150px',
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
])

const handleSearch = () => getTableData(getParams(1, PAGE_SIZE_DEFAULT))

const handleReset = () => {
  Object.assign(searchForm, searchFormInitData)
  handleSearch()
}

const handleUsernameBlur = () => handleSearch()

const handleStatusChange = () => handleSearch()

const handleOptTypeChange = () => handleSearch()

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
