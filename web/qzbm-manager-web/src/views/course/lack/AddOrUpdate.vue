<template>
  <a-modal
    v-model:open="isOpen"
    :title="lackId ? '修改缺课' : '新增缺课'"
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
              @search="getClassroomList"
              @change="handleClassGradeChange"
            >
              <template v-if="stuState.loading" #notFoundContent>
                <a-spin size="small" />
              </template>
            </a-select>
          </a-form-item>
          <a-form-item label="学生" name="stuId">
            <a-select
              v-model:value="formState.stuId"
              show-search
              placeholder="请选择学生"
              allowClear
              :filter-option="false"
              :not-found-content="stuState.loading ? undefined : null"
              :options="stuState.data"
              :fieldNames="{ label: 'stuName', value: 'id' }"
              @search="getTeaList"
              @change="handleStuChange"
            >
              <template v-if="stuState.loading" #notFoundContent>
                <a-spin size="small" />
              </template>
            </a-select>
          </a-form-item>
          <a-form-item label="周几" name="weekOne">
            <a-select
              v-model:value="formState.weekOne"
              placeholder="请选择周几"
              :options="weekOneList"
            />
          </a-form-item>
          <a-form-item label="开始时间" name="lackStartTime" validateFirst>
            <a-date-picker
              v-model:value="formState.lackStartTime"
              class="w-100P"
              placeholder="请选择开始时间"
              valueFormat="YYYY-MM-DD HH:mm:ss"
              format="YYYY-MM-DD HH:mm:ss"
              show-time
              @change="handleLackStartTimeChange"
            />
          </a-form-item>
        </a-col>
        <a-col :span="12">
          <a-form-item label="课程" name="curId">
            <a-select
              v-model:value="formState.curId"
              show-search
              placeholder="请选择课程"
              allowClear
              :filter-option="false"
              :not-found-content="courseState.loading ? undefined : null"
              :options="courseState.data"
              :fieldNames="{ label: 'courseName', value: 'id' }"
              @search="getCourseList"
              @change="handleCurChange"
            >
              <template v-if="courseState.loading" #notFoundContent>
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
          <a-form-item label="缺课状态" name="lackStatus">
            <a-select
              v-model:value="formState.lackStatus"
              placeholder="请选择缺课状态"
              :options="lackStatusList"
            />
          </a-form-item>
          <a-form-item label="结束时间" name="lackEndTime" validateFirst>
            <a-date-picker
              v-model:value="formState.lackEndTime"
              class="w-100P"
              placeholder="请选择结束时间"
              valueFormat="YYYY-MM-DD HH:mm:ss"
              format="YYYY-MM-DD HH:mm:ss"
              show-time
              @change="handleLackEndTimeChange"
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
  addLackApi,
  updateLackApi,
  getLackDetailApi,
} from '@/api/course/lack/lack'
import { AddLackReq, UpdateLackReq } from '@/api/course/lack/lack.d'
import { getStuPageListApi } from '@/api/organizational/stu/stu'
import { Stu } from '@/api/organizational/stu/stu.d'
import { getClassGradePageListApi } from '@/api/course/classGrade/classGrade'
import { ClassGrade } from '@/api/course/classGrade/classGrade.d'
import { getCoursePageListApi } from '@/api/course/up/up'
import { Course } from '@/api/course/up/up.d'
import {
  courseTypeList,
  lackStatusList,
  weekOneList,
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
  lackId?: number
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  lackId: undefined,
})

const emits = defineEmits<EmitsType>()

const isOpen = ref(false)

const formRef = ref()

