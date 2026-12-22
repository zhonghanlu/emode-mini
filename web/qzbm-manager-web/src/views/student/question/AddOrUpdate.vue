<template>
  <a-modal
    v-model:open="isOpen"
    :title="questionId ? '修改问题' : '新增问题'"
    :maskClosable="false"
    :width="1000"
    @ok="handleOk"
    @cancel="handleCancel"
  >
    <a-form :labelCol="FOMR_ITEM_LABEL_COL" :wrapperCol="FOMR_ITEM_WRAPPER_COL">
      <a-divider orientation="left">问题基础信息</a-divider>
      <a-row>
        <a-col :span="24">
          <a-form-item
            label="问题类型"
            v-bind="validateInfos.problemType"
            :labelCol="FOMR_ITEM_LABEL_COL_LARGE"
            :wrapperCol="FOMR_ITEM_WRAPPER_COL_LARGE"
          >
            <a-select
              v-model:value="formState.problemType"
              placeholder="请选择问题类型"
              allowClear
              :options="problemTypeList"
              :disabled="!basicEnable"
            />
          </a-form-item>
        </a-col>
      </a-row>
      <a-row>
        <a-col :span="24">
          <a-form-item
            label="问题描述"
            v-bind="validateInfos.problemDescription"
            :labelCol="FOMR_ITEM_LABEL_COL_LARGE"
            :wrapperCol="FOMR_ITEM_WRAPPER_COL_LARGE"
          >
            <MdEditor
              v-if="basicEnable"
              :value="formState.problemDescription"
              :handle-change="handleProblemDescriptionChange"
            />
            <MdViewer v-else :value="formState.problemDescription" />
          </a-form-item>
        </a-col>
      </a-row>
      <a-row>
        <a-col :span="12">
          <a-form-item
            label="问题分类"
            v-bind="validateInfos.problemCategoryId"
          >
            <a-tree-select
              v-model:value="formState.problemCategoryId"
              :tree-data="treeData"
              :fieldNames="{
                label: 'categoryName',
                value: 'id',
                children: 'children',
              }"
              :disabled="!basicEnable"
              placeholder="请选择问题分类"
              tree-default-expand-all
              @change="handleCategoryChange"
            />
          </a-form-item>
          <a-form-item label="问题得分" v-bind="validateInfos.problemScore">
            <a-input-number
              v-model:value="formState.problemScore"
              placeholder="请输入问题得分"
              allowClear
              :min="0"
              :disabled="!basicEnable"
            />
          </a-form-item>
        </a-col>
        <a-col :span="12">
          <a-form-item
            label="问题标签"
            v-bind="validateInfos.problemLabelIdList"
          >
            <a-select
              v-model:value="formState.problemLabelIdList"
              placeholder="请选择问题标签"
              allowClear
              :options="labelList"
              :fieldNames="{
                label: 'labelName',
                value: 'id',
              }"
              :disabled="!basicEnable"
              mode="multiple"
            />
          </a-form-item>
          <a-form-item label="问题等级" v-bind="validateInfos.problemLevel">
            <a-select
              v-model:value="formState.problemLevel"
              placeholder="请选择问题等级"
              allowClear
              :options="problemLevelList"
              :disabled="!basicEnable"
            />
          </a-form-item>
        </a-col>
      </a-row>
      <template
        v-if="
          (formState.problemType !== ProblemTypeEnum.OPERATION &&
            !questionId) ||
          operationType === OperationTypeEnum.ANSWER
        "
      >
        <a-divider orientation="left">问题选项</a-divider>
        <div class="option-container">
          <VueDraggable
            v-model="formState.bmOjOptionRequestList"
            animation="500"
            group="option"
          >
            <template #item="{ element, index }">
              <div>
                <transition-group>
                  <a-row :gutter="16" class="mb-16">
                    <a-col :span="2" :offset="1">
                      <div class="test-case-label">选项</div>
                    </a-col>
                    <a-col :span="7">
                      <a-form-item
                        v-if="element.isEdit"
                        :validate-status="editingOption.problemOptionStatus"
                        :help="editingOption.problemOptionHelp"
                      >
                        <a-input
                          v-model:value="editingOption.problemOption"
                          placeholder="请输入"
                          @blur="handleProblemOptionBlur"
                        ></a-input>
                      </a-form-item>
                      <div v-else class="test-case-value">
                        {{ element.problemOption }}
                      </div>
                    </a-col>
                    <a-col :span="2">
                      <div class="test-case-label">内容</div>
                    </a-col>
                    <a-col :span="7">
                      <a-form-item
                        v-if="element.isEdit"
                        :validate-status="editingOption.problemOContentStatus"
                        :help="editingOption.problemOContentHelp"
                      >
                        <a-input
                          v-model:value="editingOption.problemOContent"
                          placeholder="请输入"
                          @blur="handleProblemOContentBlur"
                        ></a-input>
                      </a-form-item>
                      <div v-else class="test-case-value">
                        {{ element.problemOContent }}
                      </div>
                    </a-col>
                    <a-col :span="5">
                      <template v-if="element.isEdit">
                        <a-tooltip
                          title="保存"
                          @click="handeSaveOption(element, index)"
                        >
                          <a-button type="text">
                            <SaveOutlined />
                          </a-button>
                        </a-tooltip>
                      </template>
                      <template v-else>
                        <a-tooltip title="编辑">
                          <a-button
                            type="text"
                            @click="handeEditOption(element, index)"
                          >
                            <EditOutlined />
                          </a-button>
                        </a-tooltip>
                        <a-tooltip title="添加">
                          <a-button
                            type="text"
                            @click="handeAddOption(index + 1)"
                          >
                            <PlusOutlined />
                          </a-button>
                        </a-tooltip>
                      </template>
                      <a-tooltip title="删除">
                        <a-button
                          type="text"
                          @click="handeDelOption(element, index)"
                        >
                          <MinusOutlined />
                        </a-button>
                      </a-tooltip>
                    </a-col>
                  </a-row>
                </transition-group>
              </div>
            </template>
          </VueDraggable>
          <a-flex align="center" justify="center">
            <a-button type="primary" @click="handeAddOption()">
              <PlusOutlined />
              <span>添加</span>
            </a-button>
          </a-flex>
        </div>
        <a-divider orientation="left">问题答案</a-divider>
        <div v-if="formState.answerList" class="answer-container">
          <a-row :gutter="16" class="mb-16">
            <a-col :span="22" :offset="2">
              <a-checkbox-group
                v-if="formState.problemType === ProblemTypeEnum.M_CHOICE"
                v-model:value="formState.answerList"
                name="answerList"
                :options="answerOptions"
              />
              <a-radio-group
                v-else
                v-model:value="formState.answerList[0]"
                name="answerList"
              >
                <a-radio
                  v-for="(item, index) in answerOptions"
                  :key="`${item.value}_${index}`"
                  :value="item.value"
                >
                  <span>{{ item.label }}</span>
                </a-radio>
              </a-radio-group>
            </a-col>
          </a-row>
        </div>
      </template>
      <template v-if="formState.problemType === ProblemTypeEnum.OPERATION">
        <a-divider orientation="left">问题详情</a-divider>
        <template v-if="formState.bmOjOperationRequest">
          <a-row>
            <a-col :span="24">
              <a-form-item
                label="问题标题"
                name="bmOjOperationRequest.title"
                v-bind="validateInfos['bmOjOperationRequest.title']"
                :labelCol="FOMR_ITEM_LABEL_COL_LARGE"
                :wrapperCol="FOMR_ITEM_WRAPPER_COL_LARGE"
              >
                <a-input
                  v-model:value="formState.bmOjOperationRequest.title"
                  placeholder="请输入问题标题"
                  allowClear
                  :disabled="!basicEnable"
                />
              </a-form-item>
            </a-col>
          </a-row>
          <a-row>
            <a-col :span="12">
              <a-form-item
                label="内存限制"
                v-bind="validateInfos['bmOjOperationRequest.memoryLimit']"
              >
                <a-input-number
                  v-model:value="formState.bmOjOperationRequest.memoryLimit"
                  placeholder="请输入内存限制"
                  allowClear
                  :disabled="!basicEnable"
                />
              </a-form-item>
              <a-form-item
                label="输入"
                v-bind="validateInfos['bmOjOperationRequest.input']"
              >
                <a-textarea
                  v-model:value="formState.bmOjOperationRequest.input"
                  placeholder="请输入"
                  allowClear
                  :disabled="!basicEnable"
                />
              </a-form-item>
              <a-form-item
                label="样例输入"
                v-bind="validateInfos['bmOjOperationRequest.exampleInput']"
              >
                <a-textarea
                  v-model:value="formState.bmOjOperationRequest.exampleInput"
                  placeholder="请输入样例输入"
                  allowClear
                  :disabled="!basicEnable"
                />
              </a-form-item>
            </a-col>
            <a-col :span="12">
              <a-form-item
                label="时间限制"
                v-bind="validateInfos['bmOjOperationRequest.timeLimit']"
              >
                <a-input-number
                  v-model:value="formState.bmOjOperationRequest.timeLimit"
                  placeholder="请输入时间限制"
                  allowClear
                  :disabled="!basicEnable"
                />
              </a-form-item>
              <a-form-item
                label="输出"
                v-bind="validateInfos['bmOjOperationRequest.output']"
              >
                <a-textarea
                  v-model:value="formState.bmOjOperationRequest.output"
                  placeholder="请输入"
                  allowClear
                  :disabled="!basicEnable"
                />
              </a-form-item>
              <a-form-item
                label="样例输出"
                v-bind="validateInfos['bmOjOperationRequest.exampleOutput']"
              >
                <a-textarea
                  v-model:value="formState.bmOjOperationRequest.exampleOutput"
                  placeholder="请输入样例输出"
                  allowClear
                  :disabled="!basicEnable"
                />
              </a-form-item>
            </a-col>
          </a-row>
        </template>
        <template
          v-if="!questionId || operationType === OperationTypeEnum.OPERATION"
        >
          <a-divider orientation="left">测试用例</a-divider>
          <div class="test-case-container">
            <VueDraggable
              v-model="formState.bmOjCaseRequestList"
              animation="500"
              group="TestCase"
            >
              <template #item="{ element, index }">
                <div>
                  <transition-group>
                    <a-row :gutter="16" class="mb-16">
                      <a-col :span="2" :offset="1">
                        <div class="test-case-label">输入</div>
                      </a-col>
                      <a-col :span="7">
                        <a-form-item
                          v-if="element.isEdit"
                          :validate-status="
                            editingOperationCase.inputCaseStatus
                          "
                          :help="editingOperationCase.inputCaseHelp"
                        >
                          <a-textarea
                            v-model:value="editingOperationCase.inputCase"
                            placeholder="请输入"
                            @blur="handleInputCaseBlur"
                          ></a-textarea>
                        </a-form-item>
                        <div v-else class="test-case-value">
                          <a-textarea
                            v-model:value="element.inputCase"
                            :disabled="!basicEnable"
                          ></a-textarea>
                        </div>
                      </a-col>
                      <a-col :span="2">
                        <div class="test-case-label">输出</div>
                      </a-col>
                      <a-col :span="7">
                        <a-form-item
                          v-if="element.isEdit"
                          :validate-status="
                            editingOperationCase.outputCaseStatus
                          "
                          :help="editingOperationCase.outputCaseHelp"
                        >
                          <a-textarea
                            v-model:value="editingOperationCase.outputCase"
                            placeholder="请输入"
                            @blur="handleOutputCaseBlur"
                          ></a-textarea>
                        </a-form-item>
                        <div v-else class="test-case-value">
                          <a-textarea
                            v-model:value="element.outputCase"
                            :disabled="!basicEnable"
                          ></a-textarea>
                        </div>
                      </a-col>
                      <a-col :span="5">
                        <template v-if="element.isEdit">
                          <a-tooltip
                            title="保存"
                            @click="handeSaveTestCase(element, index)"
                          >
                            <a-button type="text">
                              <SaveOutlined />
                            </a-button>
                          </a-tooltip>
                        </template>
                        <template v-else>
                          <a-tooltip title="编辑">
                            <a-button
                              type="text"
                              @click="handeEditTestCase(element, index)"
                            >
                              <EditOutlined />
                            </a-button>
                          </a-tooltip>
                          <a-tooltip title="添加">
                            <a-button
                              type="text"
                              @click="handeAddTestCase(index + 1)"
                            >
                              <PlusOutlined />
                            </a-button>
                          </a-tooltip>
                        </template>
                        <a-tooltip title="删除">
                          <a-button
                            type="text"
                            @click="handeDelTestCase(element, index)"
                          >
                            <MinusOutlined />
                          </a-button>
                        </a-tooltip>
                      </a-col>
                    </a-row>
                  </transition-group>
                </div>
              </template>
            </VueDraggable>
            <a-flex align="center" justify="center">
              <a-button type="primary" @click="handeAddTestCase()">
                <PlusOutlined />
                <span>添加</span>
              </a-button>
            </a-flex>
          </div>
        </template>
      </template>
    </a-form>

    <template #footer>
      <a-button @click="handleCancel">取消</a-button>
      <a-button type="primary" @click="handleOk">确定</a-button>
    </template>
  </a-modal>
