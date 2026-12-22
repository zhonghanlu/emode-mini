<template>
  <a-modal
    v-model:open="isOpen"
    title="文件上传"
    :maskClosable="false"
    :width="800"
    @ok="handleOk"
    @cancel="handleCancel"
  >
    <a-form
      ref="formRef"
      :model="formState"
      :rules="rules"
      :labelCol="{ span: 0 }"
      :wrapperCol="{ span: 24 }"
    >
      <a-form-item>
        <a-upload-dragger
          v-model:fileList="formState.file"
          name="file"
          :accept="accept"
          :customRequest="requestUpload"
          :multiple="false"
          :show-file-list="false"
          :before-upload="handleBeforeUpload"
          @change="handleUploadChange"
        >
          <template v-if="!url">
            <p class="ant-upload-drag-icon">
              <inbox-outlined></inbox-outlined>
            </p>
            <p class="ant-upload-text">点击选择文件或者拖入文件进行上传</p>
            <p class="ant-upload-hint">仅支持上传图片</p>
          </template>
          <template v-else>
            <img :src="url" />
          </template>
        </a-upload-dragger>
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
} from 'vue'
import { message } from 'ant-design-vue'
import type { UploadChangeParam, UploadFile } from 'ant-design-vue'
import { InboxOutlined } from '@ant-design/icons-vue'
import { uploadSingleMfBusinessApi } from '@/api/system/file/file'
import { filePrefix } from '@/utils/file'

interface FormType {
  file?: UploadFile[]
}
interface FileInfo {
  file: UploadFile
  id: number
  url: string
  fullUrl: string
}

enum EmitsEnum {
  UPDATE_OPEN = 'update:open',
  OK = 'uploadOk',
}

interface EmitsType {
  (e: EmitsEnum.UPDATE_OPEN, open: boolean): void

  (e: EmitsEnum.OK, fileInfo: FileInfo): void
}

interface PropsType {
  open: boolean
  accept?: string
  beforeUpload?: (file: File) => Promise<boolean>
  url?: string
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  accept: '*/*',
  beforeUpload: undefined,
  url: '',
})

const emits = defineEmits<EmitsType>()

const isOpen = ref(false)

const formRef = ref()

const formInitData: FormType = {
  file: [],
}

const formState = reactive<FormType>({
  ...formInitData,
})

const resetForm = () => {
  Object.assign(formState, formInitData)
}

watch([() => props.open], () => {
  isOpen.value = props.open
  resetForm()
})

const rules = ref({
  file: [
    {
      validator: (rule, value) => value.length > 0,
      message: '文件不能为空',
      trigger: 'change',
    },
  ],
})

const handleCancel = () => {
  emits(EmitsEnum.UPDATE_OPEN, isOpen.value)
}

const handleOk = async () => {
  const valid = await formRef.value.validate()
  if (!valid || !formState.file?.length) {
    return
  }
  const file = formState.file[0]
  try {
    file.status = 'uploading'
    const res = await uploadSingleMfBusinessApi(file.originFileObj as File)
    file.status = 'success'
    message.success('新增成功')
    isOpen.value = false
    const fileInfo: FileInfo = {
      file,
      id: res.data.data,
      url: file.name || '',
      fullUrl: `${filePrefix}${file.name}`,
    }
    emits(EmitsEnum.OK, fileInfo)
    handleCancel()
  } catch (error: any) {
    file.status = 'error'
    console.log(error)
  }
}

/** 上传预处理 */
const handleBeforeUpload = async (file: File) => {
  // if (file.type.indexOf('image/') === -1) {
  //   message.error('文件格式错误，请上传图片类型,如：JPG，PNG后缀的文件。', 5 * 1000)
  //   return Promise.reject(new Error('false'))
  // }

  if (props.beforeUpload && !(await props.beforeUpload(file))) {
    return Promise.reject(new Error('false'))
  }

  return Promise.resolve(file)
}

const handleUploadChange = ({ file }: UploadChangeParam) => {
  file.status = 'done'
  formState.file = [file]
}

const requestUpload = () => {
  return Promise.reject(new Error('false'))
  // do-nothing
}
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
