<template>
  <a-modal
    v-model:open="isOpen"
    :title="applyId ? '修改商品' : '新增商品'"
    :maskClosable="false"
    :width="1000"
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
          <a-form-item label="申请人" name="applyStuId">
            <a-select
              v-model:value="formState.applyStuId"
              show-search
              placeholder="请选择申请人"
              allowClear
              :filter-option="false"
              :not-found-content="stuState.loading ? undefined : null"
              :options="stuState.data"
              :fieldNames="{ label: 'stuName', value: 'id' }"
              @search="getStuList"
              @change="handleStuChange"
            >
              <template v-if="stuState.loading" #notFoundContent>
                <a-spin size="small" />
              </template>
            </a-select>
          </a-form-item>
          <a-form-item label="申请科目" name="applySubject">
            <a-select
              v-model:value="formState.applySubject"
              placeholder="请选择申请科目"
              :options="courseTypeList"
            />
          </a-form-item>
          <a-form-item label="消耗课时" name="expendClassHour">
            <a-input-number
              v-model:value="formState.expendClassHour"
              placeholder="请输入消耗课时"
              allowClear
              :min="0"
              :step="0.01"
              :precision="4"
            />
          </a-form-item>
        </a-col>
        <a-col :span="12">
          <a-form-item label="家教" name="applyTutorId">
            <a-select
              v-model:value="formState.applyTutorId"
              show-search
              placeholder="请选择家教"
              allowClear
              :filter-option="false"
              :not-found-content="teaState.loading ? undefined : null"
              :options="teaState.data"
              :fieldNames="{ label: 'teaName', value: 'teaId' }"
              @search="getTeaList"
              @change="handleTeaChange"
            >
              <template v-if="teaState.loading" #notFoundContent>
                <a-spin size="small" />
              </template>
            </a-select>
          </a-form-item>
          <a-form-item label="申请时间" name="applyTime">
            <a-range-picker
              v-model:value="formState.applyTime"
              :placeholder="['开始时间', '结束时间']"
              format="YYYY-MM-DD HH:mm"
              value-format="YYYY-MM-DD HH:mm"
              allowClear
            ></a-range-picker>
          </a-form-item>
          <a-form-item label="申请状态" name="applyStatus">
            <a-select
              v-model:value="formState.applyStatus"
              placeholder="请选择申请状态"
              :options="tutorApplyStatusList"
            />
          </a-form-item>
        </a-col>
      </a-row>
      <a-row>
        <a-col :span="24">
          <a-form-item
            label="申请地址"
            name="applyAddress"
            :labelCol="FOMR_ITEM_LABEL_COL_LARGE"
            :wrapperCol="FOMR_ITEM_WRAPPER_COL_LARGE"
          >
            <a-input
              v-model:value="formState.applyAddress"
              placeholder="请输入申请地址"
              allowClear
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
  addTutorApplyApi,
  updateTutorApplyApi,
  getTutorApplyDetailApi,
} from '@/api/edu/tutorApply/tutorApply'
import {
  AddTutorApplyReq,
  UpdateTutorApplyReq,
} from '@/api/edu/tutorApply/tutorApply.d'
import { getStuPageListApi } from '@/api/organizational/stu/stu'
import { Stu } from '@/api/organizational/stu/stu.d'
import { getTutorTeacherPageListApi } from '@/api/edu/tutorTeacher/tutorTeacher'
import { TutorTeacher } from '@/api/edu/tutorTeacher/tutorTeacher.d'
import { courseTypeList, tutorApplyStatusList } from '@/utils/typeDataText'
import {
  FOMR_ITEM_LABEL_COL,
  FOMR_ITEM_WRAPPER_COL,
  FOMR_ITEM_LABEL_COL_LARGE,
  FOMR_ITEM_WRAPPER_COL_LARGE,
} from '@/utils/constants'
import { debounce } from '@/utils/index'
import { formatPrice, num10000 } from '@/utils/util'

type FormType = Partial<UpdateTutorApplyReq>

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
  applyId?: number
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  applyId: undefined,
})

const emits = defineEmits<EmitsType>()

const isOpen = ref(false)

const formRef = ref()

