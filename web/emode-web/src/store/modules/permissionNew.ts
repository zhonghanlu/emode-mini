import { defineStore } from 'pinia'
import { constantRoutes, dynamicRoutes } from '@/router'
import { PermissionState } from './permission.d'
import { getUserDetailMenuApi } from '@/api/login/login'
import { MenuInfo } from '@/api/login/login.d'

// 匹配 views 里面所有的 .vue 文件
const modules = import.meta.glob('./../../views/**/*.vue')

export const loadView = (view: string) => {
  let res
  Object.keys(modules).forEach((path) => {
    const dir = path.split('views/')[1].split('.vue')[0]
    if (dir === view) {
      res = () => modules[path]()
    }
  })
  return res
}

const filterMenu = (menus: MenuInfo[]): MenuInfo[] => {
  const filteredMenus = menus.filter(
    (item) => item.menuType === 'Directory' || item.menuType === 'Menu'
  )
  return filteredMenus.map((item) => ({
    ...item,
    children: filterMenu(item.children || []),
  }))
}

const filterRoute = (routes: any[], menus: MenuInfo[]) => {
  const permissionRoutes: any[] = []
  routes.forEach((parentRoute) => {
    const children = parentRoute.children
      .filter((childRoute) =>
        menus.some(
          (menu) => menu.menuUrl === `${parentRoute.path}/${childRoute.path}`
        )
      )
      .map((childRoute) => {
        const permissionMenu = menus.find(
          (menu) => menu.menuUrl === `${parentRoute.path}/${childRoute.path}`
        )
        if (permissionMenu && permissionMenu.menuName) {
          childRoute.meta.title = permissionMenu.menuName
        }
        return childRoute
      })
    if (children.length) {
      permissionRoutes.push({
        ...parentRoute,
        children,
      })
    }
  })
  return permissionRoutes
}

const flattenMenu = (menus: MenuInfo[]): MenuInfo[] => {
  const flattenMenus: MenuInfo[] = []
  menus.forEach((item) => {
    flattenMenus.push({ ...item })
    if (item.children?.length) {
      flattenMenu(item.children).forEach((cItem) => {
        flattenMenus.push({ ...cItem })
      })
    }
  })
  return flattenMenus
}

const filterTopbarRoute = (menus: MenuInfo[]) =>
  menus.map((item) => ({
    ...item,
    children: [],
  }))

const usePermissionStore = defineStore('permission', {
  state: () => {
    const data: PermissionState = {
      routes: [],
      addRoutes: [],
      defaultRoutes: [],
      topbarRouters: [],
      sidebarRouters: [],
      flattenMenus: [],
      menus: [],
    }
    return data
  },
  actions: {
    setMenus(routes) {
      this.menus = routes
    },
    setRoutes(routes) {
      this.addRoutes = routes
      this.routes = constantRoutes.concat(routes)
    },
    setDefaultRoutes(routes) {
      this.defaultRoutes = constantRoutes.concat(routes)
    },
    setTopbarRoutes(routes) {
      this.topbarRouters = routes
    },
    setSidebarRouters(routes) {
      this.sidebarRouters = routes
    },
    setFlattenMenus(routes) {
      this.flattenMenus = routes
    },
    async generateRoutes() {
      const { data: res } = await getUserDetailMenuApi()
      const { data } = res
      const permissionMenus = filterMenu(data as MenuInfo[])
      const flattenMenus = flattenMenu(
        JSON.parse(JSON.stringify(permissionMenus))
      )
      const permissionRoutes = filterRoute(dynamicRoutes, flattenMenus)
      const topbarRoutes = filterTopbarRoute(permissionMenus)
      this.setFlattenMenus(flattenMenus)
      this.setTopbarRoutes(topbarRoutes)
      this.setMenus(permissionMenus)
      this.setRoutes(permissionMenus)
      this.setSidebarRouters([])

      return permissionRoutes
    },
  },
  persist: true,
})

export default usePermissionStore
