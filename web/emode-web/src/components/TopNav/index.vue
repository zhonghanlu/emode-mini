<template>
  <a-menu
    v-model:selectedKeys="selectedKeys"
    mode="horizontal"
    :items="topMenus"
    :disabledOverflow="true"
    @click="handleSelect"
  ></a-menu>
</template>

<script lang="ts" setup>
import {
  computed,
  h,
  watch,
  ref,
  onMounted,
  onBeforeUnmount,
  // nextTick,
} from 'vue'
import { useRoute, useRouter } from 'vue-router'
// import { constantRoutes } from '@/router'
import { isHttp } from '@/utils/validate'
import useAppStore from '@/store/modules/app'
// import useSettingsStore from '@/store/modules/settings'
import usePermissionStore from '@/store/modules/permissionNew'
import { MenuInfo } from '@/api/login/login.d'
import SvgIcon from '@/components/SvgIcon/index.vue'

interface InnerMenu {
  key: string
  path: string
  icon: any
  label: string
  title: string
  children?: InnerMenu[]
}

const selectedKeys = ref<string[]>([])
// 顶部栏初始数
const visibleNumber = ref<number | null>(null)
// 当前激活菜单的 index
// const currentIndex = ref(null);
// 隐藏侧边栏路由
const hideList = ['/index', '/user/profile']

const appStore = useAppStore()
// const settingsStore = useSettingsStore()
const permissionStore = usePermissionStore()
const route = useRoute()
const router = useRouter()

// 主题颜色
// const theme = computed(() => settingsStore.theme);
// 所有的路由信息
const routes = computed(() => permissionStore.menus as MenuInfo[])
const topbarRouters = computed(
  () => permissionStore.topbarRouters as MenuInfo[]
)
const flattenMenus = computed(() => permissionStore.flattenMenus as MenuInfo[])

const transformMenu = (item: MenuInfo): InnerMenu => ({
  path: item.menuUrl || '',
  key: String(item.id),
  icon: () => {
    if (!item.icon) {
      return ''
    }
    const iconClass = item.icon === '#' ? 'hash' : item.icon
    return h(SvgIcon, {
      iconClass,
      className: 'icon',
      style: { width: '16px', height: '16px' },
    })
  },
  label: item.menuName,
  title: item.menuName,
})

// 顶部显示菜单
const topMenus = computed(() => {
  let menus = topbarRouters.value
    .map((item) => transformMenu(item))
    .filter((item) => item.path !== '/index')

  if (visibleNumber.value && menus.length >= visibleNumber.value) {
    const max = visibleNumber.value as number
    const showMenus = menus.filter((item, index) => index < max)
    const moreMenus = menus.filter((item, index) => index >= max)
    if (moreMenus.length) {
      showMenus.push({
        key: 'more',
        path: '',
        label: '更多菜单',
        title: '更多菜单',
        icon: () => {
          return h(SvgIcon, {
            iconClass: 'more',
            className: 'icon',
            style: { width: '16px', height: '16px' },
          })
        },
        children: moreMenus,
      })
    }
    menus = showMenus
  }
  return menus
})

const findTopParentMenu = (menus: MenuInfo[], childMenu?: MenuInfo) => {
  let targetMenu = menus?.find((item) => item.id === childMenu?.id)
  if (targetMenu) {
    return targetMenu
  }
  let parentMenu
  menus?.forEach((item) => {
    if (targetMenu) {
      return
    }
    if (!targetMenu) {
      targetMenu = findTopParentMenu(item.children, childMenu)
    }
    if (targetMenu) {
      parentMenu = item
    }
  })
  return parentMenu
}

const activeRoutes = (menuParent: InnerMenu) => {
  const subMenus =
    routes.value.find((item) => String(item.id) === menuParent.key)?.children ||
    []
  permissionStore.setSidebarRouters(subMenus)
  return subMenus
}

watch([route, () => topMenus.value], () => {
  const { path } = route
  let activeMenu = flattenMenus.value.find((item) => item.menuUrl === path)
  let topParentMenu = findTopParentMenu(routes.value, activeMenu)
  if (!topParentMenu && path === '/index' && topMenus.value.length) {
    topParentMenu = routes.value.find(
      (item) => String(item.id) === topMenus.value[0].key
    )
  }
  if (
    topParentMenu &&
    topParentMenu?.children.length &&
    hideList.indexOf(path) === -1
  ) {
    activeMenu = topParentMenu
    appStore.toggleSideBarHide(false)
  }
  //  else if (!topParentMenu?.children?.length) {
  //   appStore.toggleSideBarHide(true)
  // }
  let innerMenu = topMenus.value.find(
    (item) => item.key === String(topParentMenu?.id)
  )
  if (!innerMenu) {
    topMenus.value.forEach((parentItem) => {
      innerMenu = parentItem.children?.find(
        (item) => item.key === String(topParentMenu?.id)
      )
    })
  }
  if (topParentMenu && innerMenu) {
    activeRoutes(innerMenu)
    selectedKeys.value = [String(topParentMenu.id)]
  } else {
    selectedKeys.value = []
  }
})

function setVisibleNumber() {
  const width = document.body.getBoundingClientRect().width - 400
  visibleNumber.value = parseInt(String(width / 160), 10)
}

const handleSelect = ({ item }: { item: { originItemValue: InnerMenu } }) => {
  const { path } = item.originItemValue
  if (path && isHttp(path)) {
    // http(s):// 路径新窗口打开
    window.open(path, '_blank')
  } else if (path) {
    router.push({ path })
    // appStore.toggleSideBarHide(true)
  } else {
    // 显示左侧联动菜单
    activeRoutes(item.originItemValue)
    appStore.toggleSideBarHide(false)
  }
}

onMounted(() => {
  setVisibleNumber()
  window.addEventListener('resize', setVisibleNumber)
})
onBeforeUnmount(() => {
  window.removeEventListener('resize', setVisibleNumber)
})
</script>

<style lang="scss"></style>
