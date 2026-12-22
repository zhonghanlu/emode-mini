<template>
  <PageWithSearch @reset="handleReset" @search="handleSearch">
    <template #search>
      <a-form layout="inline">
        <a-form-item label="权限名">
          <a-input
            v-model:value="searchForm.roleName"
            placeholder="请输入权限名"
            allowClear
            @blur="handleRoleNameBlur"
          />
        </a-form-item>
        <a-form-item label="权限码值">
          <a-input
            v-model:value="searchForm.roleCode"
            placeholder="请输入权限码值"
            allowClear
            @blur="handleRoleCodeBlur"
          />
        </a-form-item>
      </a-form>
    </template>

    <template #toobarLeft>
      <a-button
        v-hasPermi="[PermissionKeysEnum.SYSTEM_ROLE_ADD]"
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
      :roleId="curentRow?.id"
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
import { Button, Modal, message } from 'ant-design-vue'
import {
  PlusOutlined,
  EditOutlined,
  DeleteOutlined,
  ExclamationCircleOutlined,
} from '@ant-design/icons-vue'
import { usePagination } from 'vue-request'
import { PAGE_SIZE_DEFAULT, PermissionKeysEnum } from '@/utils/constants'
import { hasPermi, hasPermiOr } from '@/utils/auth'
import { getRolePageListApi, deleteRoleApi } from '@/api/system/role/role'
import { RolePageListRes, Role } from '@/api/system/role/role.d'
import PageWithSearch from '@/components/PageWithSearch/index.vue'
import AddOrUpdateModal from '@/views/system/role/AddOrUpdate.vue'

type SearchFormType = Partial<Pick<RolePageListRes, 'roleName' | 'roleCode'>>

const searchFormInitData: SearchFormType = {
  roleName: '',
  roleCode: '',
}

const addOrUpdateModalOpen = ref(false)

const curentRow = ref<Role | undefined>(undefined)

const searchForm = reactive<SearchFormType>({
  ...searchFormInitData,
})

const getPageList = async (params: RolePageListRes) => {
  const { data: res } = await getRolePageListApi(params)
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

const getParams = (pageNum, pageSize): RolePageListRes => {
  const params: RolePageListRes = {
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
    await deleteRoleApi({ id: curentRow.value?.id as number })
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
      title: '角色名',
      dataIndex: 'roleName',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '120px',
          },
        }
      },
    },
    {
      title: '角色码值',
      dataIndex: 'roleCode',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '120px',
          },
        }
      },
    },
    hasPermiOr([
      PermissionKeysEnum.SYSTEM_ROLE_EDIT,
      PermissionKeysEnum.SYSTEM_ROLE_REMOVE,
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
              hasPermi(PermissionKeysEnum.SYSTEM_ROLE_EDIT)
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
              hasPermi(PermissionKeysEnum.SYSTEM_ROLE_REMOVE)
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

const handleRoleNameBlur = () => handleSearch()

const handleRoleCodeBlur = () => handleSearch()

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
