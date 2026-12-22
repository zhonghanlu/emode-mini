<template>
  <a-modal
    v-model:open="isOpen"
    title="站内信息发送"
    :maskClosable="false"
    :width="800"
    @ok="handleOk"
    @cancel="handleCancel"
  >
    <a-form
      ref="formRef"
      :model="formState"
      :rules="rules"
      :labelCol="{ span: 6 }"
      :wrapperCol="{ span: 18 }"
    >
      <a-row gutter="25">
        <a-col :span="12">
          <a-form-item label="消息标头" name="title">
            <a-input
              v-model:value="formState.title"
              placeholder="请输入消息标头"
              allowClear
            />
          </a-form-item>
        </a-col>
        <a-col :span="12">
          <a-form-item label="消息类型" name="noticeType">
            <a-select
              v-model:value="formState.noticeType"
              placeholder="请选择消息类型"
              :options="noticeTypeList"
            />
          </a-form-item>
        </a-col>
      </a-row>
      <a-form-item
        :labelCol="{ span: 3 }"
        :wrapperCol="{ span: 21 }"
        label="消息状态"
        name="messageStatus"
      >
        <a-select
          v-model:value="formState.messageStatus"
          placeholder="请选择消息状态"
          :options="messageStatusList"
        />
      </a-form-item>
      <a-form-item
        v-show="formState.messageStatus === MessageStatusEnum.ALONE"
        :labelCol="{ span: 3 }"
        :wrapperCol="{ span: 21 }"
        label="接收人"
        name="sysSendIdList"
      >
        <a-select
          v-model:value="formState.sysSendIdList"
          mode="multiple"
          label-in-value
          placeholder="请选择接收人"
          max-tag-count="responsive"
          :filter-option="false"
          :not-found-content="userLoading ? undefined : null"
          :options="userList"
          @search="getUserData"
        >
          <template v-if="userLoading" #notFoundContent>
            <a-spin size="small" />
          </template>
        </a-select>
      </a-form-item>
      <a-form-item
        :labelCol="{ span: 3 }"
        :wrapperCol="{ span: 21 }"
        label="内容"
        name="content"
      >
        <a-textarea
          v-model:value="formState.content"
          placeholder="请输入内容"
          allowClear
          :rows="6"
        />
      </a-form-item>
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
import { LabeledValue } from 'ant-design-vue/es/select/index.d'
import { usePagination } from 'vue-request'
import { sendNoticeApi } from '@/api/system/notice/notice'
import {
  SendNoticeRes,
  MessageStatusEnum,
  NoticeTypeEnum,
} from '@/api/system/notice/notice.d'
import { getUserPageListApi } from '@/api/system/user/user'
import { messageStatusList, noticeTypeList } from '~/src/utils/typeDataText'
import { Rule } from 'ant-design-vue/es/form'

type FormType = Partial<SendNoticeRes> & {
  sysSendIdList?: LabeledValue[]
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
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
})

const emits = defineEmits<EmitsType>()

const isOpen = ref(false)

const formRef = ref()

const formInitData: FormType = {
  title: '',
  content: '',
  noticeType: NoticeTypeEnum.LOCAL,
  messageStatus: MessageStatusEnum.BROADCAST,
  sysSendRequestList: [],
  sysSendIdList: [],
}

const formState = reactive<FormType>({
  ...formInitData,
})

const resetForm = () => {
  Object.assign(formState, formInitData)
  formRef.value?.clearValidate()
}

const rules = ref({
  title: [{ required: true, message: '消息标头不能为空', trigger: 'blur' }],
  content: [{ required: true, message: '内容不能为空', trigger: 'blur' }],
  noticeType: [
    { required: true, message: '消息类型不能为空', trigger: 'change' },
  ],
  messageStatus: [
    { required: true, message: '消息状态不能为空', trigger: 'change' },
  ],
  sysSendIdList: [
    {
      required: true,
      message: '接收人不能为空',
      validator: (rule: Rule, value: LabeledValue[]) => {
        if (formState.messageStatus !== MessageStatusEnum.ALONE) {
          return Promise.resolve()
        }
        if (!value?.length) {
          return Promise.reject('false')
        }
        return Promise.resolve()
      },
      trigger: 'change',
    },
  ],
})

const getUserList = async (value: string = '') => {
  const { data: res } = await getUserPageListApi({
    pageNum: 1,
    pageSize: 10000,
    username: value,
  })
  const { data } = res
  return data.records || []
}

const {
  data: userDataSource,
  run: getUserData,
  loading: userLoading,
} = usePagination(getUserList, {
  debounceInterval: 300,
})

const userList = computed(() => {
  return (
    userDataSource.value?.map((item) => ({
      label: `${item.username} - ${item.nickname}`,
      value: item.id,
    })) || []
  )
})

watch([() => formState.messageStatus], () => {
  formState.sysSendIdList = []
})

watch([() => props.open], () => {
  isOpen.value = props.open
  resetForm()

  if (props.open) {
    getUserData()
  }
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
    const userAllList = await getUserList()
    const sysSendRequestList = userAllList
      .filter((item) =>
        formState.sysSendIdList?.some(
          (selectedItem) => item.id === Number(selectedItem.value)
        )
      )
      .map((item) => ({
        userId: item.id,
        phone: item.phone,
        email: '',
      }))
    const params = Object.assign({}, toRaw(formState), {
      sysSendRequestList,
    })
    delete params.sysSendIdList
    await sendNoticeApi(params as SendNoticeRes)
    message.success('发送成功')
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
</style>
