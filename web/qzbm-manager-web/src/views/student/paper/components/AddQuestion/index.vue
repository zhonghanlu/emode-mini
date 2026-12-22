<template>
  <div>
    <a-flex justify="center">
      <a-button type="primary" @click="handleOpenSelectedQuestionModel">
        <span>添加题目</span>
      </a-button>
    </a-flex>

    <div class="question-list">
      <div v-for="item in dataSource" :key="item.value">
        <a-divider
          v-if="
            item.simpleProblemPaperVoList.length ||
            item.operationProblemPaperVoList.length
          "
          orientation="right"
        >
          <span class="fs-24" style="color: #52c41a">{{ item.label }}题目</span>
        </a-divider>

        <ul>
          <template v-if="item.value === ProblemTypeEnum.OPERATION">
            <li
              v-for="(ques, quesIndex) in item.operationProblemPaperVoList"
              :key="ques.problemId"
              class="mb-16"
            >
              <div class="question-item">
                <div class="question-index">{{ quesIndex + 1 }}</div>
                <div class="question-content">
                  <MdViewer :value="ques.problemDescription" />
                  <a-form>
                    <a-row>
                      <a-col :span="24">
                        <a-form-item label="问题标题" class="mb-0-i">
                          <span>{{ ques.bmOjOperationVo.title }}</span>
                        </a-form-item>
                      </a-col>
                    </a-row>
                    <a-row>
                      <a-col :span="12">
                        <a-form-item label="内存限制" class="mb-0-i">
                          <span>{{ ques.bmOjOperationVo.memoryLimit }}</span>
                        </a-form-item>
                        <a-form-item label="输入" class="mb-0-i">
                          <span>{{ ques.bmOjOperationVo.input }}</span>
                        </a-form-item>
                        <a-form-item label="样例输入" class="mb-0-i">
                          <span>{{ ques.bmOjOperationVo.exampleInput }}</span>
                        </a-form-item>
                      </a-col>
                      <a-col :span="12">
                        <a-form-item label="时间限制" class="mb-0-i">
                          <span>{{ ques.bmOjOperationVo.timeLimit }}</span>
                        </a-form-item>
                        <a-form-item label="输出" class="mb-0-i">
                          <span>{{ ques.bmOjOperationVo.output }}</span>
                        </a-form-item>
                        <a-form-item label="样例输出" class="mb-0-i">
                          <span>{{ ques.bmOjOperationVo.exampleOutput }}</span>
                        </a-form-item>
                      </a-col>
                    </a-row>
                  </a-form>
                </div>
                <div class="question-operation">
                  <!-- <a-button type="text" size="small">
                    <PlusOutlined />
                  </a-button> -->
                  <a-button
                    type="text"
                    size="small"
                    @click="handleDeleteQuestion(ques)"
                  >
                    <MinusOutlined />
                  </a-button>
                </div>
              </div>
            </li>
          </template>
          <template v-else>
            <li
              v-for="(ques, quesIndex) in item.simpleProblemPaperVoList"
              :key="ques.problemId"
              class="mb-16"
            >
              <div class="question-item">
                <div class="question-index">{{ quesIndex + 1 }}</div>
                <div class="question-content">
                  <MdViewer :value="ques.problemDescription" />
                  <a-flex wrap="wrap" gap="large">
                    <div
                      v-for="option in ques.bmOjOptionDetailVoList"
                      :key="option.optionId"
                    >
                      <span
                        v-if="item.value !== ProblemTypeEnum.ESTIMATE"
                        class="mr-6"
                      >
                        {{ option.problemOption }}
                      </span>
                      <span>{{ option.problemOContent }}</span>
                    </div>
                  </a-flex>
                </div>
                <div class="question-operation">
                  <!-- <a-button type="text" size="small">
                    <PlusOutlined />
                  </a-button> -->
                  <a-button
                    type="text"
                    size="small"
                    @click="handleDeleteQuestion(ques)"
                  >
                    <MinusOutlined />
                  </a-button>
                </div>
              </div>
            </li>
          </template>
        </ul>
      </div>
    </div>

    <SelectedQuestionModel
      v-model:open="selectedQuestionModelOpen"
      :selectedKeys="selectedKeys"
      :single="single"
      @custom-ok="handleOk"
    />
  </div>
</template>

<script lang="ts" setup>
import {
  computed,
  ref,
  watch,
  h,
  withDefaults,
  defineProps,
  defineEmits,
} from 'vue'
import { Modal } from 'ant-design-vue'
import {
  /** PlusOutlined, */ MinusOutlined,
  ExclamationCircleOutlined,
} from '@ant-design/icons-vue'
import {
  OperationProblemPaper,
  SimpleProblemPaper,
} from '@/api/student/paper/paper.d'
import { problemTypeList } from '@/utils/typeDataText'
import { messageError } from '@/utils/message'
import { ProblemTypeEnum, Question } from '@/api/student/question/question.d'
import SelectedQuestionModel from '@/views/student/question/SelectModel.vue'
import MdViewer from '@/components/Md/MdViewer/index.vue'

