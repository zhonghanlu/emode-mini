<template>
  <a-modal
    v-model:open="isOpen"
    :title="categoryId ? '修改分类' : '新增分类'"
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
      <a-form-item label="父级分类" name="parentId">
        <a-tree-select
          v-model:value="formState.parentId"
          :tree-data="treeData"
          :fieldNames="{
            label: 'categoryName',
            value: 'id',
            children: 'children',
          }"
          placeholder="请选择父级分类"
          tree-default-expand-all
        />
      </a-form-item>
      <a-form-item label="分类名称" name="categoryName">
        <a-input
          v-model:value="formState.categoryName"
          placeholder="请输入分类名称"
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
  addCategoryApi,
  updateCategoryApi,
  getCategoryDetailApi,
  getCategoryTreeApi,
} from '@/api/student/category/category'
import {
  AddCategoryReq,
  UpdateCategoryReq,
  Category,
} from '@/api/student/category/category.d'
import { FOMR_ITEM_LABEL_COL, FOMR_ITEM_WRAPPER_COL } from '@/utils/constants'

type FormType = Partial<UpdateCategoryReq>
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
  categoryId?: number
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  categoryId: undefined,
})

const emits = defineEmits<EmitsType>()

const isOpen = ref(false)

const formRef = ref()

const treeData = ref<Category | null>(null)

const formInitData: FormType = {
  id: 0,
  categoryName: '',
  parentId: 0,
}

const formState = reactive<FormType>({
  ...formInitData,
})

const resetForm = () => {
  Object.assign(formState, formInitData)
  formRef.value?.clearValidate()
}

const getDetail = async (categoryId: number) => {
  const { data: res } = await getCategoryDetailApi({ id: categoryId })
  const { data } = res
  formState.categoryName = data.categoryName || ''
  formState.parentId = data.parentId || 0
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

    if (props.categoryId) {
      getDetail(props.categoryId)
    }
  }
})

const rules = ref({
  categoryName: [
    { required: true, message: '分类名称不能为空', trigger: 'blur' },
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
    if (props.categoryId) {
      tips = '修改成功'
      params.id = props.categoryId
      await updateCategoryApi(params as UpdateCategoryReq)
    } else {
      await addCategoryApi(params as AddCategoryReq)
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
