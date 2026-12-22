<template>
  <a-modal
    v-model:open="isOpen"
    title="修改补单"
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
          <a-form-item label="商品名称" name="patchProductName">
            <a-input
              v-model:value="formState.patchProductName"
              placeholder="请输入商品名称"
              allowClear
            />
          </a-form-item>
          <a-form-item label="优惠价格" name="patchReducedPrice">
            <a-input-number
              v-model:value="formState.patchReducedPrice"
              class="w-100P-i"
              placeholder="请输入优惠价格"
              allowClear
              :min="0"
              :step="0.01"
              :precision="4"
            />
          </a-form-item>
          <a-form-item label="补单人手机号" name="patchPhone">
            <a-input
              v-model:value="formState.patchPhone"
              placeholder="请输入补单人手机号"
              allowClear
            />
          </a-form-item>
          <a-form-item label="补单状态" name="patchStatus">
            <a-select
              v-model:value="formState.patchStatus"
              placeholder="请选择补单状态"
              :options="orderStatusList"
            />
          </a-form-item>
        </a-col>
        <a-col :span="12">
          <a-form-item label="总计价格" name="patchPrice">
            <a-input-number
              v-model:value="formState.patchPrice"
              class="w-100P-i"
              placeholder="请输入总计价格"
              allowClear
              :min="0"
              :step="0.01"
              :precision="4"
            />
          </a-form-item>
          <a-form-item label="实际价格" name="patchActualPrice">
            <a-input-number
              v-model:value="formState.patchActualPrice"
              class="w-100P-i"
              placeholder="请输入实际价格"
              allowClear
              :min="0"
              :step="0.01"
              :precision="4"
            />
          </a-form-item>
          <a-form-item label="补单操作人" name="patchHandlerName">
            <a-select
              v-model:value="formState.patchHandlerId"
              show-search
              placeholder="请选择补单操作人"
              allowClear
              :filter-option="false"
              :not-found-content="userState.loading ? undefined : null"
              :options="userState.data"
              :fieldNames="{ label: 'nickname', value: 'id' }"
              @search="getUserList"
              @change="handleUserChange"
            >
              <template v-if="userState.loading" #notFoundContent>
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
  updatePatchOrderApi,
  getPatchOrderDetailApi,
} from '@/api/sale/patchOrder/patchOrder'
import { UpdatePatchOrderReq } from '@/api/sale/patchOrder/patchOrder.d'
import { orderStatusList } from '@/utils/typeDataText'
import { FOMR_ITEM_LABEL_COL, FOMR_ITEM_WRAPPER_COL } from '@/utils/constants'
import { debounce } from '@/utils/index'
import { formatPrice } from '@/utils/util'
import { validPhone } from '@/utils/validate'
import { getUserPageListApi } from '@/api/system/user/user'
import { User } from '@/api/system/user/user.d'
import type { Rule } from 'ant-design-vue/es/form'

type FormType = Partial<UpdatePatchOrderReq>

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
  patchId?: number
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  patchId: undefined,
})

const emits = defineEmits<EmitsType>()

const isOpen = ref(false)

const formRef = ref()

const formInitData: FormType = {
  id: 0,
  patchCreateTime: '',
  patchPrice: 0,
  patchReducedPrice: 0,
  patchActualPrice: 0,
  patchProductName: '',
  patchStatus: undefined,
  patchPhone: '',
  patchHandlerName: '',
  patchHandlerId: undefined,
}

const formState = reactive<FormType>({
  ...formInitData,
})

const resetForm = () => {
  Object.assign(formState, formInitData)
  formRef.value?.clearValidate()
}

const userState = ref<{
  loading: boolean
  data: User[]
}>({
  loading: false,
  data: [],
})

const getDetail = async (patchId: number) => {
  const { data: res } = await getPatchOrderDetailApi({ id: patchId })
  const { data } = res
  formState.patchCreateTime = data.patchCreateTime || ''
  formState.patchPrice = formatPrice(data.patchPrice || 0)
  formState.patchReducedPrice = formatPrice(data.patchReducedPrice || 0)
  formState.patchActualPrice = formatPrice(data.patchActualPrice || 0)
  formState.patchProductName = data.patchProductName || ''
  formState.patchStatus = data.patchStatus
  formState.patchPhone = data.patchPhone || ''
  formState.patchHandlerName = data.patchHandlerName || ''
  formState.patchHandlerId = data.patchHandlerId || undefined
}

const getUserList = debounce(
  async (username: string) => {
    try {
      userState.value.loading = true
      const res = await getUserPageListApi({
        pageNum: 1,
        pageSize: 1000,
        username,
      })
      userState.value.data = (res.data?.data?.records || []).map((item) => {
        item.username = `${item.username}-${item.nickname}`
        return item
      })
    } catch (error) {
      console.log(error)
      userState.value.data = []
    }
    userState.value.loading = false
  },
  300,
  true
)

watch([() => props.open], () => {
  isOpen.value = props.open
  resetForm()
  if (props.open) {
    getUserList()
    if (props.patchId) {
      getDetail(props.patchId)
    }
  }
})

const phoneValidator = (_rule: Rule, value: string) => {
  if (!value) {
    return Promise.reject('补单人手机号不能为空')
  }
  if (!validPhone(value)) {
    return Promise.reject('补单人手机号格式不正确')
  }
  return Promise.resolve()
}

const rules = ref({
  patchProductName: [
    { required: true, message: '商品名称不能为空', trigger: 'blur' },
  ],
  patchPrice: [
    { required: true, message: '总计价格不能为空', trigger: 'blur' },
  ],
  patchReducedPrice: [
    { required: true, message: '优惠价格不能为空', trigger: 'blur' },
  ],
  patchActualPrice: [
    { required: true, message: '实际价格不能为空', trigger: 'blur' },
  ],
  patchPhone: [
    {
      required: true,
      validator: phoneValidator,
      message: '补单人手机号不能为空',
      trigger: 'blur',
    },
  ],
  patchHandlerName: [
    { required: true, message: '操作人姓名不能为空', trigger: 'change' },
  ],
  patchStatus: [
    { required: true, message: '补单状态不能为空', trigger: 'change' },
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
    let tips = '修改成功'
    const params = Object.assign({}, toRaw(formState))
    params.id = props.patchId
    params.patchPrice = formatPrice(params.patchPrice || 0)
    params.patchReducedPrice = formatPrice(params.patchReducedPrice || 0)
    params.patchActualPrice = formatPrice(params.patchActualPrice || 0)
    await updatePatchOrderApi(params as UpdatePatchOrderReq)
    message.success(tips)
    isOpen.value = false
    emits(EmitsEnum.OK)
    handleCancel()
  } catch (error: any) {
    console.log(error)
  }
}

const handleUserChange = (value: number, option: User) => {
  formState.patchHandlerName = option?.nickname || ''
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
