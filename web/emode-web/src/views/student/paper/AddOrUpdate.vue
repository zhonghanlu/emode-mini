<template>
  <a-modal
    v-model:open="isOpen"
    :title="paperId ? '修改试卷' : '新增试卷'"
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
        <a-col :span="24">
          <a-form-item
            label="试卷封面"
            name="picId"
            :labelCol="FOMR_ITEM_LABEL_COL_LARGE"
            :wrapperCol="FOMR_ITEM_WRAPPER_COL_LARGE"
          >
            <div class="pic-container" @click="openUploadModel">
              <img v-if="formState.picUrl" :src="formState.fullPicUrl" />
              <PlusOutlined v-else />
            </div>
            <UploadModal
              v-model:open="uploadOpen"
              :beforeUpload="handleBeforeUpload"
              accept="image/*"
              @upload-ok="handleUploadOK"
            />
          </a-form-item>
        </a-col>
      </a-row>
      <a-row>
        <a-col :span="24">
          <a-form-item
            label="试卷名称"
            name="testPaperName"
            :labelCol="FOMR_ITEM_LABEL_COL_LARGE"
            :wrapperCol="FOMR_ITEM_WRAPPER_COL_LARGE"
          >
            <a-input
              v-model:value="formState.testPaperName"
              placeholder="请输入试卷名称"
              allowClear
            />
          </a-form-item>
        </a-col>
      </a-row>
      <a-row>
        <a-col :span="12">
          <a-form-item label="试卷分类" name="tpCategoryId">
            <a-tree-select
              v-model:value="formState.tpCategoryId"
              :tree-data="treeData"
              :fieldNames="{
                label: 'categoryName',
                value: 'id',
                children: 'children',
              }"
              placeholder="请选择试卷分类"
              tree-default-expand-all
              @change="handleTpCategoryIdChange"
            />
          </a-form-item>
          <!-- <a-form-item label="试卷分数" name="tpScore">
            <a-input-number
              v-model:value="formState.tpScore"
              placeholder="请输入问题分数"
              allowClear
              :min="0"
            />
          </a-form-item> -->
          <a-form-item label="判定类型" name="tpType">
            <a-select
              v-model:value="formState.tpType"
              placeholder="请选择判定类型"
              allowClear
              :options="paperTpTypeList"
            />
          </a-form-item>
        </a-col>
        <a-col :span="12">
          <a-form-item label="试卷标签" name="labelIdList">
            <a-select
              v-model:value="formState.labelIdList"
              placeholder="请选择试卷标签"
              allowClear
              :options="labelList"
              :fieldNames="{
                label: 'labelName',
                value: 'id',
              }"
              mode="multiple"
            />
          </a-form-item>
        </a-col>
      </a-row>
      <a-row v-if="!paperId">
        <a-col :span="24">
          <AddQuestion v-model:list="questionList" />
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
import { PlusOutlined } from '@ant-design/icons-vue'
import {
  addPaperApi,
  updatePaperApi,
  getPaperDetailApi,
} from '@/api/student/paper/paper'
import { AddPaperReq, UpdatePaperReq } from '@/api/student/paper/paper.d'
import { getCategoryTreeApi } from '@/api/student/category/category'
import { Category } from '@/api/student/category/category.d'
import { Label } from '@/api/student/label/label.d'
import { Question } from '@/api/student/question/question.d'
import { getLabelPageListApi } from '@/api/student/label/label'
import {
  FOMR_ITEM_LABEL_COL,
  FOMR_ITEM_WRAPPER_COL,
  FOMR_ITEM_LABEL_COL_LARGE,
  FOMR_ITEM_WRAPPER_COL_LARGE,
} from '@/utils/constants'
import { filePrefix } from '@/utils/file'
import { paperTpTypeList } from '@/utils/typeDataText'
import { messageError } from '@/utils/message'

import UploadModal from '@/views/system/file/Upload.vue'
import AddQuestion from '@/views/student/paper/components/AddQuestion/index.vue'

type FormType = Partial<UpdatePaperReq>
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
  paperId?: number
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  paperId: undefined,
})

const emits = defineEmits<EmitsType>()

const isOpen = ref(false)

const formRef = ref()

const uploadOpen = ref(false)

const treeData = ref<Category | null>(null)

const questionList = ref<Question[]>([])

const labelList = ref<Label[]>([])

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
  formState.labelIdList = (data?.tpLabelList || []).map((item) => item.labelId)
}

const getCategoryTree = async () => {
  const { data: res } = await getCategoryTreeApi()
  const { data } = res
  treeData.value = data
}

const getLabelList = async () => {
  const { data: res } = await getLabelPageListApi({
    pageNum: 1,
    pageSize: 100,
    categoryId: formState.tpCategoryId,
  })
  labelList.value = res?.data?.records || []
}

watch([() => props.open], async () => {
  isOpen.value = props.open
  resetForm()
  if (props.open) {
    getCategoryTree()

    if (props.paperId) {
      await getDetail(props.paperId)
      getLabelList()
    }
  }
})

const rules = ref({
  picId: [{ required: true, message: '试卷封面不能为空', trigger: 'blur' }],
  // tpScore: [{ required: true, message: '试卷分数不能为空', trigger: 'blur' }],
  testPaperName: [
    { required: true, message: '试卷名称不能为空', trigger: 'blur' },
  ],
  tpCategoryId: [
    { required: true, message: '试卷分类不能为空', trigger: 'blur' },
  ],
  labelIdList: [
    { required: true, message: '试卷标签不能为空', trigger: 'blur' },
  ],
  tpType: [{ required: true, message: '判定类型不能为空', trigger: 'blur' }],
  problemIdList: [{ required: true, message: '题目不能为空', trigger: 'blur' }],
})

const handleTpCategoryIdChange = (value: number, labels: string[]) => {
  formState.labelIdList = []
  formState.tpCategoryName = labels[0] || ''
  getLabelList()
}

/** 上传预处理 */
const handleBeforeUpload = async (file: File) => {
  if (file.type.indexOf('image/') === -1) {
    messageError('文件格式错误，请上传图片类型,如：JPG，PNG后缀的文件。')
    return false
  }
  return true
}

const handleUploadOK = ({ id, url, fullUrl }) => {
  console.log(id, url, fullUrl)
  formState.picId = id
  formState.picUrl = url
  formState.fullPicUrl = fullUrl
}

const openUploadModel = () => {
  uploadOpen.value = true
}

const handleCancel = () => {
  emits(EmitsEnum.UPDATE_OPEN, isOpen.value)
}

const handleOk = async () => {
  const valid = await formRef.value.validate()
  if (!valid) {
    return
  }
  if (!questionList.value.length && !props.paperId) {
    messageError('题目不能为空')
    return
  }
  formState.problemIdList = questionList.value.map((item) => item.id)
  try {
    let tips = '新增成功'
    const params = Object.assign({}, toRaw(formState))
    delete params.tpScore
    if (props.paperId) {
      tips = '修改成功'
      params.id = props.paperId
      await updatePaperApi(params as UpdatePaperReq)
    } else {
      params.id = 0
      await addPaperApi(params as AddPaperReq)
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
</style>
