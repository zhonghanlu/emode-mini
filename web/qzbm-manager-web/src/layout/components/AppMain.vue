<template>
  <section class="app-main">
    <router-view v-slot="{ Component, route }">
      <transition name="fade-transform" mode="out-in">
        <keep-alive :include="tagsViewStore.cachedViews">
          <component
            :is="Component"
            v-if="!route.meta.link"
            :key="route.path"
          />
        </keep-alive>
      </transition>
    </router-view>
    <iframe-toggle />
  </section>
</template>

<script setup>
import { onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import useTagsViewStore from '@/store/modules/tagsView'
import iframeToggle from './IframeToggle/index'

const _route = useRoute()
const tagsViewStore = useTagsViewStore()

function addIframe() {
  if (_route.meta.link) {
    useTagsViewStore().addIframeView(_route)
  }
}

onMounted(() => {
  addIframe()
})

watch(_route, () => {
  addIframe()
})
</script>

<style lang="scss" scoped>
.app-main {
  position: relative;
  width: 100%;
  min-height: calc(100vh - 32px);
  overflow: hidden;
  box-sizing: border-box;
}

.fixed-header + .app-main {
  padding-top: 70px;
}

.hasTagsView {
  .fixed-header + .app-main {
    padding-top: 110px;
  }
}
</style>

<style lang="scss">
::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}

::-webkit-scrollbar-track {
  background-color: #f1f1f1;
}

::-webkit-scrollbar-thumb {
  border-radius: 3px;
  background-color: #c0c0c0;
}
</style>
