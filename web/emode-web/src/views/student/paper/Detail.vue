<template>
  <a-modal
    v-model:open="isOpen"
    title="试卷详情"
    :maskClosable="false"
    :width="1000"
    @ok="handleOk"
    @cancel="handleCancel"
  >
    <a-form
      ref="formRef"
      :model="formState"
      :labelCol="FOMR_ITEM_LABEL_COL"
      :wrapperCol="FOMR_ITEM_WRAPPER_COL"
    >
      <a-flex justify="center">
        <div class="pic-container">
          <img v-if="formState.picUrl" :src="formState.fullPicUrl" />
        </div>
      </a-flex>
      <a-flex justify="center">
        <div class="paper-name">{{ formState.testPaperName }}</div>
      </a-flex>
      <a-flex justify="space-between" class="mb-16">
        <div class="paper-attr-item">
          <div class="pr-10">判定类型</div>
          <div>{{ getPaperTpTypeByText(formState.tpType) }}</div>
        </div>
        <div class="paper-attr-item">
          <div class="pr-10">试卷分数</div>
          <div>{{ formState.tpScore }}</div>
        </div>
        <div class="paper-attr-item">
          <div class="pr-10">试卷分类</div>
          <div>{{ formState.tpCategoryName }}</div>
        </div>
        <div class="paper-attr-item">
          <div class="pr-10">试卷标签</div>
          <div>{{ formState.tpLabelName }}</div>
        </div>
      </a-flex>
      <a-row>
        <a-col :span="24">
          <AddQuestion
            v-model:list="questionList"
            :single="true"
            @custom-ok="handleAddQuestionOk"
            @custom-del="handleAddQuestionDel"
          />
        </a-col>
      </a-row>
    </a-form>

    <template #footer>
      <a-button @click="handleClose">取消</a-button>
    </template>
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
} from 'vue'
import { message } from 'ant-design-vue'
import {
  getPaperDetailApi,
  addQuestionApi,
  deleteQuestionApi,
} from '@/api/student/paper/paper'
import { UpdatePaperReq } from '@/api/student/paper/paper.d'
import { ProblemTypeEnum, Question } from '@/api/student/question/question.d'
import { FOMR_ITEM_LABEL_COL, FOMR_ITEM_WRAPPER_COL } from '@/utils/constants'
import { filePrefix } from '@/utils/file'
import { getPaperTpTypeByText } from '@/utils/typeDataText'

import AddQuestion from '@/views/student/paper/components/AddQuestion/index.vue'

type FormType = Partial<UpdatePaperReq> & {
  tpLabelName: string
}
enum EmitsEnum {
  UPDATE_OPEN = 'update:open',
  OK = 'ok',
  DEL = 'del',
  ADD = 'add',
}

interface EmitsType {
  (e: EmitsEnum.UPDATE_OPEN, open: boolean): void
  (e: EmitsEnum.OK): void
  (e: EmitsEnum.DEL): void
  (e: EmitsEnum.ADD): void
}

interface PropsType {
  open: boolean
  paperId?: number
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  paperId: undefined,
})

const emits = defineEmits<EmitsType>()

const isOpen = ref(false)

const formRef = ref()

const questionList = ref<Question[]>([])

const formInitData: FormType = {
  id: 0,
  testPaperName: '',
  picId: 0,
  picUrl: '',
  fullPicUrl: '',
  tpCategoryId: undefined,
  tpCategoryName: '',
  tpScore: 0,
  tpType: undefined,
  problemIdList: [],
  labelIdList: [],
  tpLabelName: '',
}

const formState = reactive<FormType>({
  ...formInitData,
})

const resetForm = () => {
  Object.assign(formState, formInitData)
  questionList.value = []
  formRef.value?.clearValidate()
}

const getDetail = async (paperId: number) => {
  const { data: res } = await getPaperDetailApi({ id: paperId })
  const { data } = res
  formState.testPaperName = data.testPaperName || ''
  formState.picId = data.picId || 0
  formState.picUrl = data.picUrl || ''
  formState.fullPicUrl = `${filePrefix}${formState.picUrl}`
  formState.tpCategoryId = data.tpCategoryId || undefined
  formState.tpCategoryName = data.tpCategoryName || ''
  formState.tpScore = data.tpScore || 0
  formState.tpType = data.tpType || undefined
  formState.labelIdList = (data.tpLabelList || []).map((item) => item.labelId)
  formState.tpLabelName = (data.tpLabelList || [])
    .map((item) => item.labelName)
    .join(',')
  const qlist: Question[] = []
  data.bmOjTpItemDetailVoList?.forEach((item) => {
    if (item.problemType === ProblemTypeEnum.OPERATION) {
      item.operationProblemPaperVoList.forEach((ques) => {
        qlist.push({
          id: ques.problemId,
          problemDescription: ques.problemDescription,
          problemType: item.problemType,
          operationProblemVo: {
            bmOjOperationVo: ques.bmOjOperationVo,
          },
        } as Question)
      })
    } else {
      item.simpleProblemPaperVoList.forEach((ques) => {
        qlist.push({
          id: ques.problemId,
          problemDescription: ques.problemDescription,
          problemType: item.problemType,
          simpleProblemVo: {
            bmOjOptionDetailVoList: ques.bmOjOptionDetailVoList,
          },
        } as Question)
      })
    }
  })

  questionList.value = qlist
}

const reloadDetail = async () => {
  if (props.paperId) {
    await getDetail(props.paperId)
  }
}

watch([() => props.open], async () => {
  isOpen.value = props.open
  resetForm()
  if (props.open) {
    questionList.value = []
    reloadDetail()
  }
})

const handleCancel = () => {
  emits(EmitsEnum.UPDATE_OPEN, isOpen.value)
}

const handleOk = () => {
  handleCancel()
}

const handleClose = () => {
  isOpen.value = false
  handleCancel()
}

const handleAddQuestionOk = async (
  questions: Question[],
  single: boolean,
  singleQues?: Question
) => {
  try {
    if (singleQues) {
      await addQuestionApi({
        paperId: props.paperId as number,
        problemId: singleQues.id,
      })
      message.success('添加成功')
      emits(EmitsEnum.ADD)
    }
  } catch (error) {
    console.log(error)
  }
  reloadDetail()
}

const handleAddQuestionDel = async (id: number) => {
  try {
    await deleteQuestionApi({
      paperId: props.paperId as number,
      problemId: id,
    })
    message.success('删除成功')
    emits(EmitsEnum.DEL)
  } catch (error) {
    console.log(error)
  }
  reloadDetail()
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

.pic-container {
  display: flex;
  height: 220px;
  font-size: 60px;
  align-items: center;
  justify-content: center;

  > img {
    height: 100%;
  }
}

.paper-name {
  padding: 16px;
  font-size: 24px;
  font-weight: 700;
}

.paper-attr-item {
  display: flex;
}
</style>
