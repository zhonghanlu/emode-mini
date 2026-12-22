<template>
  <a-modal
    v-model:open="isOpen"
    :title="teacherId ? '修改教师' : '新增教师'"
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
          <a-form-item label="教师姓名" name="teaName">
            <a-input
              v-model:value="formState.teaName"
              placeholder="请输入教师姓名"
              allowClear
            />
          </a-form-item>
          <a-form-item label="邮箱" name="teaEmail">
            <a-input
              v-model:value="formState.teaEmail"
              placeholder="请输入邮箱"
              allowClear
            />
          </a-form-item>
          <a-form-item label="归属机构" name="teaOrgId">
            <a-select
              v-model:value="formState.teaOrgId"
              show-search
              placeholder="请选择归属机构"
              allowClear
              :filter-option="false"
              :not-found-content="orgState.loading ? undefined : null"
              :options="orgState.data"
              :fieldNames="{ label: 'orgName', value: 'id' }"
              @search="getOrgList"
              @change="handleTeaOrgIdChange"
            >
              <template v-if="orgState.loading" #notFoundContent>
                <a-spin size="small" />
              </template>
            </a-select>
          </a-form-item>
        </a-col>
        <a-col :span="12">
          <a-form-item label="手机号码" name="teaPhone">
            <a-input
              v-model:value="formState.teaPhone"
              placeholder="请输入手机号码"
              allowClear
            />
          </a-form-item>
          <a-form-item label="性别" name="sex">
            <a-select
              v-model:value="formState.sex"
              placeholder="请选择性别"
              :options="sexList"
            />
          </a-form-item>
          <a-form-item label="头像" name="teaAvatarId">
            <UserAvatar
              v-if="isOpen"
              :default-avatar-url="formState.teaAvatarUrl"
              @ok="handleTeaAvatarOK"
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
  addTeacherApi,
  updateTeacherApi,
  getTeacherDetailApi,
} from '@/api/organizational/teacher/teacher'
import {
  AddTeacherReq,
  UpdateTeacherReq,
} from '@/api/organizational/teacher/teacher.d'
import { getOrgPageListApi } from '@/api/organizational/org/org'
import { Org } from '@/api/organizational/org/org.d'
import { sexList } from '@/utils/typeDataText'
import { FOMR_ITEM_LABEL_COL, FOMR_ITEM_WRAPPER_COL } from '@/utils/constants'
import { filePrefix } from '@/utils/file'
import { SexEnum } from '@/api/login/login.d'
import { debounce } from '@/utils/index'
import { defaultAvatarId, defaultAvatarUrl } from '@/utils/anatar'
import UserAvatar from '@/views/system/user/profile/userAvatar.vue'
import { validEmail, validPhone } from '@/utils/validate'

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
  teacherId?: number
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  teacherId: undefined,
})

const emits = defineEmits<EmitsType>()

const isOpen = ref(false)

const orgState = ref<{
  loading: boolean
  data: Org[]
}>({
  loading: false,
  data: [],
})

const formRef = ref()

const formInitData: UpdateTeacherReq = {
  id: 0,
  teaName: '',
  teaPhone: '',
  teaAvatarId: defaultAvatarId,
  teaAvatarUrl: defaultAvatarUrl,
  teaEmail: '',
  teaOrgId: undefined,
  teaOrgName: '',
  sex: SexEnum.UNKNOWN,
}

const formState = reactive<UpdateTeacherReq>({
  ...formInitData,
})

const resetForm = () => {
  Object.assign(formState, formInitData)
  formRef.value?.clearValidate()
}

const getDetail = async (teacherId: number) => {
  const { data: res } = await getTeacherDetailApi({ id: teacherId })
  const { data } = res
  formState.teaName = data.teaName || ''
  formState.teaPhone = data.teaPhone || ''
  formState.teaAvatarId = data.teaAvatarId || 0
  formState.teaAvatarUrl = data.teaAvatarUrl
    ? `${filePrefix}${data.teaAvatarUrl}`
    : ''
  formState.teaEmail = data.teaEmail || ''
  formState.teaOrgId = data.teaOrgId || undefined
  formState.teaOrgName = data.teaOrgName || ''
  formState.sex = data.sex || SexEnum.UNKNOWN
}

watch([() => props.open], () => {
  isOpen.value = props.open
  resetForm()
  if (props.open && props.teacherId) {
    getDetail(props.teacherId)
  }
})

const validateTeaPhone = async (_rule: Rule, value: string) => {
  if (!validPhone(value)) {
    return Promise.reject('请输入正确格式的手机号码')
  }
  return Promise.resolve()
}

const validateTeaEmail = async (_rule: Rule, value: string) => {
  if (!value) {
    return Promise.resolve()
  }
  if (!validEmail(value)) {
    return Promise.reject('请输入正确格式的邮箱')
  }
  return Promise.resolve()
}

const rules = ref({
  teaName: [{ required: true, message: '教师姓名不能为空', trigger: 'blur' }],
  teaPhone: [
    { required: true, message: '手机号码不能为空', trigger: 'blur' },
    { validator: validateTeaPhone, trigger: 'blur' },
  ],
  teaEmail: [{ validator: validateTeaEmail, trigger: 'blur' }],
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
    delete params.teaAvatarUrl
    if (props.teacherId) {
      tips = '修改成功'
      params.id = props.teacherId
      await updateTeacherApi(params as UpdateTeacherReq)
    } else {
      await addTeacherApi(params as AddTeacherReq)
    }
    message.success(tips)
    isOpen.value = false
    emits(EmitsEnum.OK)
    handleCancel()
  } catch (error: any) {
    console.log(error)
  }
}

const handleTeaAvatarOK = (url: string, id: number) => {
  formState.teaAvatarId = id
}

const handleTeaOrgIdChange = (value: number, option: Org) => {
  console.log(option, 'option')
  formState.teaOrgName = option?.orgName || ''
}

const getOrgList = debounce(
  async (orgName: string) => {
    try {
      orgState.value.loading = true
      const res = await getOrgPageListApi({
        pageNum: 1,
        pageSize: 1000,
        orgName,
      })
      orgState.value.data = res.data?.data?.records || []
    } catch (error) {
      console.log(error)
      orgState.value.data = []
    }
    orgState.value.loading = false
  },
  300,
  true
)

onMounted(() => {
  resetForm()
  getOrgList('')
})
</script>

<style lang="scss" scoped></style>
