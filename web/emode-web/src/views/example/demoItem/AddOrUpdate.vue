<template>
  <a-modal
    v-model:open="isOpen"
    :title="demoItemId ? '编辑示例' : '新增示例'"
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
      <a-form-item label="名称" name="name">
        <a-input
          v-model:value="formState.name"
          placeholder="请输入名称"
          allow-clear
        />
      </a-form-item>
      <a-form-item label="编码" name="code">
        <a-input
          v-model:value="formState.code"
          placeholder="请输入编码"
          allow-clear
        />
      </a-form-item>
      <a-form-item label="状态" name="status">
        <a-select
          v-model:value="formState.status"
          placeholder="请选择状态"
          :options="statusOptions"
        />
      </a-form-item>
      <a-form-item label="排序" name="sort">
        <a-input-number
          v-model:value="formState.sort"
          :min="0"
          style="width: 100%"
        />
      </a-form-item>
      <a-form-item label="备注" name="remark">
        <a-textarea
          v-model:value="formState.remark"
          :rows="3"
          placeholder="请输入备注"
        />
      </a-form-item>
    </a-form>
  </a-modal>
</template>

<script setup lang="ts">
import { ref, reactive, watch, toRaw, defineEmits } from 'vue'
import type { SelectProps } from 'ant-design-vue'
import { message } from 'ant-design-vue'
import { YesOrNoEnum } from '@/api/types.d'
import { FOMR_ITEM_LABEL_COL, FOMR_ITEM_WRAPPER_COL } from '@/utils/constants'
import { getYesOrNoList } from '@/utils/typeDataText'
import {
  addDemoItemApi,
  updateDemoItemApi,
  getDemoItemDetailApi,
} from '@/api/example/demoItem/demoItem'
import {
  AddDemoItemRes,
  UpdateDemoItemRes,
} from '@/api/example/demoItem/demoItem.d'

type FormType = Partial<UpdateDemoItemRes>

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
  demoItemId?: number
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  demoItemId: undefined,
})

const emits = defineEmits<EmitsType>()
const isOpen = ref(false)
const loading = ref(false)
const formRef = ref()

const formInitData: FormType = {
  name: '',
  code: '',
  status: YesOrNoEnum.YES,
  sort: 0,
  remark: '',
}

const statusOptions = ref<SelectProps['options']>(
  getYesOrNoList('启用', '禁用')
)

const formState = reactive<FormType>({ ...formInitData })

const resetForm = () => {
  Object.assign(formState, formInitData)
  formRef.value?.clearValidate()
}

const getDetail = async (demoItemId: number) => {
  const { data: res } = await getDemoItemDetailApi({ id: demoItemId })
  const { data } = res
  formState.name = data.name
  formState.code = data.code
  formState.status = data.status
  formState.sort = data.sort
  formState.remark = data.remark
}

watch([() => props.open], () => {
  isOpen.value = props.open
  resetForm()
  if (props.open && props.demoItemId) {
    getDetail(props.demoItemId)
  }
})

const rules = ref({
  name: [{ required: true, message: '名称不能为空', trigger: 'blur' }],
  code: [{ required: true, message: '编码不能为空', trigger: 'blur' }],
  status: [{ required: true, message: '状态不能为空', trigger: 'change' }],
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
    if (props.demoItemId) {
      params.id = props.demoItemId
      await updateDemoItemApi(params as UpdateDemoItemRes)
      message.success('修改成功')
    } else {
      await addDemoItemApi(params as AddDemoItemRes)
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
