<template>
  <PageWithSearch @reset="handleReset" @search="handleSearch">
    <template #search>
      <a-form layout="inline">
        <a-form-item label="时间范围">
          <a-range-picker
            v-model:value="searchForm.datetime"
            placeholder="请选择课程类型"
            format="YYYY-MM-DD HH:mm:ss"
            @change="handleDatetimeChange"
          ></a-range-picker>
        </a-form-item>
        <a-form-item label="课程类型">
          <a-select
            v-model:value="searchForm.courseType"
            placeholder="请选择课程类型"
            allowClear
            :options="courseTypeList"
            @change="handleCourseTypeChange"
          ></a-select>
        </a-form-item>
      </a-form>
    </template>

    <template #toobarLeft>
      <div class="count-box mb-16">
        <div class="count-item class-hour-count-sum">
          <div class="count-name">总课时数</div>
          <div class="count-botom">
            <div class="count-icon">
              <BarChartOutlined />
            </div>
            <div class="count-number">
              <span>{{ dataTotal.classHourCountSum }}</span>
            </div>
          </div>
        </div>
        <div class="count-item class-hour-count-consume">
          <div class="count-name">消耗课时数</div>
          <div class="count-botom">
            <div class="count-icon">
              <BarChartOutlined />
            </div>
            <div class="count-number">
              <span>{{ dataTotal.classHourCountConsume }}</span>
            </div>
          </div>
        </div>
        <div class="count-item class-hour-count-unexpensed">
          <div class="count-name">未消耗课时数</div>
          <div class="count-botom">
            <div class="count-icon">
              <BarChartOutlined />
            </div>
            <div class="count-number">
              <span>{{ dataTotal.classHourCountUnexpensed }}</span>
            </div>
          </div>
        </div>
      </div>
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
  </PageWithSearch>
</template>

<script setup lang="ts">
import { reactive, ref, computed, onMounted } from 'vue'
import type {
  TableProps,
  TablePaginationConfig,
  PaginationProps,
} from 'ant-design-vue'
import { BarChartOutlined } from '@ant-design/icons-vue'
import { usePagination } from 'vue-request'
import { PAGE_SIZE_DEFAULT } from '@/utils/constants'
import { courseTypeList, getCourseTypeByText } from '@/utils/typeDataText'
import { getClassroomPageListApi } from '@/api/operation/report/report'
import {
  ReportClassHourPageReq,
  ReportClassHourTotal,
} from '@/api/operation/report/report.d'
import dayjs from 'dayjs'
import { formatPrice } from '@/utils/util'

import PageWithSearch from '@/components/PageWithSearch/index.vue'

type SearchFormType = Partial<
  Omit<ReportClassHourPageReq, 'pageNum' | 'pageSize'>
> & {
  datetime: dayjs.Dayjs[]
}

const searchFormInitData: SearchFormType = {
  courseType: undefined,
  teacherId: 0,
  datetime: [
    dayjs(dayjs().add(-30, 'day').format('YYYY-MM-DD 00:00:00')),
    dayjs(dayjs().format('YYYY-MM-DD 23:59:59')),
  ],
}

const searchForm = reactive<SearchFormType>({
  ...searchFormInitData,
})

const dataTotal = ref<ReportClassHourTotal>({
  classHourCountSum: 0,
  classHourCountConsume: 0,
  classHourCountUnexpensed: 0,
})

const getPageList = async (params: ReportClassHourPageReq) => {
  const { data: res } = await getClassroomPageListApi(params)
  const { data } = res
  dataTotal.value = {
    classHourCountSum: formatPrice(data.classHourCountSum || 0),
    classHourCountConsume: formatPrice(data.classHourCountConsume || 0),
    classHourCountUnexpensed: formatPrice(data.classHourCountUnexpensed || 0),
  }
  return Promise.resolve(data.page)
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

const getParams = (pageNum, pageSize): ReportClassHourPageReq => {
  const [startTime, endTime] = searchForm.datetime
  const params: ReportClassHourPageReq = {
    pageSize,
    pageNum,
    startTime: startTime.format('YYYY-MM-DD HH:mm:ss'),
    endTime: endTime.format('YYYY-MM-DD HH:mm:ss'),
  }
  if (searchForm.teacherId) {
    params.teacherId = searchForm.teacherId
  }
  if (searchForm.courseType) {
    params.courseType = searchForm.courseType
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
      title: '学生名称',
      dataIndex: 'stuName',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '200px',
            width: '200px',
            maxWidth: '200px',
          },
        }
      },
    },
    {
      title: '课程类型',
      dataIndex: 'courseType',
      customRender: ({ record }) => getCourseTypeByText(record.courseType),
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
      title: '课时',
      dataIndex: 'classHour',
      customRender: ({ record }) => formatPrice(record.classHour),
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
      title: '课时处理方式',
      dataIndex: 'classHourHandler',
      customRender: ({ record }) => record.classHourHandler,
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '120px',
          },
        }
      },
    },
  ].filter((item) => Boolean(item))
)

const handleSearch = () => getTableData(getParams(1, PAGE_SIZE_DEFAULT))

const handleReset = () => {
  Object.assign(searchForm, searchFormInitData)
  handleSearch()
}

const handleCourseTypeChange = () => handleSearch()

const handleDatetimeChange = () => handleSearch()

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

<style lang="css" scoped>
.count-box {
  display: flex;
  column-gap: 100px;

  .count-item {
    flex: 1;
    flex-shrink: 0;
    border-radius: 16px;
    padding: 16px;
    box-sizing: border-box;
    color: #fff;
  }

  .count-name {
    margin-bottom: 16px;
    font-size: 20px;
  }

  .count-botom {
    display: flex;
    align-items: center;
    justify-content: space-between;
    font-size: 20px;
  }

  .class-hour-count-sum {
    background: #1677ff;
  }

  .class-hour-count-consume {
    background: #ff4d4f;
  }

  .class-hour-count-unexpensed {
    background: #52c41a;
  }
}

::v-deep(.app-tootbar .app-tootbar-left) {
  flex: 1;
}
</style>
