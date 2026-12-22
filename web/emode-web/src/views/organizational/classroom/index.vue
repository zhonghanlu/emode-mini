<template>
  <PageWithSearch @reset="handleReset" @search="handleSearch">
    <template #search>
      <a-form layout="inline">
        <a-form-item label="教室名称">
          <a-input
            v-model:value="searchForm.roomName"
            placeholder="请输入教室名称"
            allowClear
            @blur="handleRoomNameBlur"
          />
        </a-form-item>
        <a-form-item label="教室状态">
          <a-select
            v-model:value="searchForm.roomStatus"
            :options="userTypeOptions"
            placeholder="请选择教室状态"
            allowClear
            @change="handleRoomStatusChange"
          ></a-select>
        </a-form-item>
      </a-form>
    </template>

    <template #toobarLeft>
      <a-button
        v-hasPermi="[PermissionKeysEnum.ORG_CLASSROOM_ADD]"
        type="primary"
        class="mr-15"
        @click="handleAdd"
      >
        <PlusOutlined />
        <span>新增</span>
      </a-button>
      <a-button
        v-hasPermi="[PermissionKeysEnum.ORG_CLASSROOM_SYNC_INTENTION]"
        type="primary"
        @click="handleSyncData"
      >
        <span>同步教室意向时间</span>
      </a-button>
    </template>

    <a-flex wrap="wrap" gap="middle">
      <classroom-item
        v-for="item in tableData"
        :key="item.id"
        :dataSource="item"
      >
        <template #bottom>
          <a-form-item label="操作"></a-form-item>
          <a-form-item label="">
            <a-button
              v-hasPermi="[PermissionKeysEnum.ORG_CLASSROOM_EDIT]"
              class="mr-15"
              type="text"
              @click="handleEdit(item)"
            >
              <EditOutlined />
              <span>编辑</span>
            </a-button>
            <a-button
              v-hasPermi="[PermissionKeysEnum.ORG_CLASSROOM_REMOVE]"
              class="mr-15"
              type="text"
              @click="handleDelete(item)"
            >
              <DeleteOutlined />
              <span>删除</span>
            </a-button>
            <a-button
              v-hasPermi="[PermissionKeysEnum.ORG_CLASSROOM_DETAIL]"
              type="text"
              @click="openClassroomDetailModal(item)"
            >
              <InfoCircleOutlined />
              <span>详情</span>
            </a-button>
          </a-form-item>
        </template>
      </classroom-item>
    </a-flex>
    <a-flex justify="flex-end">
      <a-pagination
        v-model:current="pagination.current"
        v-model:pageSize="pagination.pageSize"
        show-size-changer
        :total="pagination.total"
        @show-size-change="handleShowSizeChange"
      />
    </a-flex>

    <AddOrUpdateModal
      v-model:open="addOrUpdateModalOpen"
      :classroomId="curentRow?.id"
      @ok="hanldeAddOrUpdateOk"
    />
    <ClassroomDetail
      v-model:open="classroomDetailModalOpen"
      :classroom-id="curentRow?.id"
    />
  </PageWithSearch>
</template>

<script setup lang="ts">
import { reactive, ref, computed, onMounted, h } from 'vue'

import type {
  SelectProps,
  // TableProps,
  // TablePaginationConfig,
  PaginationProps,
} from 'ant-design-vue'
import { Button, Modal, message } from 'ant-design-vue'
import {
  PlusOutlined,
  EditOutlined,
  LinkOutlined,
  DeleteOutlined,
  InfoCircleOutlined,
  ExclamationCircleOutlined,
} from '@ant-design/icons-vue'
import { usePagination } from 'vue-request'
import { enableOrDisableByList } from '@/utils/typeDataText'
import { filePrefix } from '@/utils/file'
import { PAGE_SIZE_DEFAULT, PermissionKeysEnum } from '@/utils/constants'
import { hasPermi } from '@/utils/auth'
import {
  getClassroomPageListApi,
  deleteClassroomApi,
  syncClassroomApi,
} from '@/api/organizational/classroom/classroom'
import {
  ClassroomPageListReq,
  Classroom,
} from '@/api/organizational/classroom/classroom.d'
import PageWithSearch from '@/components/PageWithSearch/index.vue'
import AddOrUpdateModal from './AddOrUpdate.vue'
import ClassroomItem from './components/ClassroomItem/index.vue'
import ClassroomDetail from './Detail.vue'

const userTypeOptions = ref<SelectProps['options']>(enableOrDisableByList)

const addOrUpdateModalOpen = ref(false)

const editUserModalOpen = ref(false)

const relateUserRoleModalOpen = ref(false)

const classroomDetailModalOpen = ref(false)

const curentRow = ref<Classroom | undefined>(undefined)

const searchForm = reactive<
  Pick<ClassroomPageListReq, 'roomName' | 'roomStatus'>
>({
  roomName: '',
  roomStatus: undefined,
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
    width: 80,
  },
  {
    title: '昵称',
    dataIndex: 'nickname',
    minWidth: 120,
  },
  {
    title: '手机号',
    dataIndex: 'phone',
    minWidth: 150,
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
                  curentRow.value = record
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
                  curentRow.value = record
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

const getClassroomPageList = async (params: ClassroomPageListReq) => {
  const { data: res } = await getClassroomPageListApi(params)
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
} = usePagination(getClassroomPageList)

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

console.log(tableData, columns, loading)

const getParams = (pageNum, pageSize): ClassroomPageListReq => {
  const params: ClassroomPageListReq = {
    pageSize,
    pageNum,
    roomName: searchForm.roomName,
    roomStatus: searchForm.roomStatus,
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
  searchForm.roomStatus = undefined
  searchForm.roomName = ''
  handleSearch()
}

const handleRoomNameBlur = () => handleSearch()

const handleRoomStatusChange = () => handleSearch()

// const handleTableChange: TableProps['onChange'] = (
//   page: TablePaginationConfig
// ) => {
//   const newPageNum = page?.current || 1
//   const newPageSize = page.pageSize || PAGE_SIZE_DEFAULT
//   getTableData(getParams(newPageNum, newPageSize))
// }

const handleShowSizeChange = (current: number, pageSize: number) => {
  const newPageNum = current || 1
  const newPageSize = pageSize || PAGE_SIZE_DEFAULT
  getTableData(getParams(newPageNum, newPageSize))
}

const handleAdd = () => {
  addOrUpdateModalOpen.value = true
  curentRow.value = undefined
}

const handleEdit = (row: Classroom) => {
  addOrUpdateModalOpen.value = true
  curentRow.value = row
}

const handleDelete = async (row: Classroom) => {
  curentRow.value = row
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
    await deleteClassroomApi({ id: curentRow.value?.id as number })
    message.success('删除成功')
    handleRefresh()
  } catch (error: any) {
    console.log(error)
  }
}

const hanldeAddOrUpdateOk = () =>
  curentRow.value ? handleRefresh() : handleSearch()

const openClassroomDetailModal = (item: Classroom) => {
  curentRow.value = item
  classroomDetailModalOpen.value = true
}

const handleSyncData = async () => {
  await new Promise((resolve, reject) => {
    Modal.confirm({
      title: '提示',
      icon: h(ExclamationCircleOutlined),
      content: '确认同步教室意向时间数据吗？',
      okType: 'danger',
      onOk: () => resolve('ok'),
      onCancel: () => reject(new Error('取消')),
    })
  })
  try {
    await syncClassroomApi()
    message.success('同步成功')
    handleReset()
  } catch (error) {
    console.log(error)
  }
}

onMounted(() => {
  handleReset()
})
</script>

<style lang="css" scoped></style>
