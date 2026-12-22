<template>
  <a-modal
    v-model:open="isOpen"
    title="操作日志详情"
    :maskClosable="false"
    :width="800"
  >
    <a-form :labelCol="{ span: 7 }" :wrapperCol="{ span: 17 }">
      <a-row gutter="25">
        <a-col :span="8">
          <a-form-item label="操作id">
            <span>{{ dataInfo?.requestId }}</span>
          </a-form-item>
        </a-col>
        <a-col :span="8">
          <a-form-item label="用户账户名">
            <span>{{ dataInfo?.username }}</span>
          </a-form-item>
        </a-col>
        <a-col :span="8">
          <a-form-item label="请求类型">
            <span>{{ dataInfo?.optMethod }}</span>
          </a-form-item>
        </a-col>
      </a-row>
      <a-row gutter="25">
        <a-col :span="8">
          <a-form-item label="请求地址">
            <span>{{ dataInfo?.optUrl }}</span>
          </a-form-item>
        </a-col>
        <a-col :span="8">
          <a-form-item label="请求状态">
            <span>{{ dataInfo?.optStatus }}</span>
          </a-form-item>
        </a-col>
        <a-col :span="8">
          <a-form-item label="请求时间">
            <span>{{ dataInfo?.optTime }}</span>
          </a-form-item>
        </a-col>
      </a-row>
      <a-row>
        <a-col :span="24">
          <a-form-item
            :labelCol="{ span: 2 }"
            :wrapperCol="{ span: 22 }"
            label="请求参数"
          >
            <div class="json-box">
              <JsonViewer :value="optBody" :expand-depth="10"></JsonViewer>
            </div>
          </a-form-item>
        </a-col>
      </a-row>
    </a-form>
  </a-modal>
</template>

<script setup lang="ts">
import { defineProps, ref, withDefaults, watch, computed } from 'vue'
import { OptItem } from '@/api/system/log/log.d'
import JsonViewer from 'vue-json-viewer'

interface PropsType {
  dataInfo?: Partial<OptItem>
  open: boolean
}
enum EmitsEnum {
  UPDATE_OPEN = 'update:open',
}

interface EmitsType {
  (e: EmitsEnum.UPDATE_OPEN, open: boolean): void
}
const emits = defineEmits<EmitsType>()
const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  dataInfo: undefined,
})

watch([() => props.open], () => {
  isOpen.value = props.open
})

const isOpen = ref(false)

watch([isOpen], () => {
  emits(EmitsEnum.UPDATE_OPEN, isOpen.value)
})

const optBody = computed(() =>
  props?.dataInfo?.optBody ? JSON.parse(props.dataInfo.optBody) : null
)
</script>

<style lang="scss" scoped>
.json-box {
  max-height: 400px;
  overflow: auto;
}
</style>
