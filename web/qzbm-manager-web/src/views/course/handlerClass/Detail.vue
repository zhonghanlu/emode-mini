<template>
  <a-modal
    v-model:open="isOpen"
    title="待分班详情"
    :maskClosable="false"
    :width="500"
    :footer="null"
    @ok="handleOk"
    @cancel="handleCancel"
  >
    <a-form
      ref="formRef"
      labelAlign="right"
      :labelCol="FOMR_ITEM_LABEL_COL"
      :wrapperCol="FOMR_ITEM_WRAPPER_COL"
    >
      <a-form-item label="学生姓名">
        <span>{{ detailInfo?.stuName }}</span>
      </a-form-item>
      <a-form-item label="意向上课时间">
        <span>{{ getIntentionTimeByText(detailInfo?.intentionCurTime) }}</span>
      </a-form-item>
      <a-form-item label="课程类型">
        <span>{{ getCourseTypeByText(detailInfo?.curType) }}</span>
      </a-form-item>
      <a-form-item label="课程归属类型">
        <span>{{ getClassGradeTypeByText(detailInfo?.productType) }}</span>
      </a-form-item>
      <a-form-item label="分班状态">
        <span>
          {{ getHandlerClassStatusByText(detailInfo?.handlerClassStatus) }}
        </span>
      </a-form-item>
      <a-form-item label="核销时间">
        <span>{{ detailInfo?.consumeTime }}</span>
      </a-form-item>
    </a-form>
  </a-modal>
</template>

<script lang="ts" setup>
import { ref, watch, defineProps, withDefaults, defineEmits } from 'vue'
import {
  getIntentionTimeByText,
  getHandlerClassStatusByText,
  getCourseTypeByText,
  getClassGradeTypeByText,
} from '@/utils/typeDataText'
import { FOMR_ITEM_LABEL_COL, FOMR_ITEM_WRAPPER_COL } from '@/utils/constants'
import { getHandlerClassDetailApi } from '@/api/course/handlerClass/handlerClass'
import { HandlerClassDetailRes } from '@/api/course/handlerClass/handlerClass.d'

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
  handlerClassId: number
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  handlerClassId: undefined,
})

const emits = defineEmits<EmitsType>()

const isOpen = ref(false)

const formRef = ref()

const detailInfo = ref<HandlerClassDetailRes | null>(null)

const getDetail = async (id: number) => {
  try {
    const res = await getHandlerClassDetailApi({ id })
    detailInfo.value = res.data?.data
  } catch (error) {
    console.log(error)
    detailInfo.value = null
  }
}

watch([() => props.open], async () => {
  isOpen.value = props.open
  if (props.open) {
    getDetail(props.handlerClassId)
  }
})

const handleCancel = () => {
  emits(EmitsEnum.UPDATE_OPEN, isOpen.value)
}

const handleOk = async () => {
  handleCancel()
}
</script>

<style lang="scss" scoped></style>
