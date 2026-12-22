<template>
  <a-modal
    v-model:open="isOpen"
    :title="labelId ? '修改分类' : '新增分类'"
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
      <a-form-item label="分类" name="categoryId">
        <a-tree-select
          v-model:value="formState.categoryId"
          :tree-data="treeData"
          :fieldNames="{
            label: 'categoryName',
            value: 'id',
            children: 'children',
          }"
          placeholder="请选择分类"
          tree-default-expand-all
        />
      </a-form-item>
      <a-form-item label="标签名称" name="labelName">
        <a-input
          v-model:value="formState.labelName"
          placeholder="请输入标签名称"
          allowClear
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
  addLabelApi,
  updateLabelApi,
  getLabelDetailApi,
} from '@/api/student/label/label'
import { AddLabelReq, UpdateLabelReq } from '@/api/student/label/label.d'
import { getCategoryTreeApi } from '@/api/student/category/category'
import { Category } from '@/api/student/category/category.d'
import { FOMR_ITEM_LABEL_COL, FOMR_ITEM_WRAPPER_COL } from '@/utils/constants'

type FormType = Partial<UpdateLabelReq>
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
  labelId?: number
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  labelId: undefined,
})

const emits = defineEmits<EmitsType>()

const isOpen = ref(false)

const formRef = ref()

const treeData = ref<Category | null>(null)

const formInitData: FormType = {
  id: 0,
  categoryName: '',
  categoryId: undefined,
  labelName: '',
}

const formState = reactive<FormType>({
  ...formInitData,
})

const resetForm = () => {
  Object.assign(formState, formInitData)
  formRef.value?.clearValidate()
}

const getDetail = async (labelId: number) => {
  const { data: res } = await getLabelDetailApi({ id: labelId })
  const { data } = res
  formState.labelName = data.labelName || ''
  formState.categoryName = data.categoryName || ''
  formState.categoryId = data.categoryId || 0
}

const getCategoryTree = async () => {
  const { data: res } = await getCategoryTreeApi()
  const { data } = res
  treeData.value = data
}

watch([() => props.open], () => {
  isOpen.value = props.open
  resetForm()
  if (props.open) {
    getCategoryTree()

    if (props.labelId) {
      getDetail(props.labelId)
    }
  }
})

const rules = ref({
  labelName: [{ required: true, message: '标签名称不能为空', trigger: 'blur' }],
  categoryId: [{ required: true, message: '分类不能为空', trigger: 'blur' }],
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
    if (props.labelId) {
      tips = '修改成功'
      params.id = props.labelId
      await updateLabelApi(params as UpdateLabelReq)
    } else {
      await addLabelApi(params as AddLabelReq)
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