</template>
<script lang="ts">
export enum OperationTypeEnum {
  ADD = 'add',
  EDIT = 'edit',
  ANSWER = 'answer',
  OPERATION = 'operation',
}
</script>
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
  h,
  computed,
} from 'vue'
import { message, Form, Modal } from 'ant-design-vue'
import {
  PlusOutlined,
  MinusOutlined,
  EditOutlined,
  SaveOutlined,
  ExclamationCircleOutlined,
} from '@ant-design/icons-vue'
import {
  addQuestionApi,
  updateQuestionApi,
  getQuestionDetailApi,
  // addAnswerApi,
  // updateAnswerApi,
  // deleteAnswerApi,
  addCaseApi,
  updateCaseApi,
  deleteCaseApi,
  addOptionApi,
  updateOptionApi,
  deleteOptionApi,
} from '@/api/student/question/question'
import {
  AddQuestionReq,
  ProblemLevelEnum,
  UpdateQuestionReq,
  OperationCase,
  SimpleOption,
  ProblemTypeEnum,
  // AddAnswerReq,
  // UpdateAnswerReq,
  // DeleteAnswerReq,
  AddCaseReq,
  // UpdateCaseReq,
  // DeleteCaseReq,
  AddOptionReq,
  // UpdateOptionReq,
  // DeleteOptionReq,
} from '@/api/student/question/question.d'
import { getLabelPageListApi } from '@/api/student/label/label'
import { Label } from '@/api/student/label/label.d'
import { getCategoryTreeApi } from '@/api/student/category/category'
import { Category } from '@/api/student/category/category.d'
import { problemLevelList, problemTypeList } from '@/utils/typeDataText'
import {
  FOMR_ITEM_LABEL_COL,
  FOMR_ITEM_WRAPPER_COL,
  FOMR_ITEM_LABEL_COL_LARGE,
  FOMR_ITEM_WRAPPER_COL_LARGE,
} from '@/utils/constants'
import { messageError } from '@/utils/message'

