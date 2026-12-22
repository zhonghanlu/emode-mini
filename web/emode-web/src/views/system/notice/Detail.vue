<template>
  <a-modal
    v-model:open="isOpen"
    title="站内信息"
    :maskClosable="false"
    :width="800"
    cancelText=""
    @cancel="handleCancel"
  >
    <a-form
      ref="formRef"
      :model="dataInfo"
      :labelCol="{ span: 6 }"
      :wrapperCol="{ span: 18 }"
    >
      <a-row gutter="25">
        <a-col :span="12">
          <a-form-item label="消息标头">
            <span>{{ dataInfo?.title }}</span>
          </a-form-item>
          <a-form-item label="发送时间">
            <span>{{ dataInfo?.sendTime }}</span>
          </a-form-item>
        </a-col>
        <a-col :span="12">
          <a-form-item label="消息类型">
            <span>{{ getNoticeTypeText(dataInfo?.noticeType) }}</span>
          </a-form-item>
          <a-form-item label="消息状态">
            <span>
              {{ getMessageStatusText(dataInfo?.messageStatus) }}
            </span>
          </a-form-item>
        </a-col>
      </a-row>
      <a-form-item
        :labelCol="{ span: 3 }"
        :wrapperCol="{ span: 21 }"
        label="发送人"
      >
        <span>{{ dataInfo?.sendName }}</span>
      </a-form-item>
      <a-form-item
        :labelCol="{ span: 3 }"
        :wrapperCol="{ span: 21 }"
        label="接收人"
      >
        <span>{{ dataInfo?.receiveNameList?.join(', ') }}</span>
      </a-form-item>
      <a-form-item
        :labelCol="{ span: 3 }"
        :wrapperCol="{ span: 21 }"
        label="内容"
      >
        <span>{{ dataInfo?.content }}</span>
      </a-form-item>
    </a-form>
  </a-modal>
</template>

<script setup lang="ts">
import { ref, watch, defineProps, withDefaults, defineEmits } from 'vue'
import { getNoticeDetailApi } from '@/api/system/notice/notice'
import { Notice } from '@/api/system/notice/notice.d'
import {
  getMessageStatusText,
  getNoticeTypeText,
} from '~/src/utils/typeDataText'

enum EmitsEnum {
  UPDATE_OPEN = 'update:open',
}

interface EmitsType {
  (e: EmitsEnum.UPDATE_OPEN, open: boolean): void
}

interface PropsType {
  open: boolean
  noticeId?: number
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  noticeId: undefined,
})

const emits = defineEmits<EmitsType>()

const isOpen = ref(false)

const dataInfo = ref<Notice | undefined>()

const getNoticeDetail = async () => {
  const { data: res } = await getNoticeDetailApi({
    id: props.noticeId,
  })
  const { data } = res
  dataInfo.value = data
}

watch([() => props.open], () => {
  isOpen.value = props.open

  if (props.open) {
    getNoticeDetail()
  }
})

const handleCancel = () => {
  emits(EmitsEnum.UPDATE_OPEN, isOpen.value)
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
