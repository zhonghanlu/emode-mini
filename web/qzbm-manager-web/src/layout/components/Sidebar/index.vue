<template>
  <div :class="{ 'has-logo': showLogo }" class="sidebar-container">
    <logo v-if="showLogo" :collapse="false" />
    <SidebarMenu :menus="sidebarRouters"></SidebarMenu>
  </div>
</template>

<script lang="ts" setup>
import { computed } from 'vue'
import useSettingsStore from '@/store/modules/settings'
import usePermissionStore from '@/store/modules/permissionNew'
import SidebarMenu from './Menu.vue'
import Logo from './Logo.vue'

const settingsStore = useSettingsStore()
const permissionStore = usePermissionStore()

const sidebarRouters = computed(() => permissionStore.sidebarRouters)
const showLogo = computed(() => settingsStore.sidebarLogo)
const sideTheme = computed(() => settingsStore.sideTheme)

// 获取菜单背景色

const getMenuBackground = computed(() => {
  if (settingsStore.isDark) {
    return 'var(--sidebar-bg)'
  }
  return sideTheme.value === 'theme-dark' ? '#304156' : '#ffffff'
})
</script>

<style lang="scss" scoped>
.sidebar-container {
  padding-bottom: 32px;
  box-sizing: border-box;
  background-color: v-bind(getMenuBackground);

  .scrollbar-wrapper {
    background-color: v-bind(getMenuBackground);
  }
}
</style>