import MdEditor from '@/components/Md/MdEditor/index.vue'
import MdViewer from '@/components/Md/MdViewer/index.vue'
import VueDraggable from 'vuedraggable'

type FormType = Partial<UpdateQuestionReq>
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
  questionId?: number
  operationType?: OperationTypeEnum
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  questionId: undefined,
  operationType: OperationTypeEnum.ADD,
})

const emits = defineEmits<EmitsType>()

const isOpen = ref(false)

const treeData = ref<Category | null>(null)

const labelList = ref<Label[]>([])

const formInitData: FormType = {
  id: 0,
  problemType: undefined,
  problemCategoryId: undefined,
  problemDescription: '',
  problemScore: 100,
  problemLevel: ProblemLevelEnum.ONE,
  problemLabelIdList: [],
  bmOjOptionRequestList: [],
  answerList: [],
  bmOjOperationRequest: {
    memoryLimit: 16,
    timeLimit: 1,
    title: '',
    input: '',
    output: '',
    exampleInput: '',
    exampleOutput: '',
  },
  bmOjCaseRequestList: [],
}

const editingOperationCase = reactive<
  OperationCase & {
    inputCaseStatus?: string
    inputCaseHelp: string
    outputCaseStatus?: string
    outputCaseHelp: string
  }
>({
  inputCase: '',
  outputCase: '',
  caseId: 0,
  inputCaseStatus: undefined,
  inputCaseHelp: '',
  outputCaseStatus: undefined,
  outputCaseHelp: '',
})
const editingOperationCaseIndex = ref(0)

