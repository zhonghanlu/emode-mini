<template>
  <PageWithSearch @reset="handleReset" @search="handleSearch">
    <template #search>
      <a-form layout="inline">
        <a-form-item label="试卷名称">
          <a-input
            v-model:value="searchForm.testPaperName"
            placeholder="请输入试卷名称"
            allowClear
            @blur="handleTestPaperNameBlur"
          />
        </a-form-item>
        <a-form-item label="分类">
          <a-tree-select
            v-model:value="searchForm.tpCategoryId"
            :tree-data="categoryTreeData"
            :fieldNames="{
              label: 'categoryName',
              value: 'id',
              children: 'children',
            }"
            placeholder="请选择分类"
            tree-default-expand-all
            allowClear
            @change="handleCategoryChange"
          />
        </a-form-item>
        <a-form-item label="判定类型">
          <a-select
            v-model:value="searchForm.tpType"
            :options="paperTpTypeList"
            placeholder="请判定类型"
            allowClear
            @change="handleTpTypeChange"
          />
        </a-form-item>
      </a-form>
    </template>

    <template #toobarLeft>
      <a-button
        v-hasPermi="[PermissionKeysEnum.BMOJ_PAPER_ADD]"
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
      :paper-id="curentRow?.id"
      @ok="hanldeAddOrUpdateOk"
    />
    <DetailModal
      v-model:open="detailModalOpen"
      :paper-id="curentRow?.id"
      @del="handleModalDel"
      @add="handleModalAdd"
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
import { Button, Modal, Tooltip, message } from 'ant-design-vue'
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
import { getPaperTpTypeByText, paperTpTypeList } from '@/utils/typeDataText'
import { filePrefix } from '@/utils/file'
import { getPaperPageListApi, deletePaperApi } from '@/api/student/paper/paper'
import { PaperPageListReq, PagePaper } from '@/api/student/paper/paper.d'
import { getCategoryTreeApi } from '@/api/student/category/category'
import { labelTags } from '@/utils/label'

import PageWithSearch from '@/components/PageWithSearch/index.vue'
import AddOrUpdateModal from '@/views/student/paper/AddOrUpdate.vue'
import DetailModal from '@/views/student/paper/Detail.vue'

type SearchFormType = Partial<Omit<PaperPageListReq, 'pageNum' | 'pageSize'>>

const searchFormInitData: SearchFormType = {
  tpCategoryId: undefined,
  testPaperName: '',
  tpType: undefined,
}

const addOrUpdateModalOpen = ref(false)

const detailModalOpen = ref(false)

const curentRow = ref<PagePaper | undefined>(undefined)

const categoryTreeData = ref<any>([])

const searchForm = reactive<SearchFormType>({
  ...searchFormInitData,
})

const getPageList = async (params: PaperPageListReq) => {
  const { data: res } = await getPaperPageListApi(params)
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

const getCategoryTree = async () => {
  const { data: res } = await getCategoryTreeApi()
  const { data } = res
  categoryTreeData.value = data
}

const tableData = computed(() => dataSource.value?.records || [])

const getParams = (pageNum, pageSize): PaperPageListReq => {
  const params: PaperPageListReq = {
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
    await deletePaperApi({ id: curentRow.value?.id as number })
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
      title: '试卷封面',
      dataIndex: 'picUrl',
      customRender: ({ text }) =>
        text
          ? h(
              'img',
              {
                src: `${filePrefix}${text}`,
                style: { height: '35px', width: '70px' },
              },
              ''
            )
          : undefined,
    },
    {
      title: '试卷名称',
      dataIndex: 'testPaperName',
    },
    {
      title: '分数',
      dataIndex: 'tpScore',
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
      title: '分类',
      dataIndex: 'tpCategoryName',
      customHeaderCell: () => {
        return {
          style: {
            width: '120px',
            minWidth: '120px',
            maxWidth: '120px',
          },
        }
      },
    },
    {
      title: '标签',
      dataIndex: 'tpLabelName',
      customHeaderCell: () => {
        return {
          style: {
            width: '120px',
            minWidth: '120px',
            maxWidth: '120px',
          },
        }
      },
      customRender: ({ record }) => {
        const lables = record.tpLabelName.split(',')

        return h(
          Tooltip,
          {
            title: record.tpLabelName,
          },
          [
            h(
              'div',
              {
                class: 'ellipsis-text',
                style: {
                  width: '120px',
                },
              },
              labelTags(lables)
            ),
          ]
        )
      },
    },
    {
      title: '判定类型',
      dataIndex: 'tpType',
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
        return getPaperTpTypeByText(record.tpType)
      },
    },
    hasPermiOr([
      PermissionKeysEnum.BMOJ_PAPER_EDIT,
      PermissionKeysEnum.BMOJ_PAPER_REMOVE,
      PermissionKeysEnum.BMOJ_PAPER_DETAIL,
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
              hasPermi(PermissionKeysEnum.BMOJ_PAPER_EDIT)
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
              hasPermi(PermissionKeysEnum.BMOJ_PAPER_DETAIL)
                ? h(
                    Button,
                    {
                      type: 'text',
                      onClick: () => {
                        curentRow.value = record
                        detailModalOpen.value = true
                      },
                    },
                    [h(InfoCircleOutlined), '详情']
                  )
                : '',
              hasPermi(PermissionKeysEnum.BMOJ_PAPER_REMOVE)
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

const handleTestPaperNameBlur = () => handleSearch()

const handleCategoryChange = () => handleSearch()

const handleTpTypeChange = () => handleSearch()

const handleModalDel = () => handleRefresh()

const handleModalAdd = () => handleRefresh()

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
  getCategoryTree()
  handleReset()
})
</script>

<style lang="css" scoped></style>
