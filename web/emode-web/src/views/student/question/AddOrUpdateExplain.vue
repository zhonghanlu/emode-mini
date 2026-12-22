<template>
  <a-modal
    v-model:open="isOpen"
    :title="explainId ? '修改题解' : '新增题解'"
    :maskClosable="false"
    :width="1000"
    @ok="handleOk"
    @cancel="handleCancel"
  >
    <a-form
      ref="formRef"
      :model="formState"
      :rules="rules"
      :labelCol="FOMR_ITEM_LABEL_COL_LARGE"
      :wrapperCol="FOMR_ITEM_WRAPPER_COL_LARGE"
    >
      <a-form-item label="题解主体" name="explainContent">
        <MdEditor
          :value="formState.explainContent"
          :handle-change="handleExplainContentChange"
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
  addExplainApi,
  updateExplainApi,
} from '@/api/student/question/question'
import {
  AddExplainReq,
  ExplainItem,
  UpdateExplainReq,
} from '@/api/student/question/question.d'
import {
  FOMR_ITEM_LABEL_COL_LARGE,
  FOMR_ITEM_WRAPPER_COL_LARGE,
} from '@/utils/constants'

import MdEditor from '@/components/Md/MdEditor/index.vue'

type FormType = Partial<UpdateExplainReq>

enum EmitsEnum {
  UPDATE_OPEN = 'update:open',
  OK = 'customOk',
}

interface EmitsType {
  (e: EmitsEnum.UPDATE_OPEN, open: boolean): void
  (e: EmitsEnum.OK): void
}

interface PropsType {
  open: boolean
  questionId: number
  explainId?: number
  explain?: ExplainItem | null | undefined
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  questionId: 0,
  explainId: undefined,
  explain: undefined,
})

const emits = defineEmits<EmitsType>()

const isOpen = ref(false)

const formRef = ref()

const formInitData: FormType = {
  id: 0,
  explainContent: '',
}

const formState = reactive<FormType>({
  ...formInitData,
})

const resetForm = () => {
  Object.assign(formState, formInitData)
  formRef.value?.clearValidate()
}

watch([() => props.open], () => {
  isOpen.value = props.open
  resetForm()

  if (props.open) {
    formState.explainContent = props.explain?.explainContent || ''
  }
})

const rules = ref({
  explainContent: [
    { required: true, message: '题解主体不能为空', trigger: 'blur' },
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
    const params = Object.assign(
      {
        explainProblemId: props.questionId,
      },
      toRaw(formState)
    )
    if (props.explainId) {
      tips = '修改成功'
      params.id = props.explainId
      await updateExplainApi(params as UpdateExplainReq)
    } else {
      await addExplainApi(params as AddExplainReq)
    }
    message.success(tips)
    isOpen.value = false
    emits(EmitsEnum.OK)
    handleCancel()
  } catch (error: any) {
    console.log(error)
  }
}

const handleExplainContentChange = (value) => {
  formState.explainContent = value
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
