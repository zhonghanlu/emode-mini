<template>
  <a-config-provider :locale="locale" :theme="{ hashed: false }">
    <a-style-provider hash-priority="high">
      <!--++++++-->
      <context-holder></context-holder>
      <router-view />
    </a-style-provider>
  </a-config-provider>
</template>

<script setup>
// import { onBeforeUnmount, onMounted, ref } from 'vue'
import { ref } from 'vue'
import zhCN from 'ant-design-vue/es/locale/zh_CN'
import { contextHolder } from '@/utils/message'
// import { useRoute } from 'vue-router'
// import useCurrentPath from '@/store/modules/courrentPath'

const locale = ref(zhCN)

// const route = useRoute()
// const currentPathStore = useCurrentPath()

// const handleWindowBeforeUnload = () => {
//   currentPathStore.setCurrentPath(route.fullPath)
// }

// onMounted(() => {
//   window.addEventListener('beforeunload', handleWindowBeforeUnload)
// })

// onBeforeUnmount(() => {
//   window.removeEventListener('beforeunload', handleWindowBeforeUnload)
// })
</script>
