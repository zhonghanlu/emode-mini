<template>
  <a-modal
    v-model:open="isOpen"
    :title="courseId ? '修改课程' : '新增课程'"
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
          <a-form-item label="课程名称" name="courseName">
            <a-input
              v-model:value="formState.courseName"
              placeholder="请输入课程名称"
              allowClear
            />
          </a-form-item>
          <a-form-item label="开始时间" name="courseStartTime">
            <a-date-picker
              v-model:value="formState.courseStartTime"
              class="w-100P"
              placeholder="请选择开始时间"
              valueFormat="YYYY-MM-DD HH:mm:00"
              format="YYYY-MM-DD HH:mm"
              :show-time="{ format: 'HH:mm' }"
            />
          </a-form-item>
          <a-form-item label="班级人数" name="classPersonSize">
            <a-input-number
              v-model:value="formState.classPersonSize"
              class="w-100P-i"
              placeholder="请输入班级人数"
              allowClear
              :min="0"
            />
          </a-form-item>
          <a-form-item label="教室" name="classRoomId">
            <a-select
              v-model:value="formState.classRoomId"
              show-search
              placeholder="请选择教室"
              allowClear
              :filter-option="false"
              :not-found-content="classroomState.loading ? undefined : null"
              :options="classroomState.data"
              :fieldNames="{ label: 'roomName', value: 'id' }"
              @search="getClassrommList"
              @change="handleClassroomChange"
            >
              <template v-if="classroomState.loading" #notFoundContent>
                <a-spin size="small" />
              </template>
            </a-select>
          </a-form-item>
          <a-form-item v-if="courseId" label="课程状态" name="courseStatus">
            <a-select
              v-model:value="formState.courseStatus"
              placeholder="请选择课程状态"
              :options="courseStatusList"
            />
          </a-form-item>
        </a-col>
        <a-col :span="12">
          <a-form-item label="课程类型" name="courseType">
            <a-select
              v-model:value="formState.courseType"
              placeholder="请选择课程类型"
              :options="courseTypeList"
            />
          </a-form-item>
          <a-form-item label="结束时间" name="courseEndTime">
            <a-date-picker
              v-model:value="formState.courseEndTime"
              class="w-100P"
              placeholder="请选择结束时间"
              valueFormat="YYYY-MM-DD HH:mm:00"
              format="YYYY-MM-DD HH:mm"
              :show-time="{ format: 'HH:mm' }"
            />
          </a-form-item>
          <a-form-item label="班级" name="classGradeId">
            <a-select
              v-model:value="formState.classGradeId"
              show-search
              placeholder="请选择班级"
              allowClear
              :filter-option="false"
              :not-found-content="classGradeState.loading ? undefined : null"
              :options="classGradeState.data"
              :fieldNames="{ label: 'classGradeName', value: 'id' }"
              @search="getClassGradeList"
              @change="handleClassGradeChange"
            >
              <template v-if="classGradeState.loading" #notFoundContent>
                <a-spin size="small" />
              </template>
            </a-select>
          </a-form-item>
          <a-form-item label="教师" name="teaId">
            <a-select
              v-model:value="formState.teaId"
              show-search
              placeholder="请选择教师"
              allowClear
              :filter-option="false"
              :not-found-content="teacherState.loading ? undefined : null"
              :options="teacherState.data"
              :fieldNames="{ label: 'teaName', value: 'id' }"
              @search="getTeacherList"
              @change="handleTeacherChange"
            >
              <template v-if="teacherState.loading" #notFoundContent>
                <a-spin size="small" />
              </template>
            </a-select>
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
  addCourseApi,
  updatedCourseApi,
  getCourseDetailApi,
} from '@/api/course/up/up'
import { AddCourseReq, UpdatedCourseReq } from '@/api/course/up/up.d'
import { getClassroomPageListApi } from '@/api/organizational/classroom/classroom'
import { Classroom } from '@/api/organizational/classroom/classroom.d'
import { getTeacherPageListApi } from '@/api/organizational/teacher/teacher'
import { Teacher } from '@/api/organizational/teacher/teacher.d'
import { getClassGradePageListApi } from '@/api/course/classGrade/classGrade'
import { ClassGrade } from '@/api/course/classGrade/classGrade.d'
import { courseTypeList, courseStatusList } from '@/utils/typeDataText'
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
  courseId?: number
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  courseId: undefined,
})

const emits = defineEmits<EmitsType>()

