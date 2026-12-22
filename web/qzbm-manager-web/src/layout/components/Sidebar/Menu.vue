<template>
  <a-menu
    v-model:openKeys="state.openKeys"
    v-model:selectedKeys="state.selectedKeys"
    :theme="theme"
    :inline-collapsed="false"
    :items="innerMenus"
    @click="handleClickMenu"
  ></a-menu>
</template>

<script lang="ts" setup>
import { reactive, computed, watch, h } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { isExternal } from '@/utils/validate'
import useSettingsStore from '@/store/modules/settings'
import usePermissionStore from '@/store/modules/permissionNew'
import { MenuInfo } from '@/api/login/login.d'
import SvgIcon from '@/components/SvgIcon/index.vue'

interface PropsType {
  menus: MenuInfo[]
}

interface InnerMenu {
  key: string
  path: string
  icon: any
  label: string
  title: string
  children?: InnerMenu[]
}

const props = defineProps<PropsType>()

const router = useRouter()
const route = useRoute()
const settingStore = useSettingsStore()
const permissionStore = usePermissionStore()

const flattenMenus = computed(() => permissionStore.flattenMenus)

const state = reactive({
  selectedKeys: ['1'],
  openKeys: [],
  preOpenKeys: [],
})

const theme = computed(() =>
  settingStore.sideTheme === 'theme-dark' ? 'dark' : 'light'
)

const innerMenus = computed(() => {
  console.log(props.menus, '+++')
  const transform = (menus: MenuInfo[]) =>
    menus.map((item) => {
      const menu: InnerMenu = {
        path: item.menuUrl || '',
        key: String(item.id),
        icon: () => {
          const iconClass = item.icon === '#' ? 'hash' : item.icon
          return h(SvgIcon, {
            iconClass,
            className: 'icon',
            style: { width: '16px', height: '16px' },
          })
        },
        label: item.menuName,
        title: item.menuName,
      }
      const children = transform(item.children)
      if (children.length) {
        menu.children = children
      }
      return menu
    })

  const newMenus = transform(props.menus)
  console.log(newMenus, '=====')

  return newMenus
})

watch(
  [() => route.path, () => flattenMenus.value],
  () => {
    const menudId = flattenMenus.value.find(
      (item) => item.menuUrl === route.path
    )?.id
    state.selectedKeys = menudId ? [String(menudId)] : []
  },
  {
    immediate: true,
  }
)

watch(
  () => state.openKeys,
  (_val, oldVal) => {
    state.preOpenKeys = oldVal
  }
)

const resolvePath = (routePath, routeQuery) => {
  if (isExternal(routePath)) {
    return routePath
  }
  if (routeQuery) {
    const query = JSON.parse(routeQuery)
    return { path: routePath, query }
  }
  return routePath
}

const handleClickMenu = ({ item }) => {
  console.log('item ==', item)
  const route = resolvePath(item.path, item.query)
  if (isExternal(item.path)) {
    window.open(route, '_blank')
  } else {
    router.push(route || '/index')
  }
}
</script>
