<template>
  <PageWithSearch @reset="handleReset" @search="handleSearch">
    <template #search>
      <a-form layout="inline">
        <a-form-item label="文件名称">
          <a-input
            v-model:value="searchForm.fileName"
            placeholder="请输入文件名称"
            allowClear
            @blur="handleFileNameBlur"
          />
        </a-form-item>
        <a-form-item label="文件存储路径">
          <a-input
            v-model:value="searchForm.fileUrl"
            placeholder="请输入文件存储路径"
            allowClear
            @blur="handleFileUrlBlur"
          />
        </a-form-item>
        <a-form-item label="存储类型">
          <a-input
            v-model:value="searchForm.fileType"
            placeholder="请输入存储类型"
            allowClear
            @blur="handleFileTypeBlur"
          />
        </a-form-item>
        <a-form-item label="存储端">
          <a-select
            v-model:value="searchForm.fileDeviceBy"
            placeholder="请选择存储端"
            allowClear
            :options="fileDeviceByList"
            @change="handleFileDeviceByChange"
          />
        </a-form-item>
        <a-form-item label="存储桶名">
          <a-input
            v-model:value="searchForm.bucketName"
            placeholder="请输入存储桶名"
            allowClear
            @blur="handleBucketNameBlur"
          />
        </a-form-item>
      </a-form>
    </template>

    <template #toobarLeft>
      <a-button
        v-hasPermi="[PermissionKeysEnum.SYSTEM_FILE_ADD]"
        type="primary"
        @click="handleUpdate"
      >
        <PlusOutlined />
        <span>上传</span>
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

    <UploadModal v-model:open="uploadModalOPen" @upload-ok="hanldeUploadOk" />

    <a-image
      :style="{ display: 'none' }"
      :preview="{
        visible,
        onVisibleChange: setVisible,
      }"
      :src="imageUrl"
    />
  </PageWithSearch>
</template>

<script setup lang="ts">
import {
  reactive,
  ref,
  toRaw,
  computed,
  onMounted,
  h,
  // withDirectives,
  // resolveDirective,
} from 'vue'
import type {
  TableProps,
  TablePaginationConfig,
  PaginationProps,
} from 'ant-design-vue'
import { Button, Modal, message } from 'ant-design-vue'
import {
  PlusOutlined,
  EyeOutlined,
  DeleteOutlined,
  ExclamationCircleOutlined,
  // CopyOutlined,
  DownloadOutlined,
} from '@ant-design/icons-vue'
import { usePagination } from 'vue-request'
import { PAGE_SIZE_DEFAULT, PermissionKeysEnum } from '@/utils/constants'
import { hasPermi, hasPermiOr } from '@/utils/auth'
import { fileDeviceByList } from '@/utils/typeDataText'
import { downLoadByFetch } from '@/utils/download'
import { filePrefix } from '@/utils/file'
import { getFilePageListApi, deleteFileApi } from '@/api/system/file/file'
import { FilePageListRes, FileItem } from '@/api/system/file/file.d'
import PageWithSearch from '@/components/PageWithSearch/index.vue'
import UploadModal from '@/views/system/file/Upload.vue'

type SearchFormType = Partial<Omit<FilePageListRes, 'pageNum' | 'pageSize'>>

// const copyText = resolveDirective('copyText')

const searchFormInitData: SearchFormType = {
  fileName: '',
  fileUrl: '',
  fileType: '',
  fileDeviceBy: undefined,
  bucketName: '',
}

const uploadModalOPen = ref(false)

const curentRow = ref<FileItem | undefined>(undefined)

const visible = ref(false)
const setVisible = (value) => (visible.value = value)

const imageUrl = computed(() =>
  curentRow.value?.fileUrl ? `${filePrefix}${curentRow.value.fileUrl}` : ''
)

const searchForm = reactive<SearchFormType>({
  ...searchFormInitData,
})

const getPageList = async (params: FilePageListRes) => {
  const { data: res } = await getFilePageListApi(params)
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

const getParams = (pageNum, pageSize): FilePageListRes => {
  const params: FilePageListRes = {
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
    await deleteFileApi({ id: curentRow.value?.id as number })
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
      title: '文件名',
      dataIndex: 'fileName',
      ellipsis: true,
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '120px',
          },
        }
      },
    },
    {
      title: '文件存储路径',
      dataIndex: 'fileUrl',
      ellipsis: true,
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '120px',
          },
        }
      },
      // customRender: ({ text }) => {
      //   const imgUrl = text ? `${filePrefix}${text}` : ''
      //   return h('span', {}, [
      //     withDirectives(h(CopyOutlined), [
      //       [copyText, imgUrl, 'click', { prevent: true }],
      //     ]),
      //     h('span', {}, imgUrl),
      //   ])
      // },
    },
    {
      title: '文件存储类型',
      dataIndex: 'fileType',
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
      title: '文件存储端',
      dataIndex: 'fileDeviceBy',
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
      title: '存储桶名称',
      dataIndex: 'bucketName',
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
    hasPermiOr([
      PermissionKeysEnum.SYSTEM_FILE_DETAIL,
      PermissionKeysEnum.SYSTEM_FILE_REMOVE,
    ])
      ? {
          title: '操作',
          dataIndex: 'operation',
          ellipsis: true,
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
            const detailBtn = record.fileType?.startsWith('image/')
              ? h(
                  Button,
                  {
                    type: 'text',
                    onClick: () => {
                      curentRow.value = record
                      setVisible(true)
                    },
                  },
                  [h(EyeOutlined), '预览']
                )
              : h(
                  Button,
                  {
                    type: 'text',
                    onClick: () => {
                      downLoadByFetch(
                        `${filePrefix}${record.fileUrl}`,
                        record.fileUrl
                      )
                    },
                  },
                  [h(DownloadOutlined), '下载']
                )
            return h('div', {}, [
              hasPermi(PermissionKeysEnum.SYSTEM_FILE_DETAIL) ? detailBtn : '',
              hasPermi(PermissionKeysEnum.SYSTEM_FILE_REMOVE)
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

const handleFileNameBlur = () => handleSearch()

const handleFileUrlBlur = () => handleSearch()

const handleFileTypeBlur = () => handleSearch()

const handleFileDeviceByChange = () => handleSearch()

const handleBucketNameBlur = () => handleSearch()

const handleTableChange: TableProps['onChange'] = (
  page: TablePaginationConfig
) => {
  const newPageNum = page?.current || 1
  const newPageSize = page.pageSize || PAGE_SIZE_DEFAULT
  getTableData(getParams(newPageNum, newPageSize))
}

const handleUpdate = () => {
  curentRow.value = undefined
  uploadModalOPen.value = true
}

const hanldeUploadOk = () =>
  curentRow.value ? handleRefresh() : handleSearch()

onMounted(() => {
  handleReset()
})
</script>

<style lang="css" scoped></style>