const isOpen = ref(false)

const formRef = ref()

const classroomState = ref<{
  loading: boolean
  data: Classroom[]
}>({
  loading: false,
  data: [],
})

const teacherState = ref<{
  loading: boolean
  data: Teacher[]
}>({
  loading: false,
  data: [],
})

const classGradeState = ref<{
  loading: boolean
  data: ClassGrade[]
}>({
  loading: false,
  data: [],
})

const formInitData: UpdatedCourseReq = {
  id: 0,
  courseName: '',
  courseType: undefined,
  courseStartTime: '',
  courseEndTime: '',
  classPersonSize: 0,
  classRoomId: undefined,
  classRoomName: '',
  teaId: undefined,
  teaName: '',
  classGradeId: undefined,
  classGradeName: '',
  courseStatus: undefined,
  weekOne: undefined,
}

const formState = reactive<UpdatedCourseReq>({
  ...formInitData,
})

const resetForm = () => {
  Object.assign(formState, formInitData)
  formRef.value?.clearValidate()
}

const getDetail = async (courseId: number) => {
  const { data: res } = await getCourseDetailApi({ id: courseId })
  const { data } = res
  formState.courseName = data.courseName || ''
  formState.courseType = data.courseType
  formState.courseStartTime = data.courseStartTime || ''
  formState.courseEndTime = data.courseEndTime || ''
  formState.classPersonSize = data.classPersonSize || 0
  formState.classRoomId = data.classRoomId || undefined
  formState.classRoomName = data.classRoomName || ''
  formState.teaId = data.teaId || undefined
  formState.teaName = data.teaName || ''
  formState.classGradeId = data.classGradeId || undefined
  formState.classGradeName = data.classGradeName || ''
  formState.courseStatus = data.courseStatus || undefined
  formState.weekOne = data.weekOne || undefined
}

const getClassrommList = debounce(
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

const getTeacherList = debounce(
  async (teaName: string) => {
    try {
      classroomState.value.loading = true
      const res = await getTeacherPageListApi({
        pageNum: 1,
        pageSize: 1000,
        teaName,
      })
      teacherState.value.data = res.data?.data?.records || []
    } catch (error) {
      console.log(error)
      classroomState.value.data = []
    }
    classroomState.value.loading = false
  },
  300,
  true
)

const getClassGradeList = debounce(
  async (classGradeName: string) => {
    try {
      classroomState.value.loading = true
      const res = await getClassGradePageListApi({
        pageNum: 1,
        pageSize: 1000,
        classGradeName,
      })
      classGradeState.value.data = res.data?.data?.records || []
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
  getClassrommList()
  getTeacherList()
  getClassGradeList()
}

watch([() => props.open], async () => {
  isOpen.value = props.open
  resetForm()
  if (props.open) {
    init()
  }
  if (props.open && props.courseId) {
    getDetail(props.courseId)
  }
})

const rules = ref({
  courseName: [
    { required: true, message: '课程名称不能为空', trigger: 'blur' },
  ],
  courseStartTime: [
    { required: true, message: '开始时间不能为空', trigger: 'change' },
  ],
  courseEndTime: [
    { required: true, message: '结束时间不能为空', trigger: 'change' },
  ],
  courseType: [
    { required: true, message: '课程类型不能为空', trigger: 'change' },
  ],
  classGradeId: [
    { required: true, message: '班级不能为空', trigger: 'change' },
  ],
  teaId: [{ required: true, message: '教师不能为空', trigger: 'change' }],
  classRoomId: [{ required: true, message: '教室不能为空', trigger: 'change' }],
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
    if (props.courseId) {
      tips = '修改成功'
      params.id = props.courseId
      await updatedCourseApi(params as UpdatedCourseReq)
    } else {
      await addCourseApi(params as AddCourseReq)
    }
    message.success(tips)
    isOpen.value = false
    emits(EmitsEnum.OK)
    handleCancel()
  } catch (error: any) {
    console.log(error)
  }
}

const handleTeacherChange = (value: number, option: Teacher) => {
  formState.teaName = option?.teaName || ''
}

const handleClassroomChange = (value: number, option: Classroom) => {
  formState.classRoomName = option?.roomName || ''
}

const handleClassGradeChange = (value: number, option: ClassGrade) => {
  formState.classGradeName = option?.classGradeName || ''
}

onMounted(() => {
  resetForm()
})
</script>

<style lang="scss" scoped></style>
