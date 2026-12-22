<template>
  <a-modal
    v-model:open="isOpen"
    :title="productId ? '修改商品' : '新增商品'"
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
          <a-form-item label="商品名称" name="productName">
            <a-input
              v-model:value="formState.productName"
              placeholder="请输入商品名称"
              allowClear
            />
          </a-form-item>
          <a-form-item label="商品价格" name="productPrice">
            <a-input-number
              v-model:value="formState.productPrice"
              class="w-100P-i"
              placeholder="请输入商品价格"
              allowClear
              :min="0"
              :step="0.01"
              :precision="4"
            />
          </a-form-item>
          <a-form-item label="推荐年龄" name="recommendAge">
            <a-input
              v-model:value="formState.recommendAge"
              placeholder="请输入推荐年龄"
              allowClear
            />
          </a-form-item>
          <a-form-item label="课程语言类型" name="courseType">
            <a-select
              v-model:value="formState.courseType"
              placeholder="请选择课程语言类型"
              :options="courseTypeList"
            />
          </a-form-item>
          <a-form-item label="课程状态" name="status">
            <a-select
              v-model:value="formState.status"
              placeholder="请选择课程状态"
              :options="productStatusList"
            />
          </a-form-item>
          <a-form-item label="课程授课区间" name="classTime">
            <a-input
              v-model:value="formState.classTime"
              placeholder="请输入课程授课区间"
              allowClear
            />
          </a-form-item>
        </a-col>
        <a-col :span="12">
          <a-form-item label="课程课时" name="productHour">
            <a-input-number
              v-model:value="formState.productHour"
              class="w-100P-i"
              placeholder="请输入课程课时"
              allowClear
              :min="0"
              :step="1"
              :precision="4"
            />
          </a-form-item>
          <a-form-item label="优惠后价格" name="productReducedPrice">
            <a-input-number
              v-model:value="formState.productReducedPrice"
              class="w-100P-i"
              placeholder="请输入优惠后价格"
              allowClear
              :min="0"
              :step="0.01"
              :precision="4"
            />
          </a-form-item>
          <a-form-item label="商品课程类型" name="productType">
            <a-select
              v-model:value="formState.productType"
              placeholder="请选择商品课程类型"
              :options="classGradeTypeList"
            />
          </a-form-item>
          <a-form-item label="授课类型" name="classType">
            <a-select
              v-model:value="formState.classType"
              placeholder="请选择授课类型"
              :options="productClassTypeList"
            />
          </a-form-item>
          <a-form-item label="上下架状态" name="showStatus">
            <a-select
              v-model:value="formState.showStatus"
              placeholder="请选择上下架状态"
              :options="productShowStatusList"
            />
          </a-form-item>
          <a-form-item label="商品图片" name="productUrl">
            <UploadImage
              :max="1"
              :urls="images"
              @delete="handleImageDelelte"
              @change="handleImageChange"
            />
          </a-form-item>
        </a-col>
      </a-row>
      <a-row>
        <a-col :span="24">
          <a-form-item
            label="课程描述"
            name="description"
            :labelCol="FOMR_ITEM_LABEL_COL_LARGE"
            :wrapperCol="FOMR_ITEM_WRAPPER_COL_LARGE"
          >
            <a-textarea v-model:value="formState.description" />
          </a-form-item>
        </a-col>
      </a-row>
      <a-row>
        <a-col :span="24">
          <a-form-item
            label="课程详细介绍"
            name="courseDetail"
            :labelCol="FOMR_ITEM_LABEL_COL_LARGE"
            :wrapperCol="FOMR_ITEM_WRAPPER_COL_LARGE"
          >
            <chapter-section
              v-model:value="formState.courseDetailArr"
            ></chapter-section>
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
  computed,
} from 'vue'
import { message } from 'ant-design-vue'
import {
  addProductApi,
  updateProductApi,
  getProductDetailApi,
} from '@/api/sale/product/product'
import { AddProductReq, UpdateProductReq } from '@/api/sale/product/product.d'
import {
  classGradeTypeList,
  courseTypeList,
  productClassTypeList,
  productStatusList,
  productShowStatusList,
} from '@/utils/typeDataText'
import {
  FOMR_ITEM_LABEL_COL,
  FOMR_ITEM_WRAPPER_COL,
  FOMR_ITEM_LABEL_COL_LARGE,
  FOMR_ITEM_WRAPPER_COL_LARGE,
} from '@/utils/constants'
import { filePrefix } from '@/utils/file'
import { formatPrice, num10000 } from '@/utils/util'
import UploadImage from '@/components/UploadImage/index.vue'
// import CustomEditor from '@/components/CustomEditor/index.vue'
import ChapterSection from './components/chapterSection/index.vue'

