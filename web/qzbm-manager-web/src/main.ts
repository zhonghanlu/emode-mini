import { createApp } from 'vue'

import useInitVueRequest from '@/utils/initVueRequest'

import dayjs from 'dayjs'
import 'dayjs/locale/zh-cn'

import Antd from 'ant-design-vue'
import 'ant-design-vue/dist/reset.css'

import '@/assets/styles/index.scss' // global css

import '@wangeditor/editor/dist/css/style.css'

import 'bytemd/dist/index.css'

import elementIcons from '@/components/SvgIcon/svgicon'

// svg图标
import 'virtual:svg-icons-register'

import App from '@/App.vue'

import './permission' // permission control

// 注册指令
import plugins from '@/plugins/index.js' // plugins

import router from '@/router/index.js'
import directive from '@/directive/index' // directive
import store from '@/store/index.js'
import SvgIcon from '@/components/SvgIcon'

// 字典标签组件
import DictTag from '@/components/DictTag'

useInitVueRequest()

const app = createApp(App)

// 全局组件挂载
app.component('DictTag', DictTag)

app.use(router)
app.use(store)
app.use(plugins)
app.use(elementIcons)
app.component('SvgIcon', SvgIcon)

directive(app)

app.use(Antd)

dayjs.locale('zh-cn')

app.mount('#app')
