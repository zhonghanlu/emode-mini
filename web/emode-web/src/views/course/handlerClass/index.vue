<template>
  <PageWithSearch @reset="handleReset" @search="handleSearch">
    <template #search>
      <a-form layout="inline">
        <a-form-item label="学生姓名">
          <a-input
            v-model:value="searchForm.stuName"
            placeholder="请输入学生姓名"
            allowClear
            @blur="handleStuNameBlur"
          />
        </a-form-item>
        <a-form-item label="意向时间">
          <a-select
            v-model:value="searchForm.intentionCurTime"
            placeholder="请选择意向时间"
            allowClear
            :options="intentionTimeList"
            @blur="handleIntentionCurTimeChange"
          />
        </a-form-item>
        <a-form-item label="课程类型">
          <a-select
            v-model:value="searchForm.curType"
            placeholder="请选择课程类型"
            allowClear
            :options="courseTypeList"
            @blur="handleCurTypeChange"
          />
        </a-form-item>
        <a-form-item label="时效类型">
          <a-select
            v-model:value="searchForm.productType"
            placeholder="请选择时效类型"
            allowClear
            :options="classGradeTypeList"
            @blur="handleProductTypeChange"
          />
        </a-form-item>
        <a-form-item label="分班状态">
          <a-select
            v-model:value="searchForm.handlerClassStatus"
            placeholder="请选择分班状态"
            allowClear
            :options="handlerClassStatusList"
            @blur="handleClassStatusChange"
          />
        </a-form-item>
      </a-form>
    </template>

    <template #toobarLeft>
      <a-button
        v-hasPermi="[PermissionKeysEnum.COURSE_HANDLER_CLASS_PLACEMENT]"
        type="primary"
        @click="handlePlacementClass"
      >
        <span>一键分班</span>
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

    <PlacementClassModal
      v-model:open="placementClassModalOpen"
      @emit-ok="hanldePlacementClassOk"
    />
    <PlacementConfirmedClassModal
      v-model:open="placementConfirmedClassModalOpen"
      :placementClassData="placementClassData"
      @emit-ok="hanldePlacementConfirmedClassOk"
    />
    <DetailModal
      v-model:open="detailModalOpen"
      :handler-class-id="curentRow?.id"
    ></DetailModal>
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
import { PAGE_SIZE_DEFAULT, PermissionKeysEnum } from '@/utils/constants'
import { hasPermi, hasPermiOr } from '@/utils/auth'
import {
  intentionTimeList,
  getIntentionTimeByText,
  handlerClassStatusList,
  getHandlerClassStatusByText,
  courseTypeList,
  getCourseTypeByText,
  classGradeTypeList,
  getClassGradeTypeByText,
} from '@/utils/typeDataText'
import { getHandlerClassPageListApi } from '@/api/course/handlerClass/handlerClass'
import {
  HandlerClassPageListReq,
  HandlerClass,
  PlacementClassRes,
} from '@/api/course/handlerClass/handlerClass.d'
import PageWithSearch from '@/components/PageWithSearch/index.vue'
import PlacementClassModal from '@/views/course/handlerClass/PlacementClass.vue'
import PlacementConfirmedClassModal from '@/views/course/handlerClass/PlacementConfirmedClass.vue'
import DetailModal from '@/views/course/handlerClass/Detail.vue'

type SearchFormType = Partial<
  Omit<HandlerClassPageListReq, 'pageNum' | 'pageSize'>
>

const searchFormInitData: SearchFormType = {
  stuName: '',
  intentionCurTime: undefined,
  consumeTime: undefined,
  curType: undefined,
  productType: undefined,
  handlerClassStatus: undefined,
}

const placementClassModalOpen = ref(false)

const placementConfirmedClassModalOpen = ref(false)

const detailModalOpen = ref(false)

const curentRow = ref<HandlerClass | undefined>(undefined)

const placementClassData = ref<PlacementClassRes | undefined>(undefined)

const searchForm = reactive<SearchFormType>({
  ...searchFormInitData,
})

const getPageList = async (params: HandlerClassPageListReq) => {
  const { data: res } = await getHandlerClassPageListApi(params)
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

const getParams = (pageNum, pageSize): HandlerClassPageListReq => {
  const params: HandlerClassPageListReq = {
    pageSize,
    pageNum,
    ...toRaw(searchForm),
  }
  return params
}

// const handleRefresh = () => {
//   getTableData(
//     getParams(
//       pagination.value.current || 1,
//       pagination.value.pageSize || PAGE_SIZE_DEFAULT
//     )
//   )
// }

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
      title: '学生姓名',
      dataIndex: 'stuName',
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
      title: '意向时间',
      dataIndex: 'intentionCurTime',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '200px',
            width: '200px',
          },
        }
      },
      customRender: ({ record }) =>
        getIntentionTimeByText(record.intentionCurTime),
    },
    {
      title: '消费时间',
      dataIndex: 'consumeTime',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '200px',
            width: '200px',
          },
        }
      },
      customRender: ({ record }) =>
        record.consumeTime ? record.consumeTime.split(' ')[0] : undefined,
    },
    {
      title: '课程类型',
      dataIndex: 'curType',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '100px',
            width: '100px',
            maxWidth: '100px',
          },
        }
      },
      customRender: ({ record }) => getCourseTypeByText(record.curType),
    },
    {
      title: '时效类型',
      dataIndex: 'productType',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '100px',
            width: '100px',
            maxWidth: '100px',
          },
        }
      },
      customRender: ({ record }) => getClassGradeTypeByText(record.productType),
    },
    {
      title: '分班状态',
      dataIndex: 'handlerClassStatus',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '100px',
            width: '100px',
            maxWidth: '100px',
          },
        }
      },
      customRender: ({ record }) =>
        getHandlerClassStatusByText(record.handlerClassStatus),
    },
    hasPermiOr([PermissionKeysEnum.COURSE_HANDLER_CLASS_DETAIL])
      ? {
          title: '操作',
          dataIndex: 'operation',
          fixed: 'right',
          customHeaderCell: () => {
            return {
              style: {
                width: '170px',
                minWidth: '170px',
                maxWidth: '170px',
              },
            }
          },
          customRender: ({ record }) => {
            return h('div', { style: { textAlign: 'center' } }, [
              hasPermi(PermissionKeysEnum.COURSE_HANDLER_CLASS_DETAIL)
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

const handleStuNameBlur = () => handleSearch()

const handleIntentionCurTimeChange = () => handleSearch()

const handleCurTypeChange = () => handleSearch()

const handleProductTypeChange = () => handleSearch()

const handleClassStatusChange = () => handleSearch()

const handleTableChange: TableProps['onChange'] = (
  page: TablePaginationConfig
) => {
  const newPageNum = page?.current || 1
  const newPageSize = page.pageSize || PAGE_SIZE_DEFAULT
  getTableData(getParams(newPageNum, newPageSize))
}

const handlePlacementClass = () => {
  curentRow.value = undefined
  placementClassModalOpen.value = true
}

const hanldePlacementClassOk = (data: PlacementClassRes) => {
  placementClassData.value = data
  placementConfirmedClassModalOpen.value = true
  handleSearch()
}

const hanldePlacementConfirmedClassOk = () => handleSearch()

const init = async () => {
  handleReset()
}

onMounted(() => {
  init()
})
</script>

<style lang="css" scoped></style>
