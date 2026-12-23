<template>
  <a-config-provider :locale="locale" :theme="theme">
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

const theme = {
  hashed: false,
  token: {
    colorPrimary: '#2563eb',
    colorInfo: '#2563eb',
    colorLink: '#2563eb',
    borderRadius: 6,
    borderRadiusLG: 8,
    colorBgLayout: '#f5f7fa',
    controlHeight: 34,
    fontFamily:
      "-apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', 'Helvetica Neue', Arial, sans-serif",
  },
  components: {
    Card: {
      borderRadiusLG: 8,
    },
    Table: {
      headerBg: '#fafafa',
      headerColor: '#606266',
      rowHoverBg: '#f7faff',
      borderColor: '#f2f3f5',
    },
  },
}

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
