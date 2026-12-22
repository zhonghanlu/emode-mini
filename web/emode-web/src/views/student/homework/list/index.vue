<template>
  <PageWithSearch @reset="handleReset" @search="handleSearch">
    <template #search>
      <a-form layout="inline">
        <a-form-item label="课程名称">
          <a-input
            v-model:value="searchForm.courseName"
            placeholder="请输入课程名称"
            allowClear
            @blur="handleCourseNameBlur"
          />
        </a-form-item>
        <a-form-item label="试卷名称">
          <a-input
            v-model:value="searchForm.paperName"
            placeholder="请输入试卷名称"
            allowClear
            @blur="handlePaperNameBlur"
          />
        </a-form-item>
      </a-form>
    </template>

    <template #toobarLeft></template>

    <a-table
      :columns="columns"
      :row-key="(record) => record.id"
      :data-source="tableData"
      :pagination="pagination"
      :loading="loading"
      :scroll="{ x: '100%' }"
      @change="handleTableChange"
    ></a-table>

    <Performance
      v-model:open="openPerformance"
      :paper-id="curentRow?.paperId"
      :course-id="curentRow?.courseId"
    ></Performance>
  </PageWithSearch>
</template>

<script setup lang="ts">
import { reactive, ref, toRaw, computed, onMounted, h } from 'vue'
import type {
  TableProps,
  TablePaginationConfig,
  PaginationProps,
} from 'ant-design-vue'
import { Button } from 'ant-design-vue'
import { InfoCircleOutlined } from '@ant-design/icons-vue'
import { usePagination } from 'vue-request'
import { PAGE_SIZE_DEFAULT } from '@/utils/constants'
import { getHomeworkPageListApi } from '@/api/student/homework/homework'
import {
  Homework,
  HomeworkPageListReq,
} from '@/api/student/homework/homework.d'
import PageWithSearch from '@/components/PageWithSearch/index.vue'
import Performance from '@/views/student/homework/list/Performance.vue'

type SearchFormType = Partial<Omit<HomeworkPageListReq, 'pageNum' | 'pageSize'>>

const searchFormInitData: SearchFormType = {
  courseName: '',
  paperName: '',
}

const openPerformance = ref(false)

const curentRow = ref<Homework | undefined>(undefined)

const searchForm = reactive<SearchFormType>({
  ...searchFormInitData,
})

const getPageList = async (params: HomeworkPageListReq) => {
  const { data: res } = await getHomeworkPageListApi(params)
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

const tableData = computed(() => dataSource.value?.records || [])

const getParams = (pageNum, pageSize): HomeworkPageListReq => {
  const params: HomeworkPageListReq = {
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
      title: '课程名称',
      dataIndex: 'courseName',
    },
    {
      title: '作业名称',
      dataIndex: 'testPaperName',
    },
    {
      title: '操作',
      dataIndex: 'operation',
      fixed: 'right',
      customHeaderCell: () => {
        return {
          style: {
            width: '160px',
            minWidth: '160px',
            maxWidth: '160px',
          },
        }
      },
      customRender: ({ record }) => {
        return h('div', {}, [
          h(
            Button,
            {
              type: 'text',
              onClick: () => {
                curentRow.value = record
                openPerformance.value = true
              },
            },
            [h(InfoCircleOutlined), '完成情况']
          ),
        ])
      },
    },
  ].filter((item) => Boolean(item))
)

const handleSearch = () => getTableData(getParams(1, PAGE_SIZE_DEFAULT))

const handleReset = () => {
  Object.assign(searchForm, searchFormInitData)
  handleSearch()
}

const handleCourseNameBlur = () => handleSearch()

const handlePaperNameBlur = () => handleSearch()

const handleTableChange: TableProps['onChange'] = (
  page: TablePaginationConfig
) => {
  const newPageNum = page?.current || 1
  const newPageSize = page.pageSize || PAGE_SIZE_DEFAULT
  getTableData(getParams(newPageNum, newPageSize))
}

onMounted(() => {
  handleReset()
})
</script>

<style lang="css" scoped></style>
