<template>
  <PageWithSearch @reset="handleReset" @search="handleSearch">
    <template #search>
      <a-form layout="inline">
        <a-form-item label="家长姓名">
          <a-input
            v-model:value="searchForm.patName"
            placeholder="请输入家长姓名"
            allowClear
            @blur="handleTeaNameBlur"
          />
        </a-form-item>
        <a-form-item label="家长手机">
          <a-input
            v-model:value="searchForm.patPhone"
            placeholder="请输入家长手机"
            allowClear
            @blur="handleTeaPhoneBlur"
          />
        </a-form-item>
      </a-form>
    </template>

    <template #toobarLeft>
      <a-button
        v-hasPermi="[PermissionKeysEnum.ORG_PATRIARCH_ADD]"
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
      :patriarchId="curentRow?.id"
      @ok="hanldeAddOrUpdateOk"
    />
    <ChildrenInfoModal
      v-model:open="childrenInfoModalOpen"
      :patriarchId="curentRow?.id"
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
  InfoCircleOutlined,
} from '@ant-design/icons-vue'
import { usePagination } from 'vue-request'
import { PAGE_SIZE_DEFAULT, PermissionKeysEnum } from '@/utils/constants'
import { hasPermi, hasPermiOr } from '@/utils/auth'
import { filePrefix } from '@/utils/file'
import {
  getPatriarchPageListApi,
  deletePatriarchApi,
} from '@/api/organizational/patriarch/patriarch'
import {
  PatriarchPageListReq,
  Patriarch,
} from '@/api/organizational/patriarch/patriarch.d'
import PageWithSearch from '@/components/PageWithSearch/index.vue'
import AddOrUpdateModal from '@/views/organizational/patriarch/AddOrUpdate.vue'
import ChildrenInfoModal from '@/views/organizational/patriarch/ChildrenInfo.vue'

type SearchFormType = Partial<
  Pick<PatriarchPageListReq, 'patName' | 'patPhone'>
>

const searchFormInitData: SearchFormType = {
  patName: '',
  patPhone: '',
}

const addOrUpdateModalOpen = ref(false)

const childrenInfoModalOpen = ref(false)

const curentRow = ref<Patriarch | undefined>(undefined)

const searchForm = reactive<SearchFormType>({
  ...searchFormInitData,
})

const getPageList = async (params: PatriarchPageListReq) => {
  const { data: res } = await getPatriarchPageListApi(params)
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

const getParams = (pageNum, pageSize): PatriarchPageListReq => {
  const params: PatriarchPageListReq = {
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
    await deletePatriarchApi({ id: curentRow.value?.id as number })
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
      title: '家长头像',
      dataIndex: 'patAvatarUrl',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '100px',
            width: '100px',
            maxWidth: '100px',
          },
        }
      },
      customRender: ({ text }) =>
        text
          ? h(
              'img',
              { src: `${filePrefix}${text}`, style: { height: '35px' } },
              ''
            )
          : undefined,
    },
    {
      title: '家长姓名',
      dataIndex: 'patName',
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
      title: '家长手机',
      dataIndex: 'patPhone',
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
      title: '家长微信号',
      dataIndex: 'patWx',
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
      title: '家长地址',
      dataIndex: 'patAddress',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '150px',
            width: '150px',
          },
        }
      },
    },
    hasPermiOr([
      PermissionKeysEnum.ORG_PATRIARCH_CHILDREN,
      PermissionKeysEnum.ORG_PATRIARCH_EDIT,
      PermissionKeysEnum.ORG_PATRIARCH_REMOVE,
    ])
      ? {
          title: '操作',
          dataIndex: 'operation',
          fixed: 'right',
          customHeaderCell: () => {
            return {
              style: {
                width: '310px',
                minWidth: '310px',
                maxWidth: '310px',
              },
            }
          },
          customRender: ({ record }) => {
            return h('div', {}, [
              hasPermi(PermissionKeysEnum.ORG_PATRIARCH_EDIT)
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
              hasPermi(PermissionKeysEnum.ORG_PATRIARCH_REMOVE)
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
              hasPermi(PermissionKeysEnum.ORG_PATRIARCH_CHILDREN)
                ? h(
                    Button,
                    {
                      type: 'text',
                      onClick: () => {
                        curentRow.value = record
                        childrenInfoModalOpen.value = true
                      },
                    },
                    [h(InfoCircleOutlined), '孩子详情']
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

const handleTeaNameBlur = () => handleSearch()

const handleTeaPhoneBlur = () => handleSearch()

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
