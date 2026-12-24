import {
  RouteLocationNormalized,
  RouteLocationNormalizedLoaded,
  NavigationGuardNext,
} from 'vue-router'
import { message } from 'ant-design-vue'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'
import { getToken } from '@/utils/auth'
import { isRelogin } from '@/utils/request'
import { isPathMatch } from '@/utils/validate'
import { FORCE_PASSWORD_PATH, FORCE_PASSWORD_QUERY } from '@/utils/constants'
import useSettingsStore from '@/store/modules/settings'
import usePermissionStore from '@/store/modules/permissionNew'
import useUserStore from '@/store/modules/user'
import useCurrentPath from '@/store/modules/courrentPath'
import useTagsViewStore from '@/store/modules/tagsView'
import router from './router'

const [messageApi] = message.useMessage()

NProgress.configure({ showSpinner: false })

const whiteList = ['/login', '/register', '/stu/homework/performance']

const isWhiteList = (path) =>
  whiteList.some((pattern) => isPathMatch(pattern, path))

const redirectToForcePassword = (
  to: RouteLocationNormalized,
  next: NavigationGuardNext
) => {
  if (to.path === FORCE_PASSWORD_PATH) {
    next()
  } else {
    next({
      path: FORCE_PASSWORD_PATH,
      query: FORCE_PASSWORD_QUERY,
      replace: true,
    })
  }
  NProgress.done()
}

const getDefaultRoute = (routes: any) => {
  const menus = usePermissionStore().flattenMenus
  const indexMenu = menus.find((item) => item.menuUrl === '/index')
  const firstMenu = menus.find((item) => item.menuType === 'Menu')
  const indexRoute = routes.find((item) => item.path === '/index')

  let toRoute = firstMenu
  routes.forEach((item) => {
    item.meta = {
      ...(item.meta || {}),
      affix: false,
    }
  })
  if (!indexMenu) {
    toRoute = null
    useTagsViewStore().delView(indexRoute)
  } else {
    indexRoute.meta.affix = true
  }
  if (!toRoute && firstMenu) {
    const firstRoute = routes.find((item) => item.path === firstMenu.menuUrl)
    if (firstRoute) {
      toRoute = firstRoute
      firstRoute.meta.affix = true
    }
  }
  routes.forEach((item) => {
    if (!item.meta.affix) {
      useTagsViewStore().delView(item)
    }
  })

  return toRoute
}

router.beforeEach(
  async (
    to: RouteLocationNormalized,
    from: RouteLocationNormalizedLoaded,
    next: NavigationGuardNext
  ) => {
    console.log('beforeEach to', to)
    NProgress.start()
    if (getToken()) {
      if (to.meta.title) {
        useSettingsStore().setTitle(to.meta.title)
      }

      if (useUserStore().mustChangePassword) {
        redirectToForcePassword(to, next)
        return
      }

      // has token
      if (to.path === '/login') {
        const toRoute = getDefaultRoute(router.getRoutes())
        next({ path: toRoute?.path || '/401' })
        NProgress.done()
      } else if (isWhiteList(to.path)) {
        next()
      } else if (!useUserStore()?.roles?.length) {
        isRelogin.show = true
        try {
          await useUserStore().getInfo()
          isRelogin.show = false
          if (useUserStore().mustChangePassword) {
            redirectToForcePassword(to, next)
            return
          }
          const accessRoutes = await usePermissionStore().generateRoutes()
          accessRoutes.forEach((route) => {
            router.addRoute(route) // 动态添加可访问路由表
          })
          const routes = router.getRoutes()
          const currentPath = useCurrentPath().currentPath
          const _path = currentPath.split('?')[0]
          if (
            currentPath &&
            routes.some((item) => item.path === _path) &&
            _path !== '/login'
          ) {
            useCurrentPath().setCurrentPath('')
            next({
              path: _path,
              query: { rd: Math.random().toString() },
              replace: true,
            }) // hack方法 确保addRoutes已完成
            return
          }
          let toRoute = getDefaultRoute(routes)
          console.log('router', router)
          if (!toRoute) {
            toRoute = to
          }
          next({ ...to, replace: true }) // hack方法 确保addRoutes已完成
        } catch (error: any) {
          try {
            await useUserStore().logOut()
          } catch (errorLogOut: any) {
            console.log(errorLogOut)
          }
          messageApi.error(error.message)
          next({ path: '/login' })
        }
      } else {
        next()
      }
    } else if (isWhiteList(to.path)) {
      // 没有token
      // 在免登录白名单，直接进入
      next()
    } else {
      // 没有token 否则全部重定向到登录页
      next(`/login?redirect=${to.fullPath}`) //
      NProgress.done()
    }
  }
)

router.afterEach(() => {
  NProgress.done()
})
