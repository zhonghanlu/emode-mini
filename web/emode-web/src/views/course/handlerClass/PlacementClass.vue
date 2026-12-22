<template>
  <a-modal
    v-model:open="isOpen"
    title="一键分班"
    :maskClosable="false"
    width="80%"
    @ok="handleOk"
    @cancel="handleCancel"
  >
    <div>
      <a-form ref="formRef" :model="formState" :rules="rules" layout="inline">
        <a-form-item label="课程类型" name="curType">
          <a-select
            v-model:value="formState.curType"
            class="select-w200-i"
            placeholder="请选择课程类型"
            allowClear
            :options="courseTypeList"
            @blur="handleCurTypeChange"
          />
        </a-form-item>
        <a-form-item label="时效类型" name="productType">
          <a-select
            v-model:value="formState.productType"
            class="select-w200-i"
            placeholder="请选择时效类型"
            allowClear
            :options="classGradeTypeList"
            @change="handleProductTypeChange"
          />
        </a-form-item>
        <a-form-item label="分班状态" name="handlerClassStatus">
          <a-select
            v-model:value="formState.handlerClassStatus"
            class="select-w200-i"
            placeholder="请选择分班状态"
            allowClear
            :options="handlerClassStatusList"
            @blur="handleClassStatusChange"
          />
        </a-form-item>
      </a-form>
      <a-table
        :row-selection="{
          selectedRowKeys: selectedRowKeys,
          onChange: handleSelectChange,
        }"
        :columns="columns"
        :row-key="(record) => record.id"
        :data-source="tableData"
        :pagination="pagination"
        :loading="loading"
        :scroll="{ x: '100%' }"
        @change="handleTableChange"
      ></a-table>
    </div>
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
  computed,
} from 'vue'
import {
  message,
  TableProps,
  TablePaginationConfig,
  PaginationProps,
} from 'ant-design-vue'
import { usePagination } from 'vue-request'
import {
  getIntentionTimeByText,
  handlerClassStatusList,
  getHandlerClassStatusByText,
  courseTypeList,
  getCourseTypeByText,
  classGradeTypeList,
  getClassGradeTypeByText,
} from '@/utils/typeDataText'
import { PAGE_SIZE_DEFAULT } from '@/utils/constants'
import {
  getHandlerClassPageListApi,
  placementClassApi,
} from '@/api/course/handlerClass/handlerClass'
import {
  HandlerClassPageListReq,
  HandlerClassStatusEnum,
  PlacementClassReq,
  PlacementClassRes,
} from '@/api/course/handlerClass/handlerClass.d'
import { messageError } from '@/utils/message'

enum EmitsEnum {
  UPDATE_OPEN = 'update:open',
  OK = 'emitOk',
}

interface EmitsType {
  (e: EmitsEnum.UPDATE_OPEN, open: boolean): void
  (e: EmitsEnum.OK, data: PlacementClassRes): void
}

interface PropsType {
  open: boolean
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
})

const emits = defineEmits<EmitsType>()

const isOpen = ref(false)

const selectedRowKeys = ref<number[]>([])

type FormStateype = Partial<
  Pick<
    HandlerClassPageListReq,
    'curType' | 'productType' | 'handlerClassStatus'
  >
>

const formStateInitData: FormStateype = {
  curType: undefined,
  productType: undefined,
  handlerClassStatus: HandlerClassStatusEnum.TO_HANDLER_CLASS,
}
const formState = reactive<FormStateype>({
  ...formStateInitData,
})

const rules = ref({
  curType: [{ required: true, trigger: 'change', message: '请选择课程类型' }],
  productType: [
    { required: true, trigger: 'change', message: '请选择时效类型' },
  ],
})

const formRef = ref()

const resetForm = () => {
  Object.assign(formState, { ...formStateInitData })

  formRef.value?.clearValidate()
}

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
    ...formState,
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
  ].filter((item) => Boolean(item))
)

const handleSearch = () => getTableData(getParams(1, PAGE_SIZE_DEFAULT))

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

watch([() => props.open], async () => {
  isOpen.value = props.open
  resetForm()
  if (props.open) {
    handleSearch()
  }
})

const handleCancel = () => {
  emits(EmitsEnum.UPDATE_OPEN, isOpen.value)
}

const handleOk = async () => {
  let valid = await formRef.value.validate()
  if (valid && !selectedRowKeys.value.length) {
    messageError('请选择待分班的学生', 5 * 1000)
    valid = false
  }
  if (!valid) {
    return
  }
  try {
    const res = await placementClassApi({
      handlerIdList: selectedRowKeys.value,
      curType: formState.curType,
      productType: formState.productType,
    } as PlacementClassReq)
    message.success('预分班成功')
    isOpen.value = false
    emits(EmitsEnum.OK, res.data.data)
    handleCancel()
  } catch (error: any) {
    console.log(error)
  }
}

const handleSelectChange = (keys: number[]) => {
  selectedRowKeys.value = keys
}
</script>

<style lang="scss" scoped></style>
