<template>
  <PageWithSearch @reset="handleReset" @search="handleSearch">
    <template #search>
      <a-form layout="inline">
        <a-form-item label="教师姓名">
          <a-input
            v-model:value="searchForm.teaName"
            placeholder="请输入教师姓名"
            allowClear
            @blur="handleTeaNameBlur"
          />
        </a-form-item>
        <a-form-item label="手机号码">
          <a-input
            v-model:value="searchForm.teaPhone"
            placeholder="请输入手机号码"
            allowClear
            @blur="handleTeaPhoneBlur"
          />
        </a-form-item>
      </a-form>
    </template>

    <template #toobarLeft>
      <a-button
        v-hasPermi="[PermissionKeysEnum.ORG_TEACHER_ADD]"
        type="primary"
        class="mr-15"
        @click="handleAdd"
      >
        <PlusOutlined />
        <span>新增</span>
      </a-button>
      <a-button
        v-hasPermi="[PermissionKeysEnum.ORG_TEACHER_SYNC_INTENTION]"
        type="primary"
        @click="handleSyncData"
      >
        <span>同步教师意向时间</span>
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
      :teacherId="curentRow?.id"
      @ok="hanldeAddOrUpdateOk"
    />
    <DetailModal v-model:open="detilModalOpen" :teacherId="curentRow?.id" />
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
  getTeacherPageListApi,
  deleteTeacherApi,
  syncTeacherApi,
} from '@/api/organizational/teacher/teacher'
import {
  TeacherPageListReq,
  Teacher,
} from '@/api/organizational/teacher/teacher.d'
import PageWithSearch from '@/components/PageWithSearch/index.vue'
import AddOrUpdateModal from '@/views/organizational/teacher/AddOrUpdate.vue'
import DetailModal from '@/views/organizational/teacher/Detail.vue'
import { getSexText } from '@/utils/typeDataText'

type SearchFormType = Partial<Pick<TeacherPageListReq, 'teaName' | 'teaPhone'>>

const searchFormInitData: SearchFormType = {
  teaName: '',
  teaPhone: '',
}

const addOrUpdateModalOpen = ref(false)

const detilModalOpen = ref(false)

const curentRow = ref<Teacher | undefined>(undefined)

const searchForm = reactive<SearchFormType>({
  ...searchFormInitData,
})

const getPageList = async (params: TeacherPageListReq) => {
  const { data: res } = await getTeacherPageListApi(params)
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

const getParams = (pageNum, pageSize): TeacherPageListReq => {
  const params: TeacherPageListReq = {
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
    await deleteTeacherApi({ id: curentRow.value?.id as number })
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
      title: '教师头像',
      dataIndex: 'teaAvatarUrl',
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
      title: '教师姓名',
      dataIndex: 'teaName',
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
      title: '性别',
      dataIndex: 'sex',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '100px',
            width: '100px',
            maxWidth: '100px',
          },
        }
      },
      customRender: ({ record }) => getSexText(record?.sex),
    },
    {
      title: '手机号码',
      dataIndex: 'teaPhone',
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
      title: '邮箱',
      dataIndex: 'teaEmail',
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
      title: '归属结构',
      dataIndex: 'teaOrgName',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '150px',
            width: '150px',
            maxWidth: '150px',
          },
        }
      },
    },
    hasPermiOr([
      PermissionKeysEnum.ORG_TEACHER_DETAIL,
      PermissionKeysEnum.ORG_TEACHER_EDIT,
      PermissionKeysEnum.ORG_TEACHER_REMOVE,
    ])
      ? {
          title: '操作',
          dataIndex: 'operation',
          fixed: 'right',
          customHeaderCell: () => {
            return {
              style: {
                width: '280px',
                minWidth: '280px',
                maxWidth: '280px',
              },
            }
          },
          customRender: ({ record }) => {
            return h('div', {}, [
              hasPermi(PermissionKeysEnum.ORG_TEACHER_DETAIL)
                ? h(
                    Button,
                    {
                      type: 'text',
                      onClick: () => {
                        curentRow.value = record
                        detilModalOpen.value = true
                      },
                    },
                    [h(InfoCircleOutlined), '详情']
                  )
                : '',
              hasPermi(PermissionKeysEnum.ORG_TEACHER_EDIT)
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
              hasPermi(PermissionKeysEnum.ORG_TEACHER_REMOVE)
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

const handleSyncData = async () => {
  await new Promise((resolve, reject) => {
    Modal.confirm({
      title: '提示',
      icon: h(ExclamationCircleOutlined),
      content: '确认同步教师意向时间数据吗？',
      okType: 'danger',
      onOk: () => resolve('ok'),
      onCancel: () => reject(new Error('取消')),
    })
  })
  try {
    await syncTeacherApi()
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
