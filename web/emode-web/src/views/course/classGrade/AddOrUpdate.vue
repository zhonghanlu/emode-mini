<template>
  <a-modal
    v-model:open="isOpen"
    :title="classGradeId ? '修改班级' : '新增班级'"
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
          <a-form-item label="班级名称" name="classGradeName">
            <a-input
              v-model:value="formState.classGradeName"
              placeholder="请输入班级名称"
              allowClear
            />
          </a-form-item>
          <a-form-item label="教师" name="teaId">
            <a-select
              v-model:value="formState.teaId"
              show-search
              placeholder="请选择教师"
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
          <a-form-item label="时效类型" name="classGradeType">
            <a-select
              v-model:value="formState.classGradeType"
              placeholder="请选择时效类型"
              :options="classGradeTypeList"
            />
          </a-form-item>
          <a-form-item
            v-if="classGradeId"
            label="班级状态"
            name="classGradeStatus"
          >
            <a-select
              v-model:value="formState.classGradeStatus"
              placeholder="请选择班级状态"
              :options="classGradeStatusList"
            />
          </a-form-item>
          <a-form-item label="特殊授课时间" name="specialIntentionCurTime">
            <a-select
              v-model:value="formState.specialIntentionCurTime"
              placeholder="请选择意特殊授课时间"
              mode="multiple"
              max-tag-count="responsive"
              :options="intentionTimeList"
            />
          </a-form-item>
        </a-col>
        <a-col :span="12">
          <a-form-item label="教室" name="classroomId">
            <a-select
              v-model:value="formState.classroomId"
              show-search
              placeholder="请选择教室"
              allowClear
              :filter-option="false"
              :not-found-content="classroomState.loading ? undefined : null"
              :options="classroomState.data"
              :fieldNames="{ label: 'roomName', value: 'id' }"
              @search="getClassroomList"
              @change="handleClassroomChange"
            >
              <template v-if="classroomState.loading" #notFoundContent>
                <a-spin size="small" />
              </template>
            </a-select>
          </a-form-item>
          <a-form-item label="课程类型" name="curType">
            <a-select
              v-model:value="formState.curType"
              placeholder="请选择课程类型"
              :options="courseTypeList"
            />
          </a-form-item>
          <a-form-item label="意向时间" name="intentionCurTime">
            <a-select
              v-model:value="formState.intentionCurTime"
              placeholder="请选择意向时间"
              :options="intentionTimeList"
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
import {
  addClassGradeApi,
  updatetClassGradeApi,
  getClassGradeDetailApi,
} from '@/api/course/classGrade/classGrade'
import {
  AddClassGradeReq,
  UpdateClassGradeReq,
} from '@/api/course/classGrade/classGrade.d'
import { getTeacherPageListApi } from '@/api/organizational/teacher/teacher'
import { Teacher } from '@/api/organizational/teacher/teacher.d'
import { getClassroomPageListApi } from '@/api/organizational/classroom/classroom'
import { Classroom } from '@/api/organizational/classroom/classroom.d'
import {
  classGradeStatusList,
  classGradeTypeList,
  courseTypeList,
  intentionTimeList,
} from '@/utils/typeDataText'
import { debounce } from '@/utils/index'
import { FOMR_ITEM_LABEL_COL, FOMR_ITEM_WRAPPER_COL } from '@/utils/constants'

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
  classGradeId?: number
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  classGradeId: undefined,
})

const emits = defineEmits<EmitsType>()

const isOpen = ref(false)

const formRef = ref()

const teaState = ref<{
  loading: boolean
  data: Teacher[]
}>({
  loading: false,
  data: [],
})

const classroomState = ref<{
  loading: boolean
  data: Classroom[]
}>({
  loading: false,
  data: [],
})

const formInitData: UpdateClassGradeReq = {
  id: 0,
  classGradeName: '',
  teaId: undefined,
  teaName: '',
  classroomId: undefined,
  classroomName: '',
  curType: undefined,
  classGradeType: undefined,
  intentionCurTime: undefined,
  classGradeStatus: undefined,
  specialIntentionCurTime: [],
}

const formState = reactive<UpdateClassGradeReq>({
  ...formInitData,
})

const resetForm = () => {
  Object.assign(formState, formInitData)
  formRef.value?.clearValidate()
}

const getDetail = async (classGradeId: number) => {
  console.log(classGradeId)
  const { data: res } = await getClassGradeDetailApi({ id: classGradeId })
  const { data } = res
  formState.classGradeName = data?.classGradeName || ''
  formState.teaId = data?.teaId
  formState.teaName = data?.teaName || ''
  formState.classroomId = data?.classroomId
  formState.curType = data?.curType
  formState.classGradeType = data?.classGradeType
  formState.intentionCurTime = data?.intentionCurTime
  formState.classGradeStatus = data?.classGradeStatus
  formState.specialIntentionCurTime = data?.specialIntentionCurTime || []
}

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

const getClassroomList = debounce(
  async (roomName: string) => {
    try {
      classroomState.value.loading = true
      const res = await getClassroomPageListApi({
        pageNum: 1,
        pageSize: 1000,
        roomName,
      })
      classroomState.value.data = res.data?.data?.records || []
    } catch (error) {
      console.log(error)
      classroomState.value.data = []
    }
    classroomState.value.loading = false
  },
  300,
  true
)

const init = async () => {
  getTeaList()
  getClassroomList()
}

watch([() => props.open], async () => {
  isOpen.value = props.open
  resetForm()
  if (props.open) {
    init()
  }
  if (props.open && props.classGradeId) {
    getDetail(props.classGradeId)
  }
})

const rules = ref({
  classGradeName: [
    { required: true, message: '学生姓名不能为空', trigger: 'blur' },
  ],
  teaId: [{ required: true, message: '教师名称不能为空', trigger: 'blur' }],
  classroomId: [
    { required: true, message: '教室名称不能为空', trigger: 'blur' },
  ],
  classGradeType: [
    { required: true, message: '时效不能为空', trigger: 'blur' },
  ],
  curType: [{ required: true, message: '课程类型不能为空', trigger: 'blur' }],
  intentionCurTime: [
    { required: true, message: '意向时间不能为空', trigger: 'blur' },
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
    if (props.classGradeId) {
      tips = '修改成功'
      params.id = props.classGradeId
      await updatetClassGradeApi(params as UpdateClassGradeReq)
    } else {
      await addClassGradeApi(params as AddClassGradeReq)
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

const handleClassroomChange = (value: number, option: Classroom) => {
  formState.classroomName = option?.roomName || ''
}

onMounted(() => {
  resetForm()
})
</script>

<style lang="scss" scoped></style>
