<template>
  <PageWithSearch @reset="handleReset" @search="handleSearch">
    <template #search>
      <a-form layout="inline">
        <a-form-item label="消息标头">
          <a-input
            v-model:value="searchForm.title"
            placeholder="请输入消息标头"
            allowClear
            @blur="handleTitleBlur"
          />
        </a-form-item>
        <a-form-item label="消息类型">
          <a-select
            v-model:value="searchForm.noticeType"
            placeholder="请选择消息类型"
            allowClear
            :options="noticeTypeList"
            @change="handleNoticeTypeChange"
          ></a-select>
        </a-form-item>
        <a-form-item label="消息状态">
          <a-select
            v-model:value="searchForm.messageStatus"
            placeholder="请选择消息状态"
            allowClear
            :options="messageStatusList"
            @change="handleMessageStatusChange"
          ></a-select>
        </a-form-item>
      </a-form>
    </template>

    <template #toobarLeft>
      <a-button
        v-hasPermi="[PermissionKeysEnum.SYSTEM_NOTICE_ADD]"
        type="primary"
        @click="handleSend"
      >
        <PlusOutlined />
        <span>发送</span>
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

    <SendModal v-model:open="sendModalOpen" @ok="hanldeAddOrUpdateOk" />

    <DetailModal v-model:open="detailModalOpen" :notice-id="curentRow?.id" />
  </PageWithSearch>
</template>

<script setup lang="ts">
import { reactive, ref, toRaw, computed, onMounted, h } from 'vue'
import type {
  TableProps,
  TablePaginationConfig,
  PaginationProps,
} from 'ant-design-vue'
import { Button } from 'ant-design-vue'
import { FileTextOutlined, PlusOutlined } from '@ant-design/icons-vue'
import { usePagination } from 'vue-request'
import { PAGE_SIZE_DEFAULT, PermissionKeysEnum } from '@/utils/constants'
import { hasPermiOr } from '@/utils/auth'
import { messageStatusList, noticeTypeList } from '@/utils/typeDataText'
import { getNoticePageListApi } from '@/api/system/notice/notice'
import { NoticePageListRes, Notice } from '@/api/system/notice/notice.d'
import PageWithSearch from '@/components/PageWithSearch/index.vue'
import SendModal from '@/views/system/notice/Send.vue'
import DetailModal from '@/views/system/notice/Detail.vue'

type SearchFormType = Partial<Omit<NoticePageListRes, 'pageNum' | 'pageSize'>>

const searchFormInitData: SearchFormType = {
  title: '',
  noticeType: undefined,
  messageStatus: undefined,
}

const sendModalOpen = ref(false)

const detailModalOpen = ref(false)

const curentRow = ref<Notice | undefined>(undefined)

const searchForm = reactive<SearchFormType>({
  ...searchFormInitData,
})

const getPageList = async (params: NoticePageListRes) => {
  const { data: res } = await getNoticePageListApi(params)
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

const getParams = (pageNum, pageSize): NoticePageListRes => {
  const params: NoticePageListRes = {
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
      title: '消息标头',
      dataIndex: 'title',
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
      title: '内容',
      dataIndex: 'content',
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
      title: '发送人姓名',
      dataIndex: 'sendName',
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
      title: '消息类型',
      dataIndex: 'noticeType',
      customRender: ({ text }) =>
        noticeTypeList.find((item) => item.value === text)?.text,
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
      title: '消息状态',
      dataIndex: 'messageStatus',
      customRender: ({ text }) =>
        messageStatusList.find((item) => item.value === text)?.text,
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
    hasPermiOr([PermissionKeysEnum.SYSTEM_NOTICE_DETAIL])
      ? {
          title: '操作',
          dataIndex: 'operation',
          fixed: 'right',
          customHeaderCell: () => {
            return {
              style: {
                width: '100px',
                minWidth: '100px',
                maxWidth: '100px',
              },
            }
          },
          customRender: ({ record }) => {
            return h('div', {}, [
              h(
                Button,
                {
                  type: 'text',
                  onClick: () => {
                    curentRow.value = record
                    detailModalOpen.value = true
                  },
                },
                [h(FileTextOutlined), '详情']
              ),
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

const handleTitleBlur = () => handleSearch()

const handleNoticeTypeChange = () => handleSearch()

const handleMessageStatusChange = () => handleSearch()

const handleTableChange: TableProps['onChange'] = (
  page: TablePaginationConfig
) => {
  const newPageNum = page?.current || 1
  const newPageSize = page.pageSize || PAGE_SIZE_DEFAULT
  getTableData(getParams(newPageNum, newPageSize))
}

const handleSend = () => {
  curentRow.value = undefined
  sendModalOpen.value = true
}

const hanldeAddOrUpdateOk = () =>
  curentRow.value ? handleRefresh() : handleSearch()

onMounted(() => {
  handleReset()
})
</script>

<style lang="css" scoped></style>
