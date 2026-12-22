<template>
  <div class="navbar">
    <hamburger
      v-show="false"
      id="hamburger-container"
      :is-active="appStore.sidebar.opened"
      class="hamburger-container"
      @toggle-click="toggleSideBar"
    />
    <breadcrumb
      v-if="!settingsStore.topNav"
      id="breadcrumb-container"
      class="breadcrumb-container"
    />
    <top-nav
      v-if="settingsStore.topNav"
      id="topmenu-container"
      class="topmenu-container"
    />

    <div class="right-menu">
      <a-tooltip title="全屏">
        <screenfull id="screenfull" class="right-menu-item hover-effect" />
      </a-tooltip>

      <!-- <a-tooltip title="主题模式" effect="dark" placement="bottom">
          <div class="right-menu-item hover-effect theme-switch-wrapper" @click="toggleTheme">
            <svg-icon v-if="settingsStore.isDark" icon-class="sunny" />
            <svg-icon v-if="!settingsStore.isDark" icon-class="moon" />
          </div>
        </a-tooltip> -->
      <div class="avatar-container">
        <a-dropdown class="right-menu-item hover-effect" @click.prevent>
          <div class="avatar-wrapper">
            <img :src="userStore.avatar" class="user-avatar" />
            <CaretDownOutlined />
          </div>
          <template #overlay>
            <a-menu @click="handleCommand">
              <router-link to="/system/user/profile">
                <a-menu-item>个人中心</a-menu-item>
              </router-link>
              <a-menu-item v-if="settingsStore.showSettings" key="setLayout">
                <span>布局设置</span>
              </a-menu-item>
              <a-menu-divider />
              <a-menu-item key="logout">
                <span>退出登录</span>
              </a-menu-item>
            </a-menu>
          </template>
        </a-dropdown>
      </div>
    </div>
  </div>
</template>

<script setup>
import { createVNode } from 'vue'
import {
  CaretDownOutlined,
  ExclamationCircleOutlined,
} from '@ant-design/icons-vue'

import { Modal } from 'ant-design-vue'
import useAppStore from '@/store/modules/app'
import useSettingsStore from '@/store/modules/settings'
import useUserStore from '@/store/modules/user'
import Screenfull from '@/components/Screenfull'
import Hamburger from '@/components/Hamburger'
import TopNav from '@/components/TopNav'
import Breadcrumb from '@/components/Breadcrumb'

const appStore = useAppStore()
const userStore = useUserStore()
const settingsStore = useSettingsStore()

const emits = defineEmits(['setLayout'])
const setLayout = () => emits('setLayout')

const toggleSideBar = () => appStore.toggleSideBar()

const logout = async () => {
  await new Promise((resovle, reject) => {
    const modal = Modal.confirm({
      title: '提示',
      content: '确定注销并退出系统吗？',
      okText: '确定',
      cancelText: '取消',
      icon: createVNode(ExclamationCircleOutlined),
      onOk() {
        resovle('ok')
        modal.destroy()
      },
      onCancel() {
        reject(new Error('modal cancel'))
        modal.destroy()
      },
    })
  })

  await userStore.logOut()

  window.location.href = '/login'
}

const handleCommand = ({ key }) => {
  switch (key) {
    case 'setLayout':
      setLayout()
      break
    case 'logout':
      logout()
      break
    default:
      break
  }
}
</script>

<style lang="scss" scoped>
.navbar {
  position: relative;
  height: 70px;
  background: var(--navbar-bg);
  overflow: hidden;
  box-shadow: 0 1px 4px rgb(0, 21, 41, 0.02);

  .hamburger-container {
    float: left;
    height: 100%;
    line-height: 46px;
    cursor: pointer;
    transition: background 0.3s;
    -webkit-tap-highlight-color: transparent;

    &:hover {
      background: rgb(0, 0, 0, 0.25);
    }
  }

  .breadcrumb-container {
    float: left;
  }

  .topmenu-container {
    position: absolute;
    left: 0;
  }

  .errLog-container {
    display: inline-block;
    vertical-align: top;
  }

  .right-menu {
    float: right;
    display: flex;
    height: 100%;
    line-height: 70px;

    &:focus {
      outline: none;
    }

    .right-menu-item {
      display: inline-block;
      padding: 0 8px;
      height: 100%;
      font-size: 18px;
      vertical-align: text-bottom;
      color: var(--navbar-text);

      &.hover-effect {
        cursor: pointer;
        transition: background 0.3s;

        &:hover {
          background: rgb(0, 0, 0, 0.25);
        }
      }

      &.theme-switch-wrapper {
        display: flex;
        align-items: center;

        svg {
          transition: transform 0.3s;

          &:hover {
            transform: scale(1.15);
          }
        }
      }
    }

    .avatar-container {
      margin-right: 40px;

      .avatar-wrapper {
        position: relative;

        .user-avatar {
          border-radius: 10px;
          width: 40px;
          height: 40px;
          cursor: pointer;
        }

        i {
          position: absolute;
          top: 25px;
          right: -20px;
          font-size: 12px;
          cursor: pointer;
        }
      }
    }
  }
}
</style>

<style lang="scss">
.topmenu-container {
  &.ant-menu-horizontal {
    line-height: 66px;

    .ant-menu-item {
      padding: 0 32px !important;

      &::after {
        inset-inline: 32px !important;
      }
    }
  }
}
</style>
