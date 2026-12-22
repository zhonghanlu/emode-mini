<template>
  <a-modal
    v-model:open="isOpen"
    :title="patriarchId ? '修改家长' : '新增家长'"
    :maskClosable="false"
    :width="800"
    @ok="handleOk"
    @cancel="handleCancel"
  >
    <a-form
      ref="formRef"
      :model="formState"
      :rules="rules"
      :labelCol="FOMR_ITEM_LABEL_COL"
      :wrapperCol="FOMR_ITEM_WRAPPER_COL"
    >
      <a-row>
        <a-col :span="12">
          <a-form-item label="家长姓名" name="patName">
            <a-input
              v-model:value="formState.patName"
              placeholder="请输入家长姓名"
              allowClear
            />
          </a-form-item>
        </a-col>
        <a-col :span="12">
          <a-form-item label="家长手机" name="patPhone">
            <a-input
              v-model:value="formState.patPhone"
              placeholder="请输入家长手机"
              allowClear
            />
          </a-form-item>
        </a-col>
      </a-row>
      <a-row>
        <a-col :span="24">
          <a-form-item
            label="家长地址"
            name="patAddress"
            :labelCol="FOMR_ITEM_LABEL_COL_LARGE"
            :wrapperCol="FOMR_ITEM_WRAPPER_COL_LARGE"
          >
            <a-input
              v-model:value="formState.patAddress"
              placeholder="请输入家长地址"
              allowClear
            />
          </a-form-item>
        </a-col>
      </a-row>
      <a-row>
        <a-col :span="12">
          <a-form-item label="家长微信" name="patWx">
            <a-input
              v-model:value="formState.patWx"
              placeholder="请输入家长微信"
              allowClear
            />
          </a-form-item>
        </a-col>
        <a-col :span="12">
          <a-form-item label="头像" name="patAvatarId">
            <UserAvatar
              v-if="isOpen"
              :default-avatar-url="formState.patAvatarUrl"
              @ok="handlePatAvatarOK"
            />
          </a-form-item>
        </a-col>
      </a-row>
    </a-form>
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
  onMounted,
  toRaw,
} from 'vue'
import { message } from 'ant-design-vue'
import type { Rule } from 'ant-design-vue/es/form'
import {
  addPatriarchApi,
  updatePatriarchApi,
  getPatriarchDetailApi,
} from '@/api/organizational/patriarch/patriarch'
import {
  AddPatriarchReq,
  UpdatePatriarchReq,
} from '@/api/organizational/patriarch/patriarch.d'
import {
  FOMR_ITEM_LABEL_COL,
  FOMR_ITEM_LABEL_COL_LARGE,
  FOMR_ITEM_WRAPPER_COL,
  FOMR_ITEM_WRAPPER_COL_LARGE,
} from '@/utils/constants'
import { filePrefix } from '@/utils/file'
import { defaultAvatarId, defaultAvatarUrl } from '@/utils/anatar'
import UserAvatar from '@/views/system/user/profile/userAvatar.vue'
import { validPhone } from '@/utils/validate'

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
  patriarchId?: number
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  patriarchId: undefined,
})

const emits = defineEmits<EmitsType>()

const isOpen = ref(false)

const formRef = ref()

const formInitData: UpdatePatriarchReq = {
  id: 0,
  patName: '',
  patPhone: '',
  patAvatarId: defaultAvatarId,
  patAvatarUrl: defaultAvatarUrl,
  patAddress: '',
  patWx: '',
}

const formState = reactive<UpdatePatriarchReq>({
  ...formInitData,
})

const resetForm = () => {
  Object.assign(formState, formInitData)
  formRef.value?.clearValidate()
}

const getDetail = async (patriarchId: number) => {
  const { data: res } = await getPatriarchDetailApi({ id: patriarchId })
  const { data } = res
  formState.patName = data.patName || ''
  formState.patPhone = data.patPhone || ''
  formState.patAvatarId = data.patAvatarId || 0
  formState.patAvatarUrl = data.patAvatarUrl
    ? `${filePrefix}${data.patAvatarUrl}`
    : ''
  formState.patAddress = data.patAddress || ''
  formState.patWx = data.patWx || ''
}

watch([() => props.open], () => {
  isOpen.value = props.open
  resetForm()
  if (props.open && props.patriarchId) {
    getDetail(props.patriarchId)
  }
})

const validatePatPhone = async (_rule: Rule, value: string) => {
  if (!validPhone(value)) {
    return Promise.reject('请输入正确格式的手机号码')
  }
  return Promise.resolve()
}

const rules = ref({
  patName: [{ required: true, message: '家长姓名不能为空', trigger: 'blur' }],
  patPhone: [
    { required: true, message: '家长手机不能为空', trigger: 'blur' },
    { validator: validatePatPhone, trigger: 'blur' },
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
    delete params.patAvatarUrl
    if (props.patriarchId) {
      tips = '修改成功'
      params.id = props.patriarchId
      await updatePatriarchApi(params as UpdatePatriarchReq)
    } else {
      await addPatriarchApi(params as AddPatriarchReq)
    }
    message.success(tips)
    isOpen.value = false
    emits(EmitsEnum.OK)
    handleCancel()
  } catch (error: any) {
    console.log(error)
  }
}

const handlePatAvatarOK = (url: string, id: number) => {
  formState.patAvatarId = id
}

onMounted(() => {
  resetForm()
})
</script>

<style lang="scss" scoped></style>
