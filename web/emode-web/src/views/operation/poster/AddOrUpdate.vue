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
      <a-form-item label="绘画人" name="posterOptName">
        <a-input
          v-model:value="formState.posterOptName"
          placeholder="请输入绘画人"
          allowClear
        />
      </a-form-item>
      <a-form-item label="海报类型" name="posterType">
        <a-select
          v-model:value="formState.posterType"
          placeholder="请选择海报类型"
          :options="posterTypeList"
        />
      </a-form-item>
      <a-form-item label="海报状态" name="posterStatus">
        <a-select
          v-model:value="formState.posterStatus"
          placeholder="请选择海报状态"
          :options="posterStatusList"
        />
      </a-form-item>
      <a-form-item
        v-show="formState.posterType === PosterTypeEnum.UP_WINDOW"
        label="跳转地址"
        name="jumpUrl"
      >
        <a-input
          v-model:value="formState.jumpUrl"
          placeholder="请输入跳转地址"
          allowClear
        />
      </a-form-item>
      <a-form-item label="图片" name="posterFileId">
        <UploadImage
          :urls="images"
          @change="handleUploadImageChange"
          @delete="handleUploadImageDelete"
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
  computed,
} from 'vue'
import { message } from 'ant-design-vue'
import {
  addPosterApi,
  updatePosterApi,
  getPosterDetailApi,
} from '@/api/operation/poster/poster'
import {
  AddPosterReq,
  PosterTypeEnum,
  UpdatePosterReq,
} from '@/api/operation/poster/poster.d'
import { posterStatusList, posterTypeList } from '@/utils/typeDataText'
import { FOMR_ITEM_LABEL_COL, FOMR_ITEM_WRAPPER_COL } from '@/utils/constants'
import UploadImage from '@/components/UploadImage/index.vue'

type FormType = Partial<UpdatePosterReq>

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
  posterFileId: undefined,
  posterUrl: '',
  posterType: undefined,
  posterStatus: undefined,
  posterOptName: '',
  jumpUrl: '',
}

const formState = reactive<FormType>({
  ...formInitData,
})

const images = computed(() => {
  return formState.posterUrl ? [formState.posterUrl] : []
})

const resetForm = () => {
  Object.assign(formState, formInitData)
  formRef.value?.clearValidate()
}

const getDetail = async (posterId: number) => {
  const { data: res } = await getPosterDetailApi({ id: posterId })
  const { data } = res
  formState.posterUrl = data.posterUrl || ''
  formState.posterFileId = data.posterFileId || undefined
  formState.posterType = data.posterType || undefined
  formState.posterStatus = data.posterStatus || undefined
  formState.posterOptName = data.posterOptName || ''
  formState.jumpUrl = data.jumpUrl || ''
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
  posterOptName: [
    { required: true, message: '绘画人不能为空', trigger: 'blur' },
  ],
  posterStatus: [
    { required: true, message: '海报状态不能为空', trigger: 'change' },
  ],
  posterType: [
    { required: true, message: '海报类型不能为空', trigger: 'change' },
  ],
  posterFileId: [
    { required: false, message: '图片不能为空', trigger: 'change' },
  ],
  jumpUrl: [{ required: false, message: '跳转地址', trigger: 'blur' }],
})

watch([() => formState.posterType], () => {
  rules.value.jumpUrl[0].required =
    formState.posterType === PosterTypeEnum.UP_WINDOW

  if (formState.posterType !== PosterTypeEnum.UP_WINDOW) {
    formState.jumpUrl = ''
  }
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
      await updatePosterApi(params as UpdatePosterReq)
    } else {
      await addPosterApi(params as AddPosterReq)
    }
    message.success(tips)
    isOpen.value = false
    emits(EmitsEnum.OK)
    handleCancel()
  } catch (error: any) {
    console.log(error)
  }
}

const handleUploadImageChange = ({ id, url }: { id: number; url: string }) => {
  formState.posterUrl = url
  formState.posterFileId = id
}

const handleUploadImageDelete = () => {
  formState.posterUrl = ''
  formState.posterFileId = undefined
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
