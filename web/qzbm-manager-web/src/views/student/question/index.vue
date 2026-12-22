<template>
  <PageWithSearch @reset="handleReset" @search="handleSearch">
    <template #search>
      <a-form layout="inline">
        <a-form-item label="分类">
          <a-tree-select
            v-model:value="searchForm.categoryId"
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
        <a-form-item label="标签">
          <a-select
            v-model:value="searchForm.labelIdList"
            :options="labelData"
            :fieldNames="{
              label: 'labelName',
              value: 'id',
            }"
            placeholder="请选择标签"
            allowClear
            @change="handleLabelChange"
          />
        </a-form-item>
        <a-form-item label="问题类型">
          <a-select
            v-model:value="searchForm.problemType"
            :options="problemTypeList"
            placeholder="请选择问题类型"
            allowClear
            @change="handleProblemTypeChange"
          />
        </a-form-item>
        <a-form-item label="问题编号">
          <a-input
            v-model:value="searchForm.problemNo"
            placeholder="请输入问题编号"
            allowClear
            @blur="handleProblemNo"
          />
        </a-form-item>
        <a-form-item label="问题">
          <a-input
            v-model:value="searchForm.problemDescription"
            placeholder="请输入问题"
            allowClear
            @blur="handleProblemDescriptionBlur"
          />
        </a-form-item>
      </a-form>
    </template>

    <template #toobarLeft>
      <a-button
        v-hasPermi="[PermissionKeysEnum.BMOJ_QUESTION_ADD]"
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
      :question-id="curentRow?.id"
      :operationType="questionOperationType"
      @ok="hanldeAddOrUpdateOk"
    />

    <ExplainModal
      v-model:open="explainModalOpen"
      :question-id="curentRow?.id"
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
import { Button, Modal, message, Switch, Tooltip } from 'ant-design-vue'
import {
  PlusOutlined,
  EditOutlined,
  DeleteOutlined,
  ExclamationCircleOutlined,
} from '@ant-design/icons-vue'
import { usePagination } from 'vue-request'
import { PAGE_SIZE_DEFAULT, PermissionKeysEnum } from '@/utils/constants'
import { hasPermi, hasPermiOr } from '@/utils/auth'
import {
  getQuestionPageListApi,
  deleteQuestionApi,
  updateQuestionStatusApi,
} from '@/api/student/question/question'
import {
  QuestionPageListReq,
  Question,
  ProblemTypeEnum,
} from '@/api/student/question/question.d'
import { getCategoryTreeApi } from '@/api/student/category/category'
import { Category } from '@/api/student/category/category.d'
import { getLabelPageListApi } from '@/api/student/label/label'
import { Label } from '@/api/student/label/label.d'
import {
  problemTypeList,
  getProblemTypeByText,
  getYesOrNoList,
} from '@/utils/typeDataText'
import { YesOrNoEnum } from '@/api/types.d'
import { labelTags } from '@/utils/label'

import PageWithSearch from '@/components/PageWithSearch/index.vue'
import AddOrUpdateModal, {
  OperationTypeEnum,
} from '@/views/student/question/AddOrUpdate.vue'
import ExplainModal from '@/views/student/question/ExplainModal.vue'

type SearchFormType = Partial<Omit<QuestionPageListReq, 'pageNum' | 'pageSize'>>

const searchFormInitData: SearchFormType = {
  problemStatus: undefined,
  categoryId: undefined,
  labelIdList: [],
  problemType: undefined,
  problemDescription: '',
  problemNo: undefined,
}

const addOrUpdateModalOpen = ref(false)

const explainModalOpen = ref(false)

const questionOperationType = ref(OperationTypeEnum.ADD)

const curentRow = ref<Question | undefined>(undefined)

const categoryTreeData = ref<Category | null>()

const labelData = ref<Label[]>([])

const statusList = ref(getYesOrNoList('启用', '关闭'))
console.log(statusList)

const searchForm = reactive<SearchFormType>({
  ...searchFormInitData,
})

const getPageList = async (params: QuestionPageListReq) => {
  const { data: res } = await getQuestionPageListApi(params)
  const { data } = res
  return Promise.resolve(data)
}

const getCategoryTree = async () => {
  const { data: res } = await getCategoryTreeApi()
  const { data } = res
  categoryTreeData.value = data
}

