<template>
  <a-breadcrumb class="app-breadcrumb" separator="/">
    <transition-group name="breadcrumb">
      <a-breadcrumb-item v-for="(item, index) in levelList" :key="index">
        <span v-if="index > 0" class="no-redirect">{{ item.menuName }}</span>
        <a v-else @click.prevent="handleLink(item)">{{ item.menuName }}</a>
      </a-breadcrumb-item>
    </transition-group>
  </a-breadcrumb>
</template>

<script lang="ts" setup>
import { ref, watchEffect } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import usePermissionStore from '@/store/modules/permissionNew'
import { MenuInfo } from '@/api/login/login.d'

type MenuInfoPartial = Partial<MenuInfo>

const route = useRoute()
const router = useRouter()
const permissionStore = usePermissionStore()
const levelList = ref<MenuInfoPartial[]>([])

function handleLink(item: MenuInfoPartial) {
  const { menuUrl } = item
  if (menuUrl) {
    router.push(menuUrl)
  }
}

function findParent(menu: MenuInfoPartial) {
  if (!menu?.parentId) {
    return []
  }
  const parent = permissionStore.flattenMenus.find(
    (item) => item.id === menu.parentId
  )
  return [parent].concat(findParent(parent))
}

function getBreadcrumb() {
  const target = permissionStore.flattenMenus.find(
    (item) => item.menuUrl === route.path
  )
  let matched = findParent(target as MenuInfoPartial)

  if (target && !matched.length) {
    matched = [target]
  }

  if (!matched.length && route.path !== '/index') {
    matched = [{ menuUrl: route.path, menuName: route.meta.title }]
  }
  if (route.path !== '/index') {
    matched = [{ menuUrl: '/index', menuName: '首页' }].concat(matched)
  }

  levelList.value = matched
}

watchEffect(() => {
  // if you go to the redirect page, do not update the breadcrumbs
  if (route.path.startsWith('/redirect/')) {
    return
  }
  getBreadcrumb()
})
getBreadcrumb()
</script>

<style lang="scss" scoped>
.app-breadcrumb.ant-breadcrumb {
  display: inline-block;
  margin-left: 8px;
  font-size: 14px;
  line-height: 50px;

  .no-redirect {
    color: #97a8be;
    cursor: text;
  }
}
</style>
