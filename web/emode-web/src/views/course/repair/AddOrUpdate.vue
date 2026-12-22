<template>
  <a-modal
    v-model:open="isOpen"
    :title="repairId ? '修改补课' : '新增补课'"
    :maskClosable="false"
    :width="1000"
    @ok="handleOk"
    @cancel="handleCancel"
  >
    <a-form
      ref="formRef"
      :model="formState"
      :rules="rules"
      :labelCol="FOMR_ITEM_LABEL_COL"
      :wrapperCol="FOMR_ITEM_WRAPPER_COL"
    >
      <a-card class="small-space mb-32-i" title="补课基本信息">
        <a-row>
          <a-col :span="12">
            <a-form-item label="补课名称" name="repairName">
              <a-input
                v-model:value="formState.repairName"
                placeholder="请输入班级名称"
                allowClear
              />
            </a-form-item>
            <a-form-item label="开始时间" name="repairStartTime" validateFirst>
              <a-date-picker
                v-model:value="formState.repairStartTime"
                class="w-100P"
                placeholder="请选择开始时间"
                valueFormat="YYYY-MM-DD HH:mm:ss"
                format="YYYY-MM-DD HH:mm:ss"
                show-time
                @change="handleRepairStartTimeChange"
              />
            </a-form-item>
            <a-form-item label="周几" name="weekOne">
              <a-select
                v-model:value="formState.weekOne"
                placeholder="请选择周几"
                :options="weekOneList"
              />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="课程类型" name="curType">
              <a-select
                v-model:value="formState.curType"
                placeholder="请选择课程类型"
                :options="courseTypeList"
              />
            </a-form-item>
            <a-form-item label="结束时间" name="repairEndTime" validateFirst>
              <a-date-picker
                v-model:value="formState.repairEndTime"
                class="w-100P"
                placeholder="请选择结束时间"
                valueFormat="YYYY-MM-DD HH:mm:ss"
                format="YYYY-MM-DD HH:mm:ss"
                show-time
                @change="handleRepairEndTimeChange"
              />
            </a-form-item>
            <a-form-item v-if="repairId" label="补课状态" name="repairStatus">
              <a-select
                v-model:value="formState.repairStatus"
                placeholder="请选择补课状态"
                :options="repairStatusList"
              />
            </a-form-item>
          </a-col>
        </a-row>
      </a-card>
    </a-form>
    <a-card v-if="!repairId" class="small-space mb-32-i" title="待补课信息">
      <PageWithSearch @reset="handleReset" @search="handleSearch">
        <template #search>
          <a-form layout="inline">
            <a-form-item label="课程名称">
              <a-input
                v-model:value="searchForm.curName"
                placeholder="请输入课程名称"
                allowClear
                @blur="handleCurNameBlur"
              />
            </a-form-item>
            <a-form-item label="课程类型">
              <a-select
                v-model:value="searchForm.curType"
                placeholder="请选择课程类型"
                allowClear
                :options="courseTypeList"
                @change="handleCurTypeChange"
              />
            </a-form-item>
            <a-form-item label="学生">
              <a-input
                v-model:value="searchForm.stuName"
                placeholder="请输入学生"
                allowClear
                @blur="handleStuNameBlur"
              />
            </a-form-item>
            <a-form-item label="周几">
              <a-select
                v-model:value="searchForm.weekOne"
                placeholder="请选择周几"
                allowClear
                :options="weekOneList"
                @change="handleWeekOneChange"
              />
            </a-form-item>
            <a-form-item label="开始时间">
              <a-date-picker
                v-model:value="searchForm.lackStartTime"
                placeholder="请选择开始时间"
                valueFormat="YYYY-MM-DD 00:00:00"
                :format="dateFormatter"
                @change="handleLackStartTimeChange"
              />
            </a-form-item>
            <a-form-item label="结束时间">
              <a-date-picker
                v-model:value="searchForm.lackEndTime"
                placeholder="请选择结束时间"
                valueFormat="YYYY-MM-DD 23:59:59"
                :format="dateFormatter"
                @change="handleLackEndTimeChange"
              />
            </a-form-item>
          </a-form>
        </template>

        <a-table
          :rowSelection="rowSelection"
          :columns="columns"
          :row-key="(record) => record.id"
          :data-source="tableData"
          :pagination="pagination"
          :loading="loading"
          :scroll="{ x: '100%' }"
          @change="handleTableChange"
        ></a-table>
      </PageWithSearch>
    </a-card>
  </a-modal>
