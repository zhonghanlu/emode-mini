<template>
  <a-modal
    v-model:open="isOpen"
    title="用户关联角色"
    :maskClosable="false"
    :width="800"
    @ok="handleOk"
    @cancel="handleCancel"
  >
    <a-form
      ref="formRef"
      :model="formState"
      :labelCol="{ span: 0 }"
      :wrapperCol="{ span: 24 }"
    >
      <a-form-item>
        <a-transfer
          v-model:target-keys="formState.roleIdList"
          :data-source="roleTransferDataSource"
          show-search
          :filter-option="filterOption"
          :render="(item) => item.title"
          @change="handleChange"
          @search="handleSearch"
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
import { getRoleAllApi } from '@/api/system/role/role'
import { Role } from '~/src/api/system/role/role.d'
import { relateUserRoleApi, getUserDetailApi } from '@/api/system/user/user'
import { RelateUserRoleRes } from '@/api/system/user/user.d'
import { TransferItem } from 'ant-design-vue/es/transfer'

interface FormType {
  id: number
  roleIdList: string[]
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
  userId?: number
}

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
  userId: undefined,
})

const emits = defineEmits<EmitsType>()

const isOpen = ref(false)

const formRef = ref()

const formInitData: FormType = {
  id: 0,
  roleIdList: [],
}

const formState = reactive<FormType>({
  ...formInitData,
})

const resetForm = () => {
  Object.assign(formState, formInitData)
}

const roleList = ref<Role[]>([])

const getDetail = async (userId: number) => {
  const { data: res } = await getUserDetailApi({ id: userId })
  const { data } = res
  formState.id = data.id
  formState.roleIdList = (data.roleList || [])
    .map((item) =>
      roleList.value.find((role) => role.roleCode === item)?.id.toString()
    )
    .filter((item) => Boolean(item)) as string[]
}

const roleTransferDataSource = computed<TransferItem[]>(() => {
  return roleList.value.map((item) => ({
    key: String(item.id),
    description: item.roleName,
    title: item.roleName,
  }))
})

const getRoleAll = async () => {
  const { data: res } = await getRoleAllApi()
  const { data } = res
  roleList.value = data || []
}

watch([() => props.open], async () => {
  isOpen.value = props.open
  resetForm()
  if (props.open) {
    await getRoleAll()
    if (props.userId) {
      getDetail(props.userId)
    }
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
    const params = Object.assign({}, toRaw(formState), {
      roleIdList: formState.roleIdList.map((item) => Number(item)),
    })
    await relateUserRoleApi(params as RelateUserRoleRes)
    message.success('角色关联成功')
    isOpen.value = false
    emits(EmitsEnum.OK)
    handleCancel()
  } catch (error: any) {
    console.log(error)
  }
}

const filterOption = (inputValue: string, option: TransferItem) => {
  return (option.description || '').indexOf(inputValue) > -1
}
const handleChange = (
  keys: string[],
  direction: string,
  moveKeys: string[]
) => {
  console.log(keys, direction, moveKeys)
}

const handleSearch = (dir: string, value: string) => {
  console.log('search:', dir, value)
}

onMounted(() => {
  resetForm()
})
</script>

<style lang="scss" scoped>
::v-deep .ant-transfer {
  .ant-transfer-list {
    flex: 1;
    height: 500px;
  }
}
</style>
