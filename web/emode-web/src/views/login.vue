<template>
  <div class="login-page">
    <div class="login-cover">
      <div class="cover-inner">
        <div class="brand">
          <img :src="logo" alt="emode-framework" class="brand-logo" />
          <div class="brand-text">
            <span class="brand-name">emode-framework</span>
            <span class="brand-sub">后台管理系统</span>
          </div>
        </div>

        <div class="cover-copy">
          <span class="cover-kicker">EMODE FRAMEWORK</span>
          <h1 class="cover-title">
            后台管理系统
            <br />
            简洁、可靠、易扩展
          </h1>
          <p class="cover-desc">
            基于 Spring Boot 2.7 与 Vue 3
            的前后端分离框架，内置权限、日志、文件、站内信与代码生成等常用能力。
          </p>
        </div>

        <ul class="cover-points">
          <li v-for="point in coverPoints" :key="point">
            <CheckOutlined class="point-check" />
            <span>{{ point }}</span>
          </li>
        </ul>

        <div class="cover-meta">
          <span>Spring Boot 2.7</span>
          <span>Vue 3</span>
          <span>Sa-Token</span>
          <span>MyBatis-Plus</span>
        </div>
      </div>
      <div class="cover-copyright">
        © {{ COPYRIGHT.year }} {{ COPYRIGHT.author }} · Apache License 2.0
      </div>
    </div>

    <div class="login-panel">
      <div class="panel-inner">
        <div class="mobile-brand">
          <img :src="logo" alt="emode-framework" />
          <span>emode-framework</span>
        </div>

        <div class="login-card">
          <div class="login-card-head">
            <h2>欢迎回来</h2>
            <p>请登录您的 emode-framework 账号</p>
          </div>

          <a-form
            ref="loginRef"
            :model="loginForm"
            :rules="loginRules"
            class="login-form"
          >
            <a-form-item name="username">
              <a-input
                v-model:value="loginForm.username"
                type="text"
                size="large"
                auto-complete="off"
                placeholder="请输入账号"
              >
                <template #prefix>
                  <svg-icon icon-class="user" class="input-icon" />
                </template>
              </a-input>
            </a-form-item>

            <a-form-item name="password">
              <a-input-password
                v-model:value="loginForm.password"
                size="large"
                auto-complete="off"
                placeholder="请输入密码"
                @keyup.enter="handleLogin"
              >
                <template #prefix>
                  <svg-icon icon-class="password" class="input-icon" />
                </template>
              </a-input-password>
            </a-form-item>

            <a-form-item v-if="captchaEnabled" name="code">
              <div class="captcha-row">
                <a-input
                  v-model:value="loginForm.code"
                  size="large"
                  auto-complete="off"
                  placeholder="请输入验证码"
                  @keyup.enter="handleLogin"
                >
                  <template #prefix>
                    <svg-icon icon-class="validCode" class="input-icon" />
                  </template>
                </a-input>
                <div class="login-code" title="点击刷新验证码" @click="getCode">
                  <img :src="codeUrl" alt="验证码" class="login-code-img" />
                </div>
              </div>
            </a-form-item>

            <div class="login-options">
              <a-checkbox v-model:checked="loginForm.rememberMe">
                记住密码
              </a-checkbox>
            </div>

            <a-form-item class="login-submit-item">
              <a-button
                :loading="loading"
                size="large"
                type="primary"
                block
                class="login-submit"
                @click.prevent="handleLogin"
              >
                <span v-if="!loading">登 录</span>
                <span v-else>登 录 中...</span>
              </a-button>
              <div v-if="register" class="register-link">
                <router-link class="link-type" to="/register">
                  立即注册
                </router-link>
              </div>
            </a-form-item>
          </a-form>

          <div class="login-hint">
            默认管理员账号
            <code>admin</code>
            /
            <code>123456</code>
            （首次登录需修改初始密码）
          </div>
        </div>

        <div class="panel-copyright">
          © {{ COPYRIGHT.year }} {{ COPYRIGHT.author }}
        </div>
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import Cookies from 'js-cookie'
import { CheckOutlined } from '@ant-design/icons-vue'
import logo from '@/assets/logo/logo.svg'
import {
  COPYRIGHT,
  FORCE_PASSWORD_PATH,
  FORCE_PASSWORD_QUERY,
} from '@/utils/constants'
import { encrypt, decrypt } from '@/utils/jsencrypt'
import useUserStore from '@/store/modules/user'
import { getCaptchaImageApi } from '@/api/login/login'
import { crypto } from '@/utils/sm2'
import usePermissionStore from '@/store/modules/permissionNew'
import { messageError } from '@/utils/message'
import useTagsViewStore from '@/store/modules/tagsView'

const coverPoints = [
  '统一响应、异常处理与操作日志',
  '用户 / 角色 / 权限 / 日志 / 站内信',
  '读取表结构一键生成前后端代码',
  '微信、短信、MinIO、AI 插件化',
]

