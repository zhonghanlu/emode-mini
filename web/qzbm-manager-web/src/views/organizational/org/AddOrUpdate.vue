<template>
  <a-modal
    v-model:open="isOpen"
    :title="orgId ? '修改机构' : '新增机构'"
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
        <a-col :span="24">
          <a-form-item
            label="机构名称"
            name="orgName"
            :labelCol="FOMR_ITEM_LABEL_COL_LARGE"
            :wrapperCol="FOMR_ITEM_WRAPPER_COL_LARGE"
          >
            <a-input
              v-model:value="formState.orgName"
              placeholder="请输入机构名称"
              allowClear
            />
          </a-form-item>
        </a-col>
      </a-row>
      <a-row>
        <a-col :span="24">
          <a-form-item
            label="机构地址"
            name="orgAddress"
            :labelCol="FOMR_ITEM_LABEL_COL_LARGE"
            :wrapperCol="FOMR_ITEM_WRAPPER_COL_LARGE"
          >
            <a-input
              v-model:value="formState.orgAddress"
              placeholder="请输入机构地址"
              allowClear
            />
          </a-form-item>
        </a-col>
      </a-row>
      <a-row>
        <a-col :span="12">
          <a-form-item label="机构经度" name="orgLatitude">
            <a-input
              v-model:value="formState.orgLatitude"
              placeholder="请输入机构经度"
              allowClear
            />
          </a-form-item>
        </a-col>
        <a-col :span="12">
          <a-form-item label="机构纬度" name="orgLongitude">
            <a-input
              v-model:value="formState.orgLongitude"
              placeholder="请输入机构纬度"
              allowClear
            />
          </a-form-item>
        </a-col>
      </a-row>
      <a-row>
        <a-col :span="12">
          <a-form-item label="负责人A" name="orgHeadA">
            <a-input
              v-model:value="formState.orgHeadA"
              placeholder="请输入负责人A"
              allowClear
            />
          </a-form-item>
        </a-col>
        <a-col :span="12">
          <a-form-item label="负责人B" name="orgHeadB">
            <a-input
              v-model:value="formState.orgHeadB"
              placeholder="请输入负责人B"
              allowClear
            />
          </a-form-item>
        </a-col>
      </a-row>
      <a-row>
        <a-col :span="24">
          <a-form-item
            label="机构描述"
            name="orgDescribed"
            :labelCol="FOMR_ITEM_LABEL_COL_LARGE"
            :wrapperCol="FOMR_ITEM_WRAPPER_COL_LARGE"
          >
            <a-textarea
              v-model:value="formState.orgDescribed"
              placeholder="请输入机构描述"
              allowClear
              :rows="4"
            />
          </a-form-item>
        </a-col>
      </a-row>
      <a-row>
        <a-col :span="12">
          <a-form-item label="机构状态" name="orgStatus">
            <a-select
              v-model:value="formState.orgStatus"
              placeholder="请选择机构状态"
              allowClear
              :options="yesOrNoOrIgnoreList"
            />
          </a-form-item>
        </a-col>
        <a-col :span="12">
          <a-form-item label="营业执照" name="orgBusinessLicenseId">
            <UploadImage
              :urls="images"
              :max="1"
              @change="handleUploadImageChange"
              @delete="handleUploadImageDelete"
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
  computed,
} from 'vue'
import { message } from 'ant-design-vue'
import {
  addOrgApi,
  updateOrgApi,
  getOrgDetailApi,
} from '@/api/organizational/org/org'
import { AddOrgReq, UpdateOrgReq } from '@/api/organizational/org/org.d'
import { yesOrNoOrIgnoreList } from '@/utils/typeDataText'
import UploadImage from '@/components/UploadImage/index.vue'
import { YesOrNoOrIgnoreEnum } from '@/api/types.d'
import {
  FOMR_ITEM_LABEL_COL,
  FOMR_ITEM_LABEL_COL_LARGE,
  FOMR_ITEM_WRAPPER_COL,
  FOMR_ITEM_WRAPPER_COL_LARGE,
} from '@/utils/constants'
import { filePrefix } from '@/utils/file'

type FormType = UpdateOrgReq & {
  orgBusinessLicenseUrl?: string
}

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
  orgId?: number
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  orgId: undefined,
})

const emits = defineEmits<EmitsType>()

const isOpen = ref(false)

const formRef = ref()

const selectedKeys = ref<number[]>([])

const formInitData: FormType = {
  id: 0,
  orgName: '',
  orgAddress: '',
  orgBusinessLicenseId: 0,
  orgDescribed: '',
  orgHeadA: '',
  orgHeadB: '',
  orgLatitude: '',
  orgLongitude: '',
  orgStatus: YesOrNoOrIgnoreEnum.IGNORE,
}

const formState = reactive<FormType>({
  ...formInitData,
})

const images = computed(() => {
  return formState.orgBusinessLicenseId && formState.orgBusinessLicenseUrl
    ? [formState.orgBusinessLicenseUrl]
    : []
})

const resetForm = () => {
  Object.assign(formState, formInitData)
  formRef.value?.clearValidate()
}

const getDetail = async (orgId: number) => {
  const { data: res } = await getOrgDetailApi({ id: orgId })
  const { data } = res
  formState.orgName = data.orgName || ''
  formState.orgAddress = data.orgAddress || ''
  formState.orgBusinessLicenseId = data.orgBusinessLicenseId || 0
  formState.orgBusinessLicenseUrl = data.orgBusinessLicenseUrl
    ? `${filePrefix}${data.orgBusinessLicenseUrl}`
    : ''
  formState.orgDescribed = data.orgDescribed || ''
  formState.orgHeadA = data.orgHeadA || ''
  formState.orgHeadB = data.orgHeadB || ''
  formState.orgLatitude = data.orgLatitude || ''
  formState.orgLongitude = data.orgLongitude || ''
  formState.orgStatus = data.orgStatus || YesOrNoOrIgnoreEnum.IGNORE
}

watch([() => props.open], () => {
  isOpen.value = props.open
  resetForm()
  if (props.open && props.orgId) {
    getDetail(props.orgId)
  }
})

const rules = ref({
  orgName: [{ required: true, message: '机构名称不能为空', trigger: 'blur' }],
  orgAddress: [
    { required: true, message: '机构地址不能为空', trigger: 'blur' },
  ],
})

const handleCancel = () => {
  emits(EmitsEnum.UPDATE_OPEN, isOpen.value)
}

const handleOk = async () => {
  console.log(formState, selectedKeys.value)
  const valid = await formRef.value.validate()
  if (!valid) {
    return
  }
  try {
    let tips = '新增成功'
    const params = Object.assign({}, toRaw(formState))
    if (props.orgId) {
      tips = '修改成功'
      params.id = props.orgId
      await updateOrgApi(params as UpdateOrgReq)
    } else {
      await addOrgApi(params as AddOrgReq)
    }
    message.success(tips)
    isOpen.value = false
    emits(EmitsEnum.OK)
    handleCancel()
  } catch (error: any) {
    console.log(error)
  }
}

const handleUploadImageChange = ({ url, id }: { url: string; id: number }) => {
  formState.orgBusinessLicenseId = id
  formState.orgBusinessLicenseUrl = url
}

const handleUploadImageDelete = () => {
  formState.orgBusinessLicenseId = 0
  formState.orgBusinessLicenseUrl = ''
}

onMounted(() => {
  resetForm()
})
</script>

<style lang="scss" scoped></style>
