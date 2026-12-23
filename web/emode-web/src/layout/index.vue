<template>
  <div
    :class="classObj"
    class="app-wrapper"
    :style="{ '--current-color': theme }"
  >
    <div v-if="sidebar.opened" class="drawer-bg" @click="handleClickOutside" />
    <side-bar v-if="!sidebar.hide" class="sidebar-container" />
    <div
      :class="{ hasTagsView: needTagsView, sidebarHide: sidebar.hide }"
      class="main-container"
    >
      <div :class="{ 'fixed-header': fixedHeader }">
        <navbar @set-layout="setLayout" />
        <tags-view v-if="needTagsView" />
      </div>
      <app-main />
      <app-footer />
      <settings ref="settingRef" />
    </div>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import useAppStore from '@/store/modules/app'
import useSettingsStore from '@/store/modules/settings'
import { AppMain, Navbar, Settings, TagsView } from './components'
import SideBar from './components/Sidebar/index.vue'
import AppFooter from './components/Footer/index.vue'

const settingsStore = useSettingsStore()
const theme = computed(() => settingsStore.theme)
const sidebar = computed(() => useAppStore().sidebar)
const needTagsView = computed(() => settingsStore.tagsView)
const fixedHeader = computed(() => settingsStore.fixedHeader)

const classObj = computed(() => ({
  // hideSidebar: !sidebar.value.opened,
  // openSidebar: sidebar.value.opened,
  openSidebar: true,
  withoutAnimation: sidebar.value.withoutAnimation,
}))

function handleClickOutside() {
  useAppStore().closeSideBar({ withoutAnimation: false })
}

const settingRef = ref(null)
function setLayout() {
  settingRef.value.openSetting()
}
</script>

<style lang="scss" scoped>
@import '@/assets/styles/mixin';

.app-wrapper {
  @include clearfix;

  position: relative;
  width: 100%;
  height: 100%;
  background: var(--emode-bg);

  &.mobile.openSidebar {
    position: fixed;
    top: 0;
  }

  .drawer-bg {
    position: absolute;
    top: 0;
    width: 100%;
    height: 100%;
    opacity: 0.3;
    background: #000;
    z-index: 999;
  }

  .fixed-header {
    position: fixed;
    top: 0;
    right: 0;
    width: calc(100% - 200px);
    transition: width 0.28s;
    z-index: 9;
    background: #ffffff;
    border-bottom: 1px solid #e4e7ed;
  }

  &.hideSidebar .fixed-header {
    width: calc(100% - 80px);
  }

  &.sidebarHide .fixed-header {
    width: 100%;
  }

  .mobile .fixed-header {
    width: 100%;
  }
}
</style>
