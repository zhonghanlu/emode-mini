<template>
  <a-form
    ref="pwdRef"
    :model="userForm"
    :rules="rules"
    :label-col="{
      xs: { span: 24 },
      sm: { span: 24 },
      md: { span: 4 },
      lg: { span: 3 },
      xl: { span: 2 },
    }"
    :wrapper-col="{
      xs: { span: 24 },
      sm: { span: 24 },
      md: { span: 20 },
      lg: { span: 21 },
      xl: { span: 22 },
    }"
  >
    <a-form-item label="旧密码" name="oldPassword">
      <a-input
        v-model:value="userForm.oldPassword"
        placeholder="请输入旧密码"
        type="password"
        show-password
      />
    </a-form-item>
    <a-form-item label="新密码" name="newPassword">
      <a-input
        v-model:value="userForm.newPassword"
        placeholder="请输入新密码"
        type="password"
        show-password
      />
    </a-form-item>
    <a-form-item label="确认密码" name="verifyPassword">
      <a-input
        v-model:value="userForm.verifyPassword"
        placeholder="请确认新密码"
        type="password"
        show-password
      />
    </a-form-item>
    <a-form-item label=" " :colon="false">
      <a-button type="primary" @click="submit">保存</a-button>
      <a-button v-if="!mustChangePassword" type="danger" @click="close">
        关闭
      </a-button>
    </a-form-item>
  </a-form>
</template>

<script lang="ts" setup>
import { ref, reactive, getCurrentInstance, computed } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { updatePasswordApi } from '@/api/system/user/user'
import useUserStore from '@/store/modules/user'
import usePermissionStore from '@/store/modules/permissionNew'
import { crypto } from '@/utils/sm2'

const { proxy } = getCurrentInstance() as any
const router = useRouter()
const userStore = useUserStore()

const pwdRef = ref()

const mustChangePassword = computed(() => userStore.mustChangePassword)

const userForm = reactive({
  oldPassword: '',
  newPassword: '',
  verifyPassword: '',
})

const equalToPassword = (rule, value, callback) => {
  if (userForm.newPassword !== value) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = ref({
  oldPassword: [{ required: true, message: '旧密码不能为空', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '新密码不能为空', trigger: 'blur' },
    { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' },
    {
      pattern: /^[^<>"'|\\]+$/,
      message: '不能包含非法字符：< > " \' \\\ |',
      trigger: 'blur',
    },
  ],
  verifyPassword: [
    { required: true, message: '确认密码不能为空', trigger: 'blur' },
    { required: true, validator: equalToPassword, trigger: 'blur' },
  ],
})

/** 提交按钮 */
const submit = async () => {
  const valid = await pwdRef.value.validate()
  if (!valid) {
    return
  }
  try {
    const wasForced = userStore.mustChangePassword
    await updatePasswordApi({
      id: userStore.id as number,
      oldPassword: crypto(userForm.oldPassword),
      newPassword: crypto(userForm.newPassword),
      verifyPassword: crypto(userForm.verifyPassword),
    })
    message.success('密码修改成功')
    userForm.oldPassword = ''
    userForm.newPassword = ''
    userForm.verifyPassword = ''
    await userStore.getInfo()
    if (wasForced) {
      await usePermissionStore().generateRoutes()
      router.replace('/index')
    }
  } catch (error: any) {
    console.log(error)
  }
}

/** 关闭按钮 */
function close() {
  proxy.$tab.closePage()
}
</script>
