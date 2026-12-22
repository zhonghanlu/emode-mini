<template>
  <PageWithSearch @reset="handleReset" @search="handleSearch">
    <template #search>
      <a-form layout="inline">
        <a-form-item label="用户名">
          <a-input
            v-model:value="searchForm.username"
            placeholder="请输入用户名"
            allowClear
            @blur="handleUserNameBlur"
          />
        </a-form-item>
        <a-form-item label="用户类型">
          <a-select
            v-model:value="searchForm.userType"
            :options="userTypeOptions"
            placeholder="请选择用户类型"
            allowClear
            @change="handleUserTypeChange"
          ></a-select>
        </a-form-item>
      </a-form>
    </template>

    <template #toobarLeft>
      <a-button
        v-hasPermi="[PermissionKeysEnum.SYSTEM_USER_ADD]"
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

    <AddUserModal v-model:open="addUserModalOpen" @ok="hanldeAddOk" />
    <EditUserModal
      v-model:open="editUserModalOpen"
      :userId="curentUser?.id"
      @ok="handleEditOk"
    />
    <RelateUserRoleModal
      v-model:open="relateUserRoleModalOpen"
      :user-id="curentUser?.id"
    />
  </PageWithSearch>
</template>

<script setup lang="ts">
import { reactive, ref, computed, onMounted, h } from 'vue'
import type {
  SelectProps,
  TableProps,
  TablePaginationConfig,
  PaginationProps,
} from 'ant-design-vue'
import { Button } from 'ant-design-vue'
import { PlusOutlined, EditOutlined, LinkOutlined } from '@ant-design/icons-vue'
import { usePagination } from 'vue-request'
import { UserTypeEnum, SexEnum, UserDetail } from '@/api/login/login.d'
import { getUserTypeText, getSexText } from '@/utils/typeDataText'
import { filePrefix } from '@/utils/file'
import { PAGE_SIZE_DEFAULT, PermissionKeysEnum } from '@/utils/constants'
import { hasPermi } from '@/utils/auth'
import { getUserPageListApi } from '@/api/system/user/user'
import { UserPageListRes } from '@/api/system/user/user.d'
import PageWithSearch from '@/components/PageWithSearch/index.vue'
import AddUserModal from './AddUser.vue'
import EditUserModal from './EditUser.vue'
import RelateUserRoleModal from './RelateUserRole.vue'

interface SearchFormType {
  username: string
  userType?: UserTypeEnum
}

const userTypeList = Object.values(UserTypeEnum).map((item) => {
  const text = getUserTypeText(item)
  const label = text
  return {
    label,
    value: item,
    text,
  }
})

const sexList = Object.values(SexEnum).map((item) => {
  const text = getSexText(item)
  const label = text
  return {
    label,
    value: item,
    text,
  }
})

const userTypeOptions = ref<SelectProps['options']>(userTypeList)

const addUserModalOpen = ref(false)

const editUserModalOpen = ref(false)

const relateUserRoleModalOpen = ref(false)

const curentUser = ref<UserDetail | undefined>(undefined)

const searchForm = reactive<SearchFormType>({
  username: '',
  userType: undefined,
})

const columns = [
  {
    title: '序号',
    width: 80,
    customRender: ({ index }) => `${index + 1}`,
  },
  {
    title: '头像',
    dataIndex: 'avatarUrl',
    width: 60,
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
    title: '用户名',
    dataIndex: 'username',
    width: 200,
  },
  {
    title: '昵称',
    dataIndex: 'nickname',
    minWidth: 200,
  },
  {
    title: '性别',
    dataIndex: 'sex',
    width: 80,
    customRender: ({ text }) =>
      sexList.find((item) => item.value === text)?.text,
  },
  {
    title: '手机号',
    dataIndex: 'phone',
    minWidth: 150,
  },
  {
    title: '用户类型',
    dataIndex: 'userType',
    width: 110,
    customRender: ({ text }) =>
      userTypeList.find((item) => item.value === text)?.text,
  },
  hasPermi(PermissionKeysEnum.SYSTEM_USER_EDIT)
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
          return [
            h(
              Button,
              {
                type: 'text',
                onClick: () => {
                  curentUser.value = record
                  editUserModalOpen.value = true
                },
              },
              [h(EditOutlined), '修改']
            ),
            h(
              Button,
              {
                type: 'text',
                onClick: () => {
                  curentUser.value = record
                  relateUserRoleModalOpen.value = true
                },
              },
              [h(LinkOutlined), '角色']
            ),
          ]
        },
      }
    : undefined,
].filter((item) => Boolean(item))

const getUserPageList = async (params: UserPageListRes) => {
  const { data: res } = await getUserPageListApi(params)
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

const getParams = (pageNum, pageSize): UserPageListRes => {
  const params: UserPageListRes = {
    pageSize,
    pageNum,
    username: searchForm.username,
    userType: searchForm.userType,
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
  searchForm.userType = undefined
  searchForm.username = ''
  handleSearch()
}

const handleUserNameBlur = () => handleSearch()

const handleUserTypeChange = () => handleSearch()

const handleTableChange: TableProps['onChange'] = (
  page: TablePaginationConfig
) => {
  const newPageNum = page?.current || 1
  const newPageSize = page.pageSize || PAGE_SIZE_DEFAULT
  getTableData(getParams(newPageNum, newPageSize))
}

const handleAdd = () => {
  addUserModalOpen.value = true
}

const hanldeAddOk = () => {
  handleSearch()
}

const handleEditOk = () => {
  handleRefresh()
}

onMounted(() => {
  handleReset()
})
</script>

<style lang="css" scoped></style>
