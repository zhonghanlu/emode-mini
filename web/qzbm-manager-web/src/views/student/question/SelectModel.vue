<template>
  <a-modal
    v-model:open="isOpen"
    title="选择问题"
    :maskClosable="false"
    width="90%"
    @ok="handleOk"
    @cancel="handleCancel"
  >
    <div>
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

        <a-table
          :columns="columns"
          :row-key="(record) => record.id"
          :data-source="tableData"
          :pagination="pagination"
          :loading="loading"
          :scroll="{ x: '100%' }"
          :row-selection="rowSelection"
          @change="handleTableChange"
        ></a-table>
      </PageWithSearch>
    </div>
  </a-modal>
</template>
<script setup lang="ts">
import { reactive, ref, toRaw, computed, onMounted, unref, watch, h } from 'vue'
import {
  type TableProps,
  type TablePaginationConfig,
  type PaginationProps,
  Tooltip,
} from 'ant-design-vue'
import {
  getQuestionPageListApi,
  getQuestionDetailApi,
} from '@/api/student/question/question'
import {
  QuestionPageListReq,
  Question,
  ProblemTypeEnum,
} from '@/api/student/question/question.d'
import { usePagination } from 'vue-request'
import { PAGE_SIZE_DEFAULT } from '@/utils/constants'
import { getCategoryTreeApi } from '@/api/student/category/category'
import { Category } from '@/api/student/category/category.d'
import { getLabelPageListApi } from '@/api/student/label/label'
import { Label } from '@/api/student/label/label.d'
import { problemTypeList, getProblemTypeByText } from '@/utils/typeDataText'
import { YesOrNoEnum } from '@/api/types.d'
import PageWithSearch from '@/components/PageWithSearch/index.vue'

enum EmitsEnum {
  UPDATE_OPEN = 'update:open',
  OK = 'customOk',
}

interface EmitsType {
  (e: EmitsEnum.UPDATE_OPEN, open: boolean): void
  (
    e: EmitsEnum.OK,
    selectedRowKeys: number[],
    selectedRows: Question[],
    single: boolean
  ): void
}

interface PropsType {
  open: boolean
  problemType?: ProblemTypeEnum
  selectedKeys: number[]
  single?: boolean
}

const isOpen = ref(false)

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  problemType: undefined,
  single: false,
})
const emits = defineEmits<EmitsType>()

console.log(props)

const selectedRows = ref<Question[]>([])
const selectedRowKeys = ref<number[]>([])

const handleCancel = () => {
  isOpen.value = false
  emits(EmitsEnum.UPDATE_OPEN, isOpen.value)
}

const handleOk = async () => {
  emits(EmitsEnum.OK, unref(selectedRowKeys), unref(selectedRows), props.single)
  handleCancel()
}

type SearchFormType = Partial<Omit<QuestionPageListReq, 'pageNum' | 'pageSize'>>

const searchFormInitData: SearchFormType = {
  problemStatus: undefined,
  categoryId: undefined,
  labelIdList: [],
  problemType: undefined,
  problemDescription: '',
}

const categoryTreeData = ref<Category | null>()

const labelData = ref<Label[]>([])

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
  })
  const { data } = res
  labelData.value = data.records || []
}

watch([() => props.open], async () => {
  isOpen.value = props.open

  if (props.open) {
    if (props.single) {
      selectedRowKeys.value = []
    }
    getCategoryTree()
    getLabelData()
  }
})
watch(
  [() => props.selectedKeys],
  () => {
    if (props.single) {
      selectedRowKeys.value = []
    } else {
      selectedRowKeys.value = props.selectedKeys
    }
  },
  {
    immediate: true,
    deep: true,
  }
)

const rowSelection = computed(() => {
  return {
    selectedRowKeys,
    onSelect: async (record: Question, selected: boolean) => {
      console.log(record, selected)
      if (props.single) {
        selectedRows.value = []
        selectedRowKeys.value = []
        if (selected) {
          const res = await getQuestionDetailApi({
            id: record.id,
          })
          selectedRows.value = [res.data.data]
          selectedRowKeys.value = [record.id]
        }
      } else {
        const arr = selectedRows.value.filter((item) => item.id !== record.id)
        const arrKeys = selectedRowKeys.value.filter(
          (item) => item !== record.id
        )
        if (selected) {
          const res = await getQuestionDetailApi({
            id: record.id,
          })
          arr.push(res.data.data)
          arrKeys.push(record.id)
        }
        selectedRows.value = arr
        selectedRowKeys.value = arrKeys
      }

      console.log('rowSelection onSelect')
      console.log(selectedRows.value)
      console.log(selectedRowKeys.value)
    },
    onSelectAll: (selected: boolean, rows: Question[], changes: Question[]) => {
      console.log(selected, selectedRows, changes)
      if (selected) {
        selectedRows.value = [...selectedRows.value, ...changes]
        selectedRowKeys.value = [
          ...selectedRowKeys.value,
          ...changes.map((item) => item.id),
        ]
      } else {
        selectedRows.value = selectedRows.value.filter(
          (item) => !changes.some((citem) => item.id === citem.id)
        )
        selectedRowKeys.value = selectedRowKeys.value.filter(
          (item) => !changes.some((citem) => item === citem.id)
        )
      }
    },
    hideDefaultSelections: true,
    hideSelectAll: true,
  }
})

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
                style: {
                  width: '550px',
                },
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
            width: '60px',
            minWidth: '60px',
            maxWidth: '60px',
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
            width: '60px',
            minWidth: '60px',
            maxWidth: '60px',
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
            width: '100px',
            minWidth: '100px',
            maxWidth: '100px',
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
            width: '100px',
            minWidth: '100px',
            maxWidth: '100px',
          },
        }
      },
      customRender({ record }) {
        const msg = (record.labelList || []).map((item) => item.labelName)
        return h(
          Tooltip,
          {
            title: msg,
          },
          [
            h(
              'div',
              {
                class: 'ellipsis-text',
                style: {
                  width: '100px',
                },
              },
              msg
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
            width: '100px',
            minWidth: '100px',
            maxWidth: '100px',
          },
        }
      },
      customRender: ({ record }) => {
        return record.problemStatus === YesOrNoEnum.YES ? '开启' : '关闭'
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
  ].filter((item) => Boolean(item))
)

const handleSearch = () => getTableData(getParams(1, PAGE_SIZE_DEFAULT))

const handleReset = () => {
  Object.assign(searchForm, searchFormInitData)
  handleSearch()
}

const handleProblemDescriptionBlur = () => handleSearch()

const handleCategoryChange = () => handleSearch()

const handleLabelChange = () => handleSearch()

const handleProblemTypeChange = () => handleSearch()

const handleTableChange: TableProps['onChange'] = (
  page: TablePaginationConfig
) => {
  const newPageNum = page?.current || 1
  const newPageSize = page.pageSize || PAGE_SIZE_DEFAULT
  getTableData(getParams(newPageNum, newPageSize))
}

onMounted(() => {
  getLabelData()
  getCategoryTree()
  handleReset()
})
</script>

<style lang="scss" scoped>
.ant-input-number {
  width: 100%;
}

::v-deep .ant-tree {
  border: 1px solid var(--tags-item-border, #d8dce5);
  border-radius: 8px;
  padding: 15px 15px 15px 5px;
}

.test-case-label {
  height: 32px;
  line-height: 32px;
  text-align: right;
}

.test-case-value {
  min-height: 32px;
  line-height: 32px;
}
</style>