const formInitData: FormType = {
  id: 0,
  applyStuId: undefined,
  applyName: '',
  applySubject: undefined,
  applyTime: [],
  applyTutorId: undefined,
  applyTutorTeaName: '',
  expendClassHour: 0,
  applyAddress: '',
  applyStatus: undefined,
}

const formState = reactive<FormType>({
  ...formInitData,
})

const resetForm = () => {
  Object.assign(formState, formInitData)
  formRef.value?.clearValidate()
}

const getDetail = async (applyId: number) => {
  const { data: res } = await getTutorApplyDetailApi({ id: applyId })
  const { data } = res
  formState.applyName = data.applyName || ''
  formState.applyStuId = data.applyStuId || undefined
  formState.applySubject = data.applySubject || undefined
  formState.applyTime = [data.applyStartTime, data.applyEndTime]
  formState.applyTutorId = data.applyTutorId || undefined
  formState.applyTutorTeaName = data.applyTutorTeaName || ''
  formState.expendClassHour = formatPrice(data.expendClassHour || 0)
  formState.applyAddress = data.applyAddress || ''
  formState.applyStatus = data.applyStatus || undefined
}

const stuState = ref<{
  loading: boolean
  data: Stu[]
}>({
  loading: false,
  data: [],
})

const getStuList = debounce(
  async (stuName: string) => {
    try {
      stuState.value.loading = true
      const res = await getStuPageListApi({
        pageNum: 1,
        pageSize: 1000,
        stuName,
      })
      stuState.value.data = res.data?.data?.records || []
    } catch (error) {
      console.log(error)
      stuState.value.data = []
    }
    stuState.value.loading = false
  },
  300,
  true
)

const teaState = ref<{
  loading: boolean
  data: TutorTeacher[]
}>({
  loading: false,
  data: [],
})

const getTeaList = debounce(
  async (teaName: string) => {
    try {
      teaState.value.loading = true
      const res = await getTutorTeacherPageListApi({
        pageNum: 1,
        pageSize: 1000,
        teaName,
      })
      teaState.value.data = res.data?.data?.records || []
    } catch (error) {
      console.log(error)
      teaState.value.data = []
    }
    teaState.value.loading = false
  },
  300,
  true
)

watch([() => props.open], () => {
  isOpen.value = props.open
  resetForm()
  if (props.open) {
    getStuList()
    getTeaList()
    if (props.applyId) {
      getDetail(props.applyId)
    }
  }
})

const applyTimeValidator = (_rule: any, value: string[]) => {
  if (!value || !value.length) {
    return Promise.reject('申请时间不能为空')
  }
  return Promise.resolve()
}

const rules = ref({
  applyStuId: [
    { required: true, message: '申请人不能为空', trigger: 'change' },
  ],
  applySubject: [
    { required: true, message: '申请科目不能为空', trigger: 'change' },
  ],
  applyTime: [
    {
      required: true,
      validator: applyTimeValidator,
      message: '申请时间不能为空',
      trigger: 'change',
    },
  ],
  applyTutorId: [
    { required: true, message: '家教不能为空', trigger: 'change' },
  ],
  expendClassHour: [
    { required: true, message: '消耗课时不能为空', trigger: 'blur' },
  ],
  applyAddress: [
    { required: true, message: '申请地址不能为空', trigger: 'blur' },
  ],
  applyStatus: [
    { required: true, message: '申请状态不能为空', trigger: 'change' },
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
    params.applyTime = (params.applyTime as string[]).join('--')
    params.expendClassHour = num10000(params.expendClassHour)
    if (props.applyId) {
      tips = '修改成功'
      params.id = props.applyId
      await updateTutorApplyApi(params as UpdateTutorApplyReq)
    } else {
      await addTutorApplyApi(params as AddTutorApplyReq)
    }
    message.success(tips)
    isOpen.value = false
    emits(EmitsEnum.OK)
    handleCancel()
  } catch (error: any) {
    console.log(error)
  }
}

const handleStuChange = (value: number, option: Stu) => {
  formState.applyName = option?.stuName || ''
}

const handleTeaChange = (value: number, option: TutorTeacher) => {
  formState.applyTutorTeaName = option?.teaName || ''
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