const editingOption = reactive<
  SimpleOption & {
    problemOptionStatus?: string
    problemOptionHelp: string
    problemOContentStatus?: string
    problemOContentHelp: string
  }
>({
  problemOption: '',
  problemOContent: '',
  optionId: 0,
  problemOContentStatus: undefined,
  problemOContentHelp: '',
  problemOptionStatus: undefined,
  problemOptionHelp: '',
})
const editingOptionIndex = ref(0)

const intiFormData = () => {
  return JSON.parse(JSON.stringify(formInitData)) as FormType
}

const formState = reactive<FormType>({
  ...intiFormData(),
})

const answerOptions = computed(() => {
  return (formState.bmOjOptionRequestList || [])
    .filter((item) => !item.isNew)
    .map((item, index) => {
      const label =
        formState.problemType === ProblemTypeEnum.ESTIMATE
          ? ''
          : `${item.problemOption} `
      return {
        label: `${label}${item.problemOContent}`,
        value: item.optionId,
      }
    })
})

const basicEnable = computed(() =>
  [OperationTypeEnum.ADD, OperationTypeEnum.EDIT].includes(props.operationType)
)

const getDetail = async (questionId: number) => {
  const { data: res } = await getQuestionDetailApi({ id: questionId })
  const { data } = res
  formState.problemType = data.problemType || undefined
  formState.problemDescription = data.problemDescription || ''
  formState.problemLevel = data.problemLevel || ProblemLevelEnum.ONE
  formState.problemCategoryId = data.problemCategoryId || undefined
  formState.problemScore = data.problemScore || 0
  formState.problemLabelIdList = (data.bmOjLabelSimpleVoList || []).map(
    (item) => item.id
  )
  formState.bmOjOperationRequest = data.operationProblemVo?.bmOjOperationVo
  formState.bmOjCaseRequestList =
    data.operationProblemVo?.bmOjCaseDetailVoList || []
  formState.bmOjOptionRequestList =
    data.simpleProblemVo?.bmOjOptionDetailVoList || []
  // .sort((a, b) => {
  //   if (a.problemOption > b.problemOption) {
  //     return 1
  //   } else if (a.problemOption < b.problemOption) {
  //     return -1
  //   } else {
  //     return 0
  //   }
  // })
  formState.answerList = (
    data.simpleProblemVo?.bmOjAnswerDetailVoList || []
  ).map((item) => item.answerOptionId)
}

