import { defineStore } from 'pinia'
// import auth from '@/plugins/auth'
// import router, { constantRoutes, dynamicRoutes } from '@/router'
import { constantRoutes, dynamicRoutes } from '@/router'
// import { getRouters } from '@/api/menu'
// import Layout from '@/layout/index'
// import ParentView from '@/components/ParentView'
// import InnerLink from '@/layout/components/InnerLink'
import { PermissionState } from './permission.d'
import { getUserDetailMenuApi } from '@/api/login/login'
// import { MenuInfo, MenuTypeEnum } from '@/api/login/login.d'
import { MenuInfo } from '@/api/login/login.d'

// 匹配views里面所有的.vue文件
const modules = import.meta.glob('./../../views/**/*.vue')

console.log('modules')
console.log(modules)

export const loadView = (view) => {
  let res
  Object.keys(modules).forEach((path) => {
    const dir = path.split('views/')[1].split('.vue')[0]
    if (dir === view) {
      res = () => modules[path]()
    }
  })
  return res
}

const filterMenu = (menus: MenuInfo[]) => {
  const filte人Menus = menus.filter(
    (item) => item.menuType === 'Directory' || item.menuType === 'Menu'
  )
  return filte人Menus.map((item) => {
    const menu = {
      ...item,
      children: filterMenu(item.children || []),
    }

    return menu
  })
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

const flattenMenu = (menus: MenuInfo[]) => {
  const flattenMenus: MenuInfo[] = []
  menus.forEach((item) => {
    flattenMenus.push({
      ...item,
    })
    if (item.children?.length) {
      flattenMenu(item.children).forEach((cItem) => {
        flattenMenus.push({
          ...cItem,
        })
      })
    }
  })
  return flattenMenus
}

const filterTopbarRoute = (menus: MenuInfo[]) =>
  menus.map((item) => {
    const menu = {
      ...item,
      children: [],
    }

    return menu
  })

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
      await getUserDetailMenuApi()
      const { data: res } = await getUserDetailMenuApi()
      const { data } = res
      // data.unshift({
      //   id: -1,
      //   parentId: 0,
      //   children: [],
      //   menuName: '首页',
      //   menuUrl: '/index',
      //   permissions: [],
      //   menuType: MenuTypeEnum.Menu,
      //   icon: '',
      //   sort: 0,
      // })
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
      // this.setSidebarRouters(permissionMenus)
      this.setSidebarRouters([])

      return permissionRoutes
    },
  },
  // persist属性来启用持久化功能
  persist: true,
})

export default usePermissionStore
