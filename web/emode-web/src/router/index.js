import { createWebHistory, createRouter } from 'vue-router'
/* Layout */
import Layout from '@/layout'

/**
 * Note: 路由配置项
 *
 * hidden: true                     // 当设置 true 的时候该路由不会再侧边栏出现 如401，login等页面
 * alwaysShow: true                 // 当你一个路由下面的 children 声明的路由大于1个时，自动会变成嵌套的模式
 * redirect: noRedirect             // 当设置 noRedirect 的时候该路由在面包屑导航中不可被点击
 * name:'router-name'               // 设定路由的名字，一定要填写不然使用<keep-alive>时会出现各种问题
 * query: '{"id": 1, "name": "ry"}' // 访问路由的默认传递参数
 * roles: ['admin', 'common']       // 访问路由的角色权限
 * permissions: ['a:a:a', 'b:b:b']  // 访问路由的菜单权限
 * meta : {
    noCache: true                   // 如果设置为true，则不会被 <keep-alive> 缓存(默认 false)
    title: 'title'                  // 设置该路由在侧边栏和面包屑中展示的名字
    icon: 'svg-name'                // 设置该路由的图标
    breadcrumb: false               // 如果设置为false，则不会在breadcrumb面包屑中显示
    activeMenu: '/system/user'      // 当路由设置了该属性，则会高亮相对应的侧边栏。
  }
 */

// 公共路由
export const constantRoutes = [
  {
    path: '/redirect',
    component: Layout,
    hidden: true,
    children: [
      {
        path: '/redirect/:path(.*)',
        component: () => import('@/views/redirect/index.vue'),
      },
    ],
  },
  {
    path: '/login',
    component: () => import('@/views/login'),
    hidden: true,
  },
  {
    path: '/:pathMatch(.*)*',
    component: () => import('@/views/error/404'),
    hidden: true,
  },
  {
    path: '/401',
    component: () => import('@/views/error/401'),
    hidden: true,
  },
  {
    path: '',
    component: Layout,
    redirect: '/index',
    children: [
      {
        path: '/index',
        component: () => import('@/views/index'),
        name: 'Index',
        meta: { title: '首页', icon: 'dashboard', affix: false },
      },
    ],
  },
  {
    path: '/system/user',
    component: Layout,
    hidden: true,
    redirect: 'noredirect',
    children: [
      {
        path: 'profile',
        component: () => import('@/views/system/user/profile/index'),
        name: 'Profile',
        meta: { title: '个人中心', icon: 'user' },
      },
    ],
  },
]

// 动态路由，基于用户权限动态去加载（菜单 menuUrl 需与 path 拼装结果一致）
export const dynamicRoutes = [
  {
    path: '/system',
    name: 'system',
    component: Layout,
    hidden: true,
    redirect: 'noredirect',
    children: [
      {
        path: 'user/index',
        component: () => import('@/views/system/user/index'),
        name: 'UserIndex',
        meta: { title: '用户管理', icon: 'UserOutlined', affix: false },
      },
      {
        path: 'role/index',
        component: () => import('@/views/system/role/index'),
        name: 'RoleIndex',
        meta: { title: '角色管理', icon: 'UserSwitchOutlined', affix: false },
      },
      {
        path: 'auth/index',
        component: () => import('@/views/system/auth/index'),
        name: 'AuthIndex',
        meta: {
          title: '权限管理',
          icon: 'DeploymentUnitOutlined',
          affix: false,
        },
      },
      {
        path: 'config/index',
        component: () => import('@/views/system/config/index'),
        name: 'ConfigIndex',
        meta: {
          title: '参数配置',
          icon: 'DeploymentUnitOutlined',
          affix: false,
        },
      },
      {
        path: 'file/index',
        component: () => import('@/views/system/file/index'),
        name: 'FileIndex',
        meta: { title: '文件管理', icon: 'FileOutlined', affix: false },
      },
      {
        path: 'login_log/index',
        component: () => import('@/views/system/log/login/index'),
        name: 'LoginLogIndex',
        meta: { title: '登录日志', icon: 'LoginOutlined', affix: false },
      },
      {
        path: 'opt_log/index',
        component: () => import('@/views/system/log/act/index'),
        name: 'ActLogIndex',
        meta: { title: '操作日志', icon: 'FileTextOutlined', affix: false },
      },
      {
        path: 'notice/index',
        component: () => import('@/views/system/notice/index'),
        name: 'NoticeIndex',
        meta: { title: '站内信', icon: 'MessageOutlined', affix: false },
      },
      {
        path: 'gen/index',
        component: () => import('@/views/system/gen/index'),
        name: 'GenIndex',
        meta: { title: '代码生成', icon: 'CodeOutlined', affix: false },
      },
      {
        path: 'monitor/index',
        component: () => import('@/views/system/monitor/index'),
        name: 'MonitorIndex',
        meta: { title: '系统监控', icon: 'MonitorOutlined', affix: false },
      },
    ],
  },
  {
    path: '/example',
    name: 'example',
    component: Layout,
    hidden: true,
    redirect: 'noredirect',
    children: [
      {
        path: 'demoItem/index',
        component: () => import('@/views/example/demoItem/index'),
        name: 'DemoItemIndex',
        meta: { title: 'CRUD示例', icon: 'TableOutlined', affix: false },
      },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes: constantRoutes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) {
      return savedPosition
    }
    return { top: 0 }
  },
})

export default router