const getCategoryTree = async () => {
  const { data: res } = await getCategoryTreeApi()
  const { data } = res
  treeData.value = data
}

const getLabelList = async () => {
  const { data: res } = await getLabelPageListApi({
    categoryId: formState.problemCategoryId,
    pageNum: 1,
    pageSize: 1000,
  })
  const { data } = res
  labelList.value = data.records || []
}

const { validateInfos, validate, clearValidate } = Form.useForm(
  formState,
  reactive({
    problemDescription: [
      { required: true, message: '问题描述不能为空', trigger: 'blur' },
    ],
    problemType: [
      { required: true, message: '问题类型不能为空', trigger: 'change' },
    ],
    problemCategoryId: [
      { required: true, message: '问题分类不能为空', trigger: 'change' },
    ],
    problemLevel: [
      { required: true, message: '问题等级不能为空', trigger: 'change' },
    ],
    problemLabelIdList: [
      { required: true, message: '问题等级不能为空', trigger: 'change' },
    ],
    problemScore: [
      { required: true, message: '问题分数不能为空', trigger: 'blur' },
    ],
    'bmOjOperationRequest.title': [
      { required: true, message: '问题标题不能为空' },
    ],
    'bmOjOperationRequest.memoryLimit': [
      { required: true, message: '内存限制不能为空' },
    ],
    'bmOjOperationRequest.input': [{ required: true, message: '输入不能为空' }],
    'bmOjOperationRequest.exampleInput': [
      { required: true, message: '样例输入不能为空' },
    ],
    'bmOjOperationRequest.timeLimit': [
      { required: true, message: '时间限制不能为空' },
    ],
    'bmOjOperationRequest.output': [
      { required: true, message: '输出不能为空' },
    ],
    'bmOjOperationRequest.exampleOutput': [
      { required: true, message: '样例输出不能为空' },
    ],
  })
)

const resetForm = () => {
  Object.assign(formState, intiFormData())
  clearValidate()
}

watch([() => props.open], async () => {
  isOpen.value = props.open
  resetForm()
  if (props.open) {
    getCategoryTree()

    if (props.questionId) {
      await getDetail(props.questionId)
      getLabelList()
    }
  }
})

