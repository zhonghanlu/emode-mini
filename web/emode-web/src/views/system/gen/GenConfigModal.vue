<template>
  <a-modal
    v-model:open="isOpen"
    title="代码生成"
    width="760px"
    :confirm-loading="loading"
    @cancel="handleCancel"
  >
    <template #footer>
      <a-button @click="handleCancel">取消</a-button>
      <a-button :loading="previewLoading" @click="handlePreview">
        预览代码
      </a-button>
      <a-button
        v-hasPermi="[PermissionKeysEnum.SYSTEM_GEN_DOWNLOAD]"
        type="primary"
        :loading="downloadLoading"
        @click="handleDownload"
      >
        下载代码
      </a-button>
    </template>

    <a-form
      ref="formRef"
      :model="formState"
      :rules="rules"
      :label-col="FOMR_ITEM_LABEL_COL"
      :wrapper-col="FOMR_ITEM_WRAPPER_COL"
    >
      <a-form-item label="表名">
        <a-input v-model:value="formState.tableName" disabled />
      </a-form-item>
      <a-form-item label="模块名" name="moduleName">
        <a-input
          v-model:value="formState.moduleName"
          placeholder="如 example"
          allow-clear
        />
      </a-form-item>
      <a-form-item label="业务名" name="businessName">
        <a-input
          v-model:value="formState.businessName"
          placeholder="小驼峰，如 demoItem"
          allow-clear
        />
      </a-form-item>
      <a-form-item label="类名" name="className">
        <a-input
          v-model:value="formState.className"
          placeholder="大驼峰，如 DemoItem"
          allow-clear
        />
      </a-form-item>
      <a-form-item label="基础包名" name="packageName">
        <a-input
          v-model:value="formState.packageName"
          placeholder="领域层基础包名"
          allow-clear
        />
      </a-form-item>
      <a-form-item label="权限前缀" name="permissionPrefix">
        <a-input
          v-model:value="formState.permissionPrefix"
          placeholder="如 example:demo"
          allow-clear
        />
      </a-form-item>
      <a-form-item label="接口路径" name="apiPath">
        <a-input
          v-model:value="formState.apiPath"
          placeholder="如 /example/demo-item"
          allow-clear
        />
      </a-form-item>
      <a-form-item label="功能名称" name="functionName">
        <a-input
          v-model:value="formState.functionName"
          placeholder="如 示例管理"
          allow-clear
        />
      </a-form-item>
      <a-form-item label="作者" name="author">
        <a-input v-model:value="formState.author" allow-clear />
      </a-form-item>
    </a-form>
  </a-modal>

  <a-modal
    v-model:open="previewOpen"
    title="代码预览"
    width="1000px"
    :footer="null"
  >
    <div v-if="previewList.length" class="preview-wrap">
      <div class="preview-files">
        <div
          v-for="(item, index) in previewList"
          :key="item.filePath"
          class="preview-file"
          :class="{ active: index === activeIndex }"
          @click="activeIndex = index"
        >
          {{ item.filePath }}
        </div>
      </div>
      <pre class="preview-code">{{ activeContent }}</pre>
    </div>
  </a-modal>
</template>

<script setup lang="ts">
import { ref, reactive, watch, computed } from 'vue'
import { message } from 'ant-design-vue'
import {
  FOMR_ITEM_LABEL_COL,
  FOMR_ITEM_WRAPPER_COL,
  PermissionKeysEnum,
} from '@/utils/constants'
import { previewGenCodeApi, downloadGenCodeApi } from '@/api/system/gen/gen'
import { GenTable, GenConfigReq, GenPreviewVo } from '@/api/system/gen/gen.d'

type FormType = Partial<GenConfigReq>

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
  table?: GenTable
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  table: undefined,
})

const emits = defineEmits<EmitsType>()

const isOpen = ref(false)
const formRef = ref()
const previewLoading = ref(false)
const downloadLoading = ref(false)
const previewOpen = ref(false)
const previewList = ref<GenPreviewVo[]>([])
const activeIndex = ref(0)

