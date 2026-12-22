<template>
  <a-modal
    v-model:open="isOpen"
    :title="teaId ? '修改商品' : '新增商品'"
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
          <a-form-item label="老师" name="teaId">
            <a-select
              v-model:value="formState.teaId"
              show-search
              placeholder="请选择老师"
              allowClear
              :filter-option="false"
              :not-found-content="teaState.loading ? undefined : null"
              :options="teaState.data"
              :fieldNames="{ label: 'teaName', value: 'id' }"
              @search="getTeaList"
              @change="handleTeaChange"
            >
              <template v-if="teaState.loading" #notFoundContent>
                <a-spin size="small" />
              </template>
            </a-select>
          </a-form-item>
          <a-form-item label="空闲时间" name="leisureTime">
            <a-input
              v-model:value="formState.leisureTime"
              placeholder="请输入空闲时间"
              allowClear
            />
          </a-form-item>
        </a-col>
        <a-col :span="12">
          <a-form-item label="授课范围" name="giveClassType">
            <a-select
              v-model:value="formState.giveClassType"
              placeholder="请选择授课范围"
              :options="courseTypeList"
              mode="multiple"
            />
          </a-form-item>
        </a-col>
      </a-row>
      <a-row>
        <a-col :span="24">
          <a-form-item
            label="详细介绍"
            name="courseDetail"
            :labelCol="FOMR_ITEM_LABEL_COL_LARGE"
            :wrapperCol="FOMR_ITEM_WRAPPER_COL_LARGE"
          >
            <CustomEditor v-model:value="formState.tutorDetail" />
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
  addTutorTeacherApi,
  updateTutorTeacherApi,
  getTutorTeacherDetailApi,
} from '@/api/edu/tutorTeacher/tutorTeacher'
import {
  AddTutorTeacherReq,
  UpdateTutorTeacherReq,
} from '@/api/edu/tutorTeacher/tutorTeacher.d'
import { getTeacherPageListApi } from '@/api/organizational/teacher/teacher'
import { Teacher } from '@/api/organizational/teacher/teacher.d'
import { courseTypeList } from '@/utils/typeDataText'
import {
  FOMR_ITEM_LABEL_COL,
  FOMR_ITEM_WRAPPER_COL,
  FOMR_ITEM_LABEL_COL_LARGE,
  FOMR_ITEM_WRAPPER_COL_LARGE,
} from '@/utils/constants'
import { debounce } from '@/utils/index'
import CustomEditor from '@/components/CustomEditor/index.vue'

type FormType = Partial<UpdateTutorTeacherReq>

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
  teaId?: number
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  teaId: undefined,
})

const emits = defineEmits<EmitsType>()

const isOpen = ref(false)

const formRef = ref()

const formInitData: FormType = {
  id: 0,
  teaId: undefined,
  teaName: '',
  giveClassType: [],
  leisureTime: '',
  tutorDetail: '',
}

const formState = reactive<FormType>({
  ...formInitData,
})

const resetForm = () => {
  Object.assign(formState, formInitData)
  formRef.value?.clearValidate()
}

const getDetail = async (teaId: number) => {
  const { data: res } = await getTutorTeacherDetailApi({ id: teaId })
  const { data } = res
  formState.teaName = data.teaName || ''
  formState.teaId = data.teaId || undefined
  try {
    formState.giveClassType = data.giveClassType
      ? JSON.parse(data.giveClassType as string)
      : []
  } catch (error) {
    console.log(error)
    formState.giveClassType = []
  }
  formState.leisureTime = data.leisureTime || ''
  formState.tutorDetail = data.tutorDetail || ''
}

const teaState = ref<{
  loading: boolean
  data: Teacher[]
}>({
  loading: false,
  data: [],
})

const getTeaList = debounce(
  async (teaName: string) => {
    try {
      teaState.value.loading = true
      const res = await getTeacherPageListApi({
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
    getTeaList()
    if (props.teaId) {
      getDetail(props.teaId)
    }
  }
})

const rules = ref({
  teaId: [{ required: true, message: '老师不能为空', trigger: 'change' }],
  giveClassType: [
    { required: true, message: '授课范围不能为空', trigger: 'change' },
  ],
  leisureTime: [
    { required: true, message: '空闲时间不能为空', trigger: 'blur' },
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
    params.giveClassType = JSON.stringify(params.giveClassType || [])
    if (props.teaId) {
      tips = '修改成功'
      params.id = props.teaId
      await updateTutorTeacherApi(params as UpdateTutorTeacherReq)
    } else {
      await addTutorTeacherApi(params as AddTutorTeacherReq)
    }
    message.success(tips)
    isOpen.value = false
    emits(EmitsEnum.OK)
    handleCancel()
  } catch (error: any) {
    console.log(error)
  }
}

const handleTeaChange = (value: number, option: Teacher) => {
  formState.teaName = option?.teaName || ''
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