const userStore = useUserStore()
const route = useRoute()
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
    if (userStore.mustChangePassword) {
      router.push({
        path: FORCE_PASSWORD_PATH,
        query: FORCE_PASSWORD_QUERY,
      })
      return
    }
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
.login-page {
  display: flex;
  width: 100%;
  min-height: 100vh;
  background: #f5f7fa;
}

.login-cover {
  display: flex;
  flex: 1 1 56%;
  flex-direction: column;
  min-height: 100vh;
  padding: 44px 56px 32px;
  color: rgba(255, 255, 255, 0.92);
  background: #203553;
  box-sizing: border-box;
}

.cover-inner {
  display: flex;
  flex: 1;
  flex-direction: column;
  max-width: 560px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
}

.brand-logo {
  width: 40px;
  height: 40px;
  padding: 0;
  border-radius: 8px;
  background: transparent;
  box-sizing: border-box;
}

.brand-text {
  display: flex;
  flex-direction: column;
  line-height: 1.25;
}

.brand-name {
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 0.3px;
}

.brand-sub {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.6);
}

.cover-copy {
  margin-top: 72px;
}

.cover-kicker {
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 1.6px;
  color: #93b4e8;
}

.cover-title {
  margin: 14px 0 16px;
  font-size: 34px;
  font-weight: 600;
  line-height: 1.4;
  letter-spacing: 0.5px;
  color: #ffffff;
}

.cover-desc {
  margin: 0;
  max-width: 460px;
  font-size: 14px;
  line-height: 1.8;
  color: rgba(255, 255, 255, 0.68);
}

.cover-points {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px 24px;
  margin: 32px 0 0;
  padding: 0;
  max-width: 500px;
  list-style: none;

  li {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 13px;
    color: rgba(255, 255, 255, 0.8);
  }
}

.point-check {
  flex-shrink: 0;
  font-size: 12px;
  color: #93b4e8;
}

.cover-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 8px 0;
  margin-top: auto;
  padding-top: 40px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.55);

  span + span::before {
    margin: 0 10px;
    color: rgba(255, 255, 255, 0.3);
    content: '·';
  }
}

.cover-copyright {
  margin-top: 24px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.4);
}

.login-panel {
  display: flex;
  flex: 0 0 44%;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  padding: 32px 48px;
  box-sizing: border-box;
  background: #f5f7fa;
}

.panel-inner {
  width: 100%;
  max-width: 380px;
}

.mobile-brand {
  display: none;
  align-items: center;
  justify-content: center;
  gap: 10px;
  margin-bottom: 24px;
  font-size: 18px;
  font-weight: 600;
  color: #303133;

  img {
    width: 34px;
    height: 34px;
    border-radius: 6px;
  }
}

.login-card {
  padding: 32px 32px 24px;
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  background: #ffffff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.03);
}

.login-card-head {
  margin-bottom: 24px;

  h2 {
    margin: 0 0 8px;
    font-size: 22px;
    font-weight: 600;
    color: #303133;
  }

  p {
    margin: 0;
    font-size: 13px;
    color: #909399;
  }
}

.login-form {
  .input-icon {
    width: 15px;
    height: 15px;
    color: #a8abb2;
  }

  :deep(.ant-input-affix-wrapper) {
    border-color: #dcdfe6;
    border-radius: 6px;
    background: #ffffff;
    transition:
      border-color 0.2s ease,
      box-shadow 0.2s ease;

    &:hover {
      border-color: #b3cdf7;
    }

    &:focus-within {
      border-color: #2563eb;
      box-shadow: 0 0 0 2px rgba(37, 99, 235, 0.1);
    }

    input {
      font-size: 14px;
      background: transparent;
    }
  }

  :deep(.ant-form-item) {
    margin-bottom: 16px;
  }
}

.captcha-row {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 100%;

  .ant-input-affix-wrapper {
    flex: 1;
  }
}

.login-code {
  flex-shrink: 0;
  width: 112px;
  height: 40px;
  overflow: hidden;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
  background: #f5f7fa;
  cursor: pointer;

  .login-code-img {
    display: block;
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
}

.login-options {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: 2px 0 18px;
  font-size: 13px;
  color: #606266;
}

.login-submit-item {
  margin-bottom: 0 !important;
}

.login-submit {
  height: 42px;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  letter-spacing: 1px;
}

.register-link {
  float: right;
  margin-top: 12px;
}

.login-hint {
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid #ebeef5;
  font-size: 12px;
  text-align: center;
  color: #909399;

  code {
    margin: 0 3px;
    padding: 1px 5px;
    border-radius: 3px;
    font-size: 12px;
    color: #606266;
    background: #f2f4f7;
  }
}

.panel-copyright {
  margin-top: 20px;
  font-size: 12px;
  text-align: center;
  color: #a8abb2;
}

.link-type {
  color: #2563eb;
}

:deep(.ant-checkbox-wrapper) {
  font-size: 13px;
  color: #606266;
}

@media (max-width: 992px) {
  .login-cover {
    display: none;
  }

  .login-panel {
    flex: 1 1 100%;
    padding: 28px 20px;
  }

  .mobile-brand {
    display: flex;
  }
}

@media (max-width: 480px) {
  .login-card {
    padding: 24px 20px 20px;
  }
}
</style>
