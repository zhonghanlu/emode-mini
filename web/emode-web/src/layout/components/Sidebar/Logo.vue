<template>
  <div class="sidebar-logo-container" :class="{ collapse: collapse }">
    <transition name="sidebarLogoFade">
      <router-link
        v-if="collapse"
        key="collapse"
        class="sidebar-logo-link"
        to="/"
      >
        <img v-if="logo" :src="logo" class="sidebar-logo" />
        <h1 v-else class="sidebar-title">{{ brand }}</h1>
      </router-link>
      <router-link v-else key="expand" class="sidebar-logo-link" to="/">
        <img v-if="logo" :src="logo" class="sidebar-logo" />
        <div class="sidebar-brand-text">
          <h1 class="sidebar-title">{{ brand }}</h1>
          <span v-if="subTitle" class="sidebar-subtitle">{{ subTitle }}</span>
        </div>
      </router-link>
    </transition>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import logo from '@/assets/logo/logo.svg'
import useSettingsStore from '@/store/modules/settings'

defineProps({
  collapse: {
    type: Boolean,
    required: true,
  },
})

const fullTitle = import.meta.env.VITE_APP_TITLE || 'emode-framework'
const titleParts = fullTitle.split(' ')
const brand = titleParts[0] || fullTitle
const subTitle = titleParts.slice(1).join(' ')
const settingsStore = useSettingsStore()
const sideTheme = computed(() => settingsStore.sideTheme)

// 获取Logo背景色

const getLogoBackground = computed(() => {
  if (settingsStore.isDark) {
    return 'var(--sidebar-bg)'
  }
  return sideTheme.value === 'theme-dark' ? '#304156' : '#ffffff'
})

// 获取Logo文字颜色

const getLogoTextColor = computed(() => {
  if (settingsStore.isDark) {
    return 'var(--sidebar-text)'
  }
  return sideTheme.value === 'theme-dark' ? '#fff' : '#1e293b'
})
</script>

<style lang="scss" scoped>
.sidebarLogoFade-enter-active {
  transition: opacity 1.5s;
}

.sidebarLogoFade-enter,
.sidebarLogoFade-leave-to {
  opacity: 0;
}

.sidebar-logo-container {
  position: relative;
  box-sizing: border-box;
  width: 100%;
  height: 70px;
  padding: 0 16px;
  text-align: left;
  background: v-bind(getLogoBackground);
  border-bottom: 1px solid #e4e7ed;
  overflow: hidden;

  & .sidebar-logo-link {
    display: flex;
    align-items: center;
    gap: 10px;
    width: 100%;
    height: 100%;

    & .sidebar-logo {
      flex-shrink: 0;
      width: 34px;
      height: 34px;
      border-radius: 6px;
    }

    & .sidebar-brand-text {
      display: flex;
      flex-direction: column;
      min-width: 0;
      line-height: 1.2;
    }

    & .sidebar-title {
      margin: 0;
      overflow: hidden;
      font-family: Avenir, 'Helvetica Neue', Arial, Helvetica, sans-serif;
      font-size: 15px;
      font-weight: 600;
      letter-spacing: 0.2px;
      color: v-bind(getLogoTextColor);
      white-space: nowrap;
      text-overflow: ellipsis;
    }

    & .sidebar-subtitle {
      margin-top: 2px;
      overflow: hidden;
      font-size: 11px;
      color: #909399;
      white-space: nowrap;
      text-overflow: ellipsis;
    }
  }

  &.collapse {
    padding: 0;

    .sidebar-logo-link {
      justify-content: center;
    }

    .sidebar-logo {
      margin-right: 0;
    }
  }
}
</style>