const handleCategoryChange = () => {
  formState.problemLabelIdList = []
  getLabelList()
}

const handleProblemDescriptionChange = (value: string) => {
  formState.problemDescription = value
}

const validateOptionEditing = () => {
  if (formState.bmOjOptionRequestList?.some((item) => item.isEdit)) {
    messageError('请先保存正在编辑的选项，然后再操作')
    return true
  }
  return false
}

const clearValidateProblemOption = () => {
  editingOption.problemOptionStatus = ''
  editingOption.problemOptionHelp = ''
}

const validateProblemOption = () => {
  if (editingOption.problemOption) {
    clearValidateProblemOption()
    return true
  }
  editingOption.problemOptionStatus = 'error'
  editingOption.problemOptionHelp = '选项不能为空'
  return false
}

const clearValidateProblemOContent = () => {
  editingOption.problemOContentStatus = ''
  editingOption.problemOContentHelp = ''
}

const validateProblemOContent = () => {
  if (editingOption.problemOContent) {
    clearValidateProblemOContent()
    return true
  }
  editingOption.problemOContentStatus = 'error'
  editingOption.problemOContentHelp = '选项不能为空'
  return false
}

const validateOption = () => {
  if (
    [validateProblemOption(), validateProblemOContent()].some((valid) => !valid)
  ) {
    return false
  }
  return true
}

const clearValidateOption = () => {
  clearValidateProblemOption()
  clearValidateProblemOContent()
}

const handeAddOption = (index?: number) => {
  clearValidateOption()
  if (validateOptionEditing()) {
    return
  }
  if (formState.bmOjOptionRequestList) {
    let _index = formState.bmOjOptionRequestList.length
    if (typeof index !== 'undefined' && index >= 0) {
      _index = index
    }
    formState.bmOjOptionRequestList = formState.bmOjOptionRequestList.map(
      (item) => {
        item.isNew = false
        return item
      }
    )
    const newOption: SimpleOption = {
      optionId: Math.ceil(Math.random() * 10000),
      problemOContent: '',
      problemOption: '',
      isEdit: true,
      isNew: true,
    }
    formState.bmOjOptionRequestList.splice(_index, 0, newOption)

    editingOption.optionId = 0
    editingOption.problemOContent = ''
    editingOption.problemOption = ''

    editingOptionIndex.value = _index
  }
}

const handeEditOption = (item: SimpleOption, index: number) => {
  clearValidateOption()
  if (validateOptionEditing()) {
    return
  }

  if (formState.bmOjOptionRequestList) {
    formState.bmOjOptionRequestList[index].isEdit = true
    const { optionId, problemOContent, problemOption } =
      formState.bmOjOptionRequestList[index]
    editingOption.optionId = optionId
    editingOption.problemOContent = problemOContent
    editingOption.problemOption = problemOption

    editingOptionIndex.value = index
  }
}

const handeDelOption = async (item: SimpleOption, index: number) => {
  try {
    if (index !== editingOptionIndex.value && validateOptionEditing()) {
      return
    }

    await new Promise((resolve, reject) => {
      Modal.confirm({
        title: '提示',
        icon: h(ExclamationCircleOutlined),
        content: '确认删除当前数据吗？',
        okType: 'danger',
        onOk: () => resolve('ok'),
        onCancel: () => reject(new Error('取消')),
      })
    })

    if (item.optionId && item.optionId > 10000) {
      // 后端接口删除
      await deleteOptionApi({ id: item.optionId })
      getDetail(props.questionId as number)
    }
    if (formState.bmOjOptionRequestList) {
      formState.bmOjOptionRequestList.splice(index, 1)
    }
  } catch (error) {
    console.log(error)
  }
}

const handeSaveOption = async (item: SimpleOption, index: number) => {
  if (!validateOption()) {
    return
  }
  if (props.questionId) {
    // 后端接口保存
    const params: AddOptionReq = {
      problemId: props.questionId,
      problemOContent: editingOption.problemOContent,
      problemOption: editingOption.problemOption,
    }
    if (item.optionId && item.optionId > 10000) {
      await updateOptionApi({ ...params, id: item.optionId })
    } else {
      await addOptionApi(params)
    }
    getDetail(props.questionId as number)
  }

  if (formState.bmOjOptionRequestList) {
    formState.bmOjOptionRequestList[index].isEdit = false
    formState.bmOjOptionRequestList[index].isNew = false
    formState.bmOjOptionRequestList[index].problemOContent =
      editingOption.problemOContent
    formState.bmOjOptionRequestList[index].problemOption =
      editingOption.problemOption
  }
}

