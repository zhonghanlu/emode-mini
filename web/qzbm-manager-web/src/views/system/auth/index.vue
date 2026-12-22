<template>
  <PageWithSearch @reset="handleReset" @search="handleSearch">
    <template #search>
      <a-form layout="inline">
        <a-form-item label="菜单名">
          <a-input
            v-model:value="searchForm.menuName"
            placeholder="请输入菜单名"
            allowClear
            @blur="handleMenuNameBlur"
          />
        </a-form-item>
        <a-form-item label="菜单URL">
          <a-input
            v-model:value="searchForm.menuUrl"
            placeholder="请输入菜单URL"
            allowClear
            @blur="handleMenuUrlBlur"
          />
        </a-form-item>
        <a-form-item label="权限授权">
          <a-input
            v-model:value="searchForm.permissions"
            placeholder="请输入权限授权"
            allowClear
            @blur="handlePermissionsBlur"
          />
        </a-form-item>
        <a-form-item label="权限类型">
          <a-select
            v-model:value="searchForm.menuType"
            :options="menuTypeOptions"
            placeholder="请选择权限类型"
            allowClear
            @change="handleMenuTypeChange"
          ></a-select>
        </a-form-item>
      </a-form>
    </template>

    <template #toobarLeft>
      <a-button
        v-hasPermi="[PermissionKeysEnum.SYSTEM_AUTH_ADD]"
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
      :permissiond-id="curentRow?.id"
      @ok="handleAddOrUpdateOk"
    />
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
import { Button, Modal, message } from 'ant-design-vue'
import {
  PlusOutlined,
  EditOutlined,
  DeleteOutlined,
  ExclamationCircleOutlined,
} from '@ant-design/icons-vue'
import { usePagination } from 'vue-request'
import { menuTypeList } from '@/utils/typeDataText'
import { PAGE_SIZE_DEFAULT, PermissionKeysEnum } from '@/utils/constants'
import { hasPermi, hasPermiOr } from '@/utils/auth'
import {
  getPermissionPageListApi,
  deletePermissionApi,
} from '@/api/system/permission/permission'
import {
  PermissionPageListRes,
  Permission,
} from '@/api/system/permission/permission.d'
import SvgIcon from '@/components/SvgIcon/index.vue'
import PageWithSearch from '@/components/PageWithSearch/index.vue'
import AddOrUpdateModal from '@/views/system/auth/AddOrUpdate.vue'

type SearchFormType = Partial<
  Pick<
    PermissionPageListRes,
    'menuName' | 'menuUrl' | 'permissions' | 'menuType'
  >
>

const searchFormInitData: SearchFormType = {
  menuName: '',
  menuType: undefined,
  menuUrl: '',
  permissions: '',
}

const menuTypeOptions = ref<SelectProps['options']>(menuTypeList)

const addOrUpdateModalOpen = ref(false)

const curentRow = ref<Permission | undefined>(undefined)

const searchForm = reactive<SearchFormType>({
  ...searchFormInitData,
})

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
    await deletePermissionApi({ id: curentRow.value?.id as number })
    message.success('删除成功')
    handleRefresh()
  } catch (error: any) {
    console.log(error)
  }
}

const columns = ref(
  [
    // {
    //   title: '序号',
    //   customRender: ({ index }) => `${index + 1}`,
    //   customHeaderCell: () => {
    //     return {
    //       style: {
    //         minWidth: '80px',
    //         maxWidth: '80px',
    //         width: '80px',
    //       },
    //     }
    //   },
    // },
    {
      title: '菜单名',
      dataIndex: 'menuName',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '200px',
            width: '200px',
          },
        }
      },
    },
    {
      title: '父级id',
      dataIndex: 'parentId',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '80px',
            maxWidth: '80px',
            width: '80px',
          },
        }
      },
    },
    {
      title: '菜单path',
      dataIndex: 'menuPath',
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
      title: '菜单URL',
      dataIndex: 'menuUrl',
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
      title: '授权',
      dataIndex: 'permissions',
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
      title: '图标',
      dataIndex: 'icon',
      customRender: ({ text }) => {
        if (!text) {
          return ''
        }
        const iconClass = text === '#' ? 'hash' : text
        return h(SvgIcon, {
          iconClass,
          className: 'icon',
          style: { width: '16px', height: '16px' },
        })
      },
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
      title: '菜单类型',
      dataIndex: 'menuType',
      customRender: ({ text }) =>
        menuTypeList.find((item) => item.value === text)?.text,
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '110px',
            maxWidth: '110px',
            width: '110px',
          },
        }
      },
    },
    {
      title: '排序',
      dataIndex: 'sort',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '80px',
            maxWidth: '80px',
            width: '80px',
          },
        }
      },
    },
    hasPermiOr([
      PermissionKeysEnum.SYSTEM_AUTH_EDIT,
      PermissionKeysEnum.SYSTEM_AUTH_REMOVE,
    ])
      ? {
          title: '操作',
          dataIndex: 'operation',
          fixed: 'right',
          customHeaderCell: () => {
            return {
              style: {
                minWidth: '200px',
                maxWidth: '200px',
                width: '200px',
              },
            }
          },
          customRender: ({ record }) => {
            return h('div', {}, [
              hasPermi(PermissionKeysEnum.SYSTEM_AUTH_EDIT)
                ? h(
                    Button,
                    {
                      type: 'text',
                      onClick: () => {
                        addOrUpdateModalOpen.value = true
                        curentRow.value = record
                      },
                    },
                    [h(EditOutlined), '修改']
                  )
                : '',
              hasPermi(PermissionKeysEnum.SYSTEM_AUTH_REMOVE)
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

const getPageList = async (params: PermissionPageListRes) => {
  const { data: res } = await getPermissionPageListApi(params)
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

const translateData = (records: Permission[] | undefined) =>
  (records || []).map((item) => {
    const newItem = { ...item }
    delete newItem.children
    if (item.children?.length) {
      newItem.children = translateData(item.children)
    }
    return newItem
  })

const tableData = computed(() => translateData(dataSource.value?.records || []))

const getParams = (pageNum, pageSize): PermissionPageListRes => {
  const params: PermissionPageListRes = {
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

const handleSearch = () => getTableData(getParams(1, PAGE_SIZE_DEFAULT))

const handleReset = () => {
  Object.assign(searchForm, searchFormInitData)
  handleSearch()
}

const handleMenuNameBlur = () => handleSearch()

const handleMenuUrlBlur = () => handleSearch()

const handlePermissionsBlur = () => handleSearch()

const handleMenuTypeChange = () => handleSearch()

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

const handleAddOrUpdateOk = () =>
  curentRow.value ? handleRefresh() : handleSearch()

onMounted(() => {
  handleReset()
})
</script>

<style lang="css" scoped></style>