const toPascalCase = (str: string) =>
  str
    .split(/[_-]/)
    .filter(Boolean)
    .map((item) => item.charAt(0).toUpperCase() + item.slice(1))
    .join('')

const toCamelCase = (str: string) => {
  const pascal = toPascalCase(str)
  return pascal ? pascal.charAt(0).toLowerCase() + pascal.slice(1) : ''
}

const toKebabCase = (str: string) =>
  str
    .replace(/_/g, '-')
    .replace(/([A-Z])/g, '-$1')
    .toLowerCase()
    .replace(/^-/, '')

const buildDefaultForm = (table?: GenTable): FormType => {
  const tableName = table?.tableName || ''
  const cleanName = tableName.replace(/^(sys_|ex_|t_|tb_)/i, '')
  const firstSegment = cleanName.split('_')[0] || 'demo'
  const moduleName = firstSegment.toLowerCase()
  const businessName = toCamelCase(cleanName) || 'demoItem'
  return {
    tableName,
    moduleName,
    businessName,
    className: toPascalCase(businessName),
    packageName: `com.emode.${moduleName}.${businessName}`,
    permissionPrefix: `${moduleName}:${businessName}`,
    apiPath: `/${moduleName}/${toKebabCase(businessName)}`,
    functionName: table?.tableComment || businessName,
    author: 'emode',
  }
}

const formState = reactive<FormType>(buildDefaultForm())

watch([() => props.open], () => {
  isOpen.value = props.open
  if (props.open) {
    Object.assign(formState, buildDefaultForm(props.table))
    previewList.value = []
    activeIndex.value = 0
    formRef.value?.clearValidate()
  }
})

const rules = ref({
  moduleName: [{ required: true, message: '模块名不能为空', trigger: 'blur' }],
  businessName: [
    { required: true, message: '业务名不能为空', trigger: 'blur' },
  ],
  className: [{ required: true, message: '类名不能为空', trigger: 'blur' }],
  packageName: [
    { required: true, message: '基础包名不能为空', trigger: 'blur' },
  ],
  permissionPrefix: [
    { required: true, message: '权限前缀不能为空', trigger: 'blur' },
  ],
  apiPath: [{ required: true, message: '接口路径不能为空', trigger: 'blur' }],
})

const activeContent = computed(
  () => previewList.value[activeIndex.value]?.content || ''
)

const validateForm = async () => {
  await formRef.value.validate()
  return Object.assign({}, formState) as GenConfigReq
}

const handleCancel = () => {
  emits(EmitsEnum.UPDATE_OPEN, false)
}

const handlePreview = async () => {
  let params: GenConfigReq
  try {
    params = await validateForm()
  } catch {
    return
  }
  previewLoading.value = true
  try {
    const { data: res } = await previewGenCodeApi(params)
    previewList.value = res.data || []
    activeIndex.value = 0
    previewOpen.value = true
  } finally {
    previewLoading.value = false
  }
}

const handleDownload = async () => {
  let params: GenConfigReq
  try {
    params = await validateForm()
  } catch {
    return
  }
  downloadLoading.value = true
  try {
    const blob = (await downloadGenCodeApi(params)) as unknown as Blob
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `${params.tableName}.zip`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    message.success('代码生成成功')
    emits(EmitsEnum.OK)
  } finally {
    downloadLoading.value = false
  }
}
</script>

<style scoped>
.preview-wrap {
  display: flex;
  height: 65vh;
}

.preview-files {
  width: 280px;
  flex-shrink: 0;
  overflow: auto;
  border-right: 1px solid #f0f0f0;
  padding-right: 8px;
}

.preview-file {
  padding: 6px 8px;
  cursor: pointer;
  font-size: 12px;
  word-break: break-all;
  border-radius: 4px;
}

.preview-file:hover {
  background: #f5f5f5;
}

.preview-file.active {
  background: #e6f4ff;
  color: #1677ff;
}

.preview-code {
  flex: 1;
  margin: 0;
  padding: 0 0 0 12px;
  overflow: auto;
  font-size: 12px;
  line-height: 1.6;
  white-space: pre;
}
</style>