const handleProblemOContentBlur = () => {
  validateProblemOContent()
}

const handleProblemOptionBlur = () => {
  validateProblemOption()
}

const validateTestCaseEditing = () => {
  if (formState.bmOjCaseRequestList?.some((item) => item.isEdit)) {
    messageError('请先保存正在编辑的测试用例，然后再操作')
    return true
  }
  return false
}

const clearValidateInputCase = () => {
  editingOperationCase.inputCaseStatus = ''
  editingOperationCase.inputCaseHelp = ''
}

const validateInputCase = () => {
  if (editingOperationCase.inputCase) {
    clearValidateInputCase()
    return true
  }
  editingOperationCase.inputCaseStatus = 'error'
  editingOperationCase.inputCaseHelp = '输入不能为空'
  return false
}

const clearValidateOutputCase = () => {
  editingOperationCase.outputCaseStatus = ''
  editingOperationCase.outputCaseHelp = ''
}

const validateOutputCase = () => {
  if (editingOperationCase.outputCase) {
    clearValidateOutputCase()
    return true
  }
  editingOperationCase.outputCaseStatus = 'error'
  editingOperationCase.outputCaseHelp = '输出不能为空'
  return false
}

const validateCase = () => {
  if ([validateInputCase(), validateOutputCase()].some((valid) => !valid)) {
    return false
  }
  return true
}

const clearValidateCase = () => {
  clearValidateInputCase()
  clearValidateOutputCase()
}

const handeAddTestCase = (index?: number) => {
  clearValidateCase()
  if (validateTestCaseEditing()) {
    return
  }
  if (formState.bmOjCaseRequestList) {
    let _index = formState.bmOjCaseRequestList.length
    if (typeof index !== 'undefined' && index >= 0) {
      _index = index
    }
    formState.bmOjCaseRequestList = formState.bmOjCaseRequestList.map(
      (item) => {
        item.isNew = false
        return item
      }
    )
    const newCase = {
      caseId: 0,
      inputCase: '',
      outputCase: '',
      isEdit: true,
      isNew: true,
    }
    formState.bmOjCaseRequestList.splice(_index, 0, newCase)

    editingOperationCase.caseId = 0
    editingOperationCase.inputCase = ''
    editingOperationCase.outputCase = ''

    editingOperationCaseIndex.value = _index
  }
}

const handeEditTestCase = (item: OperationCase, index: number) => {
  clearValidateCase()
  if (validateTestCaseEditing()) {
    return
  }

  if (formState.bmOjCaseRequestList) {
    formState.bmOjCaseRequestList[index].isEdit = true
    const { caseId, inputCase, outputCase } =
      formState.bmOjCaseRequestList[index]
    editingOperationCase.caseId = caseId
    editingOperationCase.inputCase = inputCase
    editingOperationCase.outputCase = outputCase

    editingOperationCaseIndex.value = index
  }
}

const handeDelTestCase = async (item: OperationCase, index: number) => {
  try {
    if (
      index !== editingOperationCaseIndex.value &&
      validateTestCaseEditing()
    ) {
      return
    }

    await new Promise((resolve, reject) => {
      Modal.confirm({
        title: '提示',
        icon: h(ExclamationCircleOutlined),
        content: '确认删除当前数据吗？',
        okType: 'danger',
        onOk: () => resolve('ok'),
        onCancel: () => reject(new Error('取消')),
      })
    })

    if (item.caseId) {
      // 后端接口删除
      await deleteCaseApi({ id: item.caseId })
      getDetail(props.questionId as number)
    }
    if (formState.bmOjCaseRequestList) {
      formState.bmOjCaseRequestList.splice(index, 1)
    }
  } catch (error) {
    console.log(error)
  }
}