</template>

<script lang="ts" setup>
import {
  ref,
  watch,
  defineProps,
  withDefaults,
  defineEmits,
  reactive,
  onMounted,
  toRaw,
  computed,
  unref,
} from 'vue'
import type {
  TableProps,
  TablePaginationConfig,
  PaginationProps,
} from 'ant-design-vue'
import { message } from 'ant-design-vue'
import {
  addRepairApi,
  updateRepairApi,
  getRepairDetailApi,
} from '@/api/course/repair/repair'
import { AddRepairReq, UpdateRepairReq } from '@/api/course/repair/repair.d'
import {
  courseTypeList,
  repairStatusList,
  weekOneList,
  getCourseTypeByText,
  getWeekOneByText,
  getLackStatusByText,
} from '@/utils/typeDataText'
import { messageError } from '@/utils/message'
import { FOMR_ITEM_LABEL_COL, FOMR_ITEM_WRAPPER_COL } from '@/utils/constants'
import { usePagination } from 'vue-request'
import { PAGE_SIZE_DEFAULT } from '@/utils/constants'
import { getLackPageListApi } from '@/api/course/lack/lack'
import { LackPageListReq, LackStatusEnum } from '@/api/course/lack/lack.d'
import PageWithSearch from '@/components/PageWithSearch/index.vue'

type SearchFormType = Partial<Omit<LackPageListReq, 'pageNum' | 'pageSize'>>

const searchFormInitData: SearchFormType = {
  curName: '',
  curType: undefined,
  weekOne: undefined,
  lackStartTime: '',
  lackEndTime: '',
  stuName: '',
  lackStatus: undefined,
}

const dateFormatter = ref('YYYY-MM-DD')

const searchForm = reactive<SearchFormType>({
  ...searchFormInitData,
})

const getPageList = async (params: LackPageListReq) => {
  const { data: res } = await getLackPageListApi({
    ...params,
    lackStatus: LackStatusEnum.NO,
  })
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

const getParams = (pageNum, pageSize): LackPageListReq => {
  const params: LackPageListReq = {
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
      title: '班级名称',
      dataIndex: 'classGradeName',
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
      title: '课程名称',
      dataIndex: 'curName',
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
      title: '周几',
      dataIndex: 'weekOne',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '80px',
            width: '80px',
            maxWidth: '80px',
          },
        }
      },
      customRender: ({ record }) => getWeekOneByText(record.weekOne),
    },
    {
      title: '课表开始时间',
      dataIndex: 'lackStartTime',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '160px',
            width: '160px',
            maxWidth: '160px',
          },
        }
      },
    },
    {
      title: '课表结束时间',
      dataIndex: 'lackEndTime',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '160px',
            width: '160px',
            maxWidth: '160px',
          },
        }
      },
    },
    {
      title: '缺课状态',
      dataIndex: 'lackStatus',
      customHeaderCell: () => {
        return {
          style: {
            minWidth: '100px',
            width: '100px',
            maxWidth: '100px',
          },
        }
      },
      customRender: ({ record }) => getLackStatusByText(record.lackStatus),
    },
  ].filter((item) => Boolean(item))
)

const handleSearch = () => getTableData(getParams(1, PAGE_SIZE_DEFAULT))

const handleReset = () => {
  Object.assign(searchForm, searchFormInitData)
  handleSearch()
}

const handleCurNameBlur = () => handleSearch()

const handleStuNameBlur = () => handleSearch()

const handleCurTypeChange = () => handleSearch()

const handleWeekOneChange = () => handleSearch()

const handleLackStartTimeChange = () => handleSearch()

const handleLackEndTimeChange = () => handleSearch()

const handleTableChange: TableProps['onChange'] = (
  page: TablePaginationConfig
) => {
  const newPageNum = page?.current || 1
  const newPageSize = page.pageSize || PAGE_SIZE_DEFAULT
  getTableData(getParams(newPageNum, newPageSize))
}

const selectedRowKeys = ref<number[]>([])

