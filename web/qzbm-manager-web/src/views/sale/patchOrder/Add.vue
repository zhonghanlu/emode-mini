<template>
  <a-modal
    v-model:open="isOpen"
    title="新增补单"
    :maskClosable="false"
    :width="500"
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
      <a-form-item label="商品" name="productId">
        <a-select
          v-model:value="formState.productId"
          show-search
          placeholder="请选择商品"
          allowClear
          :filter-option="false"
          :not-found-content="productState.loading ? undefined : null"
          :options="productState.data"
          :fieldNames="{ label: 'productName', value: 'id' }"
          @search="getProductList"
        >
          <template v-if="productState.loading" #notFoundContent>
            <a-spin size="small" />
          </template>
        </a-select>
      </a-form-item>
      <a-form-item label="家长" name="patriarchId">
        <a-select
          v-model:value="formState.patriarchId"
          show-search
          placeholder="请选择家长"
          allowClear
          :filter-option="false"
          :not-found-content="patState.loading ? undefined : null"
          :options="patState.data"
          :fieldNames="{ label: 'patName', value: 'id' }"
          @search="getPatList"
          @change="handlePatChange"
        >
          <template v-if="patState.loading" #notFoundContent>
            <a-spin size="small" />
          </template>
        </a-select>
      </a-form-item>
      <a-form-item label="学生" name="studentId">
        <a-select
          v-model:value="formState.studentId"
          show-search
          placeholder="请选择学生"
          allowClear
          :filter-option="false"
          :not-found-content="stuState.loading ? undefined : null"
          :options="stuState.data"
          :fieldNames="{ label: 'stuName', value: 'id' }"
          @search="getStuList"
        >
          <template v-if="stuState.loading" #notFoundContent>
            <a-spin size="small" />
          </template>
        </a-select>
      </a-form-item>
      <a-form-item label="意向上课时间" name="intentionCurTime">
        <a-select
          v-model:value="formState.intentionCurTime"
          placeholder="请选择订单状态"
          :options="intentionTimeList"
        />
      </a-form-item>
    </a-form>
  </a-modal>
</template>

<script setup lang="ts">
import {
  ref,
  watch,
  defineProps,
  withDefaults,
  defineEmits,
  reactive,
  onMounted,
  toRaw,
} from 'vue'
import { message } from 'ant-design-vue'
import { addPatchOrderApi } from '@/api/sale/patchOrder/patchOrder'
import { AddPatchOrderReq } from '@/api/sale/patchOrder/patchOrder.d'
import { intentionTimeList } from '@/utils/typeDataText'
import { FOMR_ITEM_LABEL_COL, FOMR_ITEM_WRAPPER_COL } from '@/utils/constants'
import { debounce } from '@/utils/index'
import { getStuPageListApi } from '@/api/organizational/stu/stu'
import { Stu, StuPageListReq } from '@/api/organizational/stu/stu.d'
import { getPatriarchPageListApi } from '@/api/organizational/patriarch/patriarch'
import { Patriarch } from '@/api/organizational/patriarch/patriarch.d'
import { getProductPageListApi } from '@/api/sale/product/product'
import { Product } from '@/api/sale/product/product.d'

type FormType = Partial<AddPatchOrderReq>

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
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
})

const emits = defineEmits<EmitsType>()

const isOpen = ref(false)

const formRef = ref()

const formInitData: FormType = {
  productId: undefined,
  patriarchId: undefined,
  studentId: undefined,
  intentionCurTime: undefined,
}

const formState = reactive<FormType>({
  ...formInitData,
})

const resetForm = () => {
  Object.assign(formState, formInitData)
  formRef.value?.clearValidate()
}

const stuState = ref<{
  loading: boolean
  data: Stu[]
}>({
  loading: false,
  data: [],
})

const getStuList = debounce(
  async (stuName: string) => {
    try {
      stuState.value.loading = true
      const params: StuPageListReq = {
        pageNum: 1,
        pageSize: 1000,
        stuName,
      }
      if (formState.patriarchId) {
        params.patriarchId = formState.patriarchId
      }
      const res = await getStuPageListApi(params)
      stuState.value.data = res.data?.data?.records || []
    } catch (error) {
      console.log(error)
      stuState.value.data = []
    }
    stuState.value.loading = false
  },
  300,
  true
)

const patState = ref<{
  loading: boolean
  data: Patriarch[]
}>({
  loading: false,
  data: [],
})

const getPatList = debounce(
  async (patPhone: string) => {
    try {
      patState.value.loading = true
      const res = await getPatriarchPageListApi({
        pageNum: 1,
        pageSize: 1000,
        patPhone,
      })
      patState.value.data = (res.data?.data?.records || []).map((item) => {
        item.patName = `${item.patName} - ${item.patPhone}`
        return item
      })
    } catch (error) {
      console.log(error)
      patState.value.data = []
    }
    patState.value.loading = false
  },
  300,
  true
)

const productState = ref<{
  loading: boolean
  data: Product[]
}>({
  loading: false,
  data: [],
})

const getProductList = debounce(
  async (productName: string) => {
    try {
      productState.value.loading = true
      const res = await getProductPageListApi({
        pageNum: 1,
        pageSize: 1000,
        productName,
      })
      productState.value.data = res.data?.data?.records || []
    } catch (error) {
      console.log(error)
      productState.value.data = []
    }
    productState.value.loading = false
  },
  300,
  true
)

watch([() => props.open], () => {
  isOpen.value = props.open
  resetForm()
  if (props.open) {
    getStuList()
    getPatList()
    getProductList()
  }
})

const rules = ref({
  productId: [{ required: true, message: '商品不能为空', trigger: 'change' }],
  patriarchId: [{ required: true, message: '家长不能为空', trigger: 'change' }],
  studentId: [{ required: true, message: '学生不能为空', trigger: 'change' }],
  intentionCurTime: [
    { required: true, message: '意向上课时间不能为空', trigger: 'change' },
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
  try {
    let tips = '新增成功'
    const params = Object.assign({}, toRaw(formState))
    await addPatchOrderApi(params as AddPatchOrderReq)
    message.success(tips)
    isOpen.value = false
    emits(EmitsEnum.OK)
    handleCancel()
  } catch (error: any) {
    console.log(error)
  }
}

const handlePatChange = () => {
  getStuList()

  formState.studentId = undefined
}

onMounted(() => {
  resetForm()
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
</style>