const handeSaveTestCase = async (item: OperationCase, index: number) => {
  if (!validateCase()) {
    return
  }
  if (props.questionId) {
    // 后端接口保存
    const params: AddCaseReq = {
      problemId: props.questionId,
      inputCase: editingOperationCase.inputCase,
      outputCase: editingOperationCase.outputCase,
    }

    if (item.caseId) {
      await updateCaseApi({ ...params, id: item.caseId })
    } else {
      await addCaseApi(params)
    }

    getDetail(props.questionId as number)
  }

  if (formState.bmOjCaseRequestList) {
    formState.bmOjCaseRequestList[index].isEdit = false
    formState.bmOjCaseRequestList[index].isNew = false
    formState.bmOjCaseRequestList[index].inputCase =
      editingOperationCase.inputCase
    formState.bmOjCaseRequestList[index].outputCase =
      editingOperationCase.outputCase
  }
}

const handleInputCaseBlur = () => {
  validateInputCase()
}

const handleOutputCaseBlur = () => {
  validateOutputCase()
}

const handleCancel = () => {
  isOpen.value = false
  emits(EmitsEnum.UPDATE_OPEN, isOpen.value)
}

const validateForm = async () => {
  try {
    const operationValidateFileds = [
      'bmOjOperationRequest.title',
      'bmOjOperationRequest.memoryLimit',
      'bmOjOperationRequest.input',
      'bmOjOperationRequest.exampleInput',
      'bmOjOperationRequest.timeLimit',
      'bmOjOperationRequest.output',
      'bmOjOperationRequest.exampleOutput',
    ]
    await validate([
      'problemType',
      'problemDescription',
      'problemCategoryId',
      'problemLabelIdList',
      'problemScore',
      'problemLevel',
      ...(formState.problemType === ProblemTypeEnum.OPERATION
        ? operationValidateFileds
        : []),
    ])
    if (
      props.operationType === OperationTypeEnum.ADD &&
      formState.problemType !== ProblemTypeEnum.OPERATION
    ) {
      if (!formState.bmOjOptionRequestList?.length) {
        messageError('请添加问题选项')
        return false
      }
      if (!formState.answerList?.length) {
        messageError('请选择问题答案')
        return false
      }
    } else if (
      props.operationType === OperationTypeEnum.ADD &&
      formState.problemType === ProblemTypeEnum.OPERATION
    ) {
      if (!formState.bmOjCaseRequestList?.length) {
        messageError('请添加测试用例')
        return false
      }
    }
    return true
  } catch (error) {
    console.log(error)
    return false
  }
}

const handleOk = async () => {
  const valid = await validateForm()
  if (!valid) {
    return
  }
  try {
    let tips = '新增成功'
    const params = Object.assign({}, toRaw(formState))

    if (props.questionId) {
      delete params.bmOjCaseRequestList
      if (params.problemType !== ProblemTypeEnum.OPERATION) {
        delete params.bmOjOperationRequest
      }
      if (props.operationType === OperationTypeEnum.EDIT) {
        delete params.bmOjOptionRequestList
        delete params.answerList
      } else if (props.operationType === OperationTypeEnum.ANSWER) {
        params.bmOjOptionRequestList = (params.bmOjOptionRequestList || []).map(
          (item) => {
            item.isAnswer = !!params.answerList?.includes(
              item.optionId as number
            )
            item.problemOContent = item.problemOContent.trim()
            return item
          }
        )
        delete params.answerList
      }
      tips = '修改成功'
      params.id = props.questionId
      await updateQuestionApi(params as UpdateQuestionReq)
    } else {
      if (params.problemType === ProblemTypeEnum.OPERATION) {
        delete params.bmOjOptionRequestList
        delete params.answerList
      } else {
        delete params.bmOjCaseRequestList
        delete params.bmOjOperationRequest
        params.bmOjOptionRequestList = (params.bmOjOptionRequestList || []).map(
          (item) => {
            item.isAnswer = !!params.answerList?.includes(
              item.optionId as number
            )
            item.problemOContent = item.problemOContent.trim()
            return item
          }
        )
        delete params.answerList
      }
      await addQuestionApi(params as AddQuestionReq)
    }
    message.success(tips)
    isOpen.value = false
    emits(EmitsEnum.OK)
    handleCancel()
  } catch (error: any) {
    console.log(error)
  }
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

.test-case-label {
  height: 32px;
  line-height: 32px;
  text-align: right;
}

.test-case-value {
  min-height: 32px;
  line-height: 32px;
}
</style>
