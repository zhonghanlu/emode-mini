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
      <a-form-item label="意见类型" name="ideaType">
        <a-select
          v-model:value="formState.ideaType"
          placeholder="请选择意见类型"
          :options="ideaTypeList"
        />
      </a-form-item>
      <a-form-item label="意见内容" name="ideaContent">
        <a-textarea
          v-model:value="formState.ideaContent"
          placeholder="请输入意见内容"
          allowClear
          :auto-size="{ minRows: 3 }"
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
import {
  addIdeaApi,
  updateIdeaApi,
  getIdeaDetailApi,
} from '@/api/operation/idea/idea'
import { AddIdeaReq, UpdateIdeaReq } from '@/api/operation/idea/idea.d'
import { ideaTypeList } from '@/utils/typeDataText'
import { FOMR_ITEM_LABEL_COL, FOMR_ITEM_WRAPPER_COL } from '@/utils/constants'

type FormType = Partial<UpdateIdeaReq>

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
  ideaType: undefined,
  ideaContent: '',
}

const formState = reactive<FormType>({
  ...formInitData,
})

const resetForm = () => {
  Object.assign(formState, formInitData)
  formRef.value?.clearValidate()
}

const getDetail = async (posterId: number) => {
  const { data: res } = await getIdeaDetailApi({ id: posterId })
  const { data } = res
  formState.ideaContent = data.ideaContent || ''
  formState.ideaType = data.ideaType || undefined
}

watch([() => props.open], () => {
  isOpen.value = props.open
  resetForm()
  if (props.open) {
    if (props.posterId) {
      getDetail(props.posterId)
    }
  }
})

const rules = ref({
  ideaContent: [
    { required: true, message: '意见内容不能为空', trigger: 'blur' },
  ],
  ideaType: [
    { required: true, message: '意见类型不能为空', trigger: 'change' },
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
    if (props.posterId) {
      tips = '修改成功'
      params.id = props.posterId
      await updateIdeaApi(params as UpdateIdeaReq)
    } else {
      await addIdeaApi(params as AddIdeaReq)
    }
    message.success(tips)
    isOpen.value = false
    emits(EmitsEnum.OK)
    handleCancel()
  } catch (error: any) {
    console.log(error)
  }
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
