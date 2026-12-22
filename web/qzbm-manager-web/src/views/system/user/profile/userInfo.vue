<template>
  <a-form
    ref="userRef"
    :model="form"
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
    <a-form-item label="用户昵称" name="nickname">
      <a-input v-model:value="form.nickname" maxlength="30" />
    </a-form-item>
    <a-form-item label="手机号码" name="phone">
      <a-input v-model:value="form.phone" maxlength="11" />
    </a-form-item>
    <a-form-item label="性别" name="sex">
      <a-radio-group v-model:value="form.sex">
        <a-radio :value="SexEnum.MALE">男</a-radio>
        <a-radio :value="SexEnum.FEMALE">女</a-radio>
        <a-radio :value="SexEnum.UNKNOWN">未知</a-radio>
      </a-radio-group>
    </a-form-item>
    <a-form-item label=" " :colon="false">
      <a-button type="primary" @click="submit">保存</a-button>
      <a-button type="danger" @click="close">关闭</a-button>
    </a-form-item>
  </a-form>
</template>

<script lang="ts" setup>
import { ref, watch, getCurrentInstance, computed } from 'vue'
import { message } from 'ant-design-vue'
import { updateUserDetailApi } from '@/api/system/user/user'
import { SexEnum } from '@/api/login/login.d'
import uesUserStore from '@/store/modules/user'

const { proxy } = getCurrentInstance() as any

const user = computed(() => uesUserStore().user)

const userRef = ref()
const form = ref({
  nickname: '',
  phone: '',
  sex: SexEnum.UNKNOWN,
})
const rules = ref({
  nickName: [{ required: true, message: '用户昵称不能为空', trigger: 'blur' }],
  phone: [
    { required: true, message: '手机号码不能为空', trigger: 'blur' },
    {
      pattern: /^1[3|4|5|6|7|8|9][0-9]\d{8}$/,
      message: '请输入正确的手机号码',
      trigger: 'blur',
    },
  ],
})

/** 提交按钮 */
const submit = async () => {
  const valid = await userRef.value.validate
  if (!valid) {
    return
  }
  try {
    const { sex, nickname, phone } = form.value
    await updateUserDetailApi({
      id: uesUserStore().id as number,
      sex,
      nickname,
      phone,
    })
    message.success('修改成功')
    uesUserStore().getInfo()
  } catch (error: any) {
    console.log(error)
  }
}

/** 关闭按钮 */
function close() {
  proxy.$tab.closePage()
}

// 回显当前登录用户信息
watch(
  () => user.value,
  (newValue) => {
    if (newValue) {
      form.value = {
        nickname: newValue.nickname,
        phone: newValue.phone,
        sex: newValue.sex,
      }
    }
  },
  { immediate: true }
)
</script>