interface ChapterSectionType {
  chapter: string
  title: string[]
}

type FormType = Partial<UpdateProductReq> & {
  courseDetailArr: ChapterSectionType[]
}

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
  productId?: number
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  productId: undefined,
})

const emits = defineEmits<EmitsType>()

const isOpen = ref(false)

const formRef = ref()

const formInitData: FormType = {
  id: 0,
  productName: '',
  productHour: 0,
  productPrice: 0,
  productReducedPrice: 0,
  recommendAge: '',
  courseDetail: '',
  productType: undefined,
  courseType: undefined,
  classType: undefined,
  status: undefined,
  classTime: '',
  showStatus: undefined,
  productUrl: '',
  productUrlId: 0,
  courseDetailArr: [],
}

const formState = reactive<FormType>({
  ...formInitData,
})

const images = computed(() => {
  return formState.productUrl ? [formState.productUrl] : []
})

const resetForm = () => {
  Object.assign(formState, formInitData)
  formRef.value?.clearValidate()
}

const getDetail = async (productId: number) => {
  const { data: res } = await getProductDetailApi({ id: productId })
  const { data } = res
  formState.productName = data.productName || ''
  formState.productHour = formatPrice(data.productHour || 0)
  formState.productPrice = formatPrice(data.productPrice || 0)
  formState.productReducedPrice = formatPrice(data.productReducedPrice || 0)
  formState.recommendAge = data.recommendAge || ''
  formState.courseDetail = data.courseDetail || ''
  try {
    const courseDetailParse = JSON.parse(data.courseDetail)
    formState.courseDetailArr =
      courseDetailParse instanceof Array ? courseDetailParse : []
  } catch (error) {
    console.log(error)
    formState.courseDetailArr = []
  }
  formState.showStatus = data.showStatus || ''
  formState.productUrl = data.productUrl
    ? `${filePrefix}${data.productUrl}`
    : ''
  formState.productUrlId = data.productUrlId || 0
  formState.productType = data.productType
  formState.courseType = data.courseType
  formState.classType = data.classType
  formState.status = data.status
  formState.showStatus = data.showStatus
  formState.classTime = data.classTime || ''
  formState.description = data.description || ''
}

watch([() => props.open], () => {
  isOpen.value = props.open
  resetForm()
  if (props.open) {
    if (props.productId) {
      getDetail(props.productId)
    }
  }
})

const rules = ref({
  productName: [
    { required: true, message: '商品名称不能为空', trigger: 'blur' },
  ],
  productHour: [
    { required: true, message: '课程课时不能为空', trigger: 'blur' },
  ],
  productPrice: [
    { required: true, message: '商品价格不能为空', trigger: 'blur' },
  ],
  productReducedPrice: [
    { required: true, message: '优惠后价格不能为空', trigger: 'blur' },
  ],
  recommendAge: [
    { required: true, message: '推荐年龄不能为空', trigger: 'blur' },
  ],
  classTime: [
    { required: true, message: '课程授课区间不能为空', trigger: 'blur' },
  ],
  productType: [
    { required: true, message: '商品课程类型不能为空', trigger: 'change' },
  ],
  courseType: [
    { required: true, message: '课程语言类型不能为空', trigger: 'change' },
  ],
  classType: [
    { required: true, message: '授课类型不能为空', trigger: 'change' },
  ],
  showStatus: [
    { required: true, message: '上下架状态不能为空', trigger: 'change' },
  ],
  status: [{ required: true, message: '课程状态不能为空', trigger: 'change' }],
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
    params.productHour = num10000(params.productHour)
    params.productPrice = num10000(params.productPrice)
    params.productReducedPrice = num10000(params.productReducedPrice)
    params.courseDetail = JSON.stringify(params.courseDetailArr)
    delete (params as Partial<FormType>).courseDetailArr

    if (props.productId) {
      tips = '修改成功'
      params.id = props.productId
      await updateProductApi(params as UpdateProductReq)
    } else {
      await addProductApi(params as AddProductReq)
    }
    message.success(tips)
    isOpen.value = false
    emits(EmitsEnum.OK)
    handleCancel()
  } catch (error: any) {
    console.log(error)
  }
}

const handleImageDelelte = () => {
  formState.productUrl = ''
  formState.productUrlId = 0
}

const handleImageChange = ({ id, url }: { id: number; url: string }) => {
  formState.productUrl = url
  formState.productUrlId = id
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
