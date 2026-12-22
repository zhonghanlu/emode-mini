import { createWebHistory, createRouter } from 'vue-router'
/* Layout */
import Layout from '@/layout'

/**
 * Note: 路由配置项
 *
 * hidden: true                     // 当设置 true 的时候该路由不会再侧边栏出现 如401，login等页面，或者如一些编辑页面/edit/1
 * alwaysShow: true                 // 当你一个路由下面的 children 声明的路由大于1个时，自动会变成嵌套的模式--如组件页面
 *                                  // 只有一个时，会将那个子路由当做根路由显示在侧边栏--如引导页面
 *                                  // 若你想不管路由下面的 children 声明的个数都显示你的根路由
 *                                  // 你可以设置 alwaysShow: true，这样它就会忽略之前定义的规则，一直显示根路由
 * redirect: noRedirect             // 当设置 noRedirect 的时候该路由在面包屑导航中不可被点击
 * name:'router-name'               // 设定路由的名字，一定要填写不然使用<keep-alive>时会出现各种问题
 * query: '{"id": 1, "name": "ry"}' // 访问路由的默认传递参数
 * roles: ['admin', 'common']       // 访问路由的角色权限
 * permissions: ['a:a:a', 'b:b:b']  // 访问路由的菜单权限
 * meta : {
    noCache: true                   // 如果设置为true，则不会被 <keep-alive> 缓存(默认 false)
    title: 'title'                  // 设置该路由在侧边栏和面包屑中展示的名字
    icon: 'svg-name'                // 设置该路由的图标，对应路径src/assets/icons/svg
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

// 动态路由，基于用户权限动态去加载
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
        meta: {
          title: '用户管理',
          icon: 'UserOutlined',
          affix: false,
        },
      },
      {
        path: 'role/index',
        component: () => import('@/views/system/role/index'),
        name: 'RoleIndex',
        meta: {
          title: '角色管理',
          icon: 'UserSwitchOutlined',
          affix: false,
        },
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
        meta: {
          title: '文件管理',
          icon: 'FileOutlined',
          affix: false,
        },
      },
      {
        path: 'login_log/index',
        component: () => import('@/views/system/log/login/index'),
        name: 'LoginLogIndex',
        meta: {
          title: '登录日志',
          icon: 'LoginOutlined',
          affix: false,
        },
      },
      {
        path: 'opt_log/index',
        component: () => import('@/views/system/log/act/index'),
        name: 'ActLogIndex',
        meta: {
          title: '操作日志',
          icon: 'FileTextOutlined',
          affix: false,
        },
      },
      {
        path: 'notice/index',
        component: () => import('@/views/system/notice/index'),
        name: 'NoticeIndex',
        meta: {
          title: '站内信',
          icon: 'MessageOutlined',
          affix: false,
        },
      },
    ],
  },
  {
    path: '/org',
    name: 'org',
    component: Layout,
    hidden: true,
    redirect: 'noredirect',
    children: [
      {
        path: 'stu/index',
        component: () => import('@/views/organizational/stu/index'),
        name: 'StuIndex',
        meta: {
          title: '学生管理',
          icon: 'UserOutlined',
          affix: false,
        },
      },
      {
        path: 'patriarch/index',
        component: () => import('@/views/organizational/patriarch/index'),
        name: 'PatriarchIndex',
        meta: {
          title: '家长管理',
          icon: 'UserOutlined',
          affix: false,
        },
      },
      {
        path: 'tea/index',
        component: () => import('@/views/organizational/teacher/index'),
        name: 'TeacherIndex',
        meta: {
          title: '教师管理',
          icon: 'UserOutlined',
          affix: false,
        },
      },
      {
        path: 'room/index',
        component: () => import('@/views/organizational/classroom/index'),
        name: 'RoomIndex',
        meta: {
          title: '教室管理',
          icon: 'UserOutlined',
          affix: false,
        },
      },
      {
        path: 'school/index',
        component: () => import('@/views/organizational/org/index'),
        name: 'OrgIndex',
        meta: {
          title: '校区管理',
          icon: 'UserOutlined',
          affix: false,
        },
      },
    ],
  },
  {
    path: '/course',
    name: 'course',
    component: Layout,
    hidden: true,
    redirect: 'noredirect',
    children: [
      {
        path: 'class/index',
        component: () => import('@/views/course/handlerClass/index'),
        name: 'HandlerClassIndex',
        meta: {
          title: '待核销管理',
          icon: 'UserOutlined',
          affix: false,
        },
      },
      {
        path: 'grade/index',
        component: () => import('@/views/course/classGrade/index'),
        name: 'ClassGradeIndex',
        meta: {
          title: '班级管理',
          icon: 'UserOutlined',
          affix: false,
        },
      },
      {
        path: 'schedule/index',
        component: () => import('@/views/course/schedule/index'),
        name: 'ScheduleIndex',
        meta: {
          title: '课表管理',
          icon: 'UserOutlined',
          affix: false,
        },
      },
      {
        path: 'up/index',
        component: () => import('@/views/course/up/index'),
        name: 'UpIndex',
        meta: {
          title: '上课管理',
          icon: 'UserOutlined',
          affix: false,
        },
      },
      {
        path: 'lack/index',
        component: () => import('@/views/course/lack/index'),
        name: 'LackIndex',
        meta: {
          title: '缺课管理',
          icon: 'UserOutlined',
          affix: false,
        },
      },
      {
        path: 'repair/index',
        component: () => import('@/views/course/repair/index'),
        name: 'RepairIndex',
        meta: {
          title: '补课管理',
          icon: 'UserOutlined',
          affix: false,
        },
      },
    ],
  },
  {
    path: '/sale',
    name: 'sale',
    component: Layout,
    hidden: true,
    redirect: 'noredirect',
    children: [
      {
        path: 'product/index',
        component: () => import('@/views/sale/product/index'),
        name: 'ProductIndex',
        meta: {
          title: '产品管理',
          icon: 'UserOutlined',
        },
      },
      {
        path: 'order/index',
        component: () => import('@/views/sale/order/index'),
        name: 'OrderIndex',
        meta: {
          title: '订单管理',
          icon: 'UserOutlined',
        },
      },
      {
        path: 'patch/index',
        component: () => import('@/views/sale/patchOrder/index'),
        name: 'PatchIndex',
        meta: {
          title: '线下收款',
          icon: 'UserOutlined',
        },
      },
    ],
  },
  {
    path: '/edu',
    name: 'edu',
    component: Layout,
    hidden: true,
    redirect: 'noredirect',
    children: [
      {
        path: 'tutorTeacher/index',
        component: () => import('@/views/edu/tutorTeacher/index'),
        name: 'TutorTeacherIndex',
        meta: {
          title: '家教老师',
          icon: 'UserOutlined',
        },
      },
      {
        path: 'tutorApply/index',
        component: () => import('@/views/edu/tutorApply/index'),
        name: 'TutorApplyIndex',
        meta: {
          title: '家教申请',
          icon: 'UserOutlined',
        },
      },
    ],
  },
  {
    path: '/operation',
    name: 'operation',
    component: Layout,
    hidden: true,
    redirect: 'noredirect',
    children: [
      {
        path: 'bill/index',
        component: () => import('@/views/operation/bill/index'),
        name: 'BillIndex',
        meta: {
          title: '总账管理',
          icon: 'UserOutlined',
        },
      },
      {
        path: 'poster/index',
        component: () => import('@/views/operation/poster/index'),
        name: 'PosterIndex',
        meta: {
          title: '海报管理',
          icon: 'UserOutlined',
        },
      },
      {
        path: 'pullNew/index',
        component: () => import('@/views/operation/pullNew/index'),
        name: 'PullNewIndex',
        meta: {
          title: '拉新管理',
          icon: 'UserOutlined',
        },
      },
      {
        path: 'idea/index',
        component: () => import('@/views/operation/idea/index'),
        name: 'IdeaIndex',
        meta: {
          title: '意见箱管理',
          icon: 'UserOutlined',
        },
      },
      {
        path: 'report/index',
        component: () => import('@/views/operation/report/index'),
        name: 'ReportIndex',
        meta: {
          title: '数据报表',
          icon: 'UserOutlined',
        },
      },
    ],
  },
  {
    path: '/stu',
    name: 'stu',
    component: Layout,
    hidden: true,
    redirect: 'noredirect',
    children: [
      {
        path: 'category/index',
        component: () => import('@/views/student/category/index'),
        name: 'StuCategoryIndex',
        meta: {
          title: '分类管理',
          icon: 'UserOutlined',
        },
      },
      {
        path: 'label/index',
        component: () => import('@/views/student/label/index'),
        name: 'StuLabelIndex',
        meta: {
          title: '标签管理',
          icon: 'UserOutlined',
        },
      },
      {
        path: 'question/index',
        component: () => import('@/views/student/question/index'),
        name: 'StuAquestionIndex',
        meta: {
          title: '问题管理',
          icon: 'UserOutlined',
        },
      },
      {
        path: 'paper/index',
        component: () => import('@/views/student/paper/index'),
        name: 'StuPaperIndex',
        meta: {
          title: '试卷管理',
          icon: 'UserOutlined',
        },
      },
      {
        path: 'homework/index',
        component: () => import('@/views/student/homework/list/index'),
        name: 'StuHomeworkIndex',
        meta: {
          title: '作业列表',
          icon: 'UserOutlined',
        },
      },
      {
        path: 'submit/index',
        component: () => import('@/views/student/submit/index'),
        name: 'StuSubmitIndex',
        meta: {
          title: '提交记录',
          icon: 'UserOutlined',
        },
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