const stuState = ref<{
  loading: boolean
  data: Stu[]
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

const courseState = ref<{
  loading: boolean
  data: Course[]
}>({
  loading: false,
  data: [],
})

const formInitData: UpdateLackReq = {
  id: 0,
  classGradeId: undefined,
  classGradeName: '',
  curType: undefined,
  curId: undefined,
  curName: '',
  weekOne: undefined,
  stuId: undefined,
  stuName: '',
  lackStatus: undefined,
  lackStartTime: '',
  lackEndTime: '',
}

const formState = reactive<UpdateLackReq>({
  ...formInitData,
})

const resetForm = () => {
  Object.assign(formState, formInitData)
  formRef.value?.clearValidate()
}

const getDetail = async (lackId: number) => {
  console.log(lackId)
  const { data: res } = await getLackDetailApi({ id: lackId })
  const { data } = res
  formState.classGradeId = data?.classGradeId
  formState.classGradeName = data?.classGradeName || ''
  formState.curId = data?.curId
  formState.curName = data?.curName || ''
  formState.stuId = data?.stuId
  formState.stuName = data?.stuName || ''
  formState.curType = data?.curType
  formState.weekOne = data?.weekOne
  formState.lackStatus = data?.lackStatus
  formState.lackStartTime = data?.lackStartTime || ''
  formState.lackEndTime = data?.lackEndTime || ''
}

const getTeaList = debounce(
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

const getClassroomList = debounce(
  async (classGradeName: string) => {
    try {
      classGradeState.value.loading = true
      const res = await getClassGradePageListApi({
        pageNum: 1,
        pageSize: 1000,
        classGradeName,
      })
      classGradeState.value.data = res.data?.data?.records || []
    } catch (error) {
      console.log(error)
      classGradeState.value.data = []
    }
    classGradeState.value.loading = false
  },
  300,
  true
)

const getCourseList = debounce(
  async (courseName: string) => {
    try {
      courseState.value.loading = true
      const res = await getCoursePageListApi({
        pageNum: 1,
        pageSize: 1000,
        courseName,
      })
      courseState.value.data = res.data?.data?.records || []
    } catch (error) {
      console.log(error)
      courseState.value.data = []
    }
    courseState.value.loading = false
  },
  300,
  true
)

const init = async () => {
  getTeaList()
  getClassroomList()
  getCourseList()
}

watch([() => props.open], async () => {
  isOpen.value = props.open
  resetForm()
  if (props.open) {
    init()
  }
  if (props.open && props.lackId) {
    getDetail(props.lackId)
  }
})

const validateTime = () => {
  if (
    !!formState.lackStartTime &&
    !!formState.lackEndTime &&
    new Date(formState.lackStartTime).valueOf() <
      new Date(formState.lackEndTime).valueOf()
  ) {
    return Promise.resolve()
  }
  return Promise.reject('开始时间不能大于结束时间')
}

const rules = ref({
  classGradeId: [
    { required: true, message: '班级不能为空', trigger: 'change' },
  ],
  curId: [{ required: true, message: '课程不能为空', trigger: 'change' }],
  stuId: [{ required: true, message: '学生不能为空', trigger: 'change' }],
  curType: [{ required: true, message: '课程类型不能为空', trigger: 'change' }],
  weekOne: [{ required: true, message: '周几不能为空', trigger: 'change' }],
  lackStatus: [
    { required: true, message: '缺课类型不能为空', trigger: 'change' },
  ],
  lackStartTime: [
    { required: true, message: '开始时间不能为空', trigger: 'change' },
    {
      validator: validateTime,
      trigger: 'change',
    },
  ],
  lackEndTime: [
    { required: true, message: '结束时间不能为空', trigger: 'change' },
    {
      validator: validateTime,
      trigger: 'change',
    },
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
    if (props.lackId) {
      tips = '修改成功'
      params.id = props.lackId
      await updateLackApi(params as UpdateLackReq)
    } else {
      await addLackApi(params as AddLackReq)
    }
    message.success(tips)
    isOpen.value = false
    emits(EmitsEnum.OK)
    handleCancel()
  } catch (error: any) {
    console.log(error)
  }
}

const handleClassGradeChange = (value: number, option: ClassGrade) => {
  formState.classGradeName = option?.classGradeName || ''
}

const handleCurChange = (value: number, option: Course) => {
  formState.curName = option?.courseName || ''
}

const handleStuChange = (value: number, option: Stu) => {
  formState.stuName = option?.stuName || ''
}

const handleLackStartTimeChange = () => {
  formRef.value.validateFields('lackEndTime')
}

const handleLackEndTimeChange = () => {
  formRef.value.validateFields('lackStartTime')
}

onMounted(() => {
  resetForm()
})
</script>

<style lang="scss" scoped></style>
