<template>
  <a-modal
    v-model:open="isOpen"
    title="学生家长信息"
    :footer="null"
    width="80%"
  >
    <div class="patriarch-info">
      <a-card class="small-space mb-32-i" title="学生基本信息">
        <a-form layout="inline">
          <a-form-item label="学生姓名">{{ info?.stuName }}</a-form-item>
        </a-form>
      </a-card>
      <a-card class="small-space mb-32-i" title="家长信息">
        <PatriarchDetail :data-info="info?.bmPatriarchVo" />
      </a-card>
    </div>
  </a-modal>
</template>

<script setup lang="ts">
import { ref, defineProps, withDefaults, defineEmits, watch } from 'vue'
import { getStuPatriarchInfoApi } from '@/api/organizational/stu/stu'
import { StuPatriarchInfoRes } from '@/api/organizational/stu/stu.d'
import PatriarchDetail from '@/views/organizational/patriarch/components/Detail.vue'

interface PropsType {
  open: boolean
  stuId?: number
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  stuId: undefined,
})

const emits = defineEmits<{
  (event: 'update:open', value: boolean)
}>()

const isOpen = ref(false)

const info = ref<StuPatriarchInfoRes | null>(null)

const getPatriarchChildrenDetail = async (id: number) => {
  try {
    const res = await getStuPatriarchInfoApi({ id })
    info.value = res.data?.data
  } catch (error) {
    console.log(error)
    info.value = null
  }
}

watch([() => props.open], async () => {
  isOpen.value = props.open

  if (isOpen.value && props.stuId) {
    getPatriarchChildrenDetail(props.stuId)
  }
})

watch([() => isOpen.value], () => {
  emits('update:open', isOpen.value)
})
</script>

<style lang="scss" scoped></style>
