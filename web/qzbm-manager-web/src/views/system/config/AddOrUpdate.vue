<template>
  <a-modal
    v-model:open="isOpen"
    :title="configId ? '修改配置' : '新增配置'"
    :maskClosable="false"
    :width="500"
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
      <a-form-item label="配置名称" name="configName">
        <a-input
          v-model:value="formState.configName"
          placeholder="请输入配置名称"
          allowClear
        />
      </a-form-item>
      <a-form-item label="配置key" name="configKey">
        <a-input
          v-model:value="formState.configKey"
          placeholder="请输入配置key"
          allowClear
        />
      </a-form-item>
      <a-form-item label="实际值" name="configValue">
        <a-input
          v-model:value="formState.configValue"
          placeholder="请输入实际值"
          allowClear
        />
      </a-form-item>
      <a-form-item label="状态" name="configStatus">
        <a-select
          v-model:value="formState.configStatus"
          placeholder="请选择状态"
          :options="configStatusOptions"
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
import type { SelectProps } from 'ant-design-vue'
import {
  addConfigApi,
  updateConfigApi,
  getConfigDetailApi,
} from '@/api/system/config/config'
import { AddConfigRes, UpdateConfigRes } from '@/api/system/config/config.d'
import { YesOrNoEnum } from '@/api/types.d'
import { getYesOrNoList } from '@/utils/typeDataText'

type FormType = Partial<UpdateConfigRes>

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
  configId?: number
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  configId: undefined,
})

const emits = defineEmits<EmitsType>()

const isOpen = ref(false)

const formRef = ref()

const formInitData: FormType = {
  id: 0,
  configName: '',
  configKey: '',
  configValue: '',
  configStatus: YesOrNoEnum.YES,
}

const configStatusList = getYesOrNoList('启用', '禁用')

const configStatusOptions = ref<SelectProps['options']>(configStatusList)

const formState = reactive<FormType>({
  ...formInitData,
})

const resetForm = () => {
  Object.assign(formState, formInitData)
  formRef.value?.clearValidate()
}

const getDetail = async (configId: number) => {
  const { data: res } = await getConfigDetailApi({ id: configId })
  const { data } = res
  formState.configName = data.configName
  formState.configKey = data.configKey
  formState.configValue = data.configValue
  formState.configStatus = data.configStatus
}

watch([() => props.open], () => {
  isOpen.value = props.open
  resetForm()
  if (props.open) {
    if (props.configId) {
      getDetail(props.configId)
    }
  }
})

const rules = ref({
  configName: [
    { required: true, message: '配置名称不能为空', trigger: 'blur' },
  ],
  configKey: [{ required: true, message: '配置key不能为空', trigger: 'blur' }],
  configValue: [{ required: true, message: '真实值不能为空', trigger: 'blur' }],
  configStatus: [
    { required: true, message: '状态不能为空', trigger: 'change' },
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
    if (props.configId) {
      tips = '修改成功'
      params.id = props.configId
      await updateConfigApi(params as UpdateConfigRes)
    } else {
      await addConfigApi(params as AddConfigRes)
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
