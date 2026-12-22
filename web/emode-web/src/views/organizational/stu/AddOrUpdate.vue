<template>
  <a-modal
    v-model:open="isOpen"
    :title="stuId ? '修改学生' : '新增学生'"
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
          <a-form-item label="学生姓名" name="stuName">
            <a-input
              v-model:value="formState.stuName"
              placeholder="请输入学生姓名"
              allowClear
            />
          </a-form-item>
          <a-form-item label="学生生日" name="stuBirth">
            <a-date-picker
              v-model:value="formState.stuBirth"
              class="w-100P"
              placeholder="请选择学生生日"
              valueFormat="YYYY-MM-DD 00:00:00"
            />
          </a-form-item>
          <a-form-item label="所在学校" name="stuCurSchoolId">
            <a-select
              v-model:value="formState.stuCurSchoolId"
              placeholder="请选择所在学校"
              :options="schoolList"
              :fieldNames="{ label: 'constantKey', value: 'id' }"
              @change="handleStuCurSchoolIdChange"
            />
          </a-form-item>
          <!-- <a-form-item label="是否开通oj账户" name="ojFlag">
            <a-select
              v-model:value="formState.ojFlag"
              placeholder="请选择是否开通oj账户"
              :options="trueOrFalseList"
            />
          </a-form-item> -->
          <a-form-item label="头像" name="stuAvatarId">
            <UserAvatar
              v-if="isOpen"
              :default-avatar-url="formState.stuAvatarUrl"
              @ok="handlePatAvatarOK"
            />
          </a-form-item>
        </a-col>
        <a-col :span="12">
          <a-form-item label="学生性别" name="stuSex">
            <a-select
              v-model:value="formState.stuSex"
              placeholder="请选择学生性别"
              :options="sexList"
            />
          </a-form-item>
          <a-form-item label="学生家长" name="patriarchId">
            <a-select
              v-model:value="formState.patriarchId"
              show-search
              placeholder="请选择学生家长"
              allowClear
              :filter-option="false"
              :not-found-content="patState.loading ? undefined : null"
              :options="patState.data"
              :fieldNames="{ label: 'patName', value: 'id' }"
              @search="getPatList"
            >
              <template v-if="patState.loading" #notFoundContent>
                <a-spin size="small" />
              </template>
            </a-select>
          </a-form-item>
          <a-form-item label="所在年级" name="stuCurGradeId">
            <a-select
              v-model:value="formState.stuCurGradeId"
              placeholder="请选择所在年级"
              :options="gradeList"
              :fieldNames="{ label: 'constantKey', value: 'id' }"
              @change="handleStuCurGradeIdChange"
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
  addStuApi,
  updateStuApi,
  getStuDetailApi,
  getSchoolOrGradeApi,
  getStuPatriarchInfoApi,
} from '@/api/organizational/stu/stu'
import {
  AddStuReq,
  UpdateStuReq,
  SchoolOrGrade,
} from '@/api/organizational/stu/stu.d'
import { SexEnum } from '@/api/login/login.d'
import { getPatriarchPageListApi } from '@/api/organizational/patriarch/patriarch'
import { Patriarch } from '@/api/organizational/patriarch/patriarch.d'
import { TrueOrFalseEnum, SchoolOrGradeEnum } from '@/api/types.d'
import { filePrefix } from '@/utils/file'
import { defaultAvatarId, defaultAvatarUrl } from '@/utils/anatar'
import {
  sexList,
  // trueOrFalseList
} from '@/utils/typeDataText'
import { debounce } from '@/utils/index'
import { FOMR_ITEM_LABEL_COL, FOMR_ITEM_WRAPPER_COL } from '@/utils/constants'
import UserAvatar from '@/views/system/user/profile/userAvatar.vue'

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
  stuId?: number
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  stuId: undefined,
})

const emits = defineEmits<EmitsType>()

const isOpen = ref(false)

const formRef = ref()

const schoolList = ref<SchoolOrGrade[]>([])

const gradeList = ref<SchoolOrGrade[]>([])

const patState = ref<{
  loading: boolean
  data: Patriarch[]
}>({
  loading: false,
  data: [],
})

const formInitData: UpdateStuReq = {
  id: 0,
  stuName: '',
  stuSex: SexEnum.UNKNOWN,
  stuAvatarId: defaultAvatarId,
  stuAvatarUrl: defaultAvatarUrl,
  stuBirth: '',
  stuCurGrade: '',
  stuCurGradeId: undefined,
  stuCurSchool: '',
  stuCurSchoolId: undefined,
  ojFlag: TrueOrFalseEnum.FALSE,
  patriarchId: undefined,
}

