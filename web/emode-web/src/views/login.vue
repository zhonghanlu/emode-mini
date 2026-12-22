<template>
  <div class="login">
    <a-form
      ref="loginRef"
      :model="loginForm"
      :rules="loginRules"
      class="login-form"
    >
      <h3 class="title">emode-framework 后台管理系统</h3>
      <a-form-item name="username">
        <a-input
          v-model:value="loginForm.username"
          type="text"
          size="large"
          auto-complete="off"
          placeholder="账号"
        >
          <template #prefix>
            <svg-icon icon-class="user" class="a-input__icon input-icon" />
          </template>
        </a-input>
      </a-form-item>
      <a-form-item name="password">
        <a-input
          v-model:value="loginForm.password"
          type="password"
          size="large"
          auto-complete="off"
          placeholder="密码"
          @keyup.enter="handleLogin"
        >
          <template #prefix>
            <svg-icon icon-class="password" class="a-input__icon input-icon" />
          </template>
        </a-input>
      </a-form-item>
      <a-form-item v-if="captchaEnabled" name="code">
        <a-input
          v-model:value="loginForm.code"
          size="large"
          auto-complete="off"
          placeholder="验证码"
          style="width: 53%"
          @keyup.enter="handleLogin"
        >
          <template #prefix>
            <svg-icon icon-class="validCode" class="a-input__icon input-icon" />
          </template>
        </a-input>
        <div class="login-code">
          <img :src="codeUrl" class="login-code-img" @click="getCode" />
        </div>
      </a-form-item>
      <a-checkbox
        v-model:checked="loginForm.rememberMe"
        style="margin: 0 0 25px; color: whitesmoke"
      >
        记住密码
      </a-checkbox>
      <a-form-item style="width: 100%">
        <a-button
          :loading="loading"
          size="large"
          type="primary"
          style="width: 100%"
          @click.prevent="handleLogin"
        >
          <span v-if="!loading">登 录</span>
          <span v-else>登 录 中...</span>
        </a-button>
        <div v-if="register" style="float: right">
          <router-link class="link-type" :to="'/register'">
            立即注册
          </router-link>
        </div>
      </a-form-item>
    </a-form>
    <!--  底部  -->
    <PageFooter />
  </div>
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import Cookies from 'js-cookie'
import { encrypt, decrypt } from '@/utils/jsencrypt'
import useUserStore from '@/store/modules/user'
import { getCaptchaImageApi } from '@/api/login/login'
import { crypto } from '@/utils/sm2'
import usePermissionStore from '@/store/modules/permissionNew'
// import useCurrentPathStore from '@/store/modules/courrentPath'
import { messageError } from '@/utils/message'
import useTagsViewStore from '@/store/modules/tagsView'

import PageFooter from '@/layout/components/Footer/index.vue'

// const currentPathStore = useCurrentPathStore()

const userStore = useUserStore()
const route = useRoute()
// if (route.fullPath !== currentPathStore.currentPath) {
//   currentPathStore.setCurrentPath(route.fullPath)
// }
const router = useRouter()

useTagsViewStore().delAllViews()

const loginRef = ref()

const loginForm = ref({
  username: '',
  password: '',
  rememberMe: false,
  code: '',
  uuid: '',
})

const loginRules = {
  username: [{ required: true, trigger: 'blur', message: '请输入您的账号' }],
  password: [{ required: true, trigger: 'blur', message: '请输入您的密码' }],
  code: [{ required: true, trigger: 'change', message: '请输入验证码' }],
}

const codeUrl = ref('')
const loading = ref(false)
// 验证码开关
const captchaEnabled = ref(true)
// 注册开关
const register = ref(false)
const redirect = ref<string | undefined>(undefined)

watch(
  route,
  (newRoute) => {
    redirect.value = newRoute.query?.redirect as string
  },
  { immediate: true }
)

const getCode = async () => {
  const { data } = await getCaptchaImageApi()
  const { captchaOnOff, base64, uuid } = data.data
  captchaEnabled.value = !!captchaOnOff
  if (captchaEnabled.value) {
    codeUrl.value = base64
    loginForm.value.uuid = uuid
  }
}

const handleLogin = async () => {
  const valid = await loginRef.value.validate()
  if (!valid) {
    return
  }

  loading.value = true
  // 勾选了需要记住密码设置在 cookie 中设置记住用户名和密码
  if (loginForm.value.rememberMe) {
    Cookies.set('username', loginForm.value.username, { expires: 30 })
    Cookies.set('password', encrypt(loginForm.value.password), {
      expires: 30,
    })
    Cookies.set('rememberMe', loginForm.value.rememberMe, { expires: 30 })
  } else {
    // 否则移除
    Cookies.remove('username')
    Cookies.remove('password')
    Cookies.remove('rememberMe')
  }

  try {
    const { username, code, password, uuid } = loginForm.value
    // 调用action的登录方法
    await userStore.login({
      username,
      uuid,
      code: code.toLocaleLowerCase(),
      password: crypto(password),
    })
    const { query } = route
    const otherQueryParams = Object.keys(query).reduce((acc, cur) => {
      if (cur !== 'redirect') {
        acc[cur] = query[cur]
      }
      return acc
    }, {})
    await usePermissionStore().generateRoutes()
    const menus = usePermissionStore().flattenMenus
    const indexMenu = menus.find((item) => item.menuUrl === '/index')
    const firstMenu = menus.find((item) => item.menuType === 'Menu')
    console.log('menus===================================')
    console.log(menus)
    console.log('indexMenu', indexMenu)
    console.log('firstMenu', firstMenu)
    router.push({
      path:
        redirect.value || indexMenu?.menuUrl || firstMenu?.menuUrl || '/401',
      query: otherQueryParams,
    })
  } catch (error: any) {
    console.log(error)
    messageError('登录失败')
    // 重新获取验证码
    if (captchaEnabled.value) {
      getCode()
    }
  } finally {
    loading.value = false
  }
}
const getCookie = () => {
  const username = Cookies.get('username')
  const password = Cookies.get('password')
  const rememberMe = Cookies.get('rememberMe')
  loginForm.value.username =
    username === undefined ? loginForm.value.username : username
  loginForm.value.password =
    password === undefined ? loginForm.value.password : decrypt(password)
  loginForm.value.rememberMe =
    rememberMe === undefined ? false : Boolean(rememberMe)
}
getCode()
getCookie()
</script>

<style lang="scss" scoped>
.login {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
  background-image: url('../assets/images/login-background.jpg');
  background-size: cover;
}

.title {
  margin: 0 auto 30px;
  font-size: 26px;
  font-weight: bold;
  text-align: center;
  color: #fbf8f8;
}

.login-form {
  border: 2px solid;
  border-radius: 6px;
  padding: 25px 25px 5px;
  width: 400px;
  border-image: linear-gradient(to right, #c3d4f6, #fbfbfb) 1;

  //background: #fff;

  .a-input {
    height: 40px;

    input {
      height: 40px;
    }
  }

  .input-icon {
    margin-left: 0;
    width: 14px;
    height: 39px;
  }
}

.login-tip {
  font-size: 13px;
  text-align: center;
  color: #bfbfbf;
}

.login-code {
  float: right;
  border-radius: 8px;
  width: 45%;
  height: 55px;

  img {
    vertical-align: middle;
    cursor: pointer;
  }
}

.login-code-img {
  padding-left: 12px;
  height: 55px;
}

.app-footer {
  background-color: transparent;
  color: #fff;
}
</style>
