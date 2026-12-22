<template>
  <a-modal
    v-model:open="isOpen"
    title="补课"
    :maskClosable="false"
    :width="1000"
    @cancel="handleCancel"
  >
    <a-form
      ref="formRef"
      :model="formState"
      :labelCol="FOMR_ITEM_LABEL_COL"
      :wrapperCol="FOMR_ITEM_WRAPPER_COL"
    >
      <a-card class="small-space mb-32-i" title="补课基本信息">
        <a-row>
          <a-col :span="12">
            <a-form-item label="补课名称">
              <span>{{ repairInfo?.repairName }}</span>
            </a-form-item>
            <a-form-item label="开始时间">
              <span>{{ repairInfo?.repairStartTime }}</span>
            </a-form-item>
            <a-form-item label="周几">
              <span>{{ getWeekOneByText(repairInfo?.weekOne) }}</span>
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="课程类型">
              <span>{{ getCourseTypeByText(repairInfo?.curType) }}</span>
            </a-form-item>
            <a-form-item label="结束时间">
              <span>{{ repairInfo?.repairEndTime }}</span>
            </a-form-item>
            <a-form-item label="补课状态">
              <span>{{ getRepairStatusByText(repairInfo?.repairStatus) }}</span>
            </a-form-item>
          </a-col>
        </a-row>
      </a-card>
      <a-card class="small-space mb-32-i" title="讲义与作业">
        <UploadFile
          :urls="fileList"
          :max="10"
          @change="handleUploadFileChange"
          @delete="handleUploadFileDelete"
        />
      </a-card>
    </a-form>

    <template #footer>
      <a-button @click="hanldeRepairFinish">补课结束</a-button>
      <a-button type="primary" @click="handleOk">确认</a-button>
    </template>
  </a-modal>
</template>

<script lang="ts" setup>
import {
  ref,
  watch,
  defineProps,
  withDefaults,
  defineEmits,
  reactive,
} from 'vue'
import { message } from 'ant-design-vue'
import {
  getRepairDetailApi,
  uploadFileApi,
  finishRepairApi,
} from '@/api/course/repair/repair'
import { UploadFileReq, Repair } from '@/api/course/repair/repair.d'
import {
  getCourseTypeByText,
  getWeekOneByText,
  getRepairStatusByText,
} from '@/utils/typeDataText'
import { FOMR_ITEM_LABEL_COL, FOMR_ITEM_WRAPPER_COL } from '@/utils/constants'
import { filePrefix } from '@/utils/file'
import UploadFile from '@/components/UploadFile/index.vue'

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
  repairId?: number
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  repairId: undefined,
})

const emits = defineEmits<EmitsType>()

const isOpen = ref(false)

const formRef = ref()

const fileList = ref<string[]>([])

const formInitData: UploadFileReq = {
  repairId: 0,
  fileIdList: [],
}

const formState = reactive<UploadFileReq>({
  ...formInitData,
})

const resetForm = () => {
  Object.assign(formState, formInitData)
  formRef.value?.clearValidate()
}

const repairInfo = ref<Repair | null>(null)

const getDetail = async (repairId: number) => {
  console.log(repairId)
  const { data: res } = await getRepairDetailApi({ id: repairId })
  const { data } = res
  repairInfo.value = data
  formState.fileIdList = data.bmRepairRelationFileVoList.map((item) => item.id)
  fileList.value = data.bmRepairRelationFileVoList.map(
    (item) => `${filePrefix}${item.fileUrl}`
  )
}

const init = async () => {}

watch([() => props.open], async () => {
  isOpen.value = props.open
  resetForm()
  if (props.open) {
    init()
  }
  if (props.open && props.repairId) {
    getDetail(props.repairId)
  }
})

const handleCancel = () => {
  emits(EmitsEnum.UPDATE_OPEN, isOpen.value)
}

const handleOk = async () => {
  isOpen.value = false
  emits(EmitsEnum.UPDATE_OPEN, isOpen.value)
  emits(EmitsEnum.OK)
}

const uploadFile = async () => {
  try {
    await uploadFileApi({
      repairId: props.repairId as number,
      fileIdList: formState.fileIdList,
    })
  } catch (error) {
    console.log(error)
  }
}

const handleUploadFileChange = (fileInfo: { id: number }, files: string[]) => {
  fileList.value = files
  formState.fileIdList.push(fileInfo.id)
  uploadFile()
}

const handleUploadFileDelete = (
  url: string,
  delIndex: number,
  files: string[]
) => {
  fileList.value = files
  formState.fileIdList = formState.fileIdList.filter(
    (item, index) => index !== delIndex
  )
  uploadFile()
}

const hanldeRepairFinish = async () => {
  try {
    await finishRepairApi({
      repairId: props.repairId as number,
    })
    message.success('补课结束')
    isOpen.value = false
    emits(EmitsEnum.UPDATE_OPEN, isOpen.value)
    emits(EmitsEnum.OK)
  } catch (error) {
    console.log(error)
  }
}
</script>

<style lang="scss" scoped></style>