const patriarchPhone = ref('')

const formState = reactive<UpdateStuReq>({
  ...formInitData,
})

const resetForm = () => {
  Object.assign(formState, formInitData)
  formRef.value?.clearValidate()
}

const getDetail = async (stuId: number) => {
  const { data: res } = await getStuDetailApi({ id: stuId })
  const { data } = res
  formState.stuName = data.stuName || ''
  formState.stuBirth = data.stuBirth || ''
  formState.stuSex = data.stuSex || SexEnum.UNKNOWN
  formState.stuAvatarId = data.stuAvatarId || 0
  formState.stuAvatarUrl = data.stuAvatarUrl
    ? `${filePrefix}${data.stuAvatarUrl}`
    : ''
  formState.stuCurGradeId = data.stuCurGradeId || undefined
  formState.stuCurGrade = data.stuCurGrade || ''
  formState.stuCurSchoolId = data.stuCurSchoolId || undefined
  formState.stuCurSchool = data.stuCurSchool || ''
  // formState.ojFlag = data.ojFlag || TrueOrFalseEnum.FALSE
  // formState.patriarchId = data.patriarchId || undefined
}

const getPatriarchInfo = async (stuId: number) => {
  const { data: res } = await getStuPatriarchInfoApi({ id: stuId })
  const { data } = res
  formState.patriarchId = data.bmPatriarchVo.id || undefined
  patriarchPhone.value = data.bmPatriarchVo.patPhone || ''
}

const getSchoolOrGrade = async (type: SchoolOrGradeEnum) => {
  const { data: res } = await getSchoolOrGradeApi({ type })
  const { data } = res
  return data || []
}

const getSchoolList = async () => {
  schoolList.value = await getSchoolOrGrade(SchoolOrGradeEnum.SCHOOL)
}

const getGradeList = async () => {
  gradeList.value = await getSchoolOrGrade(SchoolOrGradeEnum.GRADE)
}

const getPatList = debounce(
  async (patPhone: string) => {
    try {
      patState.value.loading = true
      const res = await getPatriarchPageListApi({
        pageNum: 1,
        pageSize: 1000,
        patPhone,
      })
      patState.value.data = (res.data?.data?.records || []).map((item) => {
        item.patName = `${item.patName} - ${item.patPhone}`
        return item
      })
    } catch (error) {
      console.log(error)
      patState.value.data = []
    }
    patState.value.loading = false
  },
  300,
  true
)

const init = async () => {
  getSchoolList()
  getGradeList()
  getPatList()
}

watch([() => props.open], async () => {
  isOpen.value = props.open
  resetForm()
  if (props.open) {
    init()
  }
  if (props.open && props.stuId) {
    getDetail(props.stuId)
    getPatriarchInfo(props.stuId)
  }
})

const rules = ref({
  stuName: [{ required: true, message: '学生姓名不能为空', trigger: 'blur' }],
  stuBirth: [
    { required: true, message: '学生生日不能为空', trigger: 'change' },
  ],
  stuSex: [{ required: true, message: '学生性别不能为空', trigger: 'change' }],
  stuCurSchoolId: [
    { required: true, message: '当前学校不能为空', trigger: 'change' },
  ],
  stuCurGradeId: [
    { required: true, message: '当前年级不能为空', trigger: 'change' },
  ],
  ojFlag: [{ required: true, message: '当前年级不能为空', trigger: 'change' }],
  patriarchId: [
    { required: true, message: '学生家长不能为空', trigger: 'change' },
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
    delete params.stuAvatarUrl
    delete params.ojFlag
    if (props.stuId) {
      tips = '修改成功'
      params.id = props.stuId
      await updateStuApi(params as UpdateStuReq)
    } else {
      await addStuApi(params as AddStuReq)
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
  formState.stuAvatarId = id
}

const handleStuCurSchoolIdChange = (value: number, option: SchoolOrGrade) => {
  formState.stuCurSchool = option?.constantKey || ''
}

const handleStuCurGradeIdChange = (value: number, option: SchoolOrGrade) => {
  formState.stuCurGrade = option?.constantKey || ''
}

onMounted(() => {
  resetForm()
})
</script>

<style lang="scss" scoped></style>
