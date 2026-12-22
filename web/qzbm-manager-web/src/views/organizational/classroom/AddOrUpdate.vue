<template>
  <a-modal
    v-model:open="isOpen"
    :title="classroomId ? '修改教室' : '新增教室'"
    :maskClosable="false"
    :width="800"
    @ok="handleOk"
    @cancel="handleCancel"
  >
    <a-form
      ref="formRef"
      :model="formState"
      :rules="rules"
      :labelCol="{ span: 5 }"
      :wrapperCol="{ span: 19 }"
    >
      <a-row gutter="25">
        <a-col :span="12">
          <a-form-item label="教室名称" name="roomName">
            <a-input
              v-model:value="formState.roomName"
              placeholder="请输入教室名称"
              allowClear
            />
          </a-form-item>
          <a-form-item label="教室状态" name="roomStatus">
            <a-select
              v-model:value="formState.roomStatus"
              placeholder="请选择教室状态"
              :options="enableOrDisableByList"
            />
          </a-form-item>
        </a-col>
        <a-col :span="12">
          <a-form-item label="教室容量" name="roomSize">
            <a-input-number
              v-model:value="formState.roomSize"
              placeholder="请输入教室容量"
              allowClear
              :min="0"
            />
          </a-form-item>
        </a-col>
      </a-row>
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
  addClassroomApi,
  updateClassroomApi,
  getClassroomDetailApi,
} from '@/api/organizational/classroom/classroom'
import {
  AddClassroomReq,
  UpdateClassroomReq,
} from '@/api/organizational/classroom/classroom.d'
import { EnableOrDisableEnum } from '@/api/types.d'
import { enableOrDisableByList } from '@/utils/typeDataText'

type FormType = Partial<UpdateClassroomReq>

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
  classroomId?: number
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  classroomId: undefined,
})

const emits = defineEmits<EmitsType>()

const isOpen = ref(false)

const formRef = ref()

const formInitData: UpdateClassroomReq = {
  id: 0,
  roomName: '',
  roomStatus: EnableOrDisableEnum.ENABLE,
  roomSize: 0,
}

const formState = reactive<FormType>({
  ...formInitData,
})

const resetForm = () => {
  Object.assign(formState, formInitData)
  formRef.value?.clearValidate()
}

const getDetail = async (roomId: number) => {
  const { data: res } = await getClassroomDetailApi({ id: roomId })
  const { data } = res
  formState.roomName = data.roomName
  formState.roomSize = data.roomSize
  formState.roomStatus = data.roomStatus
}

watch([() => props.open], () => {
  isOpen.value = props.open
  resetForm()
  if (props.open && props.classroomId) {
    getDetail(props.classroomId)
  }
})

const rules = ref({
  roomName: [{ required: true, message: '教室名称不能为空', trigger: 'blur' }],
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
    if (props.classroomId) {
      tips = '修改成功'
      params.id = props.classroomId
      await updateClassroomApi(params as UpdateClassroomReq)
    } else {
      await addClassroomApi(params as AddClassroomReq)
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