const handleTableSelectChange = (ids: number[]) => {
  selectedRowKeys.value = ids
}

const rowSelection = computed(() => {
  return {
    selectedRowKeys: unref(selectedRowKeys),
    onChange: handleTableSelectChange,
  }
})

enum EmitsEnum {
  UPDATE_OPEN = 'update:open',
  OK = 'ok',
}

interface EmitsType {
  (e: EmitsEnum.UPDATE_OPEN, open: boolean): void
  (e: EmitsEnum.OK): void
}

interface PropsType {
  open: boolean
  repairId?: number
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  repairId: undefined,
})

const emits = defineEmits<EmitsType>()

const isOpen = ref(false)

const formRef = ref()

const formInitData: UpdateRepairReq = {
  id: 0,
  repairName: '',
  curType: undefined,
  weekOne: undefined,
  repairStatus: undefined,
  repairStartTime: '',
  repairEndTime: '',
  lackCourseIdList: [],
}

const formState = reactive<UpdateRepairReq>({
  ...formInitData,
})

const resetForm = () => {
  Object.assign(formState, formInitData)
  formRef.value?.clearValidate()
}

const getDetail = async (repairId: number) => {
  console.log(repairId)
  const { data: res } = await getRepairDetailApi({ id: repairId })
  const { data } = res
  formState.repairName = data?.repairName || ''
  formState.curType = data?.curType
  formState.weekOne = data?.weekOne
  formState.repairStatus = data?.repairStatus
  formState.repairStartTime = data?.repairStartTime || ''
  formState.repairEndTime = data?.repairEndTime || ''
  // formState.lackCourseIdList = data?.lackCourseIdList || []
}

const init = async () => {
  selectedRowKeys.value = []
  handleReset()
}

watch([() => props.open], async () => {
  isOpen.value = props.open
  resetForm()
  if (props.open) {
    init()
  }
  if (props.open && props.repairId) {
    getDetail(props.repairId)
  }
})

const validateTime = () => {
  if (
    !!formState.repairStartTime &&
    !!formState.repairEndTime &&
    new Date(formState.repairStartTime).valueOf() <
      new Date(formState.repairEndTime).valueOf()
  ) {
    return Promise.resolve()
  }
  return Promise.reject('开始时间不能大于结束时间')
}

const rules = ref({
  repairName: [
    { required: true, message: '补课名称不能为空', trigger: 'change' },
  ],
  curType: [{ required: true, message: '课程类型不能为空', trigger: 'change' }],
  weekOne: [{ required: true, message: '周几不能为空', trigger: 'change' }],
  repairStatus: [
    { required: true, message: '缺课类型不能为空', trigger: 'change' },
  ],
  repairStartTime: [
    { required: true, message: '开始时间不能为空', trigger: 'change' },
    {
      validator: validateTime,
      trigger: 'change',
    },
  ],
  repairEndTime: [
    { required: true, message: '结束时间不能为空', trigger: 'change' },
    {
      validator: validateTime,
      trigger: 'change',
    },
  ],
})

const handleCancel = () => {
  emits(EmitsEnum.UPDATE_OPEN, isOpen.value)
}

const handleOk = async () => {
  const valid = await formRef.value.validate()
  if (!valid) {
    return
  }
  if (!props.repairId && !selectedRowKeys.value.length) {
    messageError('请选择待补课')
    return
  }
  try {
    let tips = '新增成功'
    const params = Object.assign({}, toRaw(formState))
    params.lackCourseIdList = selectedRowKeys.value
    if (props.repairId) {
      tips = '修改成功'
      params.id = props.repairId
      delete params.lackCourseIdList
      await updateRepairApi(params as UpdateRepairReq)
    } else {
      await addRepairApi(params as AddRepairReq)
    }
    message.success(tips)
    isOpen.value = false
    emits(EmitsEnum.OK)
    handleCancel()
  } catch (error: any) {
    console.log(error)
  }
}

const handleRepairStartTimeChange = () => {
  formRef.value.validateFields('repairEndTime')
}

const handleRepairEndTimeChange = () => {
  formRef.value.validateFields('repairStartTime')
}

onMounted(() => {
  resetForm()
})
</script>

<style lang="scss" scoped></style>
