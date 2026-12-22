<template>
  <a-modal
    v-model:open="isOpen"
    :title="posterId ? '修改商品' : '新增商品'"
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
      <a-form-item label="拉新人" name="sourcePatriarchId">
        <a-select
          v-model:value="formState.sourcePatriarchId"
          show-search
          placeholder="请选择拉新人"
          allowClear
          :filter-option="false"
          :not-found-content="patState.loading ? undefined : null"
          :options="patState.data"
          :fieldNames="{ label: 'patName', value: 'id' }"
          @search="getPatList"
          @change="handleSourcePatriarchChange"
        >
          <template v-if="patState.loading" #notFoundContent>
            <a-spin size="small" />
          </template>
        </a-select>
      </a-form-item>
      <a-form-item label="被拉新人" name="newPatriarchId">
        <a-select
          v-model:value="formState.newPatriarchId"
          show-search
          placeholder="请选择被拉新人"
          allowClear
          :filter-option="false"
          :not-found-content="patState2.loading ? undefined : null"
          :options="patState2.data"
          :fieldNames="{ label: 'patName', value: 'id' }"
          @search="getPatList2"
          @change="handleNewPatriarchChange"
        >
          <template v-if="patState2.loading" #notFoundContent>
            <a-spin size="small" />
          </template>
        </a-select>
      </a-form-item>
      <a-form-item label="邀请码" name="invitationCode">
        <a-input
          v-model:value="formState.invitationCode"
          placeholder="请选择邀请码"
        />
      </a-form-item>
      <a-form-item label="奖励" name="reward">
        <a-input v-model:value="formState.reward" placeholder="请选择奖励" />
      </a-form-item>
      <a-form-item label="原因" name="reason">
        <a-input v-model:value="formState.reason" placeholder="请选择原因" />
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
import {
  addPullNewApi,
  updatePullNewApi,
  getPullNewDetailApi,
} from '@/api/operation/pullNew/pullNew'
import {
  AddPullNewReq,
  UpdatePullNewReq,
} from '@/api/operation/pullNew/pullNew.d'
import { getPatriarchPageListApi } from '@/api/organizational/patriarch/patriarch'
import { Patriarch } from '@/api/organizational/patriarch/patriarch.d'
import { FOMR_ITEM_LABEL_COL, FOMR_ITEM_WRAPPER_COL } from '@/utils/constants'
import { debounce } from '@/utils/index'
import { formatPrice, num10000 } from '@/utils/util'

type FormType = Partial<UpdatePullNewReq>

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
  posterId?: number
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  posterId: undefined,
})

const emits = defineEmits<EmitsType>()

const isOpen = ref(false)

const formRef = ref()

const formInitData: FormType = {
  id: 0,
  sourcePatriarchId: undefined,
  sourcePatriarchName: '',
  newPatriarchId: undefined,
  newPatriarchName: '',
  invitationCode: '',
  reward: '',
  reason: '',
}

const formState = reactive<FormType>({
  ...formInitData,
})

const resetForm = () => {
  Object.assign(formState, formInitData)
  formRef.value?.clearValidate()
}

const getDetail = async (posterId: number) => {
  const { data: res } = await getPullNewDetailApi({ id: posterId })
  const { data } = res
  formState.sourcePatriarchName = data.sourcePatriarchName || ''
  formState.sourcePatriarchId = data.sourcePatriarchId || undefined
  formState.newPatriarchId = data.newPatriarchId || undefined
  formState.newPatriarchName = data.newPatriarchName || ''
  formState.invitationCode = data.invitationCode || ''
  formState.reward = formatPrice(data.reward)
  formState.reason = data.reason || ''
}

const patState = ref<{
  loading: boolean
  data: Patriarch[]
}>({
  loading: false,
  data: [],
})

const patState2 = ref<{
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

const getPatList2 = debounce(
  async (patPhone: string) => {
    try {
      patState2.value.loading = true
      const res = await getPatriarchPageListApi({
        pageNum: 1,
        pageSize: 1000,
        patPhone,
      })
      patState2.value.data = (res.data?.data?.records || []).map((item) => {
        item.patName = `${item.patName} - ${item.patPhone}`
        return item
      })
    } catch (error) {
      console.log(error)
      patState2.value.data = []
    }
    patState2.value.loading = false
  },
  300,
  true
)

watch([() => props.open], () => {
  isOpen.value = props.open
  resetForm()
  if (props.open) {
    getPatList()
    getPatList2()
    if (props.posterId) {
      getDetail(props.posterId)
    }
  }
})

const rules = ref({
  invitationCode: [
    { required: true, message: '邀请码不能为空', trigger: 'blur' },
  ],
  sourcePatriarchId: [
    { required: true, message: '拉新人不能为空', trigger: 'change' },
  ],
  newPatriarchId: [
    { required: true, message: '被拉新人不能为空', trigger: 'change' },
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
    params.reward = num10000(params.reward)
    if (props.posterId) {
      tips = '修改成功'
      params.id = props.posterId
      await updatePullNewApi(params as UpdatePullNewReq)
    } else {
      await addPullNewApi(params as AddPullNewReq)
    }
    message.success(tips)
    isOpen.value = false
    emits(EmitsEnum.OK)
    handleCancel()
  } catch (error: any) {
    console.log(error)
  }
}

const handleSourcePatriarchChange = (value: number, option: Patriarch) => {
  formState.sourcePatriarchName = option?.patName || ''
}

const handleNewPatriarchChange = (value: number, option: Patriarch) => {
  formState.newPatriarchName = option?.patName || ''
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
