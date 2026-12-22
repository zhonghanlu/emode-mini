<template>
  <a-modal
    v-model:open="isOpen"
    title="学生家长信息"
    width="80%"
    @ok="handleOk"
    @cancel="handleCancel"
  >
    <div class="patriarch-info">
      <a-card class="small-space mb-32-i" title="成功预分班数据">
        <PreHandlerClassList
          :list="placementClassData.bmPreHandlerClassVoList"
        />
      </a-card>
      <a-card class="small-space mb-32-i" title="失败预分班数据">
        <FailHandlerClassList
          :list="placementClassData.bmFailHandlerClassVoList"
        />
      </a-card>
    </div>
  </a-modal>
</template>

<script setup lang="ts">
import { ref, defineProps, withDefaults, defineEmits, watch } from 'vue'
import { message } from 'ant-design-vue'
import { placementConfirmedClassApi } from '@/api/course/handlerClass/handlerClass'
import {
  PlacementClassRes,
  PlacementConfirmedClassReq,
} from '@/api/course/handlerClass/handlerClass.d'
import PreHandlerClassList from '@/views/course/handlerClass/components/PreHandlerClassList.vue'
import FailHandlerClassList from '@/views/course/handlerClass/components/FailHandlerClassList.vue'

interface PropsType {
  open: boolean
  placementClassData?: PlacementClassRes
}

enum EmitsEnum {
  UPDATE_OPEN = 'update:open',
  OK = 'emitOk',
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  placementClassData: () => ({
    bmPreHandlerClassVoList: [],
    bmFailHandlerClassVoList: [],
  }),
})

const emits = defineEmits<{
  (event: EmitsEnum.UPDATE_OPEN, value: boolean)
  (event: EmitsEnum.OK)
}>()

const isOpen = ref(false)

watch([() => props.open], async () => {
  isOpen.value = props.open
})

watch([() => isOpen.value], () => {
  emits(EmitsEnum.UPDATE_OPEN, isOpen.value)
})

const handleCancel = () => {
  emits(EmitsEnum.UPDATE_OPEN, isOpen.value)
}

const handleOk = async () => {
  try {
    await placementConfirmedClassApi({
      bmPlacementConfirmedClassRequests: (
        props.placementClassData || []
      ).bmPreHandlerClassVoList.map((item) => {
        return {
          classGradeName: item.classGradeName,
          intentionCurTime: item.intentionCurTime,
          teacherId: item.teacherId,
          teacherName: item.teacherName,
          classroomId: item.classroomId,
          classroomName: item.classroomName,
          curType: item.curType,
          productType: item.productType,
          stuInfoList: item.stuInfoList,
        }
      }),
    } as PlacementConfirmedClassReq)
    message.success('分班成功')
    isOpen.value = false
    emits(EmitsEnum.OK)
    handleCancel()
  } catch (error: any) {
    console.log(error)
  }
}
</script>

<style lang="scss" scoped></style>