enum EmitsEnum {
  UPDATE_LIST = 'update:list',
  OK = 'customOk',
  DEL = 'customDel',
}

interface PropsType {
  list: Question[]
  single?: boolean
}

interface EmitsType {
  (e: EmitsEnum.UPDATE_LIST, questions: Question[]): void
  (
    e: EmitsEnum.OK,
    questions: Question[],
    single: boolean,
    singleQues?: Question
  ): void | Promise<void>
  (e: EmitsEnum.DEL, questionId: number)
}

const props = withDefaults(defineProps<PropsType>(), {
  list: () => [],
  single: false,
})

const emits = defineEmits<EmitsType>()

const selectedQuestionModelOpen = ref(false)

const selectedArr = ref<Question[]>([])

watch(
  [() => props.list],
  () => {
    selectedArr.value = props.list
  },
  {
    immediate: true,
    deep: true,
  }
)

watch(
  [() => selectedArr.value],
  () => {
    console.log('watch selectedArr.value')
    emits(EmitsEnum.UPDATE_LIST, selectedArr.value)
  },
  {
    immediate: true,
    deep: true,
  }
)

const selectedKeys = computed(() => {
  return selectedArr.value.map((item) => item.id)
})

const dataSource = ref<
  {
    label: string
    value: ProblemTypeEnum
    operationProblemPaperVoList: OperationProblemPaper[]
    simpleProblemPaperVoList: SimpleProblemPaper[]
  }[]
>(
  problemTypeList.map((item) => ({
    ...item,
    operationProblemPaperVoList: [],
    simpleProblemPaperVoList: [],
  }))
)

watch(
  [() => selectedArr.value],
  () => {
    dataSource.value = dataSource.value.map((item) => {
      if (item.value === ProblemTypeEnum.OPERATION) {
        item.operationProblemPaperVoList = selectedArr.value
          .filter((ques) => ques.problemType === item.value)
          .map((ques) => {
            return {
              problemId: ques.id,
              problemDescription: ques.problemDescription,
              bmOjOperationVo: ques.operationProblemVo?.bmOjOperationVo || {},
            } as OperationProblemPaper
          })
      } else {
        item.simpleProblemPaperVoList = selectedArr.value
          .filter((ques) => ques.problemType === item.value)
          .map((ques) => {
            return {
              problemId: ques.id,
              problemDescription: ques.problemDescription,
              bmOjOptionDetailVoList:
                ques.simpleProblemVo?.bmOjOptionDetailVoList || [],
            } as SimpleProblemPaper
          })
      }
      return item
    })
  },
  {
    immediate: true,
    deep: true,
  }
)

const handleOpenSelectedQuestionModel = () => {
  selectedQuestionModelOpen.value = true
}

const handleDeleteQuestion = async (
  ques: OperationProblemPaper | SimpleProblemPaper
) => {
  try {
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
    selectedArr.value = selectedArr.value.filter(
      (item) => item.id !== ques.problemId
    )

    emits(EmitsEnum.DEL, ques.problemId)
  } catch (error) {
    console.log(error)
  }
}

const handleOk = (
  selectedRowKeys: number[],
  selectedRows: Question[],
  single: boolean
) => {
  console.log('handleOk')
  console.log(selectedRowKeys, selectedRows, single, props.single)
  if (single) {
    if (selectedArr.value.some((item) => selectedRowKeys.includes(item.id))) {
      messageError('请勿重复添加')
    } else {
      selectedArr.value = [...selectedArr.value, ...selectedRows]
    }
  } else {
    selectedArr.value = selectedArr.value.filter((item) =>
      selectedRowKeys.includes(item.id)
    )
    selectedArr.value = [
      ...selectedArr.value,
      ...selectedRows.filter((item) => !selectedKeys.value.includes(item.id)),
    ]
  }

  console.log('selectedArr, selectedKeys')
  console.log(selectedArr, selectedKeys)

  emits(
    EmitsEnum.OK,
    selectedArr.value,
    single,
    single && selectedRows.length ? selectedRows[0] : undefined
  )
}
</script>

<style lang="scss" scoped>
.question-item {
  display: flex;

  .question-index {
    padding-right: 8px;
    width: 30px;
    text-align: right;
    flex-shrink: 0;
    box-sizing: border-box;
  }

  .question-content {
    overflow: hidden;
    flex: 1;
  }

  .question-operation {
    padding-left: 8px;
    width: 40px;
    flex-shrink: 0;
    box-sizing: border-box;
  }
}

::v-deep(.ant-divider) {
  &::before {
    width: 0 !important;
  }
}
</style>
