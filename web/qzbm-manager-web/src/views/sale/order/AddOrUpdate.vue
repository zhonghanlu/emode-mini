<template>
  <a-modal
    v-model:open="isOpen"
    :title="orderId ? '修改订单' : '新增订单'"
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
      <a-row>
        <a-col :span="12">
          <a-form-item label="商品名称" name="orderProductName">
            <a-input
              v-model:value="formState.orderProductName"
              placeholder="请输入商品名称"
              allowClear
            />
          </a-form-item>
          <a-form-item label="优惠价格" name="orderReducedPrice">
            <a-input-number
              v-model:value="formState.orderReducedPrice"
              class="w-100P-i"
              placeholder="请输入优惠价格"
              allowClear
              :min="0"
              :step="0.01"
              :precision="4"
            />
          </a-form-item>
          <a-form-item label="订单人手机号" name="orderPhone">
            <a-input
              v-model:value="formState.orderPhone"
              placeholder="请输入订单人手机号"
              allowClear
            />
          </a-form-item>
          <a-form-item label="订单状态" name="orderStatus">
            <a-select
              v-model:value="formState.orderStatus"
              placeholder="请选择订单状态"
              :options="orderStatusList"
            />
          </a-form-item>
        </a-col>
        <a-col :span="12">
          <a-form-item label="总金额" name="orderPrice">
            <a-input-number
              v-model:value="formState.orderPrice"
              class="w-100P-i"
              placeholder="请输入总金额"
              allowClear
              :min="0"
              :step="0.01"
              :precision="4"
            />
          </a-form-item>
          <a-form-item label="实际支付价格" name="orderActualPrice">
            <a-input-number
              v-model:value="formState.orderActualPrice"
              class="w-100P-i"
              placeholder="请输入实际支付价格"
              allowClear
              :min="0"
              :step="0.01"
              :precision="4"
            />
          </a-form-item>
          <a-form-item label="被核销人" name="orderConsumedName">
            <a-select
              v-model:value="formState.orderConsumedId"
              show-search
              placeholder="请选择被核销人"
              allowClear
              :filter-option="false"
              :not-found-content="stuState.loading ? undefined : null"
              :options="stuState.data"
              :fieldNames="{ label: 'stuName', value: 'id' }"
              @search="getStuList"
              @change="handleStuChange"
            >
              <template v-if="stuState.loading" #notFoundContent>
                <a-spin size="small" />
              </template>
            </a-select>
          </a-form-item>
        </a-col>
      </a-row>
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
import {
  addOrderApi,
  updateOrderApi,
  getOrderDetailApi,
} from '@/api/sale/order/order'
import { AddOrderReq, UpdateOrderReq } from '@/api/sale/order/order.d'
import { orderStatusList } from '@/utils/typeDataText'
import { FOMR_ITEM_LABEL_COL, FOMR_ITEM_WRAPPER_COL } from '@/utils/constants'
import { debounce } from '@/utils/index'
import { formatPrice, num10000 } from '@/utils/util'
import { validPhone } from '@/utils/validate'
import { getStuPageListApi } from '@/api/organizational/stu/stu'
import { Stu } from '@/api/organizational/stu/stu.d'
import type { Rule } from 'ant-design-vue/es/form'

type FormType = Partial<UpdateOrderReq>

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
  orderId?: number
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  orderId: undefined,
})

const emits = defineEmits<EmitsType>()

const isOpen = ref(false)

const formRef = ref()

const formInitData: FormType = {
  id: 0,
  orderCreateTime: '',
  orderPrice: 0,
  orderReducedPrice: 0,
  orderActualPrice: 0,
  orderProductName: '',
  orderStatus: undefined,
  orderPhone: '',
  orderConsumedName: '',
  orderConsumedId: undefined,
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

const getDetail = async (orderId: number) => {
  const { data: res } = await getOrderDetailApi({ id: orderId })
  const { data } = res
  formState.orderCreateTime = data.orderCreateTime || ''
  formState.orderPrice = formatPrice(data.orderPrice || 0)
  formState.orderReducedPrice = formatPrice(data.orderReducedPrice || 0)
  formState.orderActualPrice = formatPrice(data.orderActualPrice || 0)
  formState.orderProductName = data.orderProductName || ''
  formState.orderStatus = data.orderStatus
  formState.orderPhone = data.orderPhone || ''
  formState.orderConsumedName = data.orderConsumedName || ''
  formState.orderConsumedId = data.orderConsumedId || undefined
}

const getStuList = debounce(
  async (stuName: string) => {
    try {
      stuState.value.loading = true
      const res = await getStuPageListApi({
        pageNum: 1,
        pageSize: 1000,
        stuName,
      })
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

watch([() => props.open], () => {
  isOpen.value = props.open
  resetForm()
  if (props.open) {
    getStuList()
    if (props.orderId) {
      getDetail(props.orderId)
    }
  }
})

const phoneValidator = (_rule: Rule, value: string) => {
  if (!value) {
    return Promise.reject('订单人手机号不能为空')
  }
  if (!validPhone(value)) {
    return Promise.reject('订单人手机号格式不正确')
  }
  return Promise.resolve()
}

const rules = ref({
  orderProductName: [
    { required: true, message: '商品名称不能为空', trigger: 'blur' },
  ],
  orderPrice: [{ required: true, message: '总金额不能为空', trigger: 'blur' }],
  orderReducedPrice: [
    { required: true, message: '优惠价格不能为空', trigger: 'blur' },
  ],
  orderActualPrice: [
    { required: true, message: '实际支付价格不能为空', trigger: 'blur' },
  ],
  orderPhone: [
    {
      required: true,
      validator: phoneValidator,
      message: '订单人手机号不能为空',
      trigger: 'blur',
    },
  ],
  orderConsumedName: [
    { required: true, message: '被核销人不能为空', trigger: 'change' },
  ],
  orderStatus: [
    { required: true, message: '订单状态不能为空', trigger: 'change' },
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
    params.orderPrice = num10000(params.orderPrice)
    params.orderReducedPrice = num10000(params.orderReducedPrice)
    params.orderReducedPrice = num10000(params.orderReducedPrice)
    if (props.orderId) {
      tips = '修改成功'
      params.id = props.orderId
      await updateOrderApi(params as UpdateOrderReq)
    } else {
      await addOrderApi(params as AddOrderReq)
    }
    message.success(tips)
    isOpen.value = false
    emits(EmitsEnum.OK)
    handleCancel()
  } catch (error: any) {
    console.log(error)
  }
}

const handleStuChange = (value: number, option: Stu) => {
  formState.orderConsumedName = option?.stuName || ''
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