const getLabelData = async () => {
  const { data: res } = await getLabelPageListApi({
    pageNum: 1,
    pageSize: 100,
    categoryId: searchForm.categoryId,
  })
  const { data } = res
  labelData.value = data.records || []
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

const getParams = (pageNum, pageSize): QuestionPageListReq => {
  const params: QuestionPageListReq = {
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
    await deleteQuestionApi({ id: curentRow.value?.id as number })
    message.success('删除成功')
    handleRefresh()
  } catch (error: any) {
    console.log(error)
  }
}

const handleUpdateStatus = async (val: YesOrNoEnum) => {
  try {
    await new Promise((resolve, reject) => {
      Modal.confirm({
        title: '提示',
        icon: h(ExclamationCircleOutlined),
        content: `确认${val === YesOrNoEnum.YES ? '开启' : '关闭'}当前数据吗？`,
        okType: 'danger',
        onOk: () => resolve('ok'),
        onCancel: () => reject(new Error('取消')),
      })
    })
    await updateQuestionStatusApi({
      id: curentRow.value?.id as number,
      status: val,
    })
    message.success('操作成功')
  } catch (error: any) {
    console.log(error)
  } finally {
    handleRefresh()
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
      title: '题号',
      dataIndex: 'problemNo',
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
      title: '问题类型',
      dataIndex: 'problemType',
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
        return getProblemTypeByText(record.problemType)
      },
    },
    {
      title: '问题描述',
      dataIndex: 'problemDescription',
      customHeaderCell: () => {
        return {
          style: {
            width: '400px',
            minWidth: '400px',
            maxWidth: '400px',
          },
        }
      },
      customRender({ record }) {
        return h(
          Tooltip,
          {
            title: record.problemDescription,
          },
          [
            h(
              'div',
              {
                class: 'ellipsis-text',
              },
              record.problemDescription
            ),
          ]
        )
      },
    },
    {
      title: '分数',
      dataIndex: 'problemScore',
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
      title: '等级',
      dataIndex: 'problemLevel',
      customHeaderCell: () => {
        return {
          style: {
            width: '80px',
            minWidth: '80px',
            maxWidth: '80px',
          },
        }
      },
      customRender: ({ record }) => {
        return `${record.problemLevel}级`
      },
    },
    {
      title: '分类',
      dataIndex: 'problemCategory',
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
      title: '标签名称',
      dataIndex: 'labelList',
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
        const labels = (record.labelList || []).map((item) => item.labelName)
        return h(
          Tooltip,
          {
            title: labels.join(','),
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
              labelTags(labels)
            ),
          ]
        )
      },
    },
    {
      title: '状态',
      dataIndex: 'problemStatus',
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
        return h(Switch, {
          checked: record.problemStatus === YesOrNoEnum.YES,
          checkedChildren: '开启',
          unCheckedChildren: '关闭',
          onChange: async (val) => {
            curentRow.value = record
            await handleUpdateStatus(val ? YesOrNoEnum.YES : YesOrNoEnum.NO)
          },
        })
      },
    },
    {
      title: '提交量',
      dataIndex: 'problemSubNum',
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
      title: 'ac量',
      dataIndex: 'problemAcNum',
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
      title: 'ac率',
      dataIndex: 'problemAcRate',
      customHeaderCell: () => {
        return {
          style: {
            width: '90px',
            minWidth: '90px',
            maxWidth: '90px',
          },
        }
      },
      customRender: ({ record }) => {
        if (!record.problemSubNum) {
          return '0%'
        }
        return `${(
          ((record.problemAcNum || 0) * 100) /
          record.problemSubNum
        ).toFixed(2)}%`
      },
    },
    hasPermiOr([
      PermissionKeysEnum.BMOJ_QUESTION_EDIT,
      PermissionKeysEnum.BMOJ_QUESTION_REMOVE,
      PermissionKeysEnum.BMOJ_QUESTION_ANSWER,
      PermissionKeysEnum.BMOJ_QUESTION_EXPLAIN,
    ])
      ? {
          title: '操作',
          dataIndex: 'operation',
          fixed: 'right',
          customHeaderCell: () => {
            return {
              style: {
                width: '240px',
                minWidth: '240px',
                maxWidth: '240px',
              },
            }
          },
          customRender: ({ record }) => {
            return h('div', {}, [
              hasPermi(PermissionKeysEnum.BMOJ_QUESTION_ANSWER)
                ? h(
                    Button,
                    {
                      type: 'text',
                      onClick: () => {
                        curentRow.value = record
                        addOrUpdateModalOpen.value = true
                        questionOperationType.value =
                          record.problemType === ProblemTypeEnum.OPERATION
                            ? OperationTypeEnum.OPERATION
                            : OperationTypeEnum.ANSWER
                      },
                    },
                    [
                      h(EditOutlined),
                      record.problemType === ProblemTypeEnum.OPERATION
                        ? '测试用例'
                        : '答案&选项',
                    ]
                  )
                : '',
              hasPermi(PermissionKeysEnum.BMOJ_QUESTION_EXPLAIN)
                ? h(
                    Button,
                    {
                      type: 'text',
                      onClick: () => {
                        curentRow.value = record
                        explainModalOpen.value = true
                      },
                    },
                    [h(EditOutlined), '题解']
                  )
                : '',
              hasPermi(PermissionKeysEnum.BMOJ_QUESTION_EDIT)
                ? h(
                    Button,
                    {
                      type: 'text',
                      onClick: () => {
                        curentRow.value = record
                        addOrUpdateModalOpen.value = true
                        questionOperationType.value = OperationTypeEnum.EDIT
                      },
                    },
                    [h(EditOutlined), '修改']
                  )
                : '',
              hasPermi(PermissionKeysEnum.BMOJ_QUESTION_REMOVE)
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

const handleProblemDescriptionBlur = () => handleSearch()

const handleProblemNo = () => handleSearch()

const handleCategoryChange = () => {
  searchForm.labelIdList = undefined
  getLabelData()
  handleSearch()
}

const handleLabelChange = () => handleSearch()

const handleProblemTypeChange = () => handleSearch()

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
  questionOperationType.value = OperationTypeEnum.ADD
}

const hanldeAddOrUpdateOk = () =>
  curentRow.value ? handleRefresh() : handleSearch()

onMounted(() => {
  getLabelData()
  getCategoryTree()
  handleReset()
})
</script>

<style lang="css" scoped></style>
