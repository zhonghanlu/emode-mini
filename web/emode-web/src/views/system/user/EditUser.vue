<template>
  <a-modal
    v-model:open="isOpen"
    title="修改用户"
    :maskClosable="false"
    :width="800"
    @ok="handleOk"
    @cancel="handleCancel"
  >
    <a-form
      ref="userFormRef"
      :model="userForm"
      :rules="rules"
      :labelCol="{ span: 5 }"
      :wrapperCol="{ span: 19 }"
    >
      <a-row gutter="25">
        <a-col :span="12">
          <a-form-item label="用户名" name="username">
            <a-input
              v-model:value="userForm.username"
              placeholder="请输入用户名"
              allowClear
            />
          </a-form-item>
          <a-form-item label="手机号" name="phone">
            <a-input
              v-model:value="userForm.phone"
              placeholder="请输入手机号"
              allowClear
            />
          </a-form-item>
          <a-form-item label="头像">
            <userAvatar
              v-if="isOpen"
              :defaultAvatarUrl="avatarUrl"
              @ok="handleAvatarOk"
            />
          </a-form-item>
        </a-col>
        <a-col :span="12">
          <a-form-item label="昵称" name="nickname">
            <a-input
              v-model:value="userForm.nickname"
              placeholder="请输入昵称"
              allowClear
            />
          </a-form-item>
          <a-form-item label="性别" name="sex">
            <a-select
              v-model:value="userForm.sex"
              :options="sexList"
              placeholder="请选择性别"
            ></a-select>
          </a-form-item>
          <!-- <a-form-item label="角色" name="roleList">
            <a-select
              v-model:value="userForm.roleList"
              :options="roleOptions"
              placeholder="请选择角色"
              mode="multiple"
              max-tag-count="responsive"
            ></a-select>
          </a-form-item> -->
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
} from 'vue'
import { message } from 'ant-design-vue'
// import type { SelectProps } from 'ant-design-vue'
import { SexEnum } from '@/api/login/login.d'
import { sexList } from '@/utils/typeDataText'
import { filePrefix } from '@/utils/file'
import { editUserApi, getUserDetailApi } from '@/api/system/user/user'
import { User } from '@/api/system/user/user.d'
// import { getRoleAllApi } from '@/api/system/role/role'
import UserAvatar from './profile/userAvatar.vue'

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
  userId: number | undefined
}

const isOpen = ref(false)

const userFormRef = ref()

const props = withDefaults(defineProps<PropsType>(), {
  open: false,
})

const emits = defineEmits<EmitsType>()

const userForm = reactive<User>({
  id: 0,
  username: '',
  nickname: '',
  phone: '',
  sex: SexEnum.MALE,
  avatarId: 0,
  // roleList: [],
})

const avatarUrl = ref(``)

const getUserDetail = async () => {
  const { data: res } = await getUserDetailApi({
    id: props.userId,
  })
  const { data } = res
  avatarUrl.value = `${filePrefix}${data.avatarUrl || ''}`
  Object.assign(userForm, data)
}

const rules = ref({
  username: [{ required: true, message: '用户名不能为空', trigger: 'blur' }],
  nickname: [{ required: true, message: '用户昵称不能为空', trigger: 'blur' }],
  phone: [
    { required: true, message: '手机号码不能为空', trigger: 'blur' },
    {
      pattern: /^1[3|4|5|6|7|8|9][0-9]\d{8}$/,
      message: '请输入正确的手机号码',
      trigger: 'blur',
    },
  ],
})

// const roleOptions = ref<SelectProps['options']>([])

// const getRoles = async () => {
//   try {
//     const { data: res } = await getRoleAllApi()
//     const { data } = res
//     roleOptions.value = (data || []).map((item) => {
//       const option = {
//         label: item.roleName,
//         value: item.roleCode,
//       }
//       return option
//     })
//   } catch (error: any) {
//     console.log(error.message)
//   }
// }

watch([() => props.open], () => {
  getUserDetail()
  // getRoles()

  isOpen.value = props.open
})

const handleCancel = () => {
  emits(EmitsEnum.UPDATE_OPEN, isOpen.value)
}

const handleOk = async () => {
  const valid = await userFormRef.value.validate()
  if (!valid) {
    return
  }
  try {
    await editUserApi(Object.assign({}, userForm))
    message.success('修改成功')
    isOpen.value = false
    emits(EmitsEnum.OK)
    handleCancel()
  } catch (error: any) {
    console.log(error)
  }
}

const handleAvatarOk = (url, id) => {
  userForm.avatarId = id
}
</script>

<style lang="scss" scoped></style>
