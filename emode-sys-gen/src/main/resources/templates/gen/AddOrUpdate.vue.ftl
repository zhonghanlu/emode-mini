<template>
  <a-modal
    v-model:open="isOpen"
    :title="${businessId} ? '编辑${functionName}' : '新增${functionName}'"
    :confirm-loading="loading"
    @cancel="handleCancel"
    @ok="handleOk"
  >
    <a-form
      ref="formRef"
      :model="formState"
      :rules="rules"
      :label-col="FOMR_ITEM_LABEL_COL"
      :wrapper-col="FOMR_ITEM_WRAPPER_COL"
    >
<#list formColumns as col>
      <a-form-item label="${col.columnComment}" name="${col.propertyName}">
<#if col.string>
<#if col.text>
        <a-textarea
          v-model:value="formState.${col.propertyName}"
          :rows="3"
          placeholder="请输入${col.columnComment}"
        />
<#else>
        <a-input
          v-model:value="formState.${col.propertyName}"
          placeholder="请输入${col.columnComment}"
          allow-clear
        />
</#if>
<#elseif col.number>
        <a-input-number
          v-model:value="formState.${col.propertyName}"
          style="width: 100%"
        />
<#elseif col.bool>
        <a-switch v-model:checked="formState.${col.propertyName}" />
<#elseif col.date>
<#if col.dateTime>
        <a-date-picker
          v-model:value="formState.${col.propertyName}"
          show-time
          value-format="YYYY-MM-DD HH:mm:ss"
          style="width: 100%"
        />
<#else>
        <a-date-picker
          v-model:value="formState.${col.propertyName}"
          value-format="YYYY-MM-DD"
          style="width: 100%"
        />
</#if>
<#else>
        <a-input
          v-model:value="formState.${col.propertyName}"
          placeholder="请输入${col.columnComment}"
          allow-clear
        />
</#if>
      </a-form-item>
</#list>
    </a-form>
  </a-modal>
</template>

<script setup lang="ts">
import { ref, reactive, watch, toRaw, defineEmits } from 'vue'
import { message } from 'ant-design-vue'
import { FOMR_ITEM_LABEL_COL, FOMR_ITEM_WRAPPER_COL } from '@/utils/constants'
import {
  add${className}Api,
  update${className}Api,
  get${className}DetailApi,
} from '${apiImport}'
import {
  Add${className}Res,
  Update${className}Res,
} from '${apiImport}.d'

type FormType = Partial<Update${className}Res>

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
  ${businessId}?: number
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  ${businessId}: undefined,
})

const emits = defineEmits<EmitsType>()
const isOpen = ref(false)
const loading = ref(false)
const formRef = ref()

const formInitData: FormType = {
<#list formColumns as col>
  ${col.propertyName}: undefined,
</#list>
}

const formState = reactive<FormType>({ ...formInitData })

const resetForm = () => {
  Object.assign(formState, formInitData)
  formRef.value?.clearValidate()
}

const getDetail = async (id: number) => {
  const { data: res } = await get${className}DetailApi({ id })
  const { data } = res
<#list formColumns as col>
  formState.${col.propertyName} = data.${col.propertyName}
</#list>
}

watch(
  [() => props.open],
  () => {
    isOpen.value = props.open
    resetForm()
    if (props.open && props.${businessId}) {
      getDetail(props.${businessId})
    }
  }
)

const rules = ref({
<#list formColumns as col>
<#if col.required>
  ${col.propertyName}: [
    {
      required: true,
      message: '${col.columnComment}不能为空',
      trigger: '<#if col.date || col.number || col.bool>change<#else>blur</#if>',
    },
  ],
</#if>
</#list>
})

const handleCancel = () => {
  emits(EmitsEnum.UPDATE_OPEN, false)
}

const handleOk = async () => {
  try {
    await formRef.value.validate()
  } catch {
    return
  }
  loading.value = true
  try {
    const params = Object.assign({}, toRaw(formState))
    if (props.${businessId}) {
      params.${pkColumn.propertyName} = props.${businessId}
      await update${className}Api(params as Update${className}Res)
      message.success('修改成功')
    } else {
      await add${className}Api(params as Add${className}Res)
      message.success('新增成功')
    }
    emits(EmitsEnum.OK)
    isOpen.value = false
    emits(EmitsEnum.UPDATE_OPEN, false)
  } finally {
    loading.value = false
  }
}
</script>
